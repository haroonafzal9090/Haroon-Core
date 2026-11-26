package riscv32

import chisel3._
import chisel3.util._


class CntrlDecode extends Module {

  val io = IO(new Bundle {

    // =====================================================
    // TypeDecode Inputs
    // =====================================================

    val R       = Input(Bool())
    val Load    = Input(Bool())
    val Store   = Input(Bool())
    val Branch1 = Input(Bool())
    val I       = Input(Bool())

    val Jal     = Input(Bool())
    val Jalr    = Input(Bool())

    val Lui     = Input(Bool())
    val Auipc   = Input(Bool())


    // =====================================================
    // Main Control Outputs
    // =====================================================

    val MemWrite = Output(Bool())
    val Branch   = Output(Bool())
    val MemRead  = Output(Bool())
    val RegWrite = Output(Bool())
    val MemtoReg = Output(Bool())


    // =====================================================
    // ALU Control
    // =====================================================

    val AluOp = Output(UInt(3.W))


    // =====================================================
    // Operand A
    //
    // 00 = RS1
    // 01 = PC
    // 10 = ZERO
    // =====================================================

    val OpA = Output(UInt(2.W))


    // =====================================================
    // Operand B
    //
    // 0 = RS2
    // 1 = IMM
    // =====================================================

    val OpB = Output(UInt(1.W))


    // =====================================================
    // Immediate Extension
    //
    // 000 = I
    // 001 = S
    // 010 = B
    // 011 = U
    // 100 = J
    // =====================================================

    val ExtSel = Output(UInt(3.W))


    // =====================================================
    // Next PC
    //
    // 00 = PC + 4
    // 01 = TARGET
    // 10 = JALR
    // =====================================================

    val NextPc = Output(UInt(2.W))
  })


  // =====================================================
  // DEFAULT
  // =====================================================

  io.MemWrite := false.B
  io.Branch   := false.B
  io.MemRead  := false.B
  io.RegWrite := false.B
  io.MemtoReg := false.B

  io.AluOp := "b111".U

  io.OpA := "b00".U
  io.OpB := OperandBSelect.RS2

  io.ExtSel := ExtendSelect.I_TYPE

  io.NextPc := NextPCSelect.PC_PLUS_4


  // =====================================================
  // R-TYPE
  //
  // ADD, SUB, SLL, SLT, SLTU, XOR, SRL, SRA, OR, AND
  // =====================================================

  when(io.R) {

    io.MemWrite := false.B
    io.Branch   := false.B
    io.MemRead  := false.B

    io.RegWrite := true.B
    io.MemtoReg := false.B

    io.AluOp := "b000".U

    // RS1
    io.OpA := "b00".U

    // RS2
    io.OpB := OperandBSelect.RS2
    
    // No immediate used in R-Type
    io.ExtSel := ExtendSelect.I_TYPE

    io.NextPc := NextPCSelect.PC_PLUS_4
  }


  // =====================================================
  // LOAD
  // LW
  //
  // Address = RS1 + IMM
  // =====================================================

  .elsewhen(io.Load) {

    io.MemWrite := false.B
    io.Branch   := false.B
    io.MemRead  := true.B

    io.RegWrite := true.B
    io.MemtoReg := true.B

    io.AluOp := "b100".U

    // RS1
    io.OpA := "b00".U

    // IMM
    io.OpB := OperandBSelect.IMM

    // I-type immediate
    io.ExtSel := ExtendSelect.I_TYPE

    io.NextPc := NextPCSelect.PC_PLUS_4
  }


  // =====================================================
  // STORE
  // SW
  //
  // Address = RS1 + IMM
  // =====================================================

  .elsewhen(io.Store) {

    io.MemWrite := true.B
    io.Branch   := false.B
    io.MemRead  := false.B

    io.RegWrite := false.B
    io.MemtoReg := false.B

    io.AluOp := "b101".U

    // RS1
    io.OpA := "b00".U

    // IMM
    io.OpB := OperandBSelect.IMM

    // S-type immediate
    io.ExtSel := ExtendSelect.S_TYPE

    io.NextPc := NextPCSelect.PC_PLUS_4
  }


