package druckeryn.examples.mastersThesis

import druckeryn.documentStructure.BookManuscript.BookConcrete
import druckeryn.mediumCompilers.PdfCompiler.paginatedToPdf
import druckeryn.typesettingConstructs.Codex.CodexStyle
import druckeryn.typesettingConstructs.Codex.defaultCodexStyle
import druckeryn.typesettingConstructs.Page.PageTemplate
import druckeryn.typesettingConstructs.Page.ContentTemplate
import druckeryn.documentStructure.BookManuscript.CombinedElements
import druckeryn.examples.mastersCitations.wordBible
import scala.collection.mutable
import druckeryn.citation.Citation
import druckeryn.examples.mastersCitations.overleafLatexUsers
import druckeryn.examples.mastersCitations.texbook
import druckeryn.examples.mastersCitations.cssThesis
import druckeryn.examples.mastersCitations.craftingInterpreters
import druckeryn.examples.mastersCitations.domainSpecificLanguages
import druckeryn.examples.mastersCitations.dslsWithScala
import druckeryn.examples.mastersCitations.oxfordDictionaryOfPublishing
import druckeryn.examples.mastersCitations.bringhurst
import druckeryn.typesettingConstructs.InspectionElements.Track
import druckeryn.documentStructure.RichText.given_Conversion_String_StringAwaitingFormatting
import druckeryn.documentStructure.BookElements.Bibliography
import druckeryn.documentStructure.BookElements.Emphasis
import druckeryn.examples.mastersCitations.practicalTypography
import druckeryn.documentStructure.BookElements.WithFormatting
import druckeryn.font.Fonts.FontWeightCommands
import druckeryn.typesettingConstructs.ParagraphStyling
import java.awt.Color
import druckeryn.examples.mastersCitations.writerImmortality
import druckeryn.examples.mastersCitations.reaperMan
import druckeryn.examples.mastersCitations.isoPdf
import druckeryn.examples.mastersCitations.given_Conversion_String_Option
import druckeryn.examples.mastersCitations.sileManual
import druckeryn.examples.mastersCitations.historyOfDocumentPreparation
import druckeryn.examples.mastersCitations.linuxCommandLine
import druckeryn.examples.mastersCitations.liangHyphenation
import druckeryn.examples.mastersCitations.breakingParagraphs
import druckeryn.documentStructure.BookElements.BulletListStyling
import druckeryn.documentStructure.RichText.FormattedString
import druckeryn.examples.mastersCitations.latexLegacy
import druckeryn.util.NonLatinSymbols.pi
import druckeryn.util.NonLatinSymbols.Pilcrow
import druckeryn.examples.mastersCitations.pdfTex
import druckeryn.examples.mastersCitations.latexGuide
import druckeryn.examples.mastersCitations.memoirLatex
import druckeryn.examples.mastersCitations.typesettingMathematics
import druckeryn.examples.mastersCitations.sileSnakes
import druckeryn.examples.mastersCitations.texLookingBack
import druckeryn.examples.mastersCitations.htmlOriginal
import druckeryn.examples.mastersCitations.sgml
import druckeryn.examples.mastersCitations.htmlStandard
import druckeryn.examples.mastersCitations.typstThesis
import druckeryn.examples.mastersCitations.multipurposeWebPublishing
import druckeryn.examples.mastersCitations.typstGithub
import druckeryn.examples.mastersCitations.typstLatex
import druckeryn.util.NonLatinSymbols.delta
import druckeryn.examples.mastersCitations.typstCodeMode
import druckeryn.examples.mastersCitations.oxfordDictionaryofInternet
import druckeryn.examples.mastersCitations.pathfinderplayercore
import druckeryn.examples.mastersCitations.northernCaves
import druckeryn.examples.mastersCitations.gameprogrammingpatternsbook
import druckeryn.examples.mastersCitations.playersHandbookDnd
import druckeryn.examples.mastersCitations.dndBeyond
import druckeryn.examples.mastersCitations.cardelliTypeSystems
import druckeryn.examples.mastersCitations.logFire
import druckeryn.examples.mastersCitations.openPdf
import druckeryn.documentStructure.BookElements.TableOfContents
import druckeryn.typesettingConstructs.InspectionElements.PageNumberOf
import druckeryn.documentStructure.RichText.RichStringFormatting
import druckeryn.documentStructure.BookElements.ParagraphStyleSetter
import druckeryn.documentStructure.BookElements.SectionTitle
import druckeryn.typesettingConstructs.CommonIndents.noIndent
import druckeryn.util.SettableOnce
import druckeryn.documentStructure.DocumentStructure.BreakElement
import druckeryn.documentStructure.BookElements.Image
import druckeryn.documentStructure.BookManuscript.BookToCodexWriteHead
import druckeryn.typesettingConstructs.Codex.ManuscriptToCodexWriteHead
import druckeryn.typesettingConstructs.Codex.CodexStyleWriteHead
import druckeryn.documentStructure.DocumentStructure.ManuscriptContentsWriteHead
import druckeryn.documentStructure.DocumentStructure.ElementToHBoxSetter
import druckeryn.documentStructure.BookElements.EnforceWidth
import druckeryn.documentStructure.BookElements.RatioOfInitialPage
import druckeryn.documentStructure.BookElements.EnforceHeight
import druckeryn.documentStructure.BookElements.AbsoluteSize
import com.whitemagicsoftware.keentype.lib.KeenType
import druckeryn.documentStructure.BookElements.SvgImageHelpers.ImageFromSVGString
import druckeryn.maths.ManualTexExpression
import druckeryn.maths.BinaryOpExpression
import druckeryn.maths.toTex
import druckeryn.maths.TexPredefinedExpressions
import druckeryn.maths.given_RegnellExp_ManualTexExpression
import druckeryn.maths.TexPredefinedSymbols._
import druckeryn.maths.given_RegnellExp_SymbolExpression
import druckeryn.maths.NumberExpression
import druckeryn.maths.given_RegnellExp_NumberExpression
import druckeryn.maths.given_RegnellExp_BinaryOpExpression
import druckeryn.maths.TexPredefinedExpressions.squareSuperEq
import druckeryn.maths.TexPredefinedExpressions.:=:
import druckeryn.maths.SymbolExpression
import druckeryn.maths.given_RegnellExp_UnaryOpExpression
import druckeryn.maths.RegnellExp
import druckeryn.maths.TexPredefinedExpressions.over
import druckeryn.maths.numEx
import druckeryn.maths.given_RegnellExp_BigPreceedingOperator
import druckeryn.maths.TexPredefinedExpressions.__
import druckeryn.maths.given_RegnellExp_SuperAndSubscriptedExpression
import druckeryn.maths.given_RegnellExp_EmptyExpression
import druckeryn.documentStructure.DocumentStructure.ElementSetterWriteHead
import druckeryn.maths.SettableEquations.Equation
import druckeryn.maths.SettableEquations.equationSet
import druckeryn.typesettingConstructs.pageConstants.ProvidedPageTemplates.A4SingleColumnPageWithNumbers
import druckeryn.typesettingConstructs.pageConstants.ProvidedPageTemplates.A4DoubleColumnPageWithNumbers
import druckeryn.typesettingConstructs.pageConstants.ProvidedPageTemplates.A5PageWithNumbers
import druckeryn.typesettingConstructs.pageConstants.ProvidedPageTemplates.RoyalOctavoWithNumbers
import druckeryn.typesettingConstructs.pageConstants.ProvidedPageTemplates.CrownQuartoWithNumbers
import scala.reflect.Typeable
import druckeryn.documentStructure.BookElements.BorderArgs
import druckeryn.documentStructure.BookToCodex
import druckeryn.html.BookToHTML
import druckeryn.documentStructure.PlainTextSource.Elements
import druckeryn.html.HtmlGeneratorWriteHead
import druckeryn.html.HtmlCompiler.toHtml
import druckeryn.typesettingConstructs.BoxAndGlue.SectionBreak
import druckeryn.documentStructure.BookManuscript.BookPlate
import druckeryn.documentStructure.HoldsOtherElements
import druckeryn.util.TypeTestHelpers.IterableTypeable
import druckeryn.documentStructure.BookElements.WithBackground
import druckeryn.examples.mastersThesis.MastersIntroduction.Introduction
import druckeryn.examples.mastersThesis.MastersBackground.Background
import druckeryn.examples.mastersThesis.MastersProjectPlan.ProjectPlan
import druckeryn.examples.mastersThesis.MastersEvaluationPlan.EvaluationPlan
import druckeryn.examples.mastersThesis.MastersCore1.Core1
import druckeryn.typesettingConstructs.BoxAndGlue.VerticalSpace
import druckeryn.examples.mastersThesis.MastersCore2.Core2
import druckeryn.examples.mastersThesis.MastersCore3.Core3
import druckeryn.examples.mastersThesis.MastersCore4.Core4
import druckeryn.examples.mastersThesis.EvaluationSection.Evaluation
import druckeryn.typesettingConstructs.pageConstants.PageSizes.A4Portrait
import druckeryn.typesettingConstructs.pageConstants.PageSetup.given_Conversion_PageSize_PageSetup
import druckeryn.font.presetFonts.EB_Garamond_Font.eb_garamond_regular_face
import druckeryn.examples.mastersThesis.MastersConclusion.Conclusion
import druckeryn.documentStructure.InlinableElements
import druckeryn.typesettingConstructs.BoxAndGlue.SectionBreakStyle
import druckeryn.typesettingConstructs.BoxAndGlue.GuaranteedVerticalSpaceAbove
import druckeryn.documentStructure.BookElements.ChapterDefaultStyle
import druckeryn.typesettingConstructs.BoxAndGlue.GuaranteedVerticalSpaceAboveStyle
import druckeryn.html.FormattedBlock
import scalatags.Text.all.*
import druckeryn.examples.mastersThesis.MastersAppendices.Appendices
import druckeryn.examples.mastersThesis.MastersTitle.titlePage
import druckeryn.typesettingConstructs.Codex.Codex
import druckeryn.documentStructure.BookElements.getSectionOccurencesString
import druckeryn.font.Fonts
import druckeryn.typesettingConstructs.BoxAndGlue.Glue
import druckeryn.typesettingConstructs.BoxAndGlue.finishingGlue
import druckeryn.typesettingConstructs.BoxAndGlue.finishingPenalty
import druckeryn.typesettingConstructs.DslAdditions.ghostElement
import druckeryn.util.TypeTestHelpers.IntersectTypeable
import druckeryn.examples.mastersThesis.MastersPreamble.Preamble
import druckeryn.typesettingConstructs.BoxAndGlue.KeepWith
import druckeryn.documentStructure.RichText.<#
import druckeryn.examples.mastersThesis.MastersDeclarations.Declaration
import druckeryn.examples.mastersThesis.MastersParser.ast.JsonValue
import druckeryn.examples.mastersThesis.MastersParser.ast.JsonString
import druckeryn.examples.mastersThesis.MastersParser.ast.JsonNumber
import druckeryn.examples.mastersThesis.MastersParser.ast.JsonBool
import druckeryn.examples.mastersThesis.MastersParser.ast.JsonNull
import druckeryn.examples.mastersThesis.MastersParser.ast.JsonObject
import druckeryn.examples.mastersThesis.MastersParser.ast.JsonArray
import druckeryn.util.ListUtilities.insertBetweenElements
import druckeryn.typesettingConstructs.CommonIndents.allIndent
import druckeryn.typesettingConstructs.IndentationFunc
import scala.annotation.targetName
import scala.annotation.implicitNotFound
import druckeryn.typesettingConstructs.paragraphOps
import druckeryn.documentStructure.BookElements.SectionTitle.*
import druckeryn.documentStructure.BookElements.DefaultTableStyling

