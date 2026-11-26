package riscv32

import chisel3._
import chisel3.util._

class Top(val instructionFile: String = "src/main/resources/instr.txt") extends Module {
  val io = IO(new Bundle {
    val Reg_Out = Output(SInt(32.W))
    val PC_Out = Output(UInt(32.W))
    val Debug_Reg_Addr = Input(UInt(5.W))
    val Debug_Reg_Data = Output(SInt(32.W))
  })

  // ---------------- Main modules ----------------
  val pc = Module(new ProgramCounter())
  val imem = Module(new InstructionMemory(instructionFile))
  val decoder = Module(new TypeDecode())
  val control = Module(new CntrlDecode())
  val immGen = Module(new ImmGeneration())
  val aluControl = Module(new ALUControl())
  val alu = Module(new ALU())
  val rf = Module(new RF())
  val dmem = Module(new DataMem())
  val jalrUnit = Module(new Jalr())

  // ---------------- Cache modules (data cache) ----------------
  val dCache = Module(new DataCache())
  val cacheController = Module(new CacheController())
  // Separate instruction-cache instance/controller; I-cache and D-cache
  // have independent valid/tag/data arrays and independent refill FSMs.
  val iCache = Module(new InstructionCache())
  val iCacheController = Module(new CacheController())

  // ---------------- Pipeline registers ----------------
  val ifid = Module(new IF_ID())
  val idex = Module(new ID_EXE())
  val exmem = Module(new EXE_MEM())
  val memwb = Module(new MEM_WB())

  // ---------------- IF: instruction fetch ----------------
  // I-cache request is the current byte-addressed PC. On a miss, the
  // controller temporarily drives the instruction memory block-refill address.
  iCacheController.io.requestValid := true.B
  iCacheController.io.requestAddress := pc.io.pc
  iCache.io.address := iCacheController.io.cacheAddress
  iCacheController.io.cacheHit := iCache.io.cacheHit
  iCacheController.io.cacheData := iCache.io.dataOut
  // The instruction controller reads from instruction memory during refills.
  // InstructionMemory's output is asynchronous, so it corresponds to memAddress
  // in the same cycle.
  iCacheController.io.memReadData := imem.io.inst

  // The instruction cache is read-only for this CPU. Tie off its invalidation
  // inputs explicitly so every input is initialized during elaboration.
  iCache.io.invalidateValid := false.B
  iCache.io.invalidateAddress := 0.U
  iCache.io.refillValid := iCacheController.io.refillValid
  iCache.io.refillAddress := iCacheController.io.refillAddress
  iCache.io.refillData := iCacheController.io.refillData

  // InstructionMemory is word-indexed internally; its public address is bytes.
  imem.io.addr := Mux(iCacheController.io.memoryRequest,
                       Cat(iCacheController.io.memAddress, 0.U(2.W)),
                       pc.io.pc)
  val fetchedInstruction = Mux(iCacheController.io.responseValid,
                               iCacheController.io.responseData,
                               iCache.io.dataOut)
  val iCacheStall = !iCacheController.io.responseValid
  io.PC_Out := pc.io.pc

  // ---------------- WB: write back ----------------
  val wbData = Wire(SInt(32.W))
  wbData := memwb.io.aluResult

  when(memwb.io.memToReg) {
    wbData := memwb.io.memData.asSInt
  }

  when(memwb.io.jal || memwb.io.jalr) {
    wbData := memwb.io.pc4.asSInt
  }

  rf.io.wen := memwb.io.regWrite
  rf.io.waddr := memwb.io.rd
  rf.io.wdata := wbData

  io.Reg_Out := wbData
  rf.io.debugAddr := io.Debug_Reg_Addr
  io.Debug_Reg_Data := rf.io.debugData

  // ---------------- ID: decode ----------------
  decoder.io.instr := ifid.io.instruction

  control.io.R       := decoder.io.r_type
  control.io.Load    := decoder.io.load
  control.io.Store   := decoder.io.s_type
  control.io.Branch1 := decoder.io.sb_type
  control.io.I       := decoder.io.i_type
  control.io.Jal     := decoder.io.jal
  control.io.Jalr    := decoder.io.jalr
  control.io.Lui     := decoder.io.lui
  control.io.Auipc   := decoder.io.auipc

