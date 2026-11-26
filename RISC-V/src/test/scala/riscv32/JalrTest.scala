package riscv32

import chisel3._
import chiseltest._
import org.scalatest.FreeSpec

class JalrTest extends FreeSpec with ChiselScalatestTester {

  "Jalr should calculate jump target correctly" in {

    test(new Jalr) { dut =>

      // ================================================
      // Basic JALR
      // target = in1 + in2
      // ================================================

      dut.io.in1.poke(100.S)
      dut.io.in2.poke(20.S)

      dut.clock.step()

      // 100 + 20 = 120
      dut.io.out.expect(120.S)


      // ================================================
      // JALR with odd result
      // LSB should be cleared
      // ================================================

      dut.io.in1.poke(100.S)
      dut.io.in2.poke(21.S)

      dut.clock.step()

      // 100 + 21 = 121
      // 121 & ~1 = 120
      dut.io.out.expect(120.S)


      // ================================================
      // JALR with even result
      // ================================================

      dut.io.in1.poke(200.S)
      dut.io.in2.poke(30.S)

      dut.clock.step()

      // 200 + 30 = 230
      dut.io.out.expect(230.S)


      // ================================================
      // Negative immediate
      // ================================================

      dut.io.in1.poke(100.S)
      dut.io.in2.poke(-20.S)

      dut.clock.step()

      // 100 + (-20) = 80
      dut.io.out.expect(80.S)
    }
  }
}