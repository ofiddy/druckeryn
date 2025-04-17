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

type DisplayFuncType =
  [A >: SectionTitle | FormattedString, M <: Manuscript[A, M]] => (
      CodexStyle[A],
      SectionStyling
  ) => ElementToHBoxSetter[SectionTitle, A, M]

final case class SectionStyling(
    contentStyling: ParagraphStyling = ParagraphStyling(),
    // Overrides the interparagraph skip in styling
    spaceAbove: Float = 8, // Unimplemented
    spaceBelow: Float = 18, // Unimplemented
    inlined: Boolean = false,
    displayFunc: DisplayFuncType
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
  displayFunc = DefaultSectionDisplay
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

def getSectionOccurencesString[A >: SectionTitle](
    prevElems: List[A],
    thisElement: SectionTitle
): List[Int] =
  val emptyMap = Map[Int, Int]()
  val levelMap = prevElems
    .span(_ != thisElement)
    ._1
    .appended(thisElement)
    .foldLeft(Map[Int, Int]())((m, e) =>
      e match
        case s: SectionTitle =>
          val l = s.level
          (m + ((l, m.getOrElse(l, 0) + 1))).filterKeys(_ <= l).toMap
        case _ => m
    )
    .withDefaultValue(0)
  // val levelMap =
  //   (levelMap1 + ((thisLevel, levelMap1.getOrElse(thisLevel, 0) + 1)))
  //     .filterKeys(_ <= thisLevel)
  Range(
    levelMap.keySet.minOption.getOrElse(0),
    levelMap.keySet.maxOption.getOrElse(0) + 1
  )
    .foldLeft(List[Int]())((as, i) => levelMap.getOrElse(i, 0) :: as)
    .reverse

def singleLineDisplay[A >: SectionTitle, M <: Manuscript[A, M]](
    levelDisplay: List[Int] => (
        SectionTitle,
        SectionStyling
    ) => ContainerHBox[A]
)(
    cs: CodexStyle[A],
    styling: SectionStyling
): ElementToHBoxSetter[SectionTitle, A, M] = book ?=>
  (sectionTitle, overall, currentParagraph) =>
    val levels = getSectionOccurencesString(book.contents.toList, sectionTitle)
    val prefix = levels.mkString(".")
    val cBox = levelDisplay(levels)(sectionTitle, styling)
    val overall2 =
      if !currentParagraph.isEmpty then
        overall enqueue Paragraph(
          ContainerHBox(
            (
              currentParagraph :+ finishingGlue :+ finishingPenalty
            )
          ),
          cs.paragraphStyling
        )
      else overall
    if styling.inlined then (overall2, cBox.contents)
    else
      (
        overall2 enqueue Paragraph(
          ContainerHBox(
            (
              currentParagraph :+ finishingGlue :+ finishingPenalty
            )
          ),
          styling.contentStyling
        ),
        Nil
      )

def DefaultSectionDisplay: DisplayFuncType =
  [A >: SectionTitle | FormattedString, M <: Manuscript[A, M]] =>
    (
        cs: CodexStyle[A],
        ss: SectionStyling
    ) =>
      val dottedSections = (levels: List[Int]) =>
        (section: SectionTitle, styling: SectionStyling) =>
          ContainerHBox[A](
            section.titleBody.flatMap(i =>
              i.toPrimitiveElements(styling.contentStyling.formatting)
            )
          )
      singleLineDisplay[A, M](dottedSections)(cs, ss)

// def DefaultSectionDisplay = [A >: FormattedString | SectionTitle] =>
//   (s: SectionTitle, styling: SectionStyling) =>
//     List(
//       Paragraph(
//         ContainerHBox(
//           formattedStringToHBoxes[A](
//             Nil,
//             styling.displayFunc(s.calculatedSectionPath, s.text),
//             styling.contentStyling.formatting
//           ) :+ PrimitiveHBox(0, 0, 0, s) :+ finishingGlue :+ finishingPenalty
//         ),
//         styling.contentStyling
//       )
//   )

// def TwoLineChapterDisplay =
//   (
//       line1F: RichStringFormatting,
//       line2F: RichStringFormatting
//   ) =>
//     [A >: FormattedString | SectionTitle] =>
//       (s: SectionTitle, styling: SectionStyling) =>
//         List(
//           Paragraph(
//             ContainerHBox(
//               (formattedStringToHBoxes[A](
//                 Nil,
//                 s"Chapter ${s.calculatedSectionPath.mkString(".")}",
//                 line1F
//               ) :+ finishingGlue :+ finishingPenalty)
//             ),
//             styling.contentStyling.copy(formatting = line1F)
//           ),
//           Paragraph(
//             ContainerHBox(
//               (formattedStringToHBoxes[A](
//                 Nil,
//                 s.text,
//                 line2F
//               ) :+ PrimitiveHBox(
//                 0,
//                 0,
//                 0,
//                 s
//               ) :+ finishingGlue :+ finishingPenalty)
//             ),
//             styling.contentStyling.copy(formatting = line2F)
//           )
//       )
