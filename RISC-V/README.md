# Haroon-Core — Pipelined RISC-V Processor in Chisel

An educational 32-bit RISC-V-style processor implemented in **Scala and Chisel**, featuring a five-stage pipeline, hazard handling, forwarding, instruction/data caches, and simulation tests.

> **Project status:** This repository contains the RTL and test sources. The complete test suite was **not run while preparing this archive** because `sbt` is not installed in the packaging environment. Run `sbt test` locally before treating the current revision as fully verified.

## Features

- Five-stage pipeline: **IF → ID → EX → MEM → WB**
- Instruction decode, immediate generation, ALU control and arithmetic/logic operations
- Register file with a debug read port
- Pipeline registers between stages
- EX/MEM and MEM/WB forwarding, plus WB-to-ID bypass
- Load-use hazard detection and pipeline stall/bubble handling
- Branch, JAL and JALR redirect/flush handling
- Separate direct-mapped instruction and data caches
- Four-word cache-block refill controller
- Write-through data-memory stores with D-cache line invalidation
- Program images for hazard and Fibonacci-style integration tests

## Architecture at a glance

```mermaid
flowchart LR
    PC[Program Counter] --> IC[I-Cache + Controller]
    IC --> IFID[IF/ID]
    IFID --> DEC[Decode + Register File + Immediate]
    DEC --> IDEX[ID/EX]
    IDEX --> EX[ALU + Forwarding + Branch/JALR]
    EX --> EXMEM[EX/MEM]
    EXMEM --> DC[D-Cache + Controller]
    DC --> MEMWB[MEM/WB]
    MEMWB --> WB[Writeback Mux]
    WB --> RF[Register File]
    RF --> DEC
    EX --> PC
```

The I-cache and D-cache have independent data/tag/valid storage and independent cache-controller state machines. Cache misses delay pipeline progress while the controller fetches a whole block.

## Repository layout

```text
RISC-V/
├── README.md
├── PIPELINE_README.md
├── CACHE_IMPLEMENTATION.md
├── build.sbt
├── project/
│   └── build.properties
└── src/
    ├── main/
    │   ├── resources/
    │   │   ├── instr.txt
    │   │   ├── hazards.txt
    │   │   └── fibonacci.txt
    │   └── scala/riscv32/
    │       ├── Top.scala
    │       ├── ProgramCounter.scala
    │       ├── IF_ID.scala
    │       ├── ID_EXE.scala
    │       ├── EXE_MEM.scala
    │       ├── MEM_WB.scala
    │       ├── DirectMappedCache.scala
    │       ├── InstructionCache.scala
    │       ├── DataCache.scala
    │       ├── CacheController.scala
    │       └── ... decode, ALU, register-file and memory modules
    └── test/scala/riscv32/
        └── ... unit and integration tests
```

## Requirements

Install a compatible Java JDK and SBT. The project is configured for Scala **2.12.13**, Chisel **3.4.3**, and ChiselTest **0.3.3** in `build.sbt`. These are older versions; use a Java/SBT setup compatible with this toolchain if dependency resolution or compilation fails.

Check installations:

```bash
java -version
sbt --version
```

## Build and test

Run these commands from the directory containing `build.sbt`:

```bash
# Compile main and test sources
sbt compile
sbt Test/compile

# Run all tests
sbt test

# Run selected cache tests
sbt "testOnly riscv32.DirectMappedCacheTest"
sbt "testOnly riscv32.CacheControllerTest"
sbt "testOnly riscv32.InstructionCacheTest"
sbt "testOnly riscv32.DataCacheTest"

# Run processor-level tests individually
sbt "testOnly riscv32.TopTest"
sbt "testOnly riscv32.FibonacciTest"
```

Test success should be determined from the actual SBT output. A test source existing in the repository does not, by itself, mean it has passed.

## Run the processor in a test

The `Top` module accepts a path to a text file containing machine-code instructions, one hexadecimal instruction per line. Existing tests instantiate it with a program file, for example:

```scala
test(new Top("src/main/resources/hazards.txt")) { dut =>
  dut.clock.step(80)
  // Read architectural registers through the debug port.
}
```

`Top` exposes `PC_Out`, `Reg_Out`, and a debug register address/data pair. The provided tests show how to drive and inspect these signals using ChiselTest.

## Pipeline and hazard behavior

- **IF:** PC supplies a byte address; the instruction controller checks/refills the I-cache.
- **ID:** decode and register reads occur; WB data can be bypassed to decode-stage operands.
- **EX:** forwarded operands feed the ALU and branch/jump target logic.
- **MEM:** load requests use the D-cache; stores update backing memory and invalidate the corresponding D-cache index.
- **WB:** a mux selects ALU result, load data, or PC+4 for register writeback.
- **Load-use:** when an instruction in ID/EX is a load whose destination is needed by the following instruction, the front end is stalled and a bubble is injected.
- **Control flow:** a resolved redirect flushes younger instructions. If a cache wait is active, the redirect is delayed until the wait can complete safely.

Detailed notes: [`PIPELINE_README.md`](PIPELINE_README.md).

## Cache design

Each cache is direct-mapped and contains 8 lines × 16 bytes per line = **128 bytes of data capacity**. Each block holds four 32-bit words. Address fields are:

| Address bits | Meaning |
|---|---|
| `[31:7]` | Tag (25 bits) |
| `[6:4]` | Line index (3 bits) |
| `[3:0]` | Byte offset within a 16-byte block |
| `[3:2]` | Word selector for the 32-bit word returned by this implementation |

On a miss, the controller reads four consecutive words, refills the selected line, then returns the requested word. The D-cache uses **write-through plus line invalidation** rather than dirty-bit/write-back behavior. See [`CACHE_IMPLEMENTATION.md`](CACHE_IMPLEMENTATION.md).

## Test coverage map

| Test | Main behavior exercised |
|---|---|
| `TopTest` | Store/load, load-use stall, forwarding and taken-branch flush |
| `FibonacciTest` | Integration test for the Fibonacci program and register results |
| `DirectMappedCacheTest` | Miss, refill, hit, and same-index/different-tag conflict |
| `DataCacheTest` | D-cache refill/read and invalidation after a store-like event |
| `InstructionCacheTest` | Instruction-cache refill and word selection |
| `CacheControllerTest` | Four-word memory read sequence, refill and response |
| `ALUTest`, `ALUControlTest` | ALU operations and control selection |
| `TypeDecodeTest`, `CntrlDecodeTest`, `ImmGenerationTest` | Decode, control and immediate generation |
| `RFTest`, `DataMemTest`, `InstructionMemoryTest` | Register file and memory behavior |
| `ProgramCounterTest`, `JalrTest`, operand-select tests | PC/jump and operand selection modules |

## Known scope and limitations

- This is an educational implementation of a RISC-V subset, not a claim of complete RV32I compliance.
- The backing memory and cache-controller address widths/ranges are sized for the current small simulation environment.
- The controller reads a fixed four-word block; cache timing is tied to the current asynchronous memory model.
- The I-cache is read-only in this design and its invalidation input is tied off.
- Run and review the complete test suite after changes to pipeline timing, branch handling, cache refill, or memory interfaces.

## Contributing

1. Create a feature branch.
2. Make a focused change and add/update tests.
3. Run `sbt compile` and relevant tests, followed by `sbt test` when possible.
4. Include test results in the pull request description.

## License

No license file was present in the supplied project archive. Add a license only after choosing the terms under which you want others to use, modify, and redistribute this project.