  immGen.io.instr := ifid.io.instruction
  immGen.io.pc := ifid.io.pc

  val selectedImm = Wire(SInt(32.W))
  selectedImm := immGen.io.i_imm

  when(control.io.ExtSel === ExtendSelect.S_TYPE) {
    selectedImm := immGen.io.s_imm
  }.elsewhen(control.io.ExtSel === ExtendSelect.B_TYPE) {
    selectedImm := immGen.io.sb_imm
  }.elsewhen(control.io.ExtSel === ExtendSelect.U_TYPE) {
    selectedImm := immGen.io.u_imm
  }.elsewhen(control.io.ExtSel === ExtendSelect.J_TYPE) {
    selectedImm := immGen.io.uj_imm
  }

  rf.io.raddr1 := ifid.io.instruction(19,15)
  rf.io.raddr2 := ifid.io.instruction(24,20)

  // WB-to-ID bypass
  val idRs1Data = Wire(SInt(32.W))
  val idRs2Data = Wire(SInt(32.W))

  idRs1Data := rf.io.rdata1
  idRs2Data := rf.io.rdata2

  when(memwb.io.regWrite &&
       memwb.io.rd =/= 0.U &&
       memwb.io.rd === ifid.io.instruction(19,15)) {
    idRs1Data := wbData
  }

  when(memwb.io.regWrite &&
       memwb.io.rd =/= 0.U &&
       memwb.io.rd === ifid.io.instruction(24,20)) {
    idRs2Data := wbData
  }

  aluControl.io.aluOp := control.io.AluOp
  aluControl.io.funct3 := ifid.io.instruction(14,12)
  aluControl.io.funct7 := ifid.io.instruction(30)

  // ---------------- Load-use hazard ----------------
  val usesRs1 = decoder.io.r_type || decoder.io.i_type ||
    decoder.io.load || decoder.io.s_type ||
    decoder.io.sb_type || decoder.io.jalr

  val usesRs2 = decoder.io.r_type ||
    decoder.io.s_type || decoder.io.sb_type

  val loadUseHazard =
    idex.io.memRead &&
    (idex.io.rd =/= 0.U) &&
    ((usesRs1 && idex.io.rd === ifid.io.instruction(19,15)) ||
     (usesRs2 && idex.io.rd === ifid.io.instruction(24,20)))

  // ---------------- EX: forwarding and ALU ----------------
  val forwardedRs1 = Wire(SInt(32.W))
  val forwardedRs2 = Wire(SInt(32.W))

  forwardedRs1 := idex.io.rs1Data
  forwardedRs2 := idex.io.rs2Data

  when(exmem.io.regWrite &&
       !exmem.io.memToReg &&
       exmem.io.rd =/= 0.U &&
       exmem.io.rd === idex.io.rs1) {
    forwardedRs1 := exmem.io.aluResult
  }.elsewhen(memwb.io.regWrite &&
             memwb.io.rd =/= 0.U &&
             memwb.io.rd === idex.io.rs1) {
    forwardedRs1 := wbData
  }

  when(exmem.io.regWrite &&
       !exmem.io.memToReg &&
       exmem.io.rd =/= 0.U &&
       exmem.io.rd === idex.io.rs2) {
    forwardedRs2 := exmem.io.aluResult
  }.elsewhen(memwb.io.regWrite &&
             memwb.io.rd =/= 0.U &&
             memwb.io.rd === idex.io.rs2) {
    forwardedRs2 := wbData
  }

  val aluA = Wire(SInt(32.W))
  val aluB = Wire(SInt(32.W))

  aluA := forwardedRs1
  when(idex.io.operandASelect === "b01".U) {
    aluA := idex.io.pc.asSInt
  }.elsewhen(idex.io.operandASelect === "b10".U) {
    aluA := 0.S
  }

  aluB := forwardedRs2
  when(idex.io.operandBSelect === OperandBSelect.IMM) {
    aluB := idex.io.immediate
  }

  alu.io.in1 := aluA
  alu.io.in2 := aluB
  alu.io.aluControl := idex.io.aluControl

