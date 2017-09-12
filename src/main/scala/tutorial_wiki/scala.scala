package tutorial_wiki

import chisel3._
import chisel3.util._
import chisel3.iotesters._

import scala.collection.mutable.ArrayBuffer

object Basic_Types_and_Operations {
  class FullAdder extends Module {
    val io = IO(new Bundle {
      val a    = Input(UInt(1.W))
      val b    = Input(UInt(1.W))
      val cin  = Input(UInt(1.W))
      val sum  = Output(UInt(1.W))
      val cout = Output(UInt(1.W))
    })

    // Generate the sum
    val a_xor_b = io.a ^ io.b
    io.sum := a_xor_b ^ io.cin
    // Generate the carry
    val a_and_b = io.a & io.b
    val b_and_cin = io.b & io.cin
    val a_and_cin = io.a & io.cin
    io.cout := a_and_b | b_and_cin | a_and_cin
  }

  class BasicALU extends Module {
    val io = IO(new Bundle {
      val a = Input(UInt(4.W))
      val b = Input(UInt(4.W))
      val opcode = Input(UInt(4.W))
      val out = Output(UInt(4.W))
    })
    io.out := 0.U //THIS SEEMS LIKE A HACK/BUG
    when (io.opcode === 0.U) {
      io.out := io.a //pass A
    } .elsewhen (io.opcode === 1.U) {
      io.out := io.b //pass B
    } .elsewhen (io.opcode === 2.U) {
      io.out := io.a + 1.U //increment A by 1
    } .elsewhen (io.opcode === 3.U) {
      io.out := io.a - 1.U //increment B by 1
    } .elsewhen (io.opcode === 4.U) {
      io.out := io.a + 4.U //increment A by 4
    } .elsewhen (io.opcode === 5.U) {
      io.out := io.a - 4.U //decrement A by 4
    } .elsewhen (io.opcode === 6.U) {
      io.out := io.a + io.b //add A and B
    } .elsewhen (io.opcode === 7.U) {
      io.out := io.a - io.b //subtract B from A
    } .elsewhen (io.opcode === 8.U) {
      io.out := io.a < io.b //set on A less than B
    } .otherwise {
      io.out :=  (io.a === io.b).asUInt() //set on A equal to B
    }
  }

  class ByteSelector extends Module {
    val io = IO(new Bundle {
      val in     = Input(UInt(32.W))
      val offset = Input(UInt(2.W))
      val out    = Output(UInt(8.W))
    })
    io.out := 0.U(8.W)
    when (io.offset === 0.U(2.W)) {
      io.out := io.in(7,0)
    } .elsewhen (io.offset === 1.U) {
      io.out := io.in(15,8)
    } .elsewhen (io.offset === 2.U) {
      io.out := io.in(23,16)
    } .otherwise {
      io.out := io.in(31,24)
    }
  }

  class HiLoMultiplier() extends Module {
    val io = IO(new Bundle {
      val A  = Input(UInt(16.W))
      val B  = Input(UInt(16.W))
      val Hi = Output(UInt(16.W))
      val Lo = Output(UInt(16.W))
    })
    val mult = io.A * io.B
    io.Lo := mult(15, 0)
    io.Hi := mult(31, 16)
  }

  class anonymous extends Module {
    val io = IO(new Bundle {
      val in  = Input(UInt(2.W))
      val out = Output(UInt(1.W))
    })
    io.out := (io.in === 0.U) // no cast
    io.out := (io.in === 0.U).asUInt() // UInt cast

  }
}

object Conditional_Assignments_and_Memories {

  class StackPointer(size:Int) extends Module {
    val io = IO(new Bundle {
      val push = Input(Bool())
      val en   = Input(Bool())
      val pop  = Input(Bool())
    })

    val sp = RegInit(0.U(log2Ceil(size).W))

    when (io.en && io.push && (sp != (size-1).U)) {
      sp := sp + 1.U
    } .elsewhen(io.en && io.pop && (sp > 0.U)) {
      sp := sp - 1.U
    }
    when(io.en && io.push && (sp != (size-1).U)) {
      sp := sp + 1.U
    } .elsewhen(io.en && io.pop && (sp > 0.U)) {
      sp := sp - 1.U
    } .otherwise {
      sp := sp
    }
  }

  class MemorySearch extends Module {
    val io = IO(new Bundle {
      val target  = Input(UInt(4.W))
      val address = Output(UInt(3.W))
      val en      = Input(Bool())
      val done    = Output(Bool())
    })
    val index  = RegInit(0.U(3.W))
    val list   = Vec(0.U, 4.U, 15.U, 14.U, 2.U, 5.U, 13.U)
    val memVal = list(index)

