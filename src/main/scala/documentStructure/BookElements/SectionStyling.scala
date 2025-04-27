package druckeryn.BookElements

import druckeryn.presetFonts.EB_Garamond_Font.eb_garamond_bold_face
import druckeryn.Fonts.Font
import druckeryn.presetFonts.EB_Garamond_Font.eb_garamond_regular
import druckeryn.presetFonts.EB_Garamond_Font.eb_garamond_regular_face
import druckeryn.paragraphStyling.TextAlignment
import druckeryn.paragraphStyling.TextAlignment._
import druckeryn.RichText.RichStringFormatting
import druckeryn.BoxAndGlue.Paragraph
import druckeryn.paragraphStyling.ParagraphStyling
import druckeryn.paragraphStyling.CommonIndents.noIndent
import druckeryn.BoxAndGlue.ContainerHBox
import druckeryn.RichText.formattedStringToHBoxes
import druckeryn.BoxAndGlue.finishingGlue
import druckeryn.BoxAndGlue.finishingPenalty
import druckeryn.RichText.FormattedString
import druckeryn.BoxAndGlue.PrimitiveHBox
import druckeryn.InlinableElements
import druckeryn.DocumentStructure.ElementToHBoxSetter
import druckeryn.BookManuscript.Book
import com.lowagie.text.Section
import druckeryn.Codex.CodexStyle
import druckeryn.DocumentStructure.BreakElement
import druckeryn.BoxAndGlue.Glue
import druckeryn.BoxAndGlue.HBoxElem
import scala.collection.immutable.Queue
import druckeryn.DocumentStructure.Manuscript
import druckeryn.RichText.awaitFormatting
import druckeryn.Codex.CodexStyleWriteHead
import druckeryn.DocumentStructure.ManuscriptContentsWriteHead
import druckeryn.InlinableTextElementResolverWriteHead
import druckeryn.RichText.StringAwaitingFormatting
import druckeryn.BoxAndGlue.GuaranteedVerticalSpaceAbove
import druckeryn.BoxAndGlue.SectionBreak
import scala.compiletime.ops.boolean
import druckeryn.BoxAndGlue.EmptyGlue
import druckeryn.BoxAndGlue.KeepWith

type DisplayFuncType =
  [
      A >: BookElements | FormattedString | StringAwaitingFormatting <: AnyRef,
      M <: CodexStyleWriteHead[A, M] & ManuscriptContentsWriteHead[A] &
        InlinableTextElementResolverWriteHead[A]
  ] => (SectionStyling) => ElementToHBoxSetter[SectionTitle[A], A, M]

final case class SectionStyling(
    contentStyling: ParagraphStyling = ParagraphStyling(),
    // Overrides the interparagraph skip in styling
    spaceAbove: Float = 8, // Unimplemented
    spaceBelow: Float = 18, // Unimplemented
    inlined: Boolean = false,
    displayFunc: DisplayFuncType,
    sectionBreakBefore: Boolean = false,
    keepWithAfter: Boolean = true // Unimplemented
)

val ChapterDefaultStyle = SectionStyling(
  contentStyling = ParagraphStyling(
    justification = RightRagged,
    marginLeft = 0,
    marginRight = 0,
    formatting = RichStringFormatting(font = Font(eb_garamond_bold_face, 24)),
    indentationScheme = noIndent
  ),
  spaceAbove = 30,
  spaceBelow = 16,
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
  spaceAbove = 8,
  spaceBelow = 10,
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
  spaceAbove = 8,
  spaceBelow = 6,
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
  spaceAbove = 8,
  spaceBelow = 6,
  inlined = false,
  displayFunc = DefaultSectionDisplay
)

def onlyText(_x: Any, t: String) = t
def numeralsFirst(xs: List[Int], t: String) = xs.mkString(".") + " - " + t

def getSectionOccurencesString[A >: SectionTitle[?]](
    prevElems: List[A],
    thisElement: SectionTitle[?]
): List[Int] =
  val emptyMap = Map[Int, Int]()
  val levelMap = prevElems
    .span(_ != thisElement)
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

