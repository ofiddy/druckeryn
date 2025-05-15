package druckeryn.examples

import druckeryn.documentStructure.BookManuscript.BookConcrete
import druckeryn.maths.RegnellExp
import druckeryn.documentStructure.BookManuscript.CombinedElements
import druckeryn.typesettingConstructs.Codex.CodexStyle
import druckeryn.typesettingConstructs.Codex.CodexStyleWriteHead
import druckeryn.documentStructure.InlinableTextElementResolverWriteHead
import druckeryn.documentStructure.DocumentStructure.ElementToHBoxSetter
import druckeryn.documentStructure.DocumentStructure.ManuscriptContentsWriteHead
import druckeryn.documentStructure.BookElements.SvgImageHelpers.ImageFromSVGString
import druckeryn.typesettingConstructs.Page.ContentTemplate
import druckeryn.typesettingConstructs.ParagraphStyling
import com.whitemagicsoftware.keentype.lib.KeenType
import druckeryn.documentStructure.BookElements.EnforceHeight
import druckeryn.documentStructure.BookElements.RatioOfInitialPage
import druckeryn.documentStructure.BookManuscript.elementToHBox
import druckeryn.documentStructure.BookManuscript.BookToCodexWriteHead
import druckeryn.documentStructure.DocumentStructure.manuscriptToCodex
import druckeryn.typesettingConstructs.Codex.ManuscriptToCodexWriteHead
import druckeryn.mediumCompilers.PdfCompiler.paginatedToPdf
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
import druckeryn.documentStructure.BookElements.AbsoluteSize
import druckeryn.documentStructure.DocumentStructure.ElementSetterWriteHead
import druckeryn.maths.SettableEquations.equationSet
import druckeryn.maths.SettableEquations.Equation
import druckeryn.typesettingConstructs.DefaultManuscriptPress
import druckeryn.typesettingConstructs.pageConstants.ProvidedPageTemplates.A4SingleColumnPageWithNumbers
import scala.reflect.Typeable
import druckeryn.util.TypeTestHelpers.UnionTypeable

object MathsPlayground:
  def genBook(typesetter: KeenType) =
    type TotalElements = CombinedElements | Equation[?]
    given Typeable[TotalElements] = UnionTypeable[CombinedElements, Equation[?]]

    val manuscript = BookConcrete[Equation[?]]()
    import manuscript._
    import manuscript.stringToInline
    import manuscript.unary_-
    type Macro = manuscript.Macro
    def > : manuscript.MacroFactory = manuscript.>

    val codexStyle: CodexStyle[TotalElements] =
      CodexStyle().copy(
        pageTemplate = A4SingleColumnPageWithNumbers.copy(contentAreas =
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
        A >: TotalElements <: AnyRef: Typeable,
        B <: CodexStyleWriteHead[A, B] & ManuscriptContentsWriteHead[A] &
          InlinableTextElementResolverWriteHead[A] &
          ElementSetterWriteHead[A, B]
    ]: ElementToHBoxSetter[TotalElements, A, B] =
      (wh, e) =>
        e match
          // Interpret as an SVG image
          case e: Equation[?] =>
            equationSet[A, B](setFunc, typesetter)(wh, e)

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
        ManuscriptToCodexWriteHead(codexStyle, text.contents.toList),
        untypedPress = (tt) =>
          DefaultManuscriptPress[TotalElements, BookToCodexWriteHead[
            TotalElements
          ]](using tt)
      )
    )

    // val codex =
    //   druckeryn.BookManuscript.defaultCodexSet(text, codexStyle)
    paginatedToPdf(codex, "Maths-Playground.pdf")
