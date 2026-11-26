package riscv32

object CacheConfig {
  val CacheSizeBytes = 128
  val BlockSizeBytes = 16
  val NumberOfLines = 8
  val WordsPerBlock = 4

  val OffsetBits = 4
  val IndexBits = 3
  val TagBits = 25
}