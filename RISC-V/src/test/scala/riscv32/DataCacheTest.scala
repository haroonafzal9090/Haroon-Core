package riscv32

import chisel3._
import chiseltest._
import org.scalatest.FreeSpec

class DataCacheTest extends FreeSpec with ChiselScalatestTester {
  "D-cache should cache a refilled data word" in {
    test(new DataCache) { dut =>
      dut.io.address.poke(0x10.U)
      dut.io.invalidateValid.poke(false.B)
      dut.io.invalidateAddress.poke(0.U)
      dut.io.refillValid.poke(false.B)
      dut.io.refillAddress.poke(0x10.U)
      dut.io.refillData(0).poke(100.U)
      dut.io.refillData(1).poke(200.U)
      dut.io.refillData(2).poke(300.U)
      dut.io.refillData(3).poke(400.U)
      dut.io.cacheHit.expect(false.B)
      dut.io.refillValid.poke(true.B)
      dut.clock.step()
      dut.io.refillValid.poke(false.B)
      dut.io.cacheHit.expect(true.B)
      dut.io.dataOut.expect(100.U)

      // A store invalidates the indexed line; the next load must miss.
      dut.io.invalidateAddress.poke(0x10.U)
      dut.io.invalidateValid.poke(true.B)
      dut.clock.step()
      dut.io.invalidateValid.poke(false.B)
      dut.io.cacheHit.expect(false.B)
    }
  }
}
