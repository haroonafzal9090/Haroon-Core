package riscv32

import chisel3._
import chiseltest._
import org.scalatest.FreeSpec

class OperandASelectTest extends FreeSpec with ChiselScalatestTester {

  "it should select RS1 by default" in {

    test(new OperandASelect) { dut =>

      dut.io.lui.poke(false.B)
      dut.io.jal.poke(false.B)
      dut.io.jalr.poke(false.B)

      dut.io.select.expect("b00".U)

    }
  }

  "it should select ZERO for LUI" in {

    test(new OperandASelect) { dut =>

      dut.io.lui.poke(true.B)
      dut.io.jal.poke(false.B)
      dut.io.jalr.poke(false.B)

      dut.io.select.expect("b10".U)

    }
  }

  "it should select PC for JAL" in {

    test(new OperandASelect) { dut =>

      dut.io.lui.poke(false.B)
      dut.io.jal.poke(true.B)
      dut.io.jalr.poke(false.B)

      dut.io.select.expect("b01".U)

    }
  }

  "it should select RS1 for JALR" in {

    test(new OperandASelect) { dut =>

      dut.io.lui.poke(false.B)
      dut.io.jal.poke(false.B)
      dut.io.jalr.poke(true.B)

      dut.io.select.expect("b00".U)

    }
  }
}