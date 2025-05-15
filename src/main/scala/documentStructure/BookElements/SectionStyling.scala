package druckeryn.documentStructure.BookElements

import druckeryn.font.presetFonts.EB_Garamond_Font.eb_garamond_bold_face
import druckeryn.font.Fonts.Font
import druckeryn.font.presetFonts.EB_Garamond_Font.eb_garamond_regular
import druckeryn.font.presetFonts.EB_Garamond_Font.eb_garamond_regular_face
import druckeryn.typesettingConstructs.TextAlignment
import druckeryn.typesettingConstructs.TextAlignment._
import druckeryn.documentStructure.RichText.RichStringFormatting
import druckeryn.typesettingConstructs.BoxAndGlue.Paragraph
import druckeryn.typesettingConstructs.ParagraphStyling
import druckeryn.typesettingConstructs.CommonIndents.noIndent
import druckeryn.typesettingConstructs.BoxAndGlue.ContainerHBox
import druckeryn.documentStructure.RichText.formattedStringToHBoxes
import druckeryn.typesettingConstructs.BoxAndGlue.finishingGlue
import druckeryn.typesettingConstructs.BoxAndGlue.finishingPenalty
import druckeryn.documentStructure.RichText.FormattedString
import druckeryn.typesettingConstructs.BoxAndGlue.PrimitiveHBox
import druckeryn.documentStructure.InlinableElements
import druckeryn.documentStructure.DocumentStructure.ElementToHBoxSetter
import druckeryn.documentStructure.BookManuscript.Book
import com.lowagie.text.Section
import druckeryn.typesettingConstructs.Codex.CodexStyle
import druckeryn.documentStructure.DocumentStructure.BreakElement
import druckeryn.typesettingConstructs.BoxAndGlue.Glue
import druckeryn.typesettingConstructs.BoxAndGlue.HBoxElem
import scala.collection.immutable.Queue
import druckeryn.documentStructure.DocumentStructure.Manuscript
import druckeryn.documentStructure.RichText.awaitFormatting
import druckeryn.typesettingConstructs.Codex.CodexStyleWriteHead
import druckeryn.documentStructure.DocumentStructure.ManuscriptContentsWriteHead
import druckeryn.documentStructure.InlinableTextElementResolverWriteHead
import druckeryn.documentStructure.RichText.StringAwaitingFormatting
import druckeryn.typesettingConstructs.BoxAndGlue.GuaranteedVerticalSpaceAbove
import druckeryn.typesettingConstructs.BoxAndGlue.SectionBreak
import scala.compiletime.ops.boolean
import druckeryn.typesettingConstructs.BoxAndGlue.EmptyGlue
import druckeryn.typesettingConstructs.BoxAndGlue.KeepWith
import druckeryn.typesettingConstructs.DslAdditions._
import language.postfixOps
import druckeryn.documentStructure.DocumentStructure.ElementSetterWriteHead
import druckeryn.typesettingConstructs.BoxAndGlue.VerticalSpace
import scala.reflect.Typeable

type SectionDisplayFuncType =
  [
      A >: BookElements | FormattedString | StringAwaitingFormatting <: AnyRef: Typeable,
      M <: CodexStyleWriteHead[A, M] & ManuscriptContentsWriteHead[A] &
        InlinableTextElementResolverWriteHead[A] & ElementSetterWriteHead[A, M]
  ] => (SectionStyling) => ElementToHBoxSetter[SectionTitle[A], A, M]

final case class SectionStyling(
    contentStyling: ParagraphStyling = ParagraphStyling(),
    // Overrides the interparagraph skip in styling
    spaceAbove: Glue = GuaranteedVerticalSpaceAbove(8),
    spaceBelow: Glue = VerticalSpace(18),
    inlined: Boolean = false,
    displayFunc: SectionDisplayFuncType,
    sectionBreakBefore: Boolean = false,
    keepWithAfter: Boolean = true
):
  infix def changeStyling(f: ParagraphStyling => ParagraphStyling) =
    copy(contentStyling = f(contentStyling))
  infix def withStyling(p: ParagraphStyling) = copy(contentStyling = p)

  infix def changeAboveSpacingBy(f: Float) =
    copy(spaceAbove = spaceAbove + GuaranteedVerticalSpaceAbove(f))
  infix def changeAboveSpacingBy(g: Glue) = copy(spaceAbove = spaceAbove + g)
  infix def withAboveSpacing(f: Float) =
    copy(spaceAbove = GuaranteedVerticalSpaceAbove(f))
  infix def withAboveSpacing(g: Glue) = copy(spaceAbove = g)

  infix def changeBelowSpacingBy(f: Float) =
    copy(spaceBelow = spaceBelow + VerticalSpace(f))
  infix def changeBelowSpacingBy(g: Glue) = copy(spaceBelow = spaceBelow + g)
  infix def withBelowSpacing(f: Float) = copy(spaceBelow = VerticalSpace(f))
  infix def withBelowSpacing(g: Glue) = copy(spaceBelow = g)

  infix def withInlined(b: Boolean) = copy(inlined = b)

  infix def withDisplayFunc(f: SectionDisplayFuncType) = copy(displayFunc = f)
  infix def withSectionBreakBefore(b: Boolean) = copy(sectionBreakBefore = b)
  infix def keepWithAfter(b: Boolean) = copy(keepWithAfter = b)

