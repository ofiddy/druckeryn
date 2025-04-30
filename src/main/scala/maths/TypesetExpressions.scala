package druckeryn.maths

trait UsesTexExpressions:
  type exp <: Exp;
  trait Exp:
    def toTex: String

  class ManualExpression(s: String) extends Exp:
    def toTex: String = s
