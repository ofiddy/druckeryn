package druckeryn.presetFonts

import druckeryn.Typeface
import druckeryn.Fonts.Font
import druckeryn.presetFonts.EB_Garamond_Font.eb_garamond_gluemap
import druckeryn.presetFonts.EB_Garamond_Font.eb_garamond_interwordGlue
import druckeryn.presetFonts.EB_Garamond_Font.eb_garamond_interlineDistance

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