    val done = (memVal === io.target) || (index === 7.U)

    unless (done) {
      index := index + 1.U
    }
    io.done    := done
    io.address := index
  }

  class BasicALU extends Module {
    val io = IO(new Bundle {
      val a      = Input(UInt(4.W))
      val b      = Input(UInt(4.W))
      val opcode = Input(UInt(2.W))
      val output = Output(UInt(4.W))
    })
    io.output := 0.U
    when (io.opcode === 0.U) {
      io.output := io.a + io.b   // ADD
    } .elsewhen (io.opcode === 1.U) {
      io.output := io.b - io.b   // SUB
    } .elsewhen (io.opcode === 2.U) {
      io.output := io.a        // PASS A
    } .otherwise {
      io.output := io.b          // PASS B
    }
  }

  class MemoryExamples extends Module {
    val io = IO(new Bundle {
      val raddr = Input(UInt(32.W))
      val rdata = Output(UInt(32.W))
      val readEnable = Input(Bool())
      val waddr = Input(UInt(32.W))
      val wdata = Input(UInt(32.W))
      val writeEnable = Input(Bool())
    })
    val numbers =
      Vec(0.U, 1.U, 2.U, 3.U)

    val myMem = Mem(128, UInt(32.W))
    val combMem =
      Mem(128, UInt(32.W))
    val seqMem =
      SyncReadMem(128, UInt(32.W))
    val wen = io.writeEnable
    val writeAddr = io.waddr
    val dataIn = io.wdata
    when(wen) {
      myMem(writeAddr) := dataIn
    }
    val raddr1 = io.raddr
    val raddr2 = io.raddr + 4.U
    val re = io.readEnable
    val read_port1 = UInt(32.W)
    val read_port2 = UInt(32.W)
    when (re) {
      read_port1 := myMem(raddr1)
      read_port2 := myMem(raddr2)
    }

    val raddr = io.raddr
    val mySeqMem =
      SyncReadMem(128, UInt(32.W))
    val read_port = Reg(UInt(32.W))
    when (re) {
      read_port := mySeqMem(raddr)
    }
  }

  class Stack(size: Int) extends Module {
    val io = IO(new Bundle {
      val dataIn  = Input(UInt(32.W))
      val dataOut = Output(UInt(32.W))
      val push    = Input(Bool())
      val pop     = Input(Bool())
      val en      = Input(Bool())
    })

    // declare the memory for the stack
    val stack_mem = Mem(size, UInt(32.W))
    val sp = RegInit(0.U(log2Ceil(size).W))
    val dataOut = RegInit(0.U(32.W))

    // Push condition - make sure stack isn't full
    when(io.en && io.push && (sp != (size-1).U)) {
      stack_mem(sp + 1.U) := io.dataIn
      sp := sp + 1.U
    }
      // Pop condition - make sure the stack isn't empty
      .elsewhen(io.en && io.pop && (sp > 0.U)) {
      sp := sp - 1.U
    }

    when(io.en) {
      dataOut := stack_mem(sp)
    }

    io.dataOut := dataOut
  }

  class DynamicMemorySearch(val n: Int, val w: Int) extends Module {
    val io = IO(new Bundle {
      val isWr   = Input(Bool())
      val wrAddr = Input(UInt(log2Ceil(n).W))
      val data   = Input(UInt(w.W))
      val en     = Input(Bool())
      val target = Output(UInt(log2Ceil(n).W))
      val done   = Output(Bool())
    })
    val index  = RegInit(0.U(log2Ceil(n).W))
    val memVal = 0.U
    /// fill in here
    io.done   := false.B
    io.target := index
  }
}

object Instantiating_Modules {
  import Basic_Types_and_Operations.FullAdder
  // A 4-bit adder with carry in and carry out
  class Adder4 extends Module {
    val io = IO(new Bundle {
      val A    = Input(UInt(4.W))
      val B    = Input(UInt(4.W))
      val Cin  = Input(UInt(1.W))
      val Sum  = Output(UInt(4.W))
      val Cout = Output(UInt(1.W))
    })
    // Adder for bit 0
    val Adder0 = Module(new FullAdder())
    Adder0.io.a   := io.A(0)
    Adder0.io.b   := io.B(0)
    Adder0.io.cin := io.Cin
    val s0 = Adder0.io.sum
    // Adder for bit 1
    val Adder1 = Module(new FullAdder())
    Adder1.io.a   := io.A(1)
    Adder1.io.b   := io.B(1)
    Adder1.io.cin := Adder0.io.cout
    val s1 = Cat(Adder1.io.sum, s0)
    // Adder for bit 2
    val Adder2 = Module(new FullAdder())
    Adder2.io.a   := io.A(2)
    Adder2.io.b   := io.B(2)
    Adder2.io.cin := Adder1.io.cout
    val s2 = Cat(Adder2.io.sum, s1)
    // Adder for bit 3
    val Adder3 = Module(new FullAdder())
    Adder3.io.a   := io.A(3)
    Adder3.io.b   := io.B(3)
    Adder3.io.cin := Adder2.io.cout
    io.Sum  := Cat(Adder3.io.sum, s2).asUInt()
    io.Cout := Adder3.io.cout
  }
  val ufix5_vec10 = Vec( 10, UInt(5.W) )

