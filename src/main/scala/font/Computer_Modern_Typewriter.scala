package druckeryn.font.presetFonts

import druckeryn.font.Typeface
import druckeryn.font.Fonts.Font
import druckeryn.font.presetFonts.EB_Garamond_Font.eb_garamond_gluemap

object Computer_Modern_Typewriter:
  val gluemap = eb_garamond_gluemap
  val interlineDistance = 13
  val interwordGlue = (4f, 0.7f, 1.33333f)

  val fp = "fonts/ComputerModernTypewriter/"

  val cmu_generator: String => Typeface = (str) =>
    Typeface(
      fp + str,
      gluemap,
      interwordGlue,
      interlineDistance
    )

  val cmu_typewriter_regular_face = cmu_generator(
    "cmuntt.ttf"
  )
  val cmu_typewriter_bold_face = cmu_generator(
    "cmuntb.ttf"
  ) styleOf cmu_typewriter_regular_face
  val cmu_typewriter_italic_face = cmu_generator(
    "cmunit.ttf"
  ) styleOf cmu_typewriter_regular_face
  val cmu_typewriter_boldItalic_face = cmu_generator(
    "cmuntx.ttf"
  ) styleOf cmu_typewriter_regular_face

  cmu_typewriter_italic_face italicOf cmu_typewriter_regular_face
  cmu_typewriter_boldItalic_face italicOf cmu_typewriter_bold_face
  cmu_typewriter_bold_face boldOf cmu_typewriter_regular_face
  cmu_typewriter_boldItalic_face boldOf cmu_typewriter_italic_face

  val cmu_typewriter_regular = Font(cmu_typewriter_regular_face, 12)