val ChapterDefaultStyle = SectionStyling(
  contentStyling = ParagraphStyling(
    justification = RightRagged,
    marginLeft = 0,
    marginRight = 0,
    formatting = RichStringFormatting(font = Font(eb_garamond_bold_face, 24)),
    indentationScheme = noIndent
  ),
  spaceAbove = GuaranteedVerticalSpaceAbove(30),
  spaceBelow = VerticalSpace(16),
  inlined = false,
  displayFunc = TwoLineDisplay,
  sectionBreakBefore = false
)

val SectionDefaultStyle = SectionStyling(
  contentStyling = ParagraphStyling(
    justification = RightRagged,
    marginLeft = 0,
    marginRight = 0,
    formatting = RichStringFormatting(font = Font(eb_garamond_bold_face, 14)),
    indentationScheme = noIndent
  ),
  spaceAbove = GuaranteedVerticalSpaceAbove(8),
  spaceBelow = VerticalSpace(10),
  inlined = false,
  displayFunc = DefaultSectionDisplay
)

val SubSectionDefaultStyle = SectionStyling(
  contentStyling = ParagraphStyling(
    justification = RightRagged,
    marginLeft = 0,
    marginRight = 0,
    formatting =
      RichStringFormatting(font = Font(eb_garamond_regular_face, 14)),
    indentationScheme = noIndent
  ),
  spaceAbove = GuaranteedVerticalSpaceAbove(8),
  spaceBelow = VerticalSpace(6),
  inlined = false,
  displayFunc = DefaultSectionDisplay
)

val SubSubSectionDefaultStyle = SectionStyling(
  contentStyling = ParagraphStyling(
    justification = RightRagged,
    marginLeft = 0,
    marginRight = 0,
    formatting =
      RichStringFormatting(font = Font(eb_garamond_regular_face, 12)),
    indentationScheme = noIndent
  ),
  spaceAbove = GuaranteedVerticalSpaceAbove(8),
  spaceBelow = VerticalSpace(6),
  inlined = false,
  displayFunc = DefaultSectionDisplay
)

def onlyText(_x: Any, t: String) = t
def numeralsFirst(xs: List[Int], t: String) = xs.mkString(".") + " - " + t

def getSectionOccurencesString[A >: SectionTitle[?] <: AnyRef](
    prevElems: List[A],
    thisElement: SectionTitle[?]
): List[Int] =
  val emptyMap = Map[Int, Int]()
  val levelMap = prevElems
    .span(_ ne thisElement)
    ._1
    .appended(thisElement)
    .foldLeft(Map[Int, Int]())((m, e) =>
      e match
        case s: SectionTitle[?] =>
          val l = s.level
          (m + ((l, m.getOrElse(l, 0) + 1))).filterKeys(_ <= l).toMap
        case _ => m
    )
    .withDefaultValue(0)
  Range(
    levelMap.keySet.minOption.getOrElse(0),
    levelMap.keySet.maxOption.getOrElse(0) + 1
  )
    .foldLeft(List[Int]())((as, i) => levelMap.getOrElse(i, 0) :: as)
    .reverse

def PureTextSectionDisplay: SectionDisplayFuncType = [
    A >: BookElements | FormattedString | StringAwaitingFormatting <: AnyRef,
    M <: CodexStyleWriteHead[A, M] & ManuscriptContentsWriteHead[A] &
      ElementSetterWriteHead[A, M] & InlinableTextElementResolverWriteHead[A]
] =>
  (styling: SectionStyling) =>
    (writeHead, sectionTitle) =>
      val whSection =
        writeHead withParagraphStyling (_ => styling.contentStyling)
      val cbox = sectionTitle.titleBody.flatMap(whSection.resolve)
      given style: ParagraphStyling =
        writeHead.getCodexWriteHead.paragraphStyling
      val wh2 = (writeHead commitWithStyle (style)) :# styling.spaceAbove
      if styling.inlined then wh2 :++ cbox
      else
        (wh2 updatingSetting (_ addingParagraph cbox withSpaceAfter styling.spaceBelow)) :# KeepWith()

