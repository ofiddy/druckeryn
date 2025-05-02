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
)
def numEx(i: Number) = NumberExpression(i)

given RegnellExp[NumberExpression] with
  def toTex(e: NumberExpression) = e.n.toString()

case class SymbolExpression(
    s: String
)

given RegnellExp[SymbolExpression] with
  def toTex(e: SymbolExpression) = symbolToTexMap(e.s)

case class SuperAndSubscriptedExpression[
    O: RegnellExp,
    P: RegnellExp,
    B: RegnellExp
](original: O, superscript: Option[P] = None, subscript: Option[P] = None)

given [
    O: RegnellExp,
    P: RegnellExp,
    B: RegnellExp
]: RegnellExp[SuperAndSubscriptedExpression[O, P, B]] with
  def toTex(e: SuperAndSubscriptedExpression[O, P, B]): String =
    s"{${e.original.toTex}}"
      + e.superscript.map(e2 => s"^{${e2.toTex}}").getOrElse("")
      + e.subscript.map(e2 => s"_{${e2.toTex}}").getOrElse("")

case class UnaryOpExpression[E1: RegnellExp, E2: RegnellExp](
    symbol: E1,
    exp: E2
)

given [O: RegnellExp, E: RegnellExp]: RegnellExp[UnaryOpExpression[O, E]] with
  def toTex(e: UnaryOpExpression[O, E]): String =
    s"{${e.symbol.toTex}}" + " " + s"{${e.exp.toTex}}}"

case class BinaryOpExpression[A: RegnellExp, B: RegnellExp, O: RegnellExp](
    symbol: O,
    left: A,
    right: B
)

given [A: RegnellExp, B: RegnellExp, O: RegnellExp]
    : RegnellExp[BinaryOpExpression[A, B, O]] with
  def toTex(e: BinaryOpExpression[A, B, O]): String =
    s"{{${e.left.toTex}}" + " " + e.symbol.toTex + " " + s"{${e.right.toTex}}}"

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
      + s"_{${e.lowerLimit.toTex}}"
      + s"^{${e.upperLimit.toTex}}" + "}"

case class EmptyExpression()
given RegnellExp[EmptyExpression] with
  def toTex(e: EmptyExpression) = ""

case class RootExpression[N: RegnellExp, E: RegnellExp](numRoot: N, exp: E)
given [N: RegnellExp, E: RegnellExp]: RegnellExp[RootExpression[N, E]] with
  def toTex(e: RootExpression[N, E]): String =
    s"{\\root {${e.numRoot.toTex}} \\of {${e.exp.toTex}}}"
