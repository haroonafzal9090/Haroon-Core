package riscv32
import chisel3._

object NextPCSelect {
  val PC_PLUS_4 = "b00".U(2.W)
  val TARGET    = "b01".U(2.W)
  val JALR      = "b10".U(2.W)
}

class NextPCSelectIO extends Bundle {

  val branch = Input(Bool())
  val jal    = Input(Bool())
  val jalr   = Input(Bool())

  val select = Output(UInt(2.W))
}

class NextPCSelect extends Module {

  val io = IO(new NextPCSelectIO)

  // Default:
  // PC = PC + 4
  io.select := NextPCSelect.PC_PLUS_4

  // Branch or JAL -> target
  when(io.branch || io.jal) {
    io.select := NextPCSelect.TARGET
  }

  // JALR -> JALR target
  when(io.jalr) {
    io.select := NextPCSelect.JALR
  }
}

