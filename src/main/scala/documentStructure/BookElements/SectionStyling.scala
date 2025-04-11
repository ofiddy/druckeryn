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

final case class SectionStyling(
    contentStyling: ParagraphStyling = ParagraphStyling(),
    // Overrides the interparagraph skip in styling
    spaceAbove: Float = 8,
    spaceBelow: Float = 18,
    inlined: Boolean = false, // Unimplemented
    displayFunc: (List[Int], String) => String = numeralsFirst, // Unimplemented
    customOutputFunc: Option[[A] => (List[Int]) => List[Paragraph[A]]] =
      None // Unimplemented
)

val ChapterDefaultStyle = SectionStyling(
  // styling = RichStringFormatting(font = Font(eb_garamond_bold_face, 24)),
  contentStyling = ParagraphStyling(
    justification = RightRagged,
    marginLeft = 0,
    marginRight = 0,
    formatting = RichStringFormatting(font = Font(eb_garamond_bold_face, 24)),
    indentationScheme = noIndent
  ),
  spaceAbove = 8,
  spaceBelow = 42,
  inlined = false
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
