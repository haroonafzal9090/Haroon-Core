package riscv32

import chisel3._
import chiseltest._
import org.scalatest.FreeSpec

class TopTest extends FreeSpec with ChiselScalatestTester {

  def readReg(dut: Top, index: Int): BigInt = {
    dut.io.Debug_Reg_Addr.poke(index.U)
    dut.io.Debug_Reg_Data.peek().litValue
  }

  "pipeline should handle store, load-use stall, forwarding, and taken-branch flush" in {
    test(new Top("src/main/resources/hazards.txt")) { dut =>
      dut.io.Debug_Reg_Addr.poke(0.U)
      dut.clock.step(80)

      assert(readReg(dut, 1) == 42)
      assert(readReg(dut, 2) == 42)
      assert(readReg(dut, 3) == 84)
      assert(readReg(dut, 4) == 0) // wrong-path instruction must be flushed
      assert(readReg(dut, 5) == 7)
    }
  }
}
