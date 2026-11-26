package riscv32

import chisel3._
import chiseltest._
import org.scalatest.FreeSpec

class CntrlDecodeTest extends FreeSpec with ChiselScalatestTester {

  "CntrlDecode should generate correct control signals" in {

    test(new CntrlDecode) { dut =>

      // Default all inputs = 0
      dut.io.R.poke(false.B)
      dut.io.Load.poke(false.B)
      dut.io.Store.poke(false.B)
      dut.io.Branch1.poke(false.B)
      dut.io.I.poke(false.B)
      dut.io.Jal.poke(false.B)
      dut.io.Jalr.poke(false.B)
      dut.io.Lui.poke(false.B)
      dut.io.Auipc.poke(false.B)

      // =================================================
      // R-TYPE
      // =================================================

      dut.io.R.poke(true.B)

      dut.clock.step()

      dut.io.RegWrite.expect(true.B)
      dut.io.MemRead.expect(false.B)
      dut.io.MemWrite.expect(false.B)
      dut.io.Branch.expect(false.B)

      dut.io.AluOp.expect("b000".U)
      dut.io.OpA.expect("b00".U)
      dut.io.OpB.expect(OperandBSelect.RS2)
      dut.io.NextPc.expect(NextPCSelect.PC_PLUS_4)


      // =================================================
      // I-TYPE
      // =================================================

      dut.io.R.poke(false.B)
      dut.io.I.poke(true.B)

      dut.clock.step()

      dut.io.RegWrite.expect(true.B)
      dut.io.AluOp.expect("b001".U)
      dut.io.OpA.expect("b00".U)
      dut.io.OpB.expect(OperandBSelect.IMM)


      // =================================================
      // LOAD
      // =================================================

      dut.io.I.poke(false.B)
      dut.io.Load.poke(true.B)

      dut.clock.step()

      dut.io.RegWrite.expect(true.B)
      dut.io.MemRead.expect(true.B)
      dut.io.MemWrite.expect(false.B)
      dut.io.MemtoReg.expect(true.B)

      dut.io.AluOp.expect("b100".U)
      dut.io.OpB.expect(OperandBSelect.IMM)


      // =================================================
      // STORE
      // =================================================

      dut.io.Load.poke(false.B)
      dut.io.Store.poke(true.B)

      dut.clock.step()

      dut.io.RegWrite.expect(false.B)
      dut.io.MemWrite.expect(true.B)
      dut.io.MemRead.expect(false.B)

      dut.io.AluOp.expect("b101".U)
      dut.io.OpB.expect(OperandBSelect.IMM)


      // =================================================
      // BRANCH
      // =================================================

      dut.io.Store.poke(false.B)
      dut.io.Branch1.poke(true.B)

      dut.clock.step()

      dut.io.Branch.expect(true.B)
      dut.io.RegWrite.expect(false.B)

      dut.io.AluOp.expect("b010".U)
      dut.io.OpB.expect(OperandBSelect.RS2)
      dut.io.NextPc.expect(NextPCSelect.TARGET)


      // =================================================
      // JAL
      // =================================================

      dut.io.Branch1.poke(false.B)
      dut.io.Jal.poke(true.B)

      dut.clock.step()

      dut.io.RegWrite.expect(true.B)
      dut.io.AluOp.expect("b011".U)

      dut.io.OpA.expect("b01".U)
      dut.io.OpB.expect(OperandBSelect.IMM)

      dut.io.NextPc.expect(NextPCSelect.TARGET)


      // =================================================
      // JALR
      // =================================================

      dut.io.Jal.poke(false.B)
      dut.io.Jalr.poke(true.B)

      dut.clock.step()

      dut.io.RegWrite.expect(true.B)
      dut.io.AluOp.expect("b011".U)

      dut.io.OpA.expect("b00".U)
      dut.io.OpB.expect(OperandBSelect.IMM)

      dut.io.NextPc.expect(NextPCSelect.JALR)


      // =================================================
      // LUI
      // =================================================

      dut.io.Jalr.poke(false.B)
      dut.io.Lui.poke(true.B)

      dut.clock.step()

      dut.io.RegWrite.expect(true.B)
      dut.io.AluOp.expect("b110".U)

      dut.io.OpA.expect("b10".U)
      dut.io.OpB.expect(OperandBSelect.IMM)


      // =================================================
      // AUIPC
      // =================================================

      dut.io.Lui.poke(false.B)
      dut.io.Auipc.poke(true.B)

      dut.clock.step()

      dut.io.RegWrite.expect(true.B)
      dut.io.AluOp.expect("b110".U)

      dut.io.OpA.expect("b01".U)
      dut.io.OpB.expect(OperandBSelect.IMM)
    }
  }
}