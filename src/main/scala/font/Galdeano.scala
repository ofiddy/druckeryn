package druckeryn.font.presetFonts

import druckeryn.font.Typeface
import druckeryn.font.Fonts.Font
import druckeryn.font.presetFonts.EB_Garamond_Font.eb_garamond_gluemap
import druckeryn.font.presetFonts.EB_Garamond_Font.eb_garamond_interwordGlue
import druckeryn.font.presetFonts.EB_Garamond_Font.eb_garamond_interlineDistance

object Galdeano:
  val gluemap = eb_garamond_gluemap
  val interlineDistance = 13
  val interwordGlue = eb_garamond_interwordGlue

  val fp = "src\\fonts\\Galdeano\\"

  val galdeano_regular_face = Typeface(
    fp + "Galdeano-Regular.ttf",
    gluemap,
    interwordGlue,
    interlineDistance
  )

  val galdeano_regular = Font(galdeano_regular_face, 12)
