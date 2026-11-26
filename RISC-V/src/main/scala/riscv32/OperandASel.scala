package riscv32
import chisel3._

class OperandASelectIO extends Bundle {

  val lui  = Input(Bool())
  val jalr = Input(Bool())
  val jal  = Input(Bool())

  val select = Output(UInt(2.W))
}

class OperandASelect extends Module {

  val io = IO(new OperandASelectIO)

  // ----------------------------------------------------------
  // Encoding
  //
  // 00 -> Register rs1
  // 01 -> PC
  // 10 -> Zero
  // 11 -> Reserved
  // ----------------------------------------------------------

  io.select := "b00".U

  // LUI needs zero
  when(io.lui) {
    io.select := "b10".U
  }

  // JAL needs PC
  when(io.jal) {
    io.select := "b01".U
  }

  // JALR needs rs1
  when(io.jalr) {
    io.select := "b00".U
  }
}

