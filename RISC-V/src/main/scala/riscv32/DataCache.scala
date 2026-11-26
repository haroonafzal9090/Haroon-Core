package riscv32

/** Data cache (D-cache): stores data blocks fetched from DataMem.
  * The cache arrays and address mapping are shared with DirectMappedCache.
  * Each instantiated module owns independent valid, tag and data registers.
  */
class DataCache extends DirectMappedCache