def singleLineDisplay[
    A >: BookElements | FormattedString | StringAwaitingFormatting <: AnyRef,
    M <: CodexStyleWriteHead[A, M] & ManuscriptContentsWriteHead[A]
](
    levelDisplay: List[Int] => (
        M,
        SectionTitle[A],
        SectionStyling
    ) => List[HBoxElem[A]]
)(styling: SectionStyling): ElementToHBoxSetter[SectionTitle[A], A, M] =
  writeHead ?=>
    (sectionTitle, overall, currentParagraph) =>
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
      val overall2 =
        if !currentParagraph.isEmpty then
          overall enqueue Paragraph(
            ContainerHBox(
              (
                currentParagraph :+ finishingGlue :+ finishingPenalty
              )
            ),
            writeHead.getCodexWriteHead.paragraphStyling
          )
        else overall
      if styling.inlined then
        (
          overall2 enqueue ((if styling.sectionBreakBefore then SectionBreak
                             else EmptyGlue) + GuaranteedVerticalSpaceAbove(
            styling.spaceAbove
          )),
          cBox,
          writeHead
        )
      else
        (
          overall2 enqueue ((if styling.sectionBreakBefore then SectionBreak
                             else EmptyGlue) + GuaranteedVerticalSpaceAbove(
            styling.spaceAbove
          )) enqueue Paragraph(
            ContainerHBox(
              (
                cBox :+ finishingGlue :+ finishingPenalty
              )
            ),
            styling.contentStyling
          ) enqueueAll (if styling.keepWithAfter then List(KeepWith())
                        else Nil) enqueue Glue(styling.spaceBelow, 0, 0),
          Nil,
          writeHead
        )

def DefaultSectionDisplay: DisplayFuncType =
  [
      A >: BookElements | FormattedString | StringAwaitingFormatting <: AnyRef,
      M <: CodexStyleWriteHead[A, M] & ManuscriptContentsWriteHead[A] &
        InlinableTextElementResolverWriteHead[A]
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

def TwoLineDisplay: DisplayFuncType =
  [
      A >: BookElements | FormattedString | StringAwaitingFormatting <: AnyRef,
      M <: CodexStyleWriteHead[A, M] & ManuscriptContentsWriteHead[A] &
        InlinableTextElementResolverWriteHead[A]
  ] =>
    (ss: SectionStyling) =>
      writeHead ?=>
        (section, overall, currentParagraph) =>
          val overall2 =
            if currentParagraph.isEmpty then overall
            else
              overall enqueue Paragraph(
                ContainerHBox(currentParagraph),
                writeHead.getCodexWriteHead.paragraphStyling
              )
          val levels =
            getSectionOccurencesString(writeHead.getManuscriptContents, section)
          val aboveSubTitle =
            ss.contentStyling.formatting -> (_ changeSizeBy -4)
          val writeHead2 =
            writeHead.updateCodexWriteHead(
              writeHead.getCodexWriteHead.copy(paragraphStyling =
                ss.contentStyling
              )
            )
          (
            overall2 enqueue ((if ss.sectionBreakBefore then SectionBreak
                               else EmptyGlue) + GuaranteedVerticalSpaceAbove(
              ss.spaceAbove
            ))
              enqueue
              Paragraph(
                ContainerHBox(
                  PrimitiveHBox(0, 0, 0, section) +:
                    formattedStringToHBoxes(
                      Nil,
                      "Chapter " + levels.mkString("."),
                      aboveSubTitle
                    ) :+ finishingGlue :+ finishingPenalty
                ),
                ss.contentStyling.copy(formatting = aboveSubTitle)
              ) enqueue KeepWith() enqueue
              Paragraph(
                ContainerHBox(
                  section.titleBody.flatMap(i =>
                    writeHead2.resolve(i)
                  ) :+ finishingGlue :+ finishingPenalty
                ),
                ss.contentStyling
              ) enqueue Glue(ss.spaceBelow, 0, 0),
            Nil,
            writeHead
        )