  val c_vec32 = Vec(Seq.fill(32){ 0.U })
  c_vec32(0) := 1.U
  val reg5 = RegInit(0.U(32.W))
  reg5 := c_vec32(5)
  val FullAdders =
    Vec(Seq.fill(16){ Module(new FullAdder()).io })
  val aVal = 42.U(16.W)
  val myReg = Reg(Vec(32, UInt(16.W)))
  myReg(8) := aVal

  val sel = Wire(UInt(16.W))
  val ctrlReg1 = RegInit(0.U(32.W))
  val ctrlReg2 = RegInit(0.U(32.W))
  val ctrlRegs = Vec(ctrlReg1, ctrlReg2)
  ctrlRegs(sel) := 1.U(32.W)

  val bogusVecOfReg = Vec(2, Reg(UInt(32.W)))

  class VecShiftRegisterSimple extends Module {
    val io = IO(new Bundle {
      val in  = Input(UInt(8.W))
      val out = Output(UInt(8.W))
    })
    val initValues = Seq.fill(4) { 0.U(8.W) }
    val delays = RegInit(Vec(initValues))
//    ...
    io.out := 0.U
  }

  // A n-bit adder with carry in and carry out
  class Adder(n: Int) extends Module {
    val io = IO(new Bundle {
      val A    = Input(UInt(n.W))
      val B    = Input(UInt(n.W))
      val Cin  = Input(UInt(1.W))
      val Sum  = Output(UInt(n.W))
      val Cout = Output(UInt(1.W))
    })
    // create a vector of FullAdders
    val FAs = Vec(Seq.fill(n){ Module(new FullAdder()).io })

    // define carry and sum wires
    val carry = Wire(Vec(n+1, UInt(1.W)))
    val sum   = Wire(Vec(n, Bool()))

    // first carry is the top level carry in
    carry(0) := io.Cin

    // wire up the ports of the full adders
    for(i <- 0 until n) {
      FAs(i).a   := io.A(i)
      FAs(i).b   := io.B(i)
      FAs(i).cin := carry(i)
      carry(i+1) := FAs(i).cout
      sum(i)     := FAs(i).sum.toBool()
    }
    io.Sum  := sum.asUInt()
    io.Cout := carry(n)
  }

  val adder4 = Module(new Adder(4))

  class FIFO(width: Int, depth: Int) extends Module {
    val io = IO( new Bundle{
      val in = UInt(64.W)
      val out = UInt(64.W)
    })
  }
  val fifo1 = Module(new FIFO(16, 32))
  val fifo2 = Module(new FIFO(width = 16, depth = 32))
  val fifo3 = Module(new FIFO(depth = 32, width = 16))

  // Parameter examples

  class Adder2(val w: Int) extends Module {
    val io = IO(new Bundle {
      val in0 = Input(UInt(1.W))
      val in1 = Input(UInt(1.W))
      val out = Output(UInt(1.W))
    })
    io.out := 0.U
  }

}

object ScriptingHardwareGeneration {
  import Basic_Types_and_Operations.FullAdder

  // A n-bit adder with carry in and carry out
  class Adder(n: Int) extends Module {
    val io = IO(new Bundle {
      val A    = Input(UInt(n.W))
      val B    = Input(UInt(n.W))
      val Cin  = Input(UInt(1.W))
      val Sum  = Output(UInt(n.W))
      val Cout = Output(UInt(1.W))
    })
    // create a vector of FullAdders
    val FAs = Vec(Seq.fill(n) { Module(new FullAdder()).io })
    val carry = Vec(Seq.fill(n + 1) { UInt(1.W) })
    val sum = Vec(Seq.fill(n) { Bool() })

    // first carry is the top level carry in
    carry(0) := io.Cin

    // wire up the ports of the full adders
    for (i <- 0 until n) {
      FAs(i).a := io.A(i)
      FAs(i).b := io.B(i)
      FAs(i).cin := carry(i)
      carry(i + 1) := FAs(i).cout
      sum(i) := FAs(i).sum.toBool()
    }
    io.Sum := sum.asUInt()
    io.Cout := carry(n)
  }

