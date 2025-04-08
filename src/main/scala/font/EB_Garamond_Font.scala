package druckeryn.presetFonts

import druckeryn.Typeface
import druckeryn.Fonts.Font

object EB_Garamond_Font:
  val eb_garamond_gluemap: PartialFunction[Char, (Float, Float, Float)] =
    case '.' => (5f, 3f, 0.5f)

  val eb_garamond_interlineDistance = 13
  val eb_garamond_regular_face =
    Typeface(
      "src\\fonts\\EBGaramond-Regular.ttf",
      eb_garamond_gluemap,
      (4f, 2f, 1.33333f),
      eb_garamond_interlineDistance
    )

  val eb_garamond_regular = Font(eb_garamond_regular_face, 12)
