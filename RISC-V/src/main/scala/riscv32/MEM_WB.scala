package riscv32

import chisel3._

/** MEM/WB pipeline register: carries memory results into write-back. */
class MEM_WB extends Module {
  val io = IO(new Bundle {
    val inPC4 = Input(UInt(32.W))
    val inALUResult = Input(SInt(32.W))
    val inMemData = Input(UInt(32.W))
    val inRd = Input(UInt(5.W))
    val inMemToReg = Input(Bool())
    val inRegWrite = Input(Bool())
    val inJal = Input(Bool())
    val inJalr = Input(Bool())

    val pc4 = Output(UInt(32.W))
    val aluResult = Output(SInt(32.W))
    val memData = Output(UInt(32.W))
    val rd = Output(UInt(5.W))
    val memToReg = Output(Bool())
    val regWrite = Output(Bool())
    val jal = Output(Bool())
    val jalr = Output(Bool())
  })

  val pc4Reg = RegInit(0.U(32.W))
  val aluResultReg = RegInit(0.S(32.W))
  val memDataReg = RegInit(0.U(32.W))
  val rdReg = RegInit(0.U(5.W))
  val memToRegReg = RegInit(false.B)
  val regWriteReg = RegInit(false.B)
  val jalReg = RegInit(false.B)
  val jalrReg = RegInit(false.B)

  pc4Reg := io.inPC4
  aluResultReg := io.inALUResult
  memDataReg := io.inMemData
  rdReg := io.inRd
  memToRegReg := io.inMemToReg
  regWriteReg := io.inRegWrite
  jalReg := io.inJal
  jalrReg := io.inJalr

  io.pc4 := pc4Reg
  io.aluResult := aluResultReg
  io.memData := memDataReg
  io.rd := rdReg
  io.memToReg := memToRegReg
  io.regWrite := regWriteReg
  io.jal := jalReg
  io.jalr := jalrReg
}