  // Simple up counter that increments from 0 and wraps around
  class UpCounter(CounterWidth: Int) extends Module {
    val io = IO(new Bundle {
      val output = Output(UInt(CounterWidth.W))
      val ce     = Input(Bool())
    })
  }

  // Simple down counter that decrements from
  // 2^CounterWidth-1 then wraps around
  class DownCounter(CounterWidth: Int) extends Module {
    val io = IO(new Bundle {
      val output = Output(UInt(CounterWidth.W))
      val ce     = Input(Bool())
    })
  }

  // Simple one hot counter that increments from one hot 0
  // to CounterWidth-1 then wraps around
  class OneHotCounter(CounterWidth: Int) extends Module {
    val io = IO(new Bundle {
      val output = Output(UInt(CounterWidth.W))
      val ce     = Input(Bool())
    })
  }

  class Counter(CounterWidth: Int, CounterType: String)
    extends Module {
    val io = IO(new Bundle {
      val output = Output(UInt(CounterWidth.W))
      val ce     = Input(Bool())
    })
    if (CounterType == "UpCounter") {
      val upcounter = new UpCounter(CounterWidth)
      upcounter.io.ce := io.ce
      io.output := upcounter.io.output
    } else if (CounterType == "DownCounter") {
      val downcounter = new DownCounter(CounterWidth)
      downcounter.io.ce := io.ce
      io.output := downcounter.io.output
    } else if (CounterType == "OneHotCounter") {
      val onehotcounter = new OneHotCounter(CounterWidth)
      onehotcounter.io.ce := io.ce
      io.output := onehotcounter.io.output
    } else {
      // default output 1
      io.output := 1.U
    }
  }

  val downcounter =
    Module(new Counter(16, "DownCounter"))

  // instantiate an up counter of width 16
  val upcounter =
    Module(new Counter(16, "UpCounter"))

  // instantiate a one hot counter of width 16
  val onehotcounter =
    Module(new Counter(16, "OneHotCounter"))

  object DefCounter {
    def wrapAround(n: UInt, max: UInt) =
      Mux(n > max, 0.U, n)

    def counter(max: UInt, en: Bool, amt: UInt) = {
      val x = RegInit(0.U(max.getWidth.W))
      x := wrapAround(x + amt, max)
      x
    }
  }

  import DefCounter.counter
  class DefCounter extends Module {
    val io = IO(new Bundle {
      val inc = Input(Bool())
      val amt = Input(UInt(4.W))
      val tot = Output(UInt(8.W))
    })
    io.tot := counter(255.U, io.inc, io.amt)
  }

  class VecShiftRegisterParam(val n: Int, val w: Int) extends Module {
    val io = IO(new Bundle {
      val in = Input(UInt(w.W))
      val out = Output(UInt(w.W))
    })
    //    ...
    io.out := 0.U
  }

  class Mul extends Module {
    val io = IO(new Bundle {
      val x = Input(UInt(4.W))
      val y = Input(UInt(4.W))
      val z = Output(UInt(8.W))
    })
    val muls = new ArrayBuffer[UInt]()

    val tab = Vec(muls)
    io.z := tab(Cat(io.x, io.y))
  }


}

object TheBasics {
  class GCD extends Module {
    val io = IO(new Bundle {
      val a  = Input(UInt(16.W))
      val b  = Input(UInt(16.W))
      val e  = Input(Bool())
      val z  = Output(UInt(16.W))
      val v  = Output(Bool())
    })
    val x  = Reg(UInt())
    val y  = Reg(UInt())
    when   (x > y) { x := x - y }
    unless (x > y) { y := y - x }
    when (io.e) { x := io.a; y := io.b }
    io.z := x
    io.v := y === 0.U
  }

  class FullAdder1 extends Module {
    val io = IO(new Bundle {
      val a    = Input(UInt(1.W))
      val b    = Input(UInt(1.W))
      val cin  = Input(UInt(1.W))
      val sum  = Output(UInt(1.W))
      val cout = Output(UInt(1.W))
    })
    // Generate the sum
    val a_xor_b = io.a ^ io.b
    io.sum := a_xor_b ^ io.cin
    // Generate the carry
    val a_and_b = io.a & io.b
    val b_and_cin = io.b & io.cin
    val a_and_cin = io.a & io.cin
    io.cout := a_and_b | b_and_cin | a_and_cin
  }

