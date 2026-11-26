package riscv32

import chisel3._

/** IF/ID pipeline register: carries fetched instruction and its PC metadata into ID. */
class IF_ID extends Module {
  val io = IO(new Bundle {
    val inPC = Input(UInt(32.W))
    val inPC4 = Input(UInt(32.W))
    val inInstruction = Input(UInt(32.W))
    val stall = Input(Bool())
    val flush = Input(Bool())

    val pc = Output(UInt(32.W))
    val pc4 = Output(UInt(32.W))
    val instruction = Output(UInt(32.W))
  })

  val pcReg = RegInit(0.U(32.W))
  val pc4Reg = RegInit(0.U(32.W))
  val instructionReg = RegInit(0.U(32.W))

  when(io.flush) {
    pcReg := 0.U
    pc4Reg := 0.U
    instructionReg := 0.U
  }.elsewhen(!io.stall) {
    pcReg := io.inPC
    pc4Reg := io.inPC4
    instructionReg := io.inInstruction
  }

  io.pc := pcReg
  io.pc4 := pc4Reg
  io.instruction := instructionReg
}
