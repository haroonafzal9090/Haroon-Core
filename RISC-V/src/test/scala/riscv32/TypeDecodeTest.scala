package riscv32
import chisel3._
import chiseltest._
import org.scalatest.FreeSpec
import TYPE_OPCODE._

class TypeDecodeTest extends FreeSpec with ChiselScalatestTester {

  "TypeDecode" in {
    test(new TypeDecode) { dut =>
      // ==========================================
      // R-TYPE
      // Opcode = 0110011
      // ==========================================

      dut.io.instr.poke("b00000000000000000000000000110011".U)

      dut.io.r_type.expect(true.B)
      dut.io.i_type.expect(false.B)
      dut.io.load.expect(false.B)
      dut.io.s_type.expect(false.B)
      dut.io.sb_type.expect(false.B)
      dut.io.lui.expect(false.B)
      dut.io.jal.expect(false.B)
      dut.io.jalr.expect(false.B)

      // ==========================================
      // I-TYPE
      // Opcode = 0010011
      // ==========================================

      dut.io.instr.poke("b00000000000000000000000000010011".U)

      dut.io.r_type.expect(false.B)
      dut.io.i_type.expect(true.B)
      dut.io.load.expect(false.B)
      dut.io.s_type.expect(false.B)
      dut.io.sb_type.expect(false.B)
      dut.io.lui.expect(false.B)
      dut.io.jal.expect(false.B)
      dut.io.jalr.expect(false.B)

      // ==========================================
      // LOAD
      // Opcode = 0000011
      // ==========================================

      dut.io.instr.poke("b00000000000000000000000000000011".U)

      dut.io.r_type.expect(false.B)
      dut.io.i_type.expect(false.B)
      dut.io.load.expect(true.B)
      dut.io.s_type.expect(false.B)
      dut.io.sb_type.expect(false.B)
      dut.io.lui.expect(false.B)
      dut.io.jal.expect(false.B)
      dut.io.jalr.expect(false.B)

      // ==========================================
      // S-TYPE / STORE
      // Opcode = 0100011
      // ==========================================

      dut.io.instr.poke("b00000000000000000000000000100011".U)

      dut.io.r_type.expect(false.B)
      dut.io.i_type.expect(false.B)
      dut.io.load.expect(false.B)
      dut.io.s_type.expect(true.B)
      dut.io.sb_type.expect(false.B)
      dut.io.lui.expect(false.B)
      dut.io.jal.expect(false.B)
      dut.io.jalr.expect(false.B)

      // ==========================================
      // SB-TYPE / BRANCH
      // Opcode = 1100011
      // ==========================================

      dut.io.instr.poke("b00000000000000000000000001100011".U)

      dut.io.r_type.expect(false.B)
      dut.io.i_type.expect(false.B)
      dut.io.load.expect(false.B)
      dut.io.s_type.expect(false.B)
      dut.io.sb_type.expect(true.B)
      dut.io.lui.expect(false.B)
      dut.io.jal.expect(false.B)
      dut.io.jalr.expect(false.B)

      // ==========================================
      // LUI
      // Opcode = 0110111
      // ==========================================

      dut.io.instr.poke("b00000000000000000000000000110111".U)

      dut.io.r_type.expect(false.B)
      dut.io.i_type.expect(false.B)
      dut.io.load.expect(false.B)
      dut.io.s_type.expect(false.B)
      dut.io.sb_type.expect(false.B)
      dut.io.lui.expect(true.B)
      dut.io.jal.expect(false.B)
      dut.io.jalr.expect(false.B)

      // ==========================================
      // AUIPC
      // Opcode = 0010111
      // ==========================================

      dut.io.instr.poke("b00000000000000000000000000010111".U)

      dut.io.r_type.expect(false.B)
      dut.io.i_type.expect(false.B)
      dut.io.load.expect(false.B)
      dut.io.s_type.expect(false.B)
      dut.io.sb_type.expect(false.B)
      dut.io.lui.expect(false.B)
      dut.io.jal.expect(false.B)
      dut.io.jalr.expect(false.B)

      // ==========================================
      // JAL
      // Opcode = 1101111
      // ==========================================

      dut.io.instr.poke("b00000000000000000000000001101111".U)

      dut.io.r_type.expect(false.B)
      dut.io.i_type.expect(false.B)
      dut.io.load.expect(false.B)
      dut.io.s_type.expect(false.B)
      dut.io.sb_type.expect(false.B)
      dut.io.lui.expect(false.B)
      dut.io.jal.expect(true.B)
      dut.io.jalr.expect(false.B)

      // ==========================================
      // JALR
      // Opcode = 1100111
      // HEX = 0x67
      // ==========================================

      dut.io.instr.poke("b00000000000000000000000001100111".U)

      dut.io.r_type.expect(false.B)
      dut.io.i_type.expect(false.B)
      dut.io.load.expect(false.B)
      dut.io.s_type.expect(false.B)
      dut.io.sb_type.expect(false.B)
      dut.io.lui.expect(false.B)
      dut.io.jal.expect(false.B)
      dut.io.jalr.expect(true.B)

      // ==========================================
      // UNKNOWN OPCODE
      // All outputs should remain false
      // ==========================================

      dut.io.instr.poke("b00000000000000000000000000000000".U)

      dut.io.r_type.expect(false.B)
      dut.io.i_type.expect(false.B)
      dut.io.load.expect(false.B)
      dut.io.s_type.expect(false.B)
      dut.io.sb_type.expect(false.B)
      dut.io.lui.expect(false.B)
      dut.io.jal.expect(false.B)
      dut.io.jalr.expect(false.B)
    }

  }
}