  jalrUnit.io.in1 := forwardedRs1
  jalrUnit.io.in2 := idex.io.immediate

  val branchTaken = idex.io.branch && alu.io.Branch.asBool
  val redirect = branchTaken || idex.io.jal || idex.io.jalr

  val redirectTarget = Wire(UInt(32.W))
  redirectTarget := idex.io.immediate.asUInt

  when(idex.io.jalr) {
    redirectTarget := jalrUnit.io.out.asUInt
  }

  // ---------------- D-cache CPU interface ----------------
  // Write-through store policy: stores update DataMem directly and invalidate
  // the matching D-cache line, avoiding stale cached data on later loads.
  dCache.io.invalidateValid := exmem.io.memWrite
  dCache.io.invalidateAddress := exmem.io.aluResult.asUInt

  val cacheLoadRequest = exmem.io.memRead

  cacheController.io.requestValid := cacheLoadRequest
  cacheController.io.requestAddress := exmem.io.aluResult.asUInt

  dCache.io.address := cacheController.io.cacheAddress

  cacheController.io.cacheHit := dCache.io.cacheHit
  cacheController.io.cacheData := dCache.io.dataOut
  // Feed each requested data-memory word back to the D-cache refill FSM.
  cacheController.io.memReadData := dmem.io.data_out

  // Cache refill wiring
  dCache.io.refillValid := cacheController.io.refillValid
  dCache.io.refillAddress := cacheController.io.refillAddress
  dCache.io.refillData := cacheController.io.refillData

  // ---------------- Cache miss stall ----------------
  // A load waits until the controller returns a valid response.
  val dCacheStall =
    cacheLoadRequest && !cacheController.io.responseValid
  // Freeze the pipeline until the current instruction fetch is available.
  // The first-cycle hit is responseValid immediately; a miss waits for refill.
  val cacheStall = dCacheStall || iCacheStall

  // A data-cache miss must freeze the backend because EX/MEM owns the
  // outstanding load. An instruction-cache miss only stalls fetch: older
  // instructions should drain through EX/MEM/MEM-WB instead of being replayed.
  // If a redirect is already waiting in ID/EX, hold that instruction until
  // the fetch controller can accept the redirected PC.
  val holdBackend = dCacheStall || (iCacheStall && redirect)
  exmem.io.hold := holdBackend

  // ---------------- Main memory ----------------
  // During a cache miss, controller supplies the block-refill word address.
  // Otherwise the CPU's normal data-memory address is used.
  val cpuWordAddress = exmem.io.aluResult.asUInt()(9,2)

  dmem.io.addr := Mux(dCacheStall, cacheController.io.memAddress, cpuWordAddress)
  dmem.io.data_selector := 0.U

  dmem.io.data_in(0) := exmem.io.storeData.asUInt
  dmem.io.data_in(1) := exmem.io.storeData.asUInt
  dmem.io.data_in(2) := exmem.io.storeData.asUInt
  dmem.io.data_in(3) := exmem.io.storeData.asUInt

  // Stores continue to write through to main memory.
  dmem.io.wr_en := exmem.io.memWrite

  // ---------------- MEM/WB ----------------
  // Cache response is selected for loads; normal memory output otherwise.
  val memoryReadData = Wire(UInt(32.W))
  memoryReadData := dmem.io.data_out

  when(cacheLoadRequest) {
    memoryReadData := cacheController.io.responseData
  }

  memwb.io.inPC4 := exmem.io.pc4
  memwb.io.inALUResult := exmem.io.aluResult
  memwb.io.inMemData := memoryReadData
  memwb.io.inRd := exmem.io.rd
  memwb.io.inMemToReg := exmem.io.memToReg

  // A D-cache miss means the EX/MEM instruction has not completed its
  // memory access, so it must not write back yet. An I-cache miss, however,
  // only delays instruction fetch. The backend is held by cacheStall in this
  // design, so allow the already-completed EX/MEM result to reach MEM/WB while
  // waiting for instruction fetch; suppressing it on every I-cache wait loses
  // completed arithmetic instructions at cache-line boundaries.
  memwb.io.inRegWrite := exmem.io.regWrite && !dCacheStall
  memwb.io.inJal := exmem.io.jal && !dCacheStall
  memwb.io.inJalr := exmem.io.jalr && !dCacheStall

