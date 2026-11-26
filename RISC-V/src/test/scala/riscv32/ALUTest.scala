package riscv32

import chisel3._
import chiseltest._
import org.scalatest.FreeSpec

class ALUTest extends FreeSpec with ChiselScalatestTester {

  "ALU should perform all operations correctly" in {

    test(new ALU) { dut =>
      // ================================================
      // ADD
      // ================================================

      dut.io.aluControl.poke("b00000".U)
      dut.io.in1.poke(10.S)
      dut.io.in2.poke(5.S)

      dut.clock.step()

      dut.io.out.expect(15.S)

      // ================================================
      // SLL
      // ================================================

      dut.io.aluControl.poke("b00001".U)
      dut.io.in1.poke(3.S)
      dut.io.in2.poke(2.S)

      dut.clock.step()

      dut.io.out.expect(12.S)

      // ================================================
      // SLT
      // ================================================

      dut.io.aluControl.poke("b00010".U)
      dut.io.in1.poke(5.S)
      dut.io.in2.poke(10.S)

      dut.clock.step()

      dut.io.out.expect(1.S)

      dut.io.in1.poke(10.S)
      dut.io.in2.poke(5.S)

      dut.clock.step()

      dut.io.out.expect(0.S)

      // ================================================
      // SLTU
      // ================================================

      dut.io.aluControl.poke("b00011".U)
      dut.io.in1.poke(5.S)
      dut.io.in2.poke(10.S)

      dut.clock.step()

      dut.io.out.expect(1.S)

      // ================================================
      // XOR
      // ================================================

      dut.io.aluControl.poke("b00100".U)
      dut.io.in1.poke(10.S)
      dut.io.in2.poke(6.S)

      dut.clock.step()

      dut.io.out.expect(12.S)

      // ================================================
      // SRL
      // ================================================

      dut.io.aluControl.poke("b00101".U)
      dut.io.in1.poke(16.S)
      dut.io.in2.poke(2.S)

      dut.clock.step()

      dut.io.out.expect(4.S)

      // ================================================
      // OR
      // ================================================

      dut.io.aluControl.poke("b00110".U)
      dut.io.in1.poke(10.S)
      dut.io.in2.poke(6.S)

      dut.clock.step()

      dut.io.out.expect(14.S)

      // ================================================
      // AND
      // ================================================

      dut.io.aluControl.poke("b00111".U)
      dut.io.in1.poke(10.S)
      dut.io.in2.poke(6.S)

      dut.clock.step()

      dut.io.out.expect(2.S)

      // ================================================
      // SUB
      // ================================================

      dut.io.aluControl.poke("b01000".U)
      dut.io.in1.poke(10.S)
      dut.io.in2.poke(5.S)

      dut.clock.step()

      dut.io.out.expect(5.S)

      // ================================================
      // SRA
      // ================================================

      dut.io.aluControl.poke("b01101".U)
      dut.io.in1.poke(-16.S)
      dut.io.in2.poke(2.S)

      dut.clock.step()

      dut.io.out.expect(-4.S)

      // ================================================
      // BEQ
      // ================================================

      dut.io.aluControl.poke("b10000".U)
      dut.io.in1.poke(10.S)
      dut.io.in2.poke(10.S)

      dut.clock.step()

      dut.io.out.expect(1.S)
      dut.io.Branch.expect(1.U)

      // BEQ false
      dut.io.in2.poke(5.S)

      dut.clock.step()

      dut.io.out.expect(0.S)
      dut.io.Branch.expect(0.U)

      // ================================================
      // BNE
      // ================================================

      dut.io.aluControl.poke("b10001".U)
      dut.io.in1.poke(10.S)
      dut.io.in2.poke(5.S)

      dut.clock.step()

      dut.io.out.expect(1.S)
      dut.io.Branch.expect(1.U)

      // ================================================
      // BLT
      // ================================================

      dut.io.aluControl.poke("b10100".U)
      dut.io.in1.poke(5.S)
      dut.io.in2.poke(10.S)

      dut.clock.step()

      dut.io.out.expect(1.S)
      dut.io.Branch.expect(1.U)

      // ================================================
      // BGE
      // ================================================

      dut.io.aluControl.poke("b10101".U)
      dut.io.in1.poke(10.S)
      dut.io.in2.poke(5.S)

      dut.clock.step()

      dut.io.out.expect(1.S)
      dut.io.Branch.expect(1.U)

      // ================================================
      // BLTU
      // ================================================

      dut.io.aluControl.poke("b10110".U)
      dut.io.in1.poke(5.S)
      dut.io.in2.poke(10.S)

      dut.clock.step()

      dut.io.out.expect(1.S)
      dut.io.Branch.expect(1.U)

      // ================================================
      // BGEU
      // ================================================

      dut.io.aluControl.poke("b10111".U)
      dut.io.in1.poke(10.S)
      dut.io.in2.poke(5.S)

      dut.clock.step()

      dut.io.out.expect(1.S)
      dut.io.Branch.expect(1.U)
// BLTU with negative value
      dut.io.aluControl.poke("b10110".U)
      dut.io.in1.poke(-16.S)
      dut.io.in2.poke(8.S)

      dut.clock.step()

      dut.io.out.expect(0.S)
      dut.io.Branch.expect(0.U)

// BGEU with negative value
      dut.io.aluControl.poke("b10111".U)
      dut.io.in1.poke(8.S)
      dut.io.in2.poke(-16.S)

      dut.clock.step()

      dut.io.out.expect(0.S)
      dut.io.Branch.expect(0.U)

      // ================================================
      // JAL / JALR
      // ================================================

      dut.io.aluControl.poke("b11111".U)
      dut.io.in1.poke(100.S)
      dut.io.in2.poke(20.S)

      dut.clock.step()

      dut.io.out.expect(100.S)
    }
  }
}
