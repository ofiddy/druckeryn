package druckeryn.maths

trait UsesTexExpressions:
  type exp <: Exp;
  trait Exp:
    def toTex: String

  case class ManualExpression(
      s: String,
      superscript: Option[Exp] = None,
      subscript: Option[Exp] = None
  ) extends Exp:
    def toTex = s

  case class NumberExp(
      n: Number,
      superscript: Option[Exp] = None,
      subscript: Option[Exp] = None
  ) extends Exp:
    def toTex = n.toString()

  case class TexControlCodeExp(
      s: String,
      superscript: Option[Exp] = None,
      subscript: Option[Exp] = None
  ) extends Exp:
    def toTex = "\\" + s
