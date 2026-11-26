package riscv32

import chisel3._
import chiseltest._
import org.scalatest.FreeSpec

/** Standalone integration test for the pipelined Fibonacci program. */
class FibonacciTest extends FreeSpec with ChiselScalatestTester {

  private def readReg(dut: Top, index: Int): BigInt = {
    dut.io.Debug_Reg_Addr.poke(index.U)
    dut.io.Debug_Reg_Data.peek().litValue
  }

  "Fibonacci program should calculate x1 through x9 correctly" in {
    test(new Top("src/main/resources/fibonacci.txt")) { dut =>
      dut.io.Debug_Reg_Addr.poke(0.U)
      dut.clock.step(100)

      assert(readReg(dut, 1) == 0)
      assert(readReg(dut, 2) == 1)
      assert(readReg(dut, 3) == 1)
      assert(readReg(dut, 4) == 2)
      assert(readReg(dut, 5) == 3)
      assert(readReg(dut, 6) == 5)
      assert(readReg(dut, 7) == 8)
      assert(readReg(dut, 8) == 13)
      assert(readReg(dut, 9) == 21)
    }
  }
}
