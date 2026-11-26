package riscv32

import chisel3._
import chiseltest._
import org.scalatest.FreeSpec

class InstructionCacheTest extends FreeSpec with ChiselScalatestTester {
  "I-cache should independently cache instruction words" in {
    test(new InstructionCache) { dut =>
      dut.io.address.poke(0x04.U)
      dut.io.invalidateValid.poke(false.B)
      dut.io.invalidateAddress.poke(0.U)
      dut.io.refillValid.poke(false.B)
      dut.io.refillAddress.poke(0x00.U)
      dut.io.refillData(0).poke(0x13.U)
      dut.io.refillData(1).poke(0x12345678.U)
      dut.io.refillData(2).poke(0xAA.U)
      dut.io.refillData(3).poke(0xBB.U)
      dut.io.cacheHit.expect(false.B)
      dut.io.refillValid.poke(true.B)
      dut.clock.step()
      dut.io.refillValid.poke(false.B)
      dut.io.cacheHit.expect(true.B)
      dut.io.dataOut.expect(0x12345678.U)
    }
  }
}
