package riscv32

/** Instruction cache (I-cache): stores instruction blocks fetched from InstructionMemory.
  * The cache arrays and address mapping are shared with DirectMappedCache.
  * Each instantiated module owns independent valid, tag and data registers.
  */
class InstructionCache extends DirectMappedCache
