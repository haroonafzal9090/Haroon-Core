package riscv32

import chisel3._
import chiseltest._
import org.scalatest.FreeSpec

class ProgramCounterTest extends FreeSpec with ChiselScalatestTester {

  "ProgramCounter should update PC correctly" in {

    test(new ProgramCounter) { dut =>

      // Initial PC
      dut.io.pc.expect(0.U)
      dut.io.pc4.expect(4.U)

      // Next PC = 4
      dut.io.input.poke(4.U)
      dut.clock.step()

      dut.io.pc.expect(4.U)
      dut.io.pc4.expect(8.U)

      // Next PC = 8
      dut.io.input.poke(8.U)
      dut.clock.step()

      dut.io.pc.expect(8.U)
      dut.io.pc4.expect(12.U)

      // Next PC = 20
      dut.io.input.poke(20.U)
      dut.clock.step()

      dut.io.pc.expect(20.U)
      dut.io.pc4.expect(24.U)

      println("ProgramCounter Test Passed")
    }
  }
}