package druckeryn.BookElements

import druckeryn.presetFonts.EB_Garamond_Font.eb_garamond_bold_face
import druckeryn.Fonts.Font
import druckeryn.BookElements.TextAlignment._
import druckeryn.presetFonts.EB_Garamond_Font.eb_garamond_regular
import druckeryn.presetFonts.EB_Garamond_Font.eb_garamond_regular_face

final case class SectionStyling(
    font: Font = Font(eb_garamond_bold_face, 18),
    alignment: TextAlignment = LeftRagged, // Unimplemented
    marginIndentPoints: Float = 0, // Unimplemented
    spaceAbove: Float = 8,
    spaceBelow: Float = 18,
    inlined: Boolean = false // Unimplemented
)

val ChapterDefaultStyle = SectionStyling(
  font = Font(eb_garamond_bold_face, 24),
  alignment = LeftRagged,
  marginIndentPoints = 0,
  spaceAbove = 8,
  spaceBelow = 42,
  inlined = false
)

val SectionDefaultStyle = SectionStyling(
  font = Font(eb_garamond_bold_face, 14),
  alignment = LeftRagged,
  marginIndentPoints = 0,
  spaceAbove = 8,
  spaceBelow = 10,
  inlined = false
)

val SubSectionDefaultStyle = SectionStyling(
  font = Font(eb_garamond_regular_face, 14),
  alignment = LeftRagged,
  marginIndentPoints = 0,
  spaceAbove = 8,
  spaceBelow = 6,
  inlined = false
)

val SubSubSectionDefaultStyle = SectionStyling(
  font = Font(eb_garamond_regular_face, 12),
  alignment = LeftRagged,
  marginIndentPoints = 0,
  spaceAbove = 8,
  spaceBelow = 6,
  inlined = false
)
