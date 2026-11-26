package riscv32

import chisel3._
import chisel3.util._
import ImmOP._

class LM_IO_Interface_ImmdValGen extends Bundle {

  val instr = Input(UInt(32.W))

  // Current PC
  val pc = Input(UInt(32.W))

  // ----------------------------------------------------------
  // Immediate outputs
  // ----------------------------------------------------------

  val i_imm  = Output(SInt(32.W))
  val s_imm  = Output(SInt(32.W))
  val sb_imm = Output(SInt(32.W))
  val u_imm  = Output(SInt(32.W))
  val uj_imm = Output(SInt(32.W))
}


class ImmGeneration extends Module {

  val io = IO(new LM_IO_Interface_ImmdValGen)

  // ----------------------------------------------------------
  // Default values
  // ----------------------------------------------------------

  io.i_imm  := 0.S
  io.s_imm  := 0.S
  io.sb_imm := 0.S
  io.u_imm  := 0.S
  io.uj_imm := 0.S


  // ==========================================================
  // I-TYPE
  // ==========================================================
  //
  // ADDI, SLTI, SLTIU, XORI, ORI, ANDI
  // SLLI, SRLI, SRAI
  // LW
  // JALR
  //
  // imm[11:0] = instr[31:20]
  // ==========================================================

  when ((io.instr(6,0) === IMM_I) || (io.instr(6,0) === IMM_LOAD) || (io.instr(6,0) === IMM_JALR)) {

    io.i_imm := Cat(
      Fill(20, io.instr(31)),
      io.instr(31,20)
    ).asSInt
  }


  // ==========================================================
  // S-TYPE
  // ==========================================================
  //
  // SW
  //
  // imm[11:5] = instr[31:25]
  // imm[4:0]  = instr[11:7]
  // ==========================================================

  when (io.instr(6,0) === IMM_S) {

    io.s_imm := Cat(
      Fill(20, io.instr(31)),
      io.instr(31,25),
      io.instr(11,7)
    ).asSInt
  }


  // ==========================================================
  // B-TYPE
  // ==========================================================
  //
  // BEQ, BNE, BLT, BGE, BLTU, BGEU
  //
  // imm[12]   = instr[31]
  // imm[11]   = instr[7]
  // imm[10:5] = instr[30:25]
  // imm[4:1]  = instr[11:8]
  // imm[0]    = 0
  //
  // PC + B-immediate
  // ==========================================================

  when (io.instr(6,0) === IMM_B) {

    val bImm = Cat(
      Fill(19, io.instr(31)),
      io.instr(31),
      io.instr(7),
      io.instr(30,25),
      io.instr(11,8),
      0.U(1.W)
    )

    io.sb_imm := (io.pc + bImm).asSInt
  }


  // ==========================================================
  // U-TYPE
  // ==========================================================
  //
  // LUI / AUIPC
  //
  // imm[31:12] = instr[31:12]
  // imm[11:0]  = 0
  //
  // IMPORTANT:
  // U immediate itself is generated here.
  // AUIPC uses:
  //
  //        PC + U-Immediate
  //
  // because Operand-A MUX selects PC.
  // ==========================================================

  when (
    (io.instr(6,0) === IMM_LUI) ||
    (io.instr(6,0) === IMM_AUIPC)
  ) {

    io.u_imm := Cat(
      io.instr(31,12),
      0.U(12.W)
    ).asSInt
  }


  // ==========================================================
  // J-TYPE
  // ==========================================================
  //
  // JAL
  //
  // imm[20]    = instr[31]
  // imm[19:12] = instr[19:12]
  // imm[11]    = instr[20]
  // imm[10:1]  = instr[30:21]
  // imm[0]     = 0
  //
  // PC + J-immediate
  // ==========================================================

  when (io.instr(6,0) === IMM_J) {

    val jImm = Cat(
      Fill(11, io.instr(31)),
      io.instr(31),
      io.instr(19,12),
      io.instr(20),
      io.instr(30,21),
      0.U(1.W)
    )

    io.uj_imm := (io.pc + jImm).asSInt
  }
}