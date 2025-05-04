package druckeryn.test.maths

import org.scalatest._
import flatspec._
import matchers._

import druckeryn.maths.TexPredefinedSymbols.unary_+
import druckeryn.maths.toTex
import druckeryn.maths.given_RegnellExp_SymbolExpression
import druckeryn.maths.ManualTexExpression
import druckeryn.maths.given_RegnellExp_ManualTexExpression
import druckeryn.maths.TexPredefinedSymbols.unary_!
import druckeryn.maths.given_RegnellExp_NumberExpression
import druckeryn.maths.UnaryOpExpression
import druckeryn.maths.given_RegnellExp_UnaryOpExpression
import druckeryn.maths.BinaryOpExpression
import druckeryn.maths.given_RegnellExp_BinaryOpExpression
import druckeryn.maths.BracketedExpression
import druckeryn.maths.given_RegnellExp_BracketedExpression
import druckeryn.maths.TexPredefinedSymbols.root
import druckeryn.maths.given_RegnellExp_RootExpression
import druckeryn.maths.BigPreceedingOperator
import druckeryn.maths.EmptyExpression
import druckeryn.maths.TexPredefinedSymbols.bigUnion
import druckeryn.maths.given_RegnellExp_BigPreceedingOperator
import druckeryn.maths.given_RegnellExp_EmptyExpression
import druckeryn.maths.RomanNameExpression
import druckeryn.maths.given_RegnellExp_RomanNameExpression
import druckeryn.maths.SuperAndSubscriptedExpression
import druckeryn.maths.given_RegnellExp_SuperAndSubscriptedExpression
import druckeryn.maths.TexPredefinedExpressions.^
import druckeryn.maths.TexPredefinedExpressions.__
import druckeryn.maths.TexPredefinedExpressions.__^

class ExpressionToTexSpec extends AnyFlatSpec with should.Matchers:
  "Symbol expressions" should "directly reproduce unmatched contents" in {
    val exp = "reallyreallylongexpressionunlikelytobeevermatched"
    (+exp).toTex shouldBe exp
  }

  it should "translate to TeX-mapped commands" in {
    (+"α").toTex shouldBe "\\alpha"
  }

  "ManualTeXExpressions" should "be unchanged" in {
    // For better or worse
    val str = "\\somethingv[ery\\painful}"
    ManualTexExpression(str).toTex shouldBe str
  }

  "Number expressions" should "be reproduced directly" in {
    val n1 = 456
    val n2 = 1.87
    (!n1).toTex shouldBe n1.toString()
    (!n2).toTex shouldBe n2.toString()
  }

  "Unary expressions" should "correctly encapsulate all components" in {
    val op = "+"
    val exp = 18
    UnaryOpExpression(
      +op,
      !exp
    ).toTex shouldBe s"{{$op} {$exp}}"
  }

  "Binary expressions" should "correctly encapsulate all components" in {
    val e1 = 20
    val e2 = "α"
    val op = "+"
    BinaryOpExpression(+op, !e1, +e2).toTex shouldBe s"{{$e1} {$op} {\\alpha}}"
  }

  "Brackets Expressions" should "surround the subexpression" in {
    val b1 = "("
    val b2 = ")"
    val e = "+"
    BracketedExpression(
      +b1,
      +e,
      +b2
    ).toTex shouldBe s"\\left${b1}{$e}\\right$b2"
  }

  "Root Expressions" should "correctly position sub elements" in {
    val n = 2
    val e = "x"
    root(n)(+e).toTex shouldBe s"{\\root {$n} \\of {$e}}"
  }

  "BigOperator Expressions" should "produce \\nolimits if sideLimits enabled" in {
    (bigUnion sideLimits true).toTex shouldBe "{\\bigcup\\nolimits_{}^{}}"
  }
  it should "produce \\limits if sideLimits disabled" in {
    (bigUnion sideLimits false).toTex shouldBe "{\\bigcup\\limits_{}^{}}"
  }
  it should "insert from and to limits" in {
    (bigUnion from +"x" to +"y" sideLimits false).toTex shouldBe "{\\bigcup\\limits_{x}^{y}}"
  }
  it should "produce a unary operator when applied to another operation" in {
    ((bigUnion from +"x" to +"y" sideLimits false)(
      +"z"
    )).toTex shouldBe "{{{\\bigcup\\limits_{x}^{y}}} {z}}"
  }

  "Roman Name Expressions" should "wrap the contents in roman text" in {
    RomanNameExpression("test").toTex shouldBe "{\\rm test}"
  }

  "SuperAndSubscriptedExpression" should "display empty when no args provided" in {
    SuperAndSubscriptedExpression(
      +"+",
      EmptyExpression(),
      EmptyExpression()
    ).toTex shouldBe "{+}^{}_{}"
  }
  it should "insert superscript" in {
    ((+"+") ^ +"x").toTex shouldBe "{+}^{x}_{}"
  }
  it should "insert subscript" in {
    ((+"+") __ +"y").toTex shouldBe "{+}^{}_{y}"
  }
  it should "insert subscript and superscript" in {
    ((+"+") __^ (+"y", +"x")).toTex shouldBe "{+}^{x}_{y}"
  }
