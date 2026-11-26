package riscv32

import chisel3._
import chiseltest._
import org.scalatest.FreeSpec

class ALUControlTest extends FreeSpec with ChiselScalatestTester {

  "ALUControl should generate correct ALU control signals" in {

    test(new ALUControl) { dut =>

      // =====================================================
      // R-TYPE
      // =====================================================

      // ADD
      dut.io.aluOp.poke("b000".U)
      dut.io.funct7.poke(0.U)
      dut.io.funct3.poke("b000".U)
      dut.io.aluCtrl.expect("b00000".U)

      // SUB
      dut.io.aluOp.poke("b000".U)
      dut.io.funct7.poke(1.U)
      dut.io.funct3.poke("b000".U)
      dut.io.aluCtrl.expect("b01000".U)

      // SLL
      dut.io.funct7.poke(0.U)
      dut.io.funct3.poke("b001".U)
      dut.io.aluCtrl.expect("b00001".U)

      // SLT
      dut.io.funct3.poke("b010".U)
      dut.io.aluCtrl.expect("b00010".U)

      // SLTU
      dut.io.funct3.poke("b011".U)
      dut.io.aluCtrl.expect("b00011".U)

      // XOR
      dut.io.funct3.poke("b100".U)
      dut.io.aluCtrl.expect("b00100".U)

      // SRL
      dut.io.funct3.poke("b101".U)
      dut.io.funct7.poke(0.U)
      dut.io.aluCtrl.expect("b00101".U)

      // SRA
      dut.io.funct3.poke("b101".U)
      dut.io.funct7.poke(1.U)
      dut.io.aluCtrl.expect("b01101".U)

      // OR (R-type funct7 bit 30 must be 0)
      dut.io.funct7.poke(0.U)
      dut.io.funct3.poke("b110".U)
      dut.io.aluCtrl.expect("b00110".U)

      // AND (R-type funct7 bit 30 must be 0)
      dut.io.funct7.poke(0.U)
      dut.io.funct3.poke("b111".U)
      dut.io.aluCtrl.expect("b00111".U)


      // =====================================================
      // I-TYPE
      // =====================================================

      dut.io.aluOp.poke("b001".U)

      // ADDI
      dut.io.funct3.poke("b000".U)
      dut.io.funct7.poke(0.U)
      dut.io.aluCtrl.expect("b00000".U)

      // SLLI
      dut.io.funct3.poke("b001".U)
      dut.io.aluCtrl.expect("b00001".U)

      // SLTI
      dut.io.funct3.poke("b010".U)
      dut.io.aluCtrl.expect("b00010".U)

      // SLTIU
      dut.io.funct3.poke("b011".U)
      dut.io.aluCtrl.expect("b00011".U)

      // XORI
      dut.io.funct3.poke("b100".U)
      dut.io.aluCtrl.expect("b00100".U)

      // SRLI
      dut.io.funct3.poke("b101".U)
      dut.io.funct7.poke(0.U)
      dut.io.aluCtrl.expect("b00101".U)

      // SRAI
      dut.io.funct3.poke("b101".U)
      dut.io.funct7.poke(1.U)
      dut.io.aluCtrl.expect("b01101".U)

      // ORI
      dut.io.funct3.poke("b110".U)
      dut.io.aluCtrl.expect("b00110".U)

      // ANDI
      dut.io.funct3.poke("b111".U)
      dut.io.aluCtrl.expect("b00111".U)


      // =====================================================
      // BRANCH
      // =====================================================

      dut.io.aluOp.poke("b010".U)

      // BEQ
      dut.io.funct3.poke("b000".U)
      dut.io.aluCtrl.expect("b10000".U)

      // BNE
      dut.io.funct3.poke("b001".U)
      dut.io.aluCtrl.expect("b10001".U)

      // BLT
      dut.io.funct3.poke("b100".U)
      dut.io.aluCtrl.expect("b10100".U)

      // BGE
      dut.io.funct3.poke("b101".U)
      dut.io.aluCtrl.expect("b10101".U)

      // BLTU
      dut.io.funct3.poke("b110".U)
      dut.io.aluCtrl.expect("b10110".U)

      // BGEU
      dut.io.funct3.poke("b111".U)
      dut.io.aluCtrl.expect("b10111".U)


      // =====================================================
      // JAL / JALR
      // =====================================================

      dut.io.aluOp.poke("b011".U)
      dut.io.funct3.poke(0.U)
      dut.io.funct7.poke(0.U)

      dut.io.aluCtrl.expect("b11111".U)


      // =====================================================
      // LW
      // =====================================================

      dut.io.aluOp.poke("b100".U)

      dut.io.aluCtrl.expect("b00000".U)


      // =====================================================
      // SW
      // =====================================================

      dut.io.aluOp.poke("b101".U)

      dut.io.aluCtrl.expect("b00000".U)


      // =====================================================
      // LUI / AUIPC
      // =====================================================

      dut.io.aluOp.poke("b110".U)

      dut.io.aluCtrl.expect("b00000".U)


      // =====================================================
      // TEST COMPLETE
      // =====================================================

      println("-----------------------------------------")
      println("ALUControl TEST PASSED!")
      println("-----------------------------------------")
    }
  }
}