def singleLineDisplay[
    A >: BookElements | FormattedString |
      StringAwaitingFormatting <: AnyRef: Typeable,
    M <: CodexStyleWriteHead[A, M] & ManuscriptContentsWriteHead[A] &
      ElementSetterWriteHead[A, M]
](
    levelDisplay: List[Int] => (
        M,
        SectionTitle[A],
        SectionStyling
    ) => List[HBoxElem[A]]
)(styling: SectionStyling): ElementToHBoxSetter[SectionTitle[A], A, M] =
  (writeHead, sectionTitle) =>
    val overall = writeHead.setContents
    val currentParagraph = writeHead.unfinishedParagraph

    val levels =
      getSectionOccurencesString(
        writeHead.getManuscriptContents,
        sectionTitle
      )
    val cBox = levelDisplay(levels)(
      writeHead,
      sectionTitle,
      styling
    ) :+ PrimitiveHBox(0, 0, 0, sectionTitle)
    given ParagraphStyling = writeHead.getCodexWriteHead.paragraphStyling
    val overall2 = overall addingParagraph currentParagraph withSpaceAfter 0
    val (q, p, wh) =
      if styling.inlined then
        (
          overall2 enqueue ((if styling.sectionBreakBefore then SectionBreak
                             else EmptyGlue) + styling.spaceAbove),
          cBox,
          writeHead
        )
      else
        (
          overall2 enqueue ((if styling.sectionBreakBefore then SectionBreak
                             else
                               EmptyGlue
          ) + styling.spaceAbove) enqueue Paragraph(
            ContainerHBox(
              (
                cBox :+ finishingGlue :+ finishingPenalty[A]
              )
            ),
            styling.contentStyling
          ) enqueueAll (if styling.keepWithAfter then List(KeepWith())
                        else Nil) enqueue styling.spaceBelow,
          Nil,
          writeHead
        )
    wh.withNewContents(q, p)

def DefaultSectionDisplay: SectionDisplayFuncType =
  [
      A >: BookElements | FormattedString | StringAwaitingFormatting <: AnyRef: Typeable,
      M <: CodexStyleWriteHead[A, M] & ManuscriptContentsWriteHead[A] &
        InlinableTextElementResolverWriteHead[A] & ElementSetterWriteHead[A, M]
  ] =>
    (ss: SectionStyling) =>
      val dottedSections = (levels: List[Int]) =>
        (writeHead: M, section: SectionTitle[A], styling: SectionStyling) =>
          val writeHead2 =
            writeHead.updateCodexWriteHead(
              writeHead.getCodexWriteHead.copy(paragraphStyling =
                styling.contentStyling
              )
            )
          section.titleBody
            .prepended((levels.mkString(".") + " - ").awaitFormatting)
            .flatMap(i => writeHead2.resolve(i))
      singleLineDisplay[A, M](dottedSections)(ss)

def TwoLineDisplay: SectionDisplayFuncType =
  [
      A >: BookElements | FormattedString | StringAwaitingFormatting <: AnyRef: Typeable,
      M <: CodexStyleWriteHead[A, M] & ManuscriptContentsWriteHead[A] &
        InlinableTextElementResolverWriteHead[A] & ElementSetterWriteHead[A, M]
  ] =>
    (ss: SectionStyling) =>
      (writeHead, sectionTitle) =>
        val overall = writeHead.setContents
        val currentParagraph = writeHead.unfinishedParagraph

        given ParagraphStyling = writeHead.getCodexWriteHead.paragraphStyling
        val overall2 =
          overall addingParagraph currentParagraph withSpaceAfter 0
        val levels =
          getSectionOccurencesString(
            writeHead.getManuscriptContents,
            sectionTitle
          )
        val aboveSubTitle =
          ss.contentStyling.formatting -> (_ changeSizeBy -4)
        val writeHead2 =
          writeHead.updateCodexWriteHead(
            writeHead.getCodexWriteHead.copy(paragraphStyling =
              ss.contentStyling
            )
          )
        val (q, p) = (
          overall2 enqueue ((if ss.sectionBreakBefore then SectionBreak
                             else EmptyGlue) + ss.spaceAbove)
            enqueue
            Paragraph(
              ContainerHBox(
                PrimitiveHBox(0, 0, 0, sectionTitle) +:
                  formattedStringToHBoxes(
                    Nil,
                    "Chapter " + levels.mkString("."),
                    aboveSubTitle
                  ) :+ finishingGlue :+ finishingPenalty[A]
              ),
              ss.contentStyling.copy(formatting = aboveSubTitle)
            ) enqueue KeepWith() enqueue
            Paragraph(
              ContainerHBox(
                sectionTitle.titleBody.flatMap(i =>
                  writeHead2.resolve(i)
                ) :+ finishingGlue :+ finishingPenalty[A]
              ),
              ss.contentStyling
            ) enqueue ss.spaceBelow enqueue KeepWith(),
          Nil
        )
        writeHead.withNewContents(q, p)
