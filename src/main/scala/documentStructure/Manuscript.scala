package druckeryn

import scala.collection.mutable.ArrayBuffer

object DocumentStructure:
  trait Manuscript[A]:

    val contents = new ArrayBuffer[A]
    def add(e: A) =
      contents += e
      this

    def write(init: Manuscript[A] ?=> Unit): Manuscript[A] =
      given m: Manuscript[A] = new Manuscript[A] {}
      init
      m

    type Macro = Manuscript[A] ?=> Manuscript[A]
    type MacroFactory = (Manuscript[A] ?=> Unit) => Macro

    def >(init: Manuscript[A] ?=> Unit): Macro =
      (m: Manuscript[A]) ?=>
        init
        m

    extension (a: A)
      def unary_-(using m: Manuscript[A]) =
        m.add(a)
        a

    // given m: Manuscript[A]:
    //   given Conversion[A, Manuscript[A]] =
    //     (a: A) => m.add(a)
