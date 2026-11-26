package riscv32

import chisel3._
import chiseltest._
import org.scalatest.FreeSpec

class RFTest extends FreeSpec with ChiselScalatestTester {
  "register file should write and read values and keep x0 at zero" in {
    test(new RF) { dut =>
      dut.io.raddr1.poke(0.U)
      dut.io.raddr2.poke(0.U)
      dut.io.debugAddr.poke(0.U)
      dut.io.wen.poke(false.B)
      dut.io.waddr.poke(0.U)
      dut.io.wdata.poke(0.S)
      dut.clock.step()

      dut.io.wen.poke(true.B)
      dut.io.waddr.poke(5.U)
      dut.io.wdata.poke(21.S)
      dut.clock.step()

      dut.io.wen.poke(false.B)
      dut.io.raddr1.poke(5.U)
      dut.io.rdata1.expect(21.S)

      dut.io.wen.poke(true.B)
      dut.io.waddr.poke(0.U)
      dut.io.wdata.poke(99.S)
      dut.clock.step()
      dut.io.debugAddr.poke(0.U)
      dut.io.debugData.expect(0.S)
    }
  }
}
