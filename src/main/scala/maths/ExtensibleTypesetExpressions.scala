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

case class UnaryOpExpression[E: RegnellExp](symbol: String, exp: E)

given [E: RegnellExp]: RegnellExp[UnaryOpExpression[E]] with
  def toTex(e: UnaryOpExpression[E]): String =
    symbolToTexMap(e.symbol) + e.exp.toTex

case class BinaryOpExpression[A: RegnellExp, B: RegnellExp](
    symbol: String,
    left: A,
    right: B
)

given [A: RegnellExp, B: RegnellExp]: RegnellExp[BinaryOpExpression[A, B]] with
  def toTex(e: BinaryOpExpression[A, B]): String =
    e.left.toTex + " " + symbolToTexMap(e.symbol) + " " + e.right.toTex
