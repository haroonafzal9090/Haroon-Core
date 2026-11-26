# RISC-V 5-stage pipeline

This project implements a small educational 5-stage RISC-V pipeline:

1. **IF** — instruction fetch using the byte-addressed PC.
2. **ID** — instruction decode, register reads, control and immediate generation.
3. **EX** — ALU operations, branch decision and forwarding.
4. **MEM** — data-memory access.
5. **WB** — register-file writeback.

## Pipeline-register files

- `src/main/scala/riscv32/IF_ID.scala` contains the standalone `IF_ID` module. It carries PC, PC+4 and the fetched instruction, and supports stall/flush.
- `src/main/scala/riscv32/ID_EXE.scala` contains the standalone `ID_EXE` module. It carries decoded operands, immediate, register numbers and control signals, and supports flush/bubble injection.
- `src/main/scala/riscv32/EXE_MEM.scala` contains the standalone `EXE_MEM` module. It carries the ALU result, store data, destination register and memory/writeback controls.
- `src/main/scala/riscv32/MEM_WB.scala` contains the standalone `MEM_WB` module. It carries the memory result, ALU result, PC+4 and writeback controls.

## Hazard handling

- EX/MEM-to-EX forwarding for ALU results.
- MEM/WB-to-EX forwarding.
- MEM/WB-to-ID bypass for register-file read/write timing.
- One-cycle stall for a load-use dependency.
- IF/ID and ID/EXE flush on taken branch, JAL and JALR.

## Tests

Run from the project root:

```bash
sbt test
```

- `src/test/scala/riscv32/FibonacciTest.scala` is the separate Fibonacci integration test. It loads `src/main/resources/fibonacci.txt` and checks x1..x9 = `0, 1, 1, 2, 3, 5, 8, 13, 21`.
- `src/test/scala/riscv32/TopTest.scala` checks `src/main/resources/hazards.txt`, including store/load, load-use stall, forwarding and taken-branch flush.
- `ImmGenerationTest` uses a correctly encoded `SW x20, 20(x2)` instruction (`0x01412A23`).
- `ALUControlTest` drives `funct7` to zero for R-type OR/AND, as those instructions have bit 30 cleared.

`InstructionMemoryTest` checks the default program using byte addresses (`0, 4, 8, ...`), matching how the PC addresses instructions.

Note: this is an educational subset, not a complete RV32I implementation. The test suite must be run in an environment with the project's Scala/SBT dependencies installed before treating it as verified.
