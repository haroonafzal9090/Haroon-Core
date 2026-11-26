package riscv32

import chisel3._
import chiseltest._
import org.scalatest.FreeSpec

class DataMemTest extends FreeSpec with ChiselScalatestTester {

  "DataMem should read and write data correctly" in {

    test(new DataMem) { dut =>

      // --------------------------------------------------
      // Address = 5
      // Write 100
      // --------------------------------------------------

      dut.io.addr.poke(5.U)

      dut.io.data_in(0).poke(100.U)
      dut.io.data_in(1).poke(200.U)
      dut.io.data_in(2).poke(300.U)
      dut.io.data_in(3).poke(400.U)

      dut.io.data_selector.poke(0.U)
      dut.io.wr_en.poke(true.B)

      dut.clock.step()

      // --------------------------------------------------
      // Read address 5
      // --------------------------------------------------

      dut.io.wr_en.poke(false.B)

      dut.io.addr.poke(5.U)
      dut.io.data_out.expect(100.U)


      // --------------------------------------------------
      // Address = 100
      // Write 500
      // --------------------------------------------------

      dut.io.addr.poke(100.U)

      dut.io.data_in(0).poke(500.U)
      dut.io.data_selector.poke(0.U)

      dut.io.wr_en.poke(true.B)

      dut.clock.step()

      // --------------------------------------------------
      // Read address 100
      // --------------------------------------------------

      dut.io.wr_en.poke(false.B)

      dut.io.addr.poke(100.U)
      dut.io.data_out.expect(500.U)


      // --------------------------------------------------
      // Address = 255
      // Test maximum 8-bit address
      // --------------------------------------------------

      dut.io.addr.poke(255.U)

      dut.io.data_in(0).poke(999.U)
      dut.io.data_selector.poke(0.U)

      dut.io.wr_en.poke(true.B)

      dut.clock.step()

      // --------------------------------------------------
      // Read address 255
      // --------------------------------------------------

      dut.io.wr_en.poke(false.B)

      dut.io.addr.poke(255.U)
      dut.io.data_out.expect(999.U)

      println("DataMem Test Passed")
    }
  }
}