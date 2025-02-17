package druckeryn

import scala.collection.mutable.ArrayBuffer

object DocumentStructure:
  trait Manuscript[A, M <: Manuscript[A, M]]:
    this: M =>

    val contents = new ArrayBuffer[A]
    def add(e: A) =
      contents += e
      this

    def write(init: M ?=> Unit): M =
      given m: M = this
      init
      m

    type Macro = M ?=> M
    type MacroFactory = (M ?=> Unit) => Macro

    def >(init: M ?=> Unit): Macro =
      (m: M) ?=>
        init
        m

    extension (a: A)
      def unary_-(using m: M) =
        m.add(a)
        a

    // given m: Manuscript[A]:
    //   given Conversion[A, Manuscript[A]] =
    //     (a: A) => m.add(a)