object mastersExample:
  case class Code[A](innerPlate: BookPlate[A]) extends HoldsOtherElements[A]:
    def subElems: List[A] = innerPlate.subElems

  @implicitNotFound(
    "Syntax highlighting requires a CodeContext: use from within a CodeFormat block"
  )
  case class CodeContext()

  case class LookupByTitle[A](target: SectionTitle[A]) extends InlinableElements

  case class ImgCaption(words: String)

  case class Appendix[A](text: List[InlinableElements & A])
      extends HoldsOtherElements[A]:
    def subElems: List[A] = text

  case class NonChapterHeading[A](text: List[InlinableElements & A])
      extends HoldsOtherElements[A]:
    def subElems: List[A] = text

  def getAppendixNumber(a: Appendix[?], l: List[? >: Appendix[?]]): Int =
    l.collect { case a: Appendix[?] => a }.indexOf(a)

  given [A: Typeable]: Typeable[Code[A]] with
    def unapply(x: Any): Option[x.type & Code[A]] = x match
      case c: Code[?]
          if IterableTypeable[A, List[A]]
            .unapply(c.innerPlate.contents)
            .isDefined =>
        Some(x.asInstanceOf[x.type & Code[A]])
      case _ => None
  given [A: Typeable]: Typeable[LookupByTitle[A]] with
    def unapply(x: Any): Option[x.type & LookupByTitle[A]] =
      def tt = druckeryn.documentStructure.given_Typeable_HoldsOtherElements
      x match
        case LookupByTitle(
              tt(SectionTitle(_))
            ) =>
          Some(x.asInstanceOf[x.type & LookupByTitle[A]])
        case _ => None
  given [A: Typeable]: Typeable[Appendix[A]] with
    override def unapply(x: Any): Option[x.type & Appendix[A]] =
      def tt = druckeryn.documentStructure.given_Typeable_HoldsOtherElements
      x match
        case tt(Appendix(_)) => Some(x.asInstanceOf[x.type & Appendix[A]])
        case _               => None
  given [A: Typeable]: Typeable[NonChapterHeading[A]] with
    override def unapply(x: Any): Option[x.type & NonChapterHeading[A]] =
      def tt = druckeryn.documentStructure.given_Typeable_HoldsOtherElements
      x match
        case tt(NonChapterHeading(_)) =>
          Some(x.asInstanceOf[x.type & NonChapterHeading[A]])
        case _ => None

  private[mastersThesis] val evaluation_flaws =
    SectionTitle(SECTION_LEVEL)("Flaws")
  private[mastersThesis] val modifiedVerticalLayout =
    SectionTitle(SUBSECTION_LEVEL)("Modified Vertical Layout")
  private[mastersThesis] val paraStyleSection =
    SectionTitle(SUBSECTION_LEVEL)(
      List(
        WithFormatting(_ -> (_ printed FontWeightCommands.UnstyledMono))(
          List("ParagraphStyling")
        )
      )
    )(using druckeryn.documentStructure.given_Typeable_HoldsOtherElements)
  private[mastersThesis] val typeableSection =
    SectionTitle(SUBSECTION_LEVEL)("Manual Typeability")
  private[mastersThesis] val contextSection =
    SectionTitle(SUBSECTION_LEVEL)("Context Functions")

  private[mastersThesis] type MastersAddedElements = Equation[?] | Code[?] |
    Appendix[?] | LookupByTitle[?] | NonChapterHeading[?] | ImgCaption |
    JsonValue
  private[mastersThesis] type ManuscriptType =
    BookConcrete[MastersAddedElements]
  private[mastersThesis] type TotalElements = CombinedElements |
    MastersAddedElements

  private[mastersThesis] def P(
      init: (BookConcrete[MastersAddedElements] ?=> ?)
  ): BookConcrete[MastersAddedElements] ?=> Unit =
    (b: BookConcrete[MastersAddedElements]) ?=>
      val mostRecent = b.contents.lastOption
      b.P {
        if mostRecent.isDefined && (mostRecent.get
            .isInstanceOf[SectionTitle[?]] || mostRecent.get
            .isInstanceOf[NonChapterHeading[?]])
        then b.NoIndent
        init
      }

  def CodeBlock(
      init: (BookConcrete[MastersAddedElements] ?=> ?)
  ): ManuscriptType ?=> Code[TotalElements] =
    b ?=>
      val c = Code[CombinedElements | MastersAddedElements](
        BookPlate(b.runInit(init))
      )
      b.add(c)
      c

  def CodeFormat(
      init: (CodeContext ?=> BookConcrete[MastersAddedElements] ?=> ?)
  ): ManuscriptType ?=> Code[TotalElements] =
    b ?=>
      val c = Code[CombinedElements | MastersAddedElements](
        BookPlate(b.runInit(init(using CodeContext())))
      )
      b.add(c)
      c

  val startTrack = Track()
  val endTrack = Track()

  val codeIndent = (l: Int) =>
    ParagraphStyleSetter(_ withIndent allIndent(l * 12))

  def genBook(path: String, typesetter: KeenType) =
    given tt: Typeable[MastersAddedElements] =
      summon

    val manuscript: ManuscriptType =
      BookConcrete[MastersAddedElements](using tt)()
    import manuscript._
    import manuscript.stringToInline
    import manuscript.unary_-
    type Macro = manuscript.Macro
    def > : manuscript.MacroFactory = manuscript.>

    val troff: Macro = > { -Monospace("troff") }
    val eqn = SmallCaps("eqn")

    def code(is: MixedInline*) = Monospace(is*)

    given citations: mutable.IndexedBuffer[Citation] = mutable.IndexedBuffer()
    val track = Track()

    var imgHandle: Option[Image[CombinedElements | MastersAddedElements]] = None

    val borderArgs = BorderArgs(Color(0, 0, 0), (2, 2, 2, 2), (0, 5, 0, 2))

    val text = manuscript write {
      Preamble;

      -TableOfContents()

      Introduction
      Background;
      // ProjectPlan;
      // EvaluationPlan;
      Core1;
      Core2;
      Core3;
      Core4;
      Evaluation(false);
      Conclusion;

      -NonChapterHeading(List("References"))
      -Bibliography()
      Declaration

      Appendices;
      -endTrack
    }

    val template =
      (A4Portrait withMargins (30, 70, 82, 70) withPageNumberPositionAndFormatting (
        (
          297.5f,
          800
        ),
        RichStringFormatting(font =
          druckeryn.font.Fonts.Font(eb_garamond_regular_face, 10)
        )
      )).asTemplateHolding[TotalElements]

    val codexStyle: CodexStyle[TotalElements] =
      CodexStyle().copy(
        pageTemplate = template,
        paragraphStyling = ParagraphStyling().copy(interParagraphSkip = 8),
        listBulletStyling = BulletListStyling(
          bulletTextSpacing = 40,
          bulletFunc =
            (_, _) => List(FormattedString("•", ParagraphStyling().formatting))
        ),
        fixedPrependedPages = List(titlePage),
        tableStyling = DefaultTableStyling.copy(
          rowStyles = (_) => (_ withMarginLeft 12 withMarginRight 12, identity)
        )
      )

    def codeTt = summon[Typeable[Code[MastersAddedElements | CombinedElements]]]
    def lookupTt =
      summon[Typeable[LookupByTitle[MastersAddedElements | CombinedElements]]]
    def appenTt: Typeable[
      HoldsOtherElements[MastersAddedElements | CombinedElements]
    ] = druckeryn.documentStructure.given_Typeable_HoldsOtherElements
    val codeColour = Color(230, 230, 230)

    class MathsToCodex extends BookToCodex[MastersAddedElements]:
      type TotalType = MastersAddedElements | CombinedElements
      override def hboxGenerator(
          writeHead: BookToCodexWriteHead[TotalElements],
          element: TotalElements
      ): BookToCodexWriteHead[TotalElements] =
        given (
            TotalElements => BookToCodexWriteHead[
              TotalElements
            ] => BookToCodexWriteHead[TotalElements]
        ) = (e) => (wh) => hboxGenerator(wh, e)
        element match
          case codeTt(c) =>
            (writeHead commitWithStyle writeHead.currentStyling) =<=
              (wh =>
                val wh2 =
                  wh changeMarginLeftBy 12 changeMarginRightBy 24 withIndent
                    noIndent withSkip 4 printed FontWeightCommands.UnstyledMono thenSet
                    (
                      WithBackground(
                        codeColour,
                        (1, 12, 2, 12)
                      ) +: c.subElems
                    )
                (wh2 commitWithStyle wh2.currentStyling) :# VerticalSpace(12)
              )
          case _: Code[?] => writeHead

          case j: JsonValue =>
            val FIELD_COL = Color(90, 140, 255)
            val STR_COL = Color(255, 70, 50)
            val OBJ_COL = Color(255, 50, 70)
            val BOOL_COL = Color(0, 0, 205)
            val ARR_COL = Color(208, 0, 205)

            given style: ParagraphStyling = writeHead.currentStyling
            j match
              case JsonString(str) =>
                writeHead =<= (_ withColour STR_COL thenSet s"\"$str\"")
              case JsonNumber(n) =>
                writeHead =<= (_ withColour BOOL_COL printed FontWeightCommands.Italic thenSet s"$n")
              case JsonBool(b) =>
                writeHead =<= (_ withColour BOOL_COL thenSet s"$b")
              case JsonNull() =>
                writeHead =<= (_ changeFont (_ printed FontWeightCommands.Italic) thenSet "null")
              case JsonObject(fields) =>
                (writeHead
                  =<= (w =>
                    w changeFont (_ withColour OBJ_COL) thenSet "{" commitWithStyle w.currentStyling
                  )
                  =<= (wh =>
                    val wh2 = wh
                      .withParagraphStyling(p =>
                        p.copy(indentationScheme =
                          IndentationFunc(f =>
                            allIndent(12)(f) + p.indentationScheme(f)
                          )
                        )
                      )
                    wh2.integrate(insertBetweenElements(fields.toList, ","))(
                      kv =>
                        wh =>
                          kv match
                            case _: String =>
                              wh thenSet "," commitWithStyle wh.currentStyling
                            case (k, v) =>
                              wh =<= (_ changeFont (_ withColour FIELD_COL) thenSet s"\"$k\"") thenSet ": " thenSet v
                    ) commitWithStyle wh2.currentStyling
                  )
                  =<= (_ changeFont (_ withColour OBJ_COL) thenSet "}"))
              case JsonArray(vals) =>
                (writeHead =<= (wh =>
                  (wh changeFont (_ withColour ARR_COL) thenSet "[").commit
                ) =<= (wh =>
                  val wh2 = wh
                    .withParagraphStyling(p =>
                      p.copy(indentationScheme =
                        IndentationFunc(f =>
                          allIndent(12)(f) + p.indentationScheme(f)
                        )
                      )
                    )
                  wh2.integrate(
                    insertBetweenElements(vals, ",")
                  )(v =>
                    wh =>
                      v match
                        case _: String =>
                          wh thenSet "," commitWithStyle wh.currentStyling
                        case j: JsonValue => wh thenSet j
                  ) commitWithStyle wh2.currentStyling
                ) =<= (_ changeFont (_ withColour ARR_COL) thenSet "]"))

          case ImgCaption(words) =>
            (writeHead :# KeepWith()) thenSet (words <# writeHead.currentFormatting
              .copy(smallCaps = true)) commitWithStyle writeHead.currentStyling

          case lookupTt(LookupByTitle(target)) =>
            if writeHead.getManuscriptContents.contains(target)
            then
              writeHead thenSet ("Section " + getSectionOccurencesString(
                writeHead.getManuscriptContents,
                target
              ).mkString("."))
            else
              writeHead.logError(
                "Attempted to lookup non-existent section title"
              )
              writeHead
          case LookupByTitle(_) => writeHead

          case appenTt(a @ Appendix(text)) =>
            val letter: Char =
              (getAppendixNumber(
                a,
                writeHead.getManuscriptContents
              ) % 26 + 'A').toChar
            given ParagraphStyling = writeHead.currentStyling
            (writeHead commitWithStyle writeHead.currentStyling) =<= (_ addBlock SectionBreakStyle addBlock GuaranteedVerticalSpaceAboveStyle(
              30
            ) withParagraphStyling ChapterDefaultStyle.contentStyling
              thenSet ("Appendix " :: letter
                .toString() :: ": " :: text) addingElement ghostElement(a)
              commitWithStyle writeHead.currentStyling
              addBlock GuaranteedVerticalSpaceAboveStyle(16))
          case Appendix(_) => writeHead

          case appenTt(c @ NonChapterHeading(text)) =>
            given ParagraphStyling = writeHead.currentStyling
            (writeHead commitWithStyle writeHead.currentStyling) =<= (_ addBlock SectionBreakStyle addBlock GuaranteedVerticalSpaceAboveStyle(
              30
            ) withParagraphStyling ChapterDefaultStyle.contentStyling
              thenSet text addingElement ghostElement(c)
              commitWithStyle ChapterDefaultStyle.contentStyling(
                writeHead.currentStyling
              )
              addBlock GuaranteedVerticalSpaceAboveStyle(16))
          case NonChapterHeading(_) => writeHead

          case s: SectionTitle[?] if s.level == 1 =>
            val withBreak =
              (writeHead commitWithStyle writeHead.currentStyling) :# SectionBreak
            bookGenerator(withBreak, s)
          case e: Equation[?] =>
            equationSet[TotalElements, BookToCodexWriteHead[
              TotalElements
            ]](
              hboxGenerator,
              typesetter
            )(writeHead, e)

          case t: TableOfContents =>
            given tt: Typeable[HoldsOtherElements[TotalElements]] =
              druckeryn.documentStructure.given_Typeable_HoldsOtherElements
            val sections = writeHead.getManuscriptContents.collect {
              case tt(s @ SectionTitle(_)) =>
                s
              case tt(a: Appendix[TotalElements]) => a
              case tt(a @ NonChapterHeading(_))   => a
            }
            sections.foldLeft(
              writeHead commitWithStyle writeHead.currentStyling addBlock SectionBreak
            )((wh, section) =>
              wh =<= ((wh) =>
                val wh2 = section match
                  case tt(s @ SectionTitle(1)) =>
                    wh changeFont (_ printed FontWeightCommands.Bold) thenSet ("Chapter " :: getSectionOccurencesString(
                      writeHead.getManuscriptContents,
                      s
                    ).mkString(".") :: ": " :: s.titleBody)
                  case tt(s @ SectionTitle(l)) =>
                    wh addingElement Glue(
                      l * 4,
                      0,
                      0
                    ) thenSet (getSectionOccurencesString(
                      writeHead.getManuscriptContents,
                      s
                    ).mkString(".") :: " - " :: s.titleBody)

                  case tt(a @ Appendix(_)) =>
                    wh changeFont (_ printed FontWeightCommands.Bold) thenSet (("Appendix " + (getAppendixNumber(
                      a,
                      writeHead.getManuscriptContents
                    ) % 26 + 'A').toChar.toString() + ": ") :: a.subElems)

                  case tt(NonChapterHeading(text)) =>
                    wh changeFont (_ printed FontWeightCommands.Bold) thenSet text

                val pageNum = writeHead.previousCodexSetting
                  .map(c => PageNumberOf(section).generateEstimate(c))
                  .getOrElse(None)
                val wh3 =
                  (wh2 :+ finishingGlue) thenSet pageNum.toList addingElement finishingPenalty
                wh3 commitWithStyle wh3.currentStyling
              )
            )

          case c: CombinedElements => bookGenerator(writeHead, c)

    val codex = MathsToCodex().toCodex(text, codexStyle)

    class HtmlOutput extends BookToHTML[MastersAddedElements]:
      type BookTypes = MastersAddedElements | CombinedElements
      def htmlGenerator[
          M <: ManuscriptContentsWriteHead[BookTypes] &
            HtmlGeneratorWriteHead[BookTypes, M]
      ](writeHead: M, element: BookTypes): M =
        given (BookTypes => M => M) = (e) => htmlGenerator(_, e)
        element match
          case codeTt(c) =>
            given ParagraphStyling = writeHead.currentStyling
            given Option[
              (java.awt.Color, druckeryn.typesettingConstructs.PaddingNESW)
            ] = writeHead.getBg
            writeHead.safeFinal =<= (wh =>
              val wh2 =
                (wh withParagraphStyling (_.copy(interParagraphSkip =
                  0
                )) changeFont (_ printed FontWeightCommands.UnstyledMono) thenSet (List(
                  WithBackground(codeColour, (0, 0, 0, 0))
                ) ++ c.subElems))
              wh2.safeFinal(using wh2.currentStyling, wh2.getBg)
            )
          case _: Code[?] => writeHead

          case ImgCaption(words) => htmlGenerator(writeHead, words)

          case j: JsonValue =>
            j match
              case JsonString(str) => writeHead thenSet str
              case JsonNumber(n)   => writeHead thenSet n.toString
              case JsonBool(b)     => writeHead thenSet b.toString
              case JsonNull()      => writeHead thenSet "null"
              case JsonObject(fields) =>
                (writeHead thenSet "{").integrate(
                  insertBetweenElements(fields.toList, ",")
                )(v =>
                  wh =>
                    v match
                      case _: String => wh thenSet ", "
                      case (k, j)    => wh thenSet j
                ) thenSet "}"
              case JsonArray(vals) =>
                writeHead thenSet "[" thenSet insertBetweenElements(
                  vals,
                  ", "
                ) thenSet "]"

          case lookupTt(LookupByTitle(target)) =>
            if writeHead.getManuscriptContents.contains(target)
            then
              writeHead thenSet getSectionOccurencesString(
                writeHead.getManuscriptContents,
                target
              ).mkString(".")
            else
              writeHead.logError(
                "Attempted to lookup non-existent section title"
              )
              writeHead
          case LookupByTitle(_) => writeHead

          case appenTt(Appendix(text)) =>
            given ParagraphStyling = writeHead.currentStyling
            given Option[
              (java.awt.Color, druckeryn.typesettingConstructs.PaddingNESW)
            ] = writeHead.getBg
            val f = SectionStylingMap(1)
            val setContents =
              writeHead.contextless withParagraphStyling f thenSet text
            writeHead.safeFinal :# FormattedBlock(
              setContents.workingBlock,
              f(writeHead.currentStyling),
              writeHead.getStyledDiv(h1)
            )
          case Appendix(_) => writeHead

          case appenTt(NonChapterHeading(text)) =>
            given ParagraphStyling = writeHead.currentStyling
            given Option[
              (java.awt.Color, druckeryn.typesettingConstructs.PaddingNESW)
            ] = writeHead.getBg
            val f = SectionStylingMap(1)
            val setContents =
              writeHead.contextless withParagraphStyling f thenSet text
            writeHead.safeFinal :# FormattedBlock(
              setContents.workingBlock,
              f(writeHead.currentStyling),
              writeHead.getStyledDiv(h1)
            )
          case NonChapterHeading(_) => writeHead

          case e: Equation[?] =>
            val str = typesetter.toSvg("$\\displaystyle " + e.toTex + "$")
            val i = ImageFromSVGString[BookTypes](str)
            htmlGenerator(writeHead, i)
          case c: CombinedElements => bookElementsSourceGenerator(writeHead, c)

    // val codex =
    //   druckeryn.BookManuscript.defaultCodexSet(text, codexStyle)
    paginatedToPdf(codex, path + ".pdf")
    toHtml(path + ".html", HtmlOutput().bookToHtml(text))
