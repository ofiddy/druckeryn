package druckeryn.examples.mastersThesis

import druckeryn.examples.mastersThesis.mastersExample.ManuscriptType
import druckeryn.examples.mastersThesis.mastersExample.TotalElements
import druckeryn.documentStructure.BookElements.WithFormatting
import druckeryn.font.Fonts.FontWeightCommands
import druckeryn.examples.mastersThesis.mastersExample.Appendix
import druckeryn.documentStructure.RichText.given_Conversion_String_StringAwaitingFormatting
import druckeryn.maths.SettableEquations.Equation
import druckeryn.maths.TexPredefinedSymbols.*
import druckeryn.maths.given
import druckeryn.maths.TexPredefinedExpressions.*

object MastersAppendices:
  def Appendices(using m: ManuscriptType): ManuscriptType =
    import m.*
    import m.>

    def code(is: MixedInline*) = Monospace(is*)
    def boldCode(is: Inlinable & TotalElements*) = WithFormatting[
      TotalElements
    ](
      _ -> (_ printed FontWeightCommands.UnstyledMono printed FontWeightCommands.Bold)
    )(is.toList)

    def P = druckeryn.examples.mastersThesis.mastersExample.P

    extension (sc: StringContext)
      // def d(args: MixedInline*): List[Inlinable] = sc.mix(args*)
      def d(args: MixedInline*): ManuscriptType ?=> ManuscriptType =
        sc.set(args*)

    def pdf = SmallCaps("pdf")
    def html = SmallCaps("html")
    def Manuscript = code("Manuscript")

    def b = druckeryn.maths.TexPredefinedSymbols.b

    import druckeryn.maths.TexPredefinedSymbols.unary_-

    > {
      -Appendix(List("Mathematics"))
      P {
        d"Wowiw!"
      }
      -Equation.toEq(
        x :=: (((-b) +- sqrt((b ^ 2) - 4 (a)(c))) over (2 (a)))
      )

      -Appendix(List("House of Leaves Examples"))
      P {
        d"Stuff!"
      }

      -Appendix(List("Player’s Handbook Examples"))
      P {
        d"More stuff!"
      }
    }
