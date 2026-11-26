package riscv32

import chisel3._
import chiseltest._
import org.scalatest.FreeSpec

class OperandBSelectTest extends FreeSpec with ChiselScalatestTester {

  "OperandBSelect should select RS2 or IMM" in {

    test(new OperandBSelect) { dut =>

      // RS2
      dut.io.select.poke(OperandBSelect.RS2)
      dut.io.rs2.poke(25.S)
      dut.io.imm.poke(100.S)

      dut.clock.step()

      dut.io.out.expect(25.S)


      // IMM
      dut.io.select.poke(OperandBSelect.IMM)
      dut.io.rs2.poke(25.S)
      dut.io.imm.poke(100.S)

      dut.clock.step()

      dut.io.out.expect(100.S)


      // Negative immediate
      dut.io.select.poke(OperandBSelect.IMM)
      dut.io.imm.poke(-20.S)

      dut.clock.step()

      dut.io.out.expect(-20.S)
    }
  }
}