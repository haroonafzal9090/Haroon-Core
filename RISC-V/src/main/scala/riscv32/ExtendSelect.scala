package riscv32

import chisel3._

object ExtendSelect {

  val I_TYPE = "b000".U(3.W)
  val S_TYPE = "b001".U(3.W)
  val B_TYPE = "b010".U(3.W)
  val U_TYPE = "b011".U(3.W)
  val J_TYPE = "b100".U(3.W)

}