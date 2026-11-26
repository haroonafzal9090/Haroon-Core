package riscv32

import chisel3._

/** ID/EX pipeline register: carries decoded operands and controls into EX. */
class ID_EXE extends Module {
  val io = IO(new Bundle {
    val flush = Input(Bool())

    val inPC = Input(UInt(32.W))
    val inPC4 = Input(UInt(32.W))
    val inRs1 = Input(UInt(5.W))
    val inRs2 = Input(UInt(5.W))
    val inRd = Input(UInt(5.W))
    val inRs1Data = Input(SInt(32.W))
    val inRs2Data = Input(SInt(32.W))
    val inImmediate = Input(SInt(32.W))
    val inAluControl = Input(UInt(5.W))
    val inOperandASelect = Input(UInt(2.W))
    val inOperandBSelect = Input(UInt(2.W))
    val inBranch = Input(Bool())
    val inMemWrite = Input(Bool())
    val inMemRead = Input(Bool())
    val inMemToReg = Input(Bool())
    val inRegWrite = Input(Bool())
    val inJal = Input(Bool())
    val inJalr = Input(Bool())
    val inFunct3 = Input(UInt(3.W))

    val pc = Output(UInt(32.W))
    val pc4 = Output(UInt(32.W))
    val rs1 = Output(UInt(5.W))
    val rs2 = Output(UInt(5.W))
    val rd = Output(UInt(5.W))
    val rs1Data = Output(SInt(32.W))
    val rs2Data = Output(SInt(32.W))
    val immediate = Output(SInt(32.W))
    val aluControl = Output(UInt(5.W))
    val operandASelect = Output(UInt(2.W))
    val operandBSelect = Output(UInt(2.W))
    val branch = Output(Bool())
    val memWrite = Output(Bool())
    val memRead = Output(Bool())
    val memToReg = Output(Bool())
    val regWrite = Output(Bool())
    val jal = Output(Bool())
    val jalr = Output(Bool())
    val funct3 = Output(UInt(3.W))
  })

  val pcReg = RegInit(0.U(32.W))
  val pc4Reg = RegInit(0.U(32.W))
  val rs1Reg = RegInit(0.U(5.W))
  val rs2Reg = RegInit(0.U(5.W))
  val rdReg = RegInit(0.U(5.W))
  val rs1DataReg = RegInit(0.S(32.W))
  val rs2DataReg = RegInit(0.S(32.W))
  val immediateReg = RegInit(0.S(32.W))
  val aluControlReg = RegInit(0.U(5.W))
  val operandASelectReg = RegInit(0.U(2.W))
  val operandBSelectReg = RegInit(0.U(2.W))
  val branchReg = RegInit(false.B)
  val memWriteReg = RegInit(false.B)
  val memReadReg = RegInit(false.B)
  val memToRegReg = RegInit(false.B)
  val regWriteReg = RegInit(false.B)
  val jalReg = RegInit(false.B)
  val jalrReg = RegInit(false.B)
  val funct3Reg = RegInit(0.U(3.W))

  when(io.flush) {
    pcReg := 0.U
    pc4Reg := 0.U
    rs1Reg := 0.U
    rs2Reg := 0.U
    rdReg := 0.U
    rs1DataReg := 0.S
    rs2DataReg := 0.S
    immediateReg := 0.S
    aluControlReg := 0.U
    operandASelectReg := 0.U
    operandBSelectReg := 0.U
    branchReg := false.B
    memWriteReg := false.B
    memReadReg := false.B
    memToRegReg := false.B
    regWriteReg := false.B
    jalReg := false.B
    jalrReg := false.B
    funct3Reg := 0.U
  }.otherwise {
    pcReg := io.inPC
    pc4Reg := io.inPC4
    rs1Reg := io.inRs1
    rs2Reg := io.inRs2
    rdReg := io.inRd
    rs1DataReg := io.inRs1Data
    rs2DataReg := io.inRs2Data
    immediateReg := io.inImmediate
    aluControlReg := io.inAluControl
    operandASelectReg := io.inOperandASelect
    operandBSelectReg := io.inOperandBSelect
    branchReg := io.inBranch
    memWriteReg := io.inMemWrite
    memReadReg := io.inMemRead
    memToRegReg := io.inMemToReg
    regWriteReg := io.inRegWrite
    jalReg := io.inJal
    jalrReg := io.inJalr
    funct3Reg := io.inFunct3
  }

  io.pc := pcReg
  io.pc4 := pc4Reg
  io.rs1 := rs1Reg
  io.rs2 := rs2Reg
  io.rd := rdReg
  io.rs1Data := rs1DataReg
  io.rs2Data := rs2DataReg
  io.immediate := immediateReg
  io.aluControl := aluControlReg
  io.operandASelect := operandASelectReg
  io.operandBSelect := operandBSelectReg
  io.branch := branchReg
  io.memWrite := memWriteReg
  io.memRead := memReadReg
  io.memToReg := memToRegReg
  io.regWrite := regWriteReg
  io.jal := jalReg
  io.jalr := jalrReg
  io.funct3 := funct3Reg
}
