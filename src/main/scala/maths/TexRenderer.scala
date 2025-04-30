package druckeryn.maths

object TexRenderer:
  def toTexPartial(f: DruckerynMathsExp => String): PartialFunction[
    DruckerynMathsExp,
    String
  ] =
    case m: ManualExpression =>
      m.s + texSuperAndSubscripts(m, f)
    case n: NumberExp         => n.n.toString() + texSuperAndSubscripts(n, f)
    case t: TexAtomExp        => "\\" + t.s + texSuperAndSubscripts(t, f)
    case u: UnaryOperationExp => u.opString + s"{${f(u.exp)}}"
    case b: BinaryOperationExp =>
      s"{${f(b.lExp)}} ${b.opString} {${f(b.rExp)}}"

  def toTex(e: DruckerynMathsExp): String =
    (toTexPartial(toTex) orElse { (e) =>
      throw RuntimeException(
        s"Enountered an Expression inside toTex not covered by the provided setting functions\n${e}"
      )
    })(e)

  def texSuperAndSubscripts(
      e: DruckerynMathsExp,
      f: DruckerynMathsExp => String
  ): String =
    val (superscript, subscript) = e match
      case a: CanBeAtom => (a.superscript, a.subscript)
      case _            => (None, None)

    "" + superscript.map(e => f(e)).getOrElse("") + subscript
      .map(e => f(e))
      .getOrElse("")
