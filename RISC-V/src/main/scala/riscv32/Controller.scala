package riscv32

import chisel3._

class Controller extends Module {

  val io = IO(new Bundle {

    val instr = Input(UInt(32.W))

    val MemWrite = Output(Bool())
    val Branch   = Output(Bool())
    val MemRead  = Output(Bool())
    val RegWrite = Output(Bool())
    val MemtoReg = Output(Bool())

    val AluOp = Output(UInt(3.W))

    val OpA = Output(UInt(2.W))
    val OpB = Output(UInt(1.W))

    val ExtSel = Output(UInt(3.W))

    val NextPc = Output(UInt(2.W))
  })

  val c1 = Module(new TypeDecode)
  val c2 = Module(new CntrlDecode)

  // Full instruction -> TypeDecode
  c1.io.instr := io.instr

  // TypeDecode -> ControlDecode
  c2.io.R       := c1.io.r_type
  c2.io.Load    := c1.io.load
  c2.io.Store   := c1.io.s_type
  c2.io.Branch1 := c1.io.sb_type
  c2.io.I       := c1.io.i_type
  c2.io.Jal     := c1.io.jal
  c2.io.Jalr    := c1.io.jalr
  c2.io.Lui     := c1.io.lui
  c2.io.Auipc   := c1.io.auipc

  // ControlDecode -> Controller
  io.MemWrite := c2.io.MemWrite
  io.Branch   := c2.io.Branch
  io.MemRead  := c2.io.MemRead
  io.RegWrite := c2.io.RegWrite
  io.MemtoReg := c2.io.MemtoReg

  io.AluOp := c2.io.AluOp

  io.OpA := c2.io.OpA
  io.OpB := c2.io.OpB

  io.ExtSel := c2.io.ExtSel

  io.NextPc := c2.io.NextPc
}