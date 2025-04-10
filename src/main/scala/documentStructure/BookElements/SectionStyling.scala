package druckeryn.BookElements

import druckeryn.presetFonts.EB_Garamond_Font.eb_garamond_bold_face
import druckeryn.Fonts.Font
import druckeryn.presetFonts.EB_Garamond_Font.eb_garamond_regular
import druckeryn.presetFonts.EB_Garamond_Font.eb_garamond_regular_face
import druckeryn.paragraphStyling.TextAlignment
import druckeryn.paragraphStyling.TextAlignment._

final case class SectionStyling(
    font: Font = Font(eb_garamond_bold_face, 18),
    alignment: TextAlignment = RightRagged, // Unimplemented
    marginIndentPoints: Float = 0, // Unimplemented
    spaceAbove: Float = 8,
    spaceBelow: Float = 18,
    inlined: Boolean = false // Unimplemented
)

val ChapterDefaultStyle = SectionStyling(
  font = Font(eb_garamond_bold_face, 24),
  alignment = RightRagged,
  marginIndentPoints = 0,
  spaceAbove = 8,
  spaceBelow = 42,
  inlined = false
)

val SectionDefaultStyle = SectionStyling(
  font = Font(eb_garamond_bold_face, 14),
  alignment = RightRagged,
  marginIndentPoints = 0,
  spaceAbove = 8,
  spaceBelow = 10,
  inlined = false
)

val SubSectionDefaultStyle = SectionStyling(
  font = Font(eb_garamond_regular_face, 14),
  alignment = RightRagged,
  marginIndentPoints = 0,
  spaceAbove = 8,
  spaceBelow = 6,
  inlined = false
)

val SubSubSectionDefaultStyle = SectionStyling(
  font = Font(eb_garamond_regular_face, 12),
  alignment = RightRagged,
  marginIndentPoints = 0,
  spaceAbove = 8,
  spaceBelow = 6,
  inlined = false
)
