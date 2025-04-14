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

final case class SectionStyling(
    contentStyling: ParagraphStyling = ParagraphStyling(),
    // Overrides the interparagraph skip in styling
    spaceAbove: Float = 8,
    spaceBelow: Float = 18,
    inlined: Boolean = false, // Unimplemented
    displayFunc: (List[Int], String) => String = numeralsFirst,
    paragraphFunc:
      [A >: FormattedString | SectionTitle] => (SectionTitle) => List[Paragraph[A]] = DefaultSectionDisplay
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
  paragraphFunc = 
    TwoLineChapterDisplay(
      RichStringFormatting(font = Font(eb_garamond_bold_face, 20)),
      RichStringFormatting(font = Font(eb_garamond_bold_face, 24))
    )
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
  inlined = false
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
  inlined = false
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
  inlined = false
)

def onlyText(_x: Any, t: String) = t
def numeralsFirst(xs: List[Int], t: String) = xs.mkString(".") + " - " + t

def getSectionOccurencesString[A >: SectionTitle](
    prevElems: List[A],
    thisLevel: Int
): List[Int] =
  val emptyMap = Map[Int, Int]()
  val levelMap1 = prevElems
    .foldLeft(Map[Int, Int]())((m, e) =>
      e match
        case SectionTitle(l) =>
          (m + ((l, m.getOrElse(l, 0) + 1))).filterKeys(_ <= l).toMap
        case _ => m
    )
    .withDefaultValue(0)
  val levelMap =
    (levelMap1 + ((thisLevel, levelMap1.getOrElse(thisLevel, 0) + 1)))
      .filterKeys(_ <= thisLevel)
  Range(
    levelMap.keySet.minOption.getOrElse(0),
    levelMap.keySet.maxOption.getOrElse(0) + 1
  )
    .foldLeft(List[Int]())((as, i) => levelMap.getOrElse(i, 0) :: as)
    .reverse

def DefaultSectionDisplay = [A >: FormattedString | SectionTitle] =>
  (s: SectionTitle) =>
    List(
      Paragraph(
        ContainerHBox(
          formattedStringToHBoxes[A](
            Nil,
            s.styling.displayFunc(s.calculatedSectionPath, s.text),
            s.styling.contentStyling.formatting
          ) :+ PrimitiveHBox(0, 0, 0, s) :+ finishingGlue :+ finishingPenalty
        ),
        s.styling.contentStyling
      )
  )

def TwoLineChapterDisplay =
  (
      line1F: RichStringFormatting,
      line2F: RichStringFormatting
  ) =>
    [A >: FormattedString | SectionTitle] =>
      (s: SectionTitle) =>
        List(
          Paragraph(
            ContainerHBox(
              (formattedStringToHBoxes[A](
                Nil,
                s"Chapter ${s.calculatedSectionPath.mkString(".")}",
                line1F
              ) :+ finishingGlue :+ finishingPenalty)
            ),
            s.styling.contentStyling.copy(formatting = line1F)
          ),
          Paragraph(ContainerHBox((formattedStringToHBoxes[A](
            Nil,
            s.text,
            line2F
          ) :+ PrimitiveHBox(0, 0, 0, s) :+ finishingGlue :+ finishingPenalty)),
          s.styling.contentStyling.copy(formatting = line2F))
      )
