package druckeryn.examples

import druckeryn.BookManuscript.BookConcrete
import druckeryn.maths.RegnellExp
import druckeryn.BookManuscript.CombinedElements
import druckeryn.Codex.CodexStyle
import druckeryn.Codex.CodexStyleWriteHead
import druckeryn.InlinableTextElementResolverWriteHead
import druckeryn.DocumentStructure.ElementToHBoxSetter
import druckeryn.DocumentStructure.ManuscriptContentsWriteHead
import documentStructure.BookElements.SvgImageHelpers.ImageFromSVGString
import druckeryn.Codex.SingleColumnPageWithNumbers
import druckeryn.typesettingConstructs.Page.ContentTemplate
import druckeryn.paragraphStyling.ParagraphStyling
import com.whitemagicsoftware.keentype.lib.KeenType
import documentStructure.BookElements.EnforceHeight
import documentStructure.BookElements.RatioOfInitialPage
import druckeryn.BookManuscript.elementToHBox
import druckeryn.BookManuscript.BookToCodexWriteHead
import druckeryn.DocumentStructure.manuscriptToCodex
import druckeryn.Codex.ManuscriptToCodexWriteHead
import druckeryn.PdfCompiler.paginatedToPdf
import druckeryn.maths.TexPredefinedSymbols._
import druckeryn.maths.TexPredefinedExpressions._
import druckeryn.maths.given_RegnellExp_SymbolExpression
import druckeryn.maths.given_RegnellExp_BinaryOpExpression
import druckeryn.maths.given_RegnellExp_UnaryOpExpression
import druckeryn.maths.numEx
import druckeryn.maths.given_RegnellExp_NumberExpression
import druckeryn.maths.given_RegnellExp_BigPreceedingOperator
import druckeryn.maths.SymbolExpression
import druckeryn.maths.given_RegnellExp_EmptyExpression
import druckeryn.maths.given_RegnellExp_RootExpression
import druckeryn.maths.given_RegnellExp_SuperAndSubscriptedExpression
import druckeryn.maths.given_RegnellExp_BracketedExpression
import druckeryn.maths.given_RegnellExp_RomanNameExpression
import documentStructure.BookElements.AbsoluteSize
import druckeryn.DocumentStructure.ElementSetterWriteHead

object MathsPlayground:
  def genBook(typesetter: KeenType) =
    case class Equation[A](a: A, toTexInst: RegnellExp[A]):
      def toTex: String = toTexInst.toTex(a)
    object Equation:
      def toEq[A: RegnellExp](a: A): Equation[A] =
        Equation(a, summon[RegnellExp[A]])

    type TotalElements = CombinedElements | Equation[?]

    val manuscript = BookConcrete[Equation[?]]()
    import manuscript._
    import manuscript.stringToInline
    import manuscript.unary_-
    type Macro = manuscript.Macro
    def > : manuscript.MacroFactory = manuscript.>

    val codexStyle: CodexStyle[TotalElements] =
      CodexStyle().copy(
        pageTemplate = SingleColumnPageWithNumbers.copy(contentAreas =
          List(ContentTemplate((50, 30), (495, 730)))
        ),
        paragraphStyling = ParagraphStyling().copy(interParagraphSkip = 8)
      )

    val text = manuscript write {
      -Equation.toEq(
        exists(x)(alpha ==> beta /\ gamma)
      )
      -Equation.toEq(
        (¬(p)) /\ ¬(q ==> (s <==> `(top)`)) over (x plus y |--> Xi)
      )
      -Equation.toEq(
        (sum from (δ :=: numEx(
          0
        )) to infinity)((δ ⊕ +"C") over (e |><| lambda))
      )
      -Equation.toEq((integral to (+"2π") from (numEx(0)))(x + Upsilon))
      -Equation.toEq(
        (product to j from (i :=: numEx(0)))((!(+"2x"))(x))
      )
      -Equation.toEq(
        (bigIntersection from n)(rho \ n)
      )
      -Equation.toEq(
        (bigUnion from n)((integral to n)((!(`partialDerivative`))(n)))
      )
      -Equation.toEq(sqrt(numEx(100) + +"2x"))
      -Equation.toEq(root(2)(phi2))
      -Equation.toEq(x ^ y)
      -Equation.toEq(x __ y)
      -Equation.toEq(x __^ (y, alpha))
      -Equation.toEq(
        (sum from (i :=: numEx(0)) to infinity)((x __ i) :=: (pi over numEx(2)))
      )
      -Equation.toEq(
        parentheses(
          (sum from (i :=: numEx(0)) to infinity)(
            (x __ i) :=: (pi over numEx(2))
          )
        )
      )
      -Equation.toEq(
        squareBrackets(
          (sum from (i :=: numEx(0)) to infinity)(
            (x __ i) :=: (pi over numEx(2))
          )
        )
      )
      -Equation.toEq(
        braces(
          (sum from (i :=: numEx(0)) to infinity)(
            (x __ i) :=: (pi over numEx(2))
          )
        )
      )
      -Equation.toEq(
        lineAround(
          (sum from (i :=: numEx(0)) to infinity)(
            (x __ i) :=: (pi over numEx(2))
          )
        )
      )
      -Equation.toEq(
        doubleLineAround(
          (sum from (i :=: numEx(0)) to infinity)(
            (x __ i) :=: (pi over numEx(2))
          )
        )
      )
      -Equation.toEq(
        (gcd from (alpha))(theta)
      )
      -Equation.toEq(
        ((roman("olly")) + (alpha))
      )
    }

    def setFunc[
        A >: TotalElements <: AnyRef,
        B <: CodexStyleWriteHead[A, B] & ManuscriptContentsWriteHead[A] &
          InlinableTextElementResolverWriteHead[A] &
          ElementSetterWriteHead[A, B]
    ]: ElementToHBoxSetter[TotalElements, A, B] =
      (wh, e) =>
        e match
          // Interpret as an SVG image
          case e: Equation[?] =>
            val str = typesetter.toSvg("$\\displaystyle " + e.toTex + "$")
            val i = ImageFromSVGString[CombinedElements](str)
            val pointSize =
              wh.getCodexWriteHead.paragraphStyling.formatting.font.pointSize
            val DEFAULT_TEX_SIZE = 10
            val newWh = wh.updateCodexWriteHead(
              wh.getCodexWriteHead.copy(imageStyle =
                wh.getCodexWriteHead.imageStyle
                  .copy(size =
                    EnforceHeight(
                      AbsoluteSize(i.size._2 * pointSize / DEFAULT_TEX_SIZE)
                    )
                  )
              )
            )
            val elemsWh = setFunc(newWh, i)
            elemsWh.withNewContents(
              elemsWh.setContents,
              elemsWh.unfinishedParagraph
            )

          case e: CombinedElements =>
            elementToHBox(wh, e)

    val codex = manuscriptToCodex[TotalElements, BookToCodexWriteHead[
      TotalElements
    ]](
      setFunc[TotalElements, BookToCodexWriteHead[
        TotalElements
      ]]
    )(
      BookToCodexWriteHead(
        ManuscriptToCodexWriteHead(codexStyle, text.contents.toList)
      )
    )

    // val codex =
    //   druckeryn.BookManuscript.defaultCodexSet(text, codexStyle)
    paginatedToPdf(codex, "Maths-Playground.pdf")
