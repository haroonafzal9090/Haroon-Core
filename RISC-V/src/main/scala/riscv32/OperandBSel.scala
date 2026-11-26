package riscv32

import chisel3._
import chisel3.util._

object OperandBSelect {

  val RS2 = "b00".U(2.W)
  val IMM = "b01".U(2.W)
}

class OperandBSelectIO extends Bundle {

  val select = Input(UInt(2.W))

  val rs2 = Input(SInt(32.W))
  val imm = Input(SInt(32.W))

  val out = Output(SInt(32.W))
}

class OperandBSelect extends Module {

  val io = IO(new OperandBSelectIO)

  io.out := 0.S

  switch(io.select) {

    is(OperandBSelect.RS2) {
      io.out := io.rs2
    }

    is(OperandBSelect.IMM) {
      io.out := io.imm
    }
  }
}