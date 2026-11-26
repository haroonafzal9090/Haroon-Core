package riscv32

import chisel3._
import chiseltest._
import org.scalatest.FreeSpec

class CacheControllerTest extends FreeSpec with ChiselScalatestTester {
  "CacheController should request four words and return refilled data" in {
    test(new CacheController) { dut =>
      dut.io.requestValid.poke(false.B)
      dut.io.requestAddress.poke(0.U)
      dut.io.cacheHit.poke(false.B)
      dut.io.cacheData.poke(0.U)
      dut.io.memReadData.poke(0.U)
      dut.clock.step()

      dut.io.requestValid.poke(true.B)
      dut.io.requestAddress.poke(0x24.U)
      dut.io.cacheHit.poke(false.B)
      dut.clock.step()
      dut.io.requestValid.poke(false.B)

      for (i <- 0 until 4) {
        dut.io.memoryRequest.expect(true.B)
        dut.io.memAddress.expect((8 + i).U) // byte 0x20 block -> word index 8
        dut.io.memReadData.poke((0xA0 + i).U)
        dut.clock.step()
      }
      dut.io.refillValid.expect(true.B)
      dut.clock.step()
      dut.io.cacheHit.poke(true.B)
      dut.io.cacheData.poke(0xA1.U)
      dut.io.responseValid.expect(true.B)
      dut.io.responseData.expect(0xA1.U)
    }
  }
}