  class FullAdder2 extends Module {
    val io = IO(new Bundle {
      val a    = Input(UInt(2.W))
      val b    = Input(UInt(2.W))
      val cin  = Input(UInt(2.W))
      val sum  = Output(UInt(2.W))
      val cout = Output(UInt(2.W))
    })
    // Generate the sum
    val a_xor_b = io.a ^ io.b
    io.sum := a_xor_b ^ io.cin
    // Generate the carry
    val a_and_b = io.a & io.b
    val b_and_cin = io.b & io.cin
    val a_and_cin = io.a & io.cin
    io.cout := a_and_b | b_and_cin | a_and_cin
  }

  class UsingRegisters extends Module {
    val io = IO( new Bundle {
      val x = UInt(16.W)
    })
    val y = io.x
    val z = RegNext(y)

    val a = Wire(UInt(8.W))
    val b = Wire(UInt(8.W))
    val w = Wire(UInt(8.W))
    // Clock the new register value when the condition a > b
    val x = Reg(UInt())
    when (a > b) { x := y }
      .elsewhen ( b > a) {x := z}
      .otherwise { x := w}

  }

  class ShiftRegister extends Module {
    val io = IO(new Bundle {
      val in  = Input(UInt(1.W))
      val out = Output(UInt(1.W))
    })
    val r0 = RegNext(io.in)
    val r1 = RegNext(r0)
    val r2 = RegNext(r1)
    val r3 = RegNext(r2)
    io.out := r3
  }

  class ShiftRegister2 extends Module {
    val io = IO(new Bundle {
      val in     = Input(UInt(1.W))
      val enable = Input(Bool())
      val out    = Output(UInt(1.W))
    })

    val r0 = Reg(UInt())
    val r1 = Reg(UInt())
    val r2 = Reg(UInt())
    val r3 = Reg(UInt())

    when (io.enable) {
      r0 := io.in
      r1 := r0
      r2 := r1
      r3 := r2
    }
    io.out := r3
  }

  class ShiftRegister3 extends Module {
    val io = IO(new Bundle {
      val in     = Input(UInt(1.W))
      val enable = Input(Bool())
      val out    = Output(UInt(1.W))
    })
    // Register reset to zero
    val r0 = RegInit(0.U(1.W))
    val r1 = RegInit(0.U(1.W))
    val r2 = RegInit(0.U(1.W))
    val r3 = RegInit(0.U(1.W))
    when (io.enable) {
      r0 := io.in
      r1 := r0
      r2 := r1
      r3 := r2
    }
    io.out := r3
  }

  class ShiftRegister4 extends Module {
    val io = IO(new Bundle {
      val in     = Input(UInt(1.W))
      val enable = Input(Bool())
      val out    = Output(UInt(1.W))
    })
    val r0 = Reg(UInt())
    val r1 = Reg(UInt())
    val r2 = Reg(UInt())
    val r3 = Reg(UInt())
    when(reset) {
      r0 := 0.U
      r1 := 0.U
      r2 := 0.U
      r3 := 0.U
    } .elsewhen(io.enable) {
      r0 := io.in
      r1 := r0
      r2 := r1
      r3 := r2
    }
    io.out := r3
  }
}

object Writing_Scala_Testbenches {
  class ByteSelector extends Module {
    val io = IO(new Bundle {
      val in     = Input(UInt(32.W))
      val offset = Input(UInt(2.W))
      val out    = Output(UInt(8.W))
    })
    io.out := 0.U(8.W)
    when (io.offset === 0.U) {
      io.out := io.in(7,0)
    } .elsewhen (io.offset === 1.U) {
      io.out := io.in(15,8)
    } .elsewhen (io.offset === 2.U) {
      io.out := io.in(23,16)
    } .otherwise {
      io.out := io.in(31,24)
    }
  }

  class ByteSelectorTests(c: ByteSelector)
    extends PeekPokeTester(c) {
    val test_in = 12345678
    for (t <- 0 until 4) {
      poke(c.io.in,     test_in)
      poke(c.io.offset, t)
      step(1)
      expect(c.io.out, (test_in >> (t * 8)) & 0xFF)
    }
  }

  class Max2 extends Module {
    val io = IO(new Bundle {
      val in0 = Input(UInt(8.W))
      val in1 = Input(UInt(8.W))
      val out = Output(UInt(8.W))
    })
    io.out := Mux(io.in0 > io.in0, io.in0, io.in1)
  }

  class Max2Tests(c: Max2) extends PeekPokeTester(c) {
    for (i <- 0 until 10) {
      // FILL THIS IN HERE
      poke(c.io.in0, 0)
      poke(c.io.in1, 0)
      // FILL THIS IN HERE
      step(1)
      expect(c.io.out, 1)
    }
  }

}
