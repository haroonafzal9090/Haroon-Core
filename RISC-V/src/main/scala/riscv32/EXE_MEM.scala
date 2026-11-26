package riscv32
import chisel3._
class EXE_MEM extends Module {

  val io = IO(new Bundle {

    // Pipeline hold signal
    val hold = Input(Bool())

    // Inputs from EX stage
    val inPC4 = Input(UInt(32.W))
    val inALUResult = Input(SInt(32.W))
    val inStoreData = Input(SInt(32.W))
    val inRd = Input(UInt(5.W))

    val inMemWrite = Input(Bool())
    val inMemRead = Input(Bool())
    val inMemToReg = Input(Bool())
    val inRegWrite = Input(Bool())

    val inJal = Input(Bool())
    val inJalr = Input(Bool())

    // Outputs to MEM stage
    val pc4 = Output(UInt(32.W))
    val aluResult = Output(SInt(32.W))
    val storeData = Output(SInt(32.W))
    val rd = Output(UInt(5.W))

    val memWrite = Output(Bool())
    val memRead = Output(Bool())
    val memToReg = Output(Bool())
    val regWrite = Output(Bool())

    val jal = Output(Bool())
    val jalr = Output(Bool())
  })

  // Pipeline registers
  val pc4Reg = RegInit(0.U(32.W))
  val aluResultReg = RegInit(0.S(32.W))
  val storeDataReg = RegInit(0.S(32.W))
  val rdReg = RegInit(0.U(5.W))

  val memWriteReg = RegInit(false.B)
  val memReadReg = RegInit(false.B)
  val memToRegReg = RegInit(false.B)
  val regWriteReg = RegInit(false.B)

  val jalReg = RegInit(false.B)
  val jalrReg = RegInit(false.B)

  // Update registers only when hold is false
  when(!io.hold) {
    pc4Reg := io.inPC4
    aluResultReg := io.inALUResult
    storeDataReg := io.inStoreData
    rdReg := io.inRd

    memWriteReg := io.inMemWrite
    memReadReg := io.inMemRead
    memToRegReg := io.inMemToReg
    regWriteReg := io.inRegWrite

    jalReg := io.inJal
    jalrReg := io.inJalr
  }

  // Register outputs
  io.pc4 := pc4Reg
  io.aluResult := aluResultReg
  io.storeData := storeDataReg
  io.rd := rdReg

  io.memWrite := memWriteReg
  io.memRead := memReadReg
  io.memToReg := memToRegReg
  io.regWrite := regWriteReg

  io.jal := jalReg
  io.jalr := jalrReg
}
