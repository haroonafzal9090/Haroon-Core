package riscv32
import chisel3._
import chisel3.util._

class CacheController extends Module {

  val io = IO(new Bundle {

    // CPU request
    val requestValid = Input(Bool())
    val requestAddress = Input(UInt(32.W))

    // Cache interface
    val cacheAddress = Output(UInt(32.W))
    val cacheHit = Input(Bool())
    val cacheData = Input(UInt(32.W))

    // Main memory interface
    val memAddress = Output(UInt(8.W))
    // High while the controller is fetching the cache block from memory
    val memoryRequest = Output(Bool())
    val memReadData = Input(UInt(32.W))

    // Cache refill interface
    val refillValid = Output(Bool())
    val refillAddress = Output(UInt(32.W))
    val refillData = Output(
      Vec(CacheConfig.WordsPerBlock, UInt(32.W))
    )

    // CPU response
    val responseValid = Output(Bool())
    val responseData = Output(UInt(32.W))
  })

  // --------------------------------
  // Controller States
  // --------------------------------

  val idle :: read :: refill :: response :: Nil = Enum(4)

  val state = RegInit(idle)

  // --------------------------------
  // Registers
  // --------------------------------

  val savedAddress = RegInit(0.U(32.W))

  val wordCounter = RegInit(0.U(2.W))

  val blockData = RegInit(
    VecInit(
      Seq.fill(CacheConfig.WordsPerBlock)(0.U(32.W))
    )
  )

  // --------------------------------
  // Default Outputs
  // --------------------------------

  io.cacheAddress := Mux(
  state === idle,
  io.requestAddress,
  savedAddress
      )

  

  io.memAddress := 0.U
  io.memoryRequest := state === read

  io.refillValid := false.B
  io.refillAddress := savedAddress
  io.refillData := blockData

  io.responseValid := false.B
  io.responseData := 0.U

  // --------------------------------
  // Controller Logic
  // --------------------------------

  when(state === idle) {

    when(io.requestValid) {

      savedAddress := io.requestAddress

      when(io.cacheHit) {

        // Cache hit: return data
        io.responseValid := true.B
        io.responseData := io.cacheData

      }.otherwise {

        // Cache miss: start memory read
        wordCounter := 0.U
        state := read
      }
    }
  }

  // --------------------------------
  // Read Block from Memory
  // --------------------------------

  when(state === read) {

    // Convert byte address to word address
    val blockStart =
      Cat(savedAddress(9, 4), 0.U(2.W))

    io.memAddress := blockStart + wordCounter

    // Save current memory word
    blockData(wordCounter) := io.memReadData

    when(wordCounter === 3.U) {

      state := refill

    }.otherwise {

      wordCounter := wordCounter + 1.U
    }
  }

  // --------------------------------
  // Refill Cache
  // --------------------------------

  when(state === refill) {

    io.refillValid := true.B
    io.refillAddress := savedAddress
    io.refillData := blockData

    state := response
  }

  // --------------------------------
  // Return Data to CPU
  // --------------------------------

  when(state === response) {

    io.responseValid := true.B
    io.responseData := io.cacheData

    state := idle
  }

}
