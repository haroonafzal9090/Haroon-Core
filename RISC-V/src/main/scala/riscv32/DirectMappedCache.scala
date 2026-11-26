package riscv32
import chisel3._
import chisel3.util._

class DirectMappedCache extends Module {

  // --------------------------------
  // Cache Input and Output Interface
  // --------------------------------

  val io = IO(new Bundle {

    // Address received from processor
    val address = Input(UInt(32.W))

    // Cache hit status
    val cacheHit = Output(Bool())

    // Data returned to processor
    val dataOut = Output(UInt(32.W))

    // Refill interface from cache controller
    val refillValid = Input(Bool())
    val refillAddress = Input(UInt(32.W))

    // Four words received from main memory
    val refillData = Input(
      Vec(
        CacheConfig.WordsPerBlock,
        UInt(32.W)
      )
    )

    // Write-through store policy: invalidate the addressed line on a store.
    val invalidateValid = Input(Bool())
    val invalidateAddress = Input(UInt(32.W))
  })

  // --------------------------------
  // Cache Valid Bits
  // --------------------------------

  val valid = RegInit(
    VecInit(
      Seq.fill(CacheConfig.NumberOfLines)(false.B)
    )
  )

  // --------------------------------
  // Cache Tag Storage
  // --------------------------------

  val tag = Reg(
    Vec(
      CacheConfig.NumberOfLines,
      UInt(CacheConfig.TagBits.W)
    )
  )

  // --------------------------------
  // Cache Data Storage
  // --------------------------------

  val data = Reg(
    Vec(
      CacheConfig.NumberOfLines,
      Vec(
        CacheConfig.WordsPerBlock,
        UInt(32.W)
      )
    )
  )

  // --------------------------------
  // Address Breakdown
  // --------------------------------

  // Extract tag from processor address
  val addressTag = io.address(31, 7)

  // Extract cache index
  val addressIndex = io.address(6, 4)

  // Extract word offset
  val wordOffset = io.address(3, 2)

  // --------------------------------
  // Cache Line Selection
  // --------------------------------

  // Read valid bit of selected cache line
  val selectedValid = valid(addressIndex)

  // Read stored tag of selected cache line
  val selectedTag = tag(addressIndex)

  // --------------------------------
  // Cache Hit Detection
  // --------------------------------

  // Hit occurs when line is valid and tag matches
  val cacheHit =
    selectedValid && (selectedTag === addressTag)

  // --------------------------------
  // Cache Read Logic
  // --------------------------------

  // Select requested word from cache line
  val selectedWord =
    data(addressIndex)(wordOffset)

  // --------------------------------
  // Cache Output
  // --------------------------------

  // Send hit status to output
  io.cacheHit := cacheHit

  // Return data only on cache hit
  io.dataOut := Mux(
    cacheHit,
    selectedWord,
    0.U
  )

  // --------------------------------
  // Refill Address Breakdown
  // --------------------------------

  // Index of cache line to refill
  val refillIndex = io.refillAddress(6, 4)

  // Tag of memory block being refilled
  val refillTag = io.refillAddress(31, 7)

  // --------------------------------
  // Cache Refill Logic
  // --------------------------------

  // A store is written to main memory by Top. Invalidating the matching
  // index prevents a later load from observing an older cached copy.
  when(io.invalidateValid) {
    valid(io.invalidateAddress(6, 4)) := false.B
  }

  when(io.refillValid) {

    // Mark cache line as valid
    valid(refillIndex) := true.B

    // Store new memory block tag
    tag(refillIndex) := refillTag

    // Store all four words
    data(refillIndex) := io.refillData
  }

}
