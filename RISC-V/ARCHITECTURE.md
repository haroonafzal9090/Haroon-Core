# Architecture Notes

This document complements `README.md` with a more detailed description of the pipeline, hazard controls, and cache path. The implementation in `src/main/scala/riscv32/` is the source of truth.

## 1. Pipeline stages and registers

```mermaid
flowchart TD
    A[IF: PC and I-cache fetch] --> B[IF/ID register]
    B --> C[ID: decode, RF read, immediate]
    C --> D[ID/EX register]
    D --> E[EX: forwarding, ALU, branch/jump decision]
    E --> F[EX/MEM register]
    F --> G[MEM: D-cache / store path]
    G --> H[MEM/WB register]
    H --> I[WB: result selection and RF write]
    I -. writeback/bypass .-> C
    I -. forwarding .-> E
```

- **IF/ID** holds the fetched instruction, its PC, and PC+4. A stall prevents new fetch data from replacing the current entry; a flush clears the entry.
- **ID/EX** carries decoded register indices/data, immediate, ALU selections, memory controls, register-write controls, and jump/branch metadata. `Top.scala` holds its inputs during selected cache waits and flushes it for bubbles/redirects.
- **EX/MEM** carries the ALU result, store data, destination register, and memory/writeback control signals. Its `hold` input prevents the stage from advancing during a backend wait.
- **MEM/WB** carries the ALU result, loaded data, PC+4, destination register, and writeback controls.

## 2. Data hazards

### Forwarding

The EX stage begins with the values captured in ID/EX. If a newer producer is found, the forwarding muxes replace those values:

1. Prefer a matching EX/MEM result when that instruction writes a register and is not a load whose value is not yet available as an ALU result.
2. Otherwise use the matching MEM/WB writeback value.
3. Otherwise retain the register-file value captured in ID/EX.

A separate WB-to-ID bypass handles a register being written back while decode reads the same register.

### Load-use stall

A load-use hazard is detected when the ID/EX instruction is a load, its destination register is nonzero, and the instruction in IF/ID actually uses that destination as `rs1` and/or `rs2`. The front end waits and ID/EX is flushed to create a bubble. The source-use checks matter because immediate fields can occupy the same instruction bit positions as register indices without being true register operands.

### Control-flow flush

Taken branches and jumps redirect the PC. Younger wrong-path work must be flushed. If a cache stall is active, `Top.scala` delays applying the redirect until the cache wait is clear, preventing a redirect from being lost while the pipeline is held.

## 3. Cache address and capacity

Each cache stores eight lines. Each line has four 32-bit words (16 bytes), for 128 bytes of data storage per cache. The I-cache and D-cache are separate instances, so their data capacities are independent.

For a byte address `A`:

- `tag = A[31:7]`
- `index = A[6:4]`
- `wordOffset = A[3:2]`
- `A[1:0]` is not used to select a sub-word value because the current cache interface returns 32-bit words.

A cache hit requires both a valid selected line and a matching tag. On a miss, the controller aligns the address down to a 16-byte block boundary and requests four sequential 32-bit words. The returned block is written to the cache line, including its tag and valid bit.

## 4. Controller state machine

```mermaid
stateDiagram-v2
    [*] --> idle
    idle --> read: valid request + cache miss
    idle --> idle: cache hit / response
    read --> read: capture each memory word
    read --> refill: fourth word captured
    refill --> response: assert refillValid
    response --> idle: return requested word
```

The controller retains the requested byte address while fetching the block. Its `memAddress` output is a word index. For example, a block beginning at byte address `0x20` starts at word index `8`, then reads word indices `8`, `9`, `10`, and `11`.

## 5. Store and invalidation behavior

The current data path is write-through: a store is sent to backing `DataMem`, and the D-cache valid bit at the store address's index is cleared. The cache does not use dirty bits or write-back. The next load to that line must miss and refill from backing memory, avoiding reuse of a stale cached copy.

Invalidation clears only the valid bit; it does not erase the data or tag registers. That is sufficient because a line with `valid = false` cannot count as a hit. An invalidation can evict a different tag that maps to the same index, causing an unnecessary miss, but does not make the old line valid.

## 6. Important verification checks

When modifying this project, verify at least:

- Load-use dependency immediately after a load.
- EX/MEM and MEM/WB forwarding priority.
- Taken branch flush and JAL/JALR redirect behavior.
- I-cache and D-cache misses while instructions are in flight.
- Refill word order and selected word offset.
- Store followed by load to the same cache index/address.
- Back-to-back requests and redirects occurring near cache waits.

Always run the relevant tests and `sbt test`; documentation is not a substitute for simulation evidence.
