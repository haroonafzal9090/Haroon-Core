package riscv32

import chisel3._
import chiseltest._
import org.scalatest.FreeSpec

class InstructionMemoryTest extends FreeSpec with ChiselScalatestTester {
  "Instruction Memory should return the instruction at a byte-addressed PC" in {
    test(new InstructionMemory("src/main/resources/instr.txt")) { dut =>
      val instructions = Seq(
        BigInt("00800093", 16), // addi x1, x0, 8
        BigInt("00200113", 16), // addi x2, x0, 2
        BigInt("002082B3", 16),
        BigInt("40208333", 16),
        BigInt("002093B3", 16),
        BigInt("0020A433", 16),
        BigInt("0020B4B3", 16),
        BigInt("0020C533", 16)
      )

      instructions.zipWithIndex.foreach { case (instruction, index) =>
        dut.io.addr.poke((index * 4).U)
        dut.io.inst.expect(instruction.U)
      }
    }
  }
}
