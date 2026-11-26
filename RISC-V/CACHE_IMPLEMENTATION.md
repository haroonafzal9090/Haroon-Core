# I-Cache and D-Cache Integration (RISC-V, Chisel)

## What was added

- `InstructionCache.scala`: named I-cache module. It reuses the project's direct-mapped cache RTL but is instantiated independently.
- `DataCache.scala`: named D-cache module, also with independent valid/tag/data registers.
- `CacheController.scala`: exposes `memoryRequest`, asserted during the four-word refill phase, so Top can select the correct memory address.
- `DirectMappedCache.scala`: supports store invalidation. The D-cache uses a **write-through + invalidate** policy: stores update DataMem and invalidate the cache line with the same index. This prevents a later load from reading stale cached data.
- `Top.scala`: separate I-cache/controller and D-cache/controller. Instruction fetches now come from the I-cache; loads use the D-cache. The pipeline is held while either controller is waiting for a miss response.
- Unit tests under `src/test/scala/riscv32/` for cache hit/miss/refill, tag conflict, controller block reads, and each cache's independent behavior.

## Cache geometry

| Setting | Value |
|---|---:|
| Capacity per cache | 128 bytes (0.125 KiB) |
| Block size | 16 bytes |
| Lines | 8 |
| Words per block | 4 x 32-bit words |
| Mapping | Direct mapped |
| Byte offset | address bits [3:0] |
| Line index | address bits [6:4] |
| Tag | address bits [31:7] |

I-cache and D-cache each have their own 128-byte storage; total cache data storage is 256 bytes, excluding tags and valid bits.

## How a read works

1. The CPU supplies a byte address.
2. The cache checks its valid bit and tag at index `[6:4]`.
3. On a hit, it selects the word using address bits `[3:2]`.
4. On a miss, the controller aligns to the 16-byte block and requests four consecutive 32-bit words.
5. The controller asserts `refillValid`; the cache stores the four words, tag, and valid bit.
6. The controller returns the requested word and the pipeline resumes.

The backing `DataMem` in this project is 256 x 32-bit words (1 KiB) and uses word-indexed addresses. `InstructionMemory` is byte-addressed at its interface and internally indexes words. The controller's `memAddress` is a word index; Top converts it to a byte address for instruction memory.

## Store behavior

The current implementation is write-through with line invalidation, not write-back:

- A store writes to DataMem.
- The D-cache invalidates the indexed line.
- A subsequent load misses and refills from the updated DataMem.

This is simple and safe for the current single-core teaching design. It avoids dirty bits and write-back state.

## Run the tests

From the project directory (`RISC-V`):

```bash
sbt "testOnly riscv32.DirectMappedCacheTest"
sbt "testOnly riscv32.CacheControllerTest"
sbt "testOnly riscv32.InstructionCacheTest"
sbt "testOnly riscv32.DataCacheTest"
```

Run all tests:

```bash
sbt test
```

## Important integration note

These are module-level tests. After they pass, run the existing full processor tests/programs (including the project's hazard and Fibonacci programs) to validate timing across the complete pipeline. Cache refill and instruction-fetch stall behavior are especially important to verify in the full-core simulation.
