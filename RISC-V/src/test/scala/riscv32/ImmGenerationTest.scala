package riscv32

import chisel3._
import chiseltest._
import org.scalatest.FreeSpec

class ImmGenerationTest extends FreeSpec with ChiselScalatestTester {

  "ImmGeneration should generate all immediate types correctly" in {

    test(new ImmGeneration) { dut =>

      // =====================================================
      // I-TYPE
      // ADDI x1, x2, 10
      // 0x00A10093
      // Immediate = 10
      // =====================================================

      dut.io.instr.poke("h00A10093".U)
      dut.io.pc.poke(100.U)
      dut.clock.step()

      dut.io.i_imm.expect(10.S)


      // =====================================================
      // S-TYPE
      // SW x20, 20(x2)
      // 0x01412A23
      // Immediate = 20
      // =====================================================

      dut.io.instr.poke("h01412A23".U)
      dut.io.pc.poke(100.U)
      dut.clock.step()

      dut.io.s_imm.expect(20.S)


      // =====================================================
      // B-TYPE
      // BEQ
      // 0x00000863
      //
      // B-immediate = 16
      // PC = 100
      // Target = 100 + 16 = 116
      // =====================================================

      dut.io.instr.poke("h00000863".U)
      dut.io.pc.poke(100.U)
      dut.clock.step()

      dut.io.sb_imm.expect(116.S)


      // =====================================================
      // U-TYPE
      // LUI
      // 0x123452B7
      //
      // U-immediate = 0x12345000
      // =====================================================

      dut.io.instr.poke("h123452B7".U)
      dut.io.pc.poke(100.U)
      dut.clock.step()

      dut.io.u_imm.expect(BigInt("12345000", 16).S(32.W))


      // =====================================================
      // U-TYPE
      // AUIPC
      // 0x12345297
      //
      // U-immediate itself = 0x12345000
      //
      // PC addition is done by:
      // Operand-A MUX -> PC
      // Operand-B MUX -> U-immediate
      // ALU -> PC + U-immediate
      // =====================================================

      dut.io.instr.poke("h12345297".U)
      dut.io.pc.poke(100.U)
      dut.clock.step()

      dut.io.u_imm.expect(BigInt("12345000", 16).S(32.W))


      // =====================================================
      // J-TYPE
      // JAL
      // 0x0100006F
      //
      // J-immediate = 16
      // PC = 100
      // Target = 116
      // =====================================================

      dut.io.instr.poke("h0100006F".U)
      dut.io.pc.poke(100.U)
      dut.clock.step()

      dut.io.uj_imm.expect(116.S)


      // =====================================================
      // NEGATIVE I-TYPE
      // ADDI x1, x2, -1
      // Immediate = -1
      // =====================================================

      dut.io.instr.poke("hFFF10093".U)
      dut.io.pc.poke(100.U)
      dut.clock.step()

      dut.io.i_imm.expect(-1.S)


      // =====================================================
      // NEGATIVE S-TYPE
      // Immediate = -1
      // =====================================================

      dut.io.instr.poke("hFE512FA3".U)
      dut.io.pc.poke(100.U)
      dut.clock.step()

      dut.io.s_imm.expect(-1.S)
    }
  }
}