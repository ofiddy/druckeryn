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
import druckeryn.maths.RegnellExp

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

    def pdf = SmallCaps("pdf")
    def html = SmallCaps("html")
    def Manuscript = code("Manuscript")

    def b = druckeryn.maths.TexPredefinedSymbols.b

    import druckeryn.maths.TexPredefinedSymbols.unary_-

    > {
      -Appendix(List("Mathematics"))
      NoIndent

      P {
        set"${code("x :=: ((-b +- sqrt((b ^ 2) - 4 (a)(c))) over (2 (a)))")}"
      }
      -Equation.toEq(
        x :=: ((-b +- sqrt((b ^ 2) - 4 (a)(c))) over (2 (a)))
      )

      P {
        set"${code("F :=: (integral to (2 (pi)) from 0)(integral to (pi over 2) from 0)(")}"
      }
      P {
        set"${code("cos(theta)(I __ max)(sin(theta))(d(theta))(d(phi))))")}"
      }
      P {
        set"Using “${code("def cos[E: RegnellExp](e: E) = cos(parentheses(e))")}”, and similar for sin"
      }

      {
        def cos[E: RegnellExp](e: E) =
          druckeryn.maths.TexPredefinedSymbols.cos(parentheses(e))
        def sin[E: RegnellExp](e: E) =
          druckeryn.maths.TexPredefinedSymbols.sin(parentheses(e))

        -Equation.toEq(
          F :=: (integral to (2 (pi)) from 0)(integral to (pi over 2) from 0)(
            cos(theta)(I __ max)(sin(theta))(
              d(theta)
            )(
              d(phi)
            )
          )
        )
      }

      P {
        set"${code("A smile B |><| Γ frown D")}"
      }
      -Equation.toEq(A smile B |><| Γ frown D)

      P {
        set"${code("forall(x)(forall(y)(squareBrackets(P(rho(x)) -->")}"
      }
      P {
        set"${code(" ¬(parentheses(P(x) --> Q(rho(y)))))))")}"
      }

      {
        def P[E: RegnellExp](e: E) =
          druckeryn.maths.TexPredefinedSymbols.P(parentheses(e))
        def Q[E: RegnellExp](e: E) =
          druckeryn.maths.TexPredefinedSymbols.Q(parentheses(e))
        def rho[E: RegnellExp](e: E) =
          druckeryn.maths.TexPredefinedSymbols.rho(parentheses(e))

        -Equation.toEq(
          forall(x)(
            forall(y)(
              squareBrackets(
                P(rho(x)) --> ¬(parentheses(P(x) --> Q(rho(y))))
              )
            )
          )
        )
      }

      P {
        set"""${code(
            """(bigIntersection to infinity from (i :=: 0))(
              x __ i
            ) :=: ((x __ 0) /\ (x __ 1) /\ (x __ 2) /\ +"...")"""
          )}"""
      }
      -Equation.toEq(
        (bigIntersection to infinity from (i :=: 0))(
          x __ i
        ) :=: ((x __ 0) /\ (x __ 1) /\ (x __ 2) /\ +"...")
      )

      -Appendix(List("House of Leaves Examples"))
      P {
        set"Stuff!"
      }

      -Appendix(List("Player’s Handbook Examples"))
      P {
        set"More stuff!"
      }
    }
