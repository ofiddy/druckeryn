package druckeryn.font.presetFonts

import druckeryn.font.Typeface
import druckeryn.font.Fonts.Font

object EB_Garamond_Font:
  val eb_garamond_gluemap: PartialFunction[Char, (Float, Float, Float)] =
    case '.' => (5f, 3f, 0.5f)

  val eb_garamond_interlineDistance = 13
  val eb_garamond_interwordGlue =
    (3f, 2f, 1.33333f) // All heuristically determined

  val fp = "src\\fonts\\EB Garamond\\"

  val eb_garamond_regular_face: Typeface =
    Typeface(
      fp + "EBGaramond-Regular.ttf",
      eb_garamond_gluemap,
      eb_garamond_interwordGlue,
      eb_garamond_interlineDistance
    )

  val eb_garamond_bold_face: Typeface = Typeface(
    fp + "EBGaramond-Bold.ttf",
    eb_garamond_gluemap,
    eb_garamond_interwordGlue,
    eb_garamond_interlineDistance
  ) styleOf eb_garamond_regular_face

  val eb_garamond_italic_face: Typeface = Typeface(
    fp + "EBGaramond-Italic.ttf",
    eb_garamond_gluemap,
    eb_garamond_interwordGlue,
    eb_garamond_interlineDistance
  ) styleOf eb_garamond_regular_face

  val eb_garamond_boldItalic_face: Typeface = Typeface(
    fp + "EBGaramond-BoldItalic.ttf",
    eb_garamond_gluemap,
    eb_garamond_interwordGlue,
    eb_garamond_interlineDistance
  ) styleOf eb_garamond_regular_face

  val eb_garamond_maths_face: Typeface = Typeface(
    fp + "Garamond-Math.otf",
    eb_garamond_gluemap,
    eb_garamond_interwordGlue,
    eb_garamond_interlineDistance
  ) mathsOf eb_garamond_regular_face

  eb_garamond_italic_face italicOf eb_garamond_regular_face
  eb_garamond_bold_face boldOf eb_garamond_regular_face
  eb_garamond_boldItalic_face italicOf eb_garamond_bold_face
  eb_garamond_boldItalic_face boldOf eb_garamond_italic_face

  val eb_garamond_regular = Font(eb_garamond_regular_face, 12)
