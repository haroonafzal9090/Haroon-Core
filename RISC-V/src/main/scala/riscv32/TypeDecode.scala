package riscv32

import chisel3._
import chisel3.util._
import TYPE_OPCODE._

class LM_IO_Interface_TypeDecode extends Bundle {
val instr = Input(UInt(32.W))

val r_type  = Output(Bool())
val i_type  = Output(Bool())
val load    = Output(Bool())
val s_type  = Output(Bool())
val sb_type = Output(Bool())
val lui     = Output(Bool())
val auipc   = Output(Bool())
val jal     = Output(Bool())
val jalr    = Output(Bool())
}

class TypeDecode extends Module {

val io = IO(new LM_IO_Interface_TypeDecode)

// Opcode = instruction bits [6:0]
val opcode = io.instr(6, 0)

// Default values
io.r_type  := false.B
io.i_type  := false.B
io.load    := false.B
io.s_type  := false.B
io.sb_type := false.B
io.lui     := false.B
io.auipc   := false.B
io.jal     := false.B
io.jalr    := false.B

// Opcode comparison
when (opcode === TYPE_OPCODE.R_TYPE) {
io.r_type := true.B

}.elsewhen (opcode === TYPE_OPCODE.I_TYPE) {
io.i_type := true.B

}.elsewhen (opcode === TYPE_OPCODE.LOAD) {
io.load := true.B

}.elsewhen (opcode === TYPE_OPCODE.S_TYPE) {
io.s_type := true.B

}.elsewhen (opcode === TYPE_OPCODE.SB_TYPE) {
io.sb_type := true.B

}.elsewhen (opcode === TYPE_OPCODE.LUI) {
io.lui := true.B

}.elsewhen (opcode === TYPE_OPCODE.AUIPC) {
io.auipc := true.B

}.elsewhen (opcode === TYPE_OPCODE.JAL) {
io.jal := true.B

}.elsewhen (opcode === TYPE_OPCODE.JALR) {
io.jalr := true.B
}
}
