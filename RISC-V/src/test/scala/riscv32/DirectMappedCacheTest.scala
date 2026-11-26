package riscv32

import chisel3._
import chiseltest._
import org.scalatest.FreeSpec

class DirectMappedCacheTest extends FreeSpec with ChiselScalatestTester {
  "DirectMappedCache should miss, refill, hit and detect tag conflicts" in {
    test(new DirectMappedCache) { dut =>
      dut.io.address.poke(0x24.U)
      dut.io.invalidateValid.poke(false.B)
      dut.io.invalidateAddress.poke(0.U)
      dut.io.refillValid.poke(false.B)
      dut.io.refillAddress.poke(0.U)
      dut.io.refillData.foreach(_.poke(0.U))
      dut.io.cacheHit.expect(false.B)

      dut.io.refillAddress.poke(0x20.U)
      dut.io.refillData(0).poke(0x11111111.U)
      dut.io.refillData(1).poke(0x22222222.U)
      dut.io.refillData(2).poke(0x33333333.U)
      dut.io.refillData(3).poke(0x44444444.U)
      dut.io.refillValid.poke(true.B)
      dut.clock.step()
      dut.io.refillValid.poke(false.B)
      dut.io.cacheHit.expect(true.B)
      dut.io.dataOut.expect(0x22222222.U) // address 0x24: word offset 1

      dut.io.address.poke(0xA0.U) // same index (2), different tag
      dut.io.cacheHit.expect(false.B)
    }
  }
}
