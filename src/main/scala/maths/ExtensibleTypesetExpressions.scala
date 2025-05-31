package druckeryn.maths

import druckeryn.maths.TexRenderer.symbolToTexMap

trait RegnellExp[E]:
  def toTex(e: E): String

extension [E: RegnellExp](e: E)
  def toTex: String = summon[RegnellExp[E]].toTex(e)

case class ManualTexExpression(
    exp: String
)

given RegnellExp[ManualTexExpression] with
  def toTex(m: ManualTexExpression) = m.exp

case class NumberExpression(
    n: Number
):
  def apply[A: RegnellExp](other: A) = UnaryOpExpression(this, other)

def numEx(i: Number) = NumberExpression(i)

given RegnellExp[NumberExpression] with
  def toTex(e: NumberExpression) = e.n.toString()

case class SymbolExpression(
    s: String
):
  def apply[A: RegnellExp](other: A) = UnaryOpExpression(this, other)

given RegnellExp[SymbolExpression] with
  def toTex(e: SymbolExpression) = symbolToTexMap(e.s)

case class SuperAndSubscriptedExpression[
    O: RegnellExp,
    P: RegnellExp,
    B: RegnellExp
](original: O, superscript: P, subscript: B)

given [
    O: RegnellExp,
    P: RegnellExp,
    B: RegnellExp
]: RegnellExp[SuperAndSubscriptedExpression[O, P, B]] with
  def toTex(e: SuperAndSubscriptedExpression[O, P, B]): String =
    s"${e.original.toTex}"
      + s"^${e.superscript.toTex}"
      + s"_${e.subscript.toTex}"

case class UnaryOpExpression[E1: RegnellExp, E2: RegnellExp](
    symbol: E1,
    exp: E2
)

given [O: RegnellExp, E: RegnellExp]: RegnellExp[UnaryOpExpression[O, E]] with
  def toTex(e: UnaryOpExpression[O, E]): String =
    s"{${e.symbol.toTex}" + " " + s"${e.exp.toTex}}"

case class BinaryOpExpression[A: RegnellExp, B: RegnellExp, O: RegnellExp](
    symbol: O,
    left: A,
    right: B,
    encapsulated: Boolean = true
)

given [A: RegnellExp, B: RegnellExp, O: RegnellExp]
    : RegnellExp[BinaryOpExpression[A, B, O]] with
  def toTex(e: BinaryOpExpression[A, B, O]): String =
    s"{${e.left.toTex}" + " " + (if e.encapsulated then s"${e.symbol.toTex}"
                                 else
                                   e.symbol.toTex
    ) + " " + s"${e.right.toTex}}"

case class BigPreceedingOperator[U: RegnellExp, L: RegnellExp, O: RegnellExp](
    symbol: O,
    upperLimit: U,
    lowerLimit: L,
    sideLimits: Boolean = false
):
  def apply[E: RegnellExp](e: E) = UnaryOpExpression(this, e)
  infix def from[E: RegnellExp](e: E) = this.copy(lowerLimit = e)
  infix def to[E: RegnellExp](e: E) = this.copy(upperLimit = e)
  infix def sideLimits(b: Boolean) = this.copy(sideLimits = b)

given [U: RegnellExp, L: RegnellExp, O: RegnellExp]
    : RegnellExp[BigPreceedingOperator[U, L, O]] with
  def toTex(e: BigPreceedingOperator[U, L, O]): String =
    "{" + e.symbol.toTex + (if e.sideLimits then "\\nolimits"
                            else "\\limits")
      + s"_${e.lowerLimit.toTex}"
      + s"^${e.upperLimit.toTex}" + "}"

case class EmptyExpression()
given RegnellExp[EmptyExpression] with
  def toTex(e: EmptyExpression) = "{}"

case class RootExpression[N: RegnellExp, E: RegnellExp](numRoot: N, exp: E)
given [N: RegnellExp, E: RegnellExp]: RegnellExp[RootExpression[N, E]] with
  def toTex(e: RootExpression[N, E]): String = e.numRoot match
    case EmptyExpression() => s"{\\sqrt{${e.exp.toTex}}}"
    case _ =>
      s"{\\root ${e.numRoot.toTex} \\of ${e.exp.toTex}}"

case class BracketedExpression[E: RegnellExp](
    left: SymbolExpression,
    exp: E,
    right: SymbolExpression
)
given [E: RegnellExp]: RegnellExp[BracketedExpression[E]] with
  def toTex(b: BracketedExpression[E]): String =
    "\\left" + b.left.toTex + "{" + b.exp.toTex + "}" + "\\right" + b.right.toTex

case class RomanNameExpression(s: String)
given RegnellExp[RomanNameExpression] with
  def toTex(e: RomanNameExpression): String = s"{\\rm ${e.s}}"

given RegnellExp[Int] with
  def toTex(i: Int): String = NumberExpression(i).toTex

given Conversion[Int, NumberExpression] with
  def apply(x: Int): NumberExpression = NumberExpression(x)
