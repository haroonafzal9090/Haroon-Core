package riscv32
import chisel3._

object ImmOP {
  val IMM_I     = "b0010011".U(7.W)
  val IMM_LOAD  = "b0000011".U(7.W)
  val IMM_JALR  = "b1100111".U(7.W)
  val IMM_S     = "b0100011".U(7.W)
  val IMM_B     = "b1100011".U(7.W)
  val IMM_LUI   = "b0110111".U(7.W)
  val IMM_AUIPC = "b0010111".U(7.W)
  val IMM_J     = "b1101111".U(7.W)
}