  // =====================================================
  // BRANCH
  //
  // BEQ, BNE, BLT, BGE, BLTU, BGEU
  // =====================================================

  .elsewhen(io.Branch1) {

    io.MemWrite := false.B
    io.Branch   := true.B
    io.MemRead  := false.B

    io.RegWrite := false.B
    io.MemtoReg := false.B

    io.AluOp := "b010".U

    // RS1
    io.OpA := "b00".U

    // RS2
    io.OpB := OperandBSelect.RS2

    // B-type immediate
    io.ExtSel := ExtendSelect.B_TYPE

    // Branch target
    io.NextPc := NextPCSelect.TARGET
  }


  // =====================================================
  // I-TYPE
  //
  // ADDI, SLLI, SLTI, SLTIU,
  // XORI, SRLI, SRAI, ORI, ANDI
  // =====================================================

  .elsewhen(io.I) {

    io.MemWrite := false.B
    io.Branch   := false.B
    io.MemRead  := false.B

    io.RegWrite := true.B
    io.MemtoReg := false.B

    io.AluOp := "b001".U

    // RS1
    io.OpA := "b00".U

    // IMM
    io.OpB := OperandBSelect.IMM

    // I-type immediate
    io.ExtSel := ExtendSelect.I_TYPE

    io.NextPc := NextPCSelect.PC_PLUS_4
  }


  // =====================================================
  // JAL
  //
  // rd = PC + 4
  // PC = PC + J-immediate
  // =====================================================

  .elsewhen(io.Jal) {

    io.MemWrite := false.B
    io.Branch   := false.B
    io.MemRead  := false.B

    io.RegWrite := true.B
    io.MemtoReg := false.B

    io.AluOp := "b011".U

    // PC
    io.OpA := "b01".U

    // IMM
    io.OpB := OperandBSelect.IMM

    // J-type immediate
    io.ExtSel := ExtendSelect.J_TYPE

    // JAL -> TARGET
    io.NextPc := NextPCSelect.TARGET
  }


  // =====================================================
  // JALR
  //
  // rd = PC + 4
  // PC = RS1 + I-immediate
  // =====================================================

  .elsewhen(io.Jalr) {

    io.MemWrite := false.B
    io.Branch   := false.B
    io.MemRead  := false.B

    io.RegWrite := true.B
    io.MemtoReg := false.B

    io.AluOp := "b011".U

    // RS1
    io.OpA := "b00".U

    // IMM
    io.OpB := OperandBSelect.IMM

    // I-type immediate
    io.ExtSel := ExtendSelect.I_TYPE

    // JALR -> JALR
    io.NextPc := NextPCSelect.JALR
  }


  // =====================================================
  // LUI
  //
  // rd = U-immediate
  //
  // ZERO + IMM
  // =====================================================

  .elsewhen(io.Lui) {

    io.MemWrite := false.B
    io.Branch   := false.B
    io.MemRead  := false.B

    io.RegWrite := true.B
    io.MemtoReg := false.B

    io.AluOp := "b110".U

    // ZERO
    io.OpA := "b10".U

    // IMM
    io.OpB := OperandBSelect.IMM

    // U-type immediate
    io.ExtSel := ExtendSelect.U_TYPE

    io.NextPc := NextPCSelect.PC_PLUS_4
  }


  // =====================================================
  // AUIPC
  //
  // rd = PC + U-immediate
  // =====================================================

  .elsewhen(io.Auipc) {

    io.MemWrite := false.B
    io.Branch   := false.B
    io.MemRead  := false.B

    io.RegWrite := true.B
    io.MemtoReg := false.B

    io.AluOp := "b110".U

    // PC
    io.OpA := "b01".U

    // IMM
    io.OpB := OperandBSelect.IMM

    // U-type immediate
    io.ExtSel := ExtendSelect.U_TYPE

    io.NextPc := NextPCSelect.PC_PLUS_4
  }
}