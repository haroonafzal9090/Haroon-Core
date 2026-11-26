package riscv32
import chisel3._

object TYPE_OPCODE {
  val R_TYPE = "b0110011".U(7.W)
  val I_TYPE = "b0010011".U(7.W)
  val LOAD = "b0000011".U(7.W)
  val S_TYPE = "b0100011".U(7.W)
  val SB_TYPE = "b1100011".U(7.W)
  val LUI = "b0110111".U(7.W)
  val AUIPC = "b0010111".U(7.W)
  val JAL = "b1101111".U(7.W)
  val JALR = "b1100111".U(7.W)
}