  // ---------------- EX/MEM inputs ----------------
  exmem.io.inPC4 := idex.io.pc4
  exmem.io.inALUResult := alu.io.out
  exmem.io.inStoreData := forwardedRs2
  exmem.io.inRd := idex.io.rd
  exmem.io.inMemWrite := idex.io.memWrite
  exmem.io.inMemRead := idex.io.memRead
  exmem.io.inMemToReg := idex.io.memToReg
  exmem.io.inRegWrite := idex.io.regWrite
  exmem.io.inJal := idex.io.jal
  exmem.io.inJalr := idex.io.jalr

  // ---------------- IF/ID ----------------
  ifid.io.inPC := pc.io.pc
  ifid.io.inPC4 := pc.io.pc4
  ifid.io.inInstruction := fetchedInstruction

  // Don't flush/redirect until cache wait has completed.
  val effectiveRedirect = redirect && !cacheStall

  ifid.io.stall := loadUseHazard || cacheStall
  ifid.io.flush := effectiveRedirect

  // ---------------- ID/EX ----------------
  // A D-cache miss (or a redirect waiting behind an I-cache miss) holds the
  // current EX instruction. During an I-cache miss alone, insert a bubble in
  // ID/EX while older instructions drain. This prevents the instruction
  // sitting in IF/ID from being executed repeatedly on every miss cycle.
  val holdIdEx = dCacheStall || (iCacheStall && redirect)
  val flushIdEx =
    (!dCacheStall && iCacheStall && !redirect) ||
    (!cacheStall && (effectiveRedirect || loadUseHazard))
  idex.io.flush := flushIdEx

  idex.io.inPC := Mux(holdIdEx, idex.io.pc, ifid.io.pc)
  idex.io.inPC4 := Mux(holdIdEx, idex.io.pc4, ifid.io.pc4)
  idex.io.inRs1 := Mux(holdIdEx, idex.io.rs1, ifid.io.instruction(19,15))
  idex.io.inRs2 := Mux(holdIdEx, idex.io.rs2, ifid.io.instruction(24,20))
  idex.io.inRd := Mux(holdIdEx, idex.io.rd, ifid.io.instruction(11,7))
  idex.io.inRs1Data := Mux(holdIdEx, idex.io.rs1Data, idRs1Data)
  idex.io.inRs2Data := Mux(holdIdEx, idex.io.rs2Data, idRs2Data)
  idex.io.inImmediate := Mux(holdIdEx, idex.io.immediate, selectedImm)
  idex.io.inAluControl := Mux(holdIdEx, idex.io.aluControl, aluControl.io.aluCtrl)
  idex.io.inOperandASelect := Mux(holdIdEx, idex.io.operandASelect, control.io.OpA)
  idex.io.inOperandBSelect := Mux(holdIdEx, idex.io.operandBSelect, control.io.OpB)
  idex.io.inBranch := Mux(holdIdEx, idex.io.branch, control.io.Branch)
  idex.io.inMemWrite := Mux(holdIdEx, idex.io.memWrite, control.io.MemWrite)
  idex.io.inMemRead := Mux(holdIdEx, idex.io.memRead, control.io.MemRead)
  idex.io.inMemToReg := Mux(holdIdEx, idex.io.memToReg, control.io.MemtoReg)
  idex.io.inRegWrite := Mux(holdIdEx, idex.io.regWrite, control.io.RegWrite)
  idex.io.inJal := Mux(holdIdEx, idex.io.jal, decoder.io.jal)
  idex.io.inJalr := Mux(holdIdEx, idex.io.jalr, decoder.io.jalr)
  idex.io.inFunct3 := Mux(holdIdEx, idex.io.funct3, ifid.io.instruction(14,12))

  // ---------------- PC update ----------------
  when(effectiveRedirect) {
    pc.io.input := redirectTarget
  }.elsewhen(cacheStall || loadUseHazard) {
    pc.io.input := pc.io.pc
  }.otherwise {
    pc.io.input := pc.io.pc4
  }
}