package druckeryn.font.presetFonts

import druckeryn.font.Typeface
import druckeryn.font.Fonts.Font
import druckeryn.font.presetFonts.EB_Garamond_Font.eb_garamond_gluemap

object IBM_Plex_Sans:
  val gluemap = eb_garamond_gluemap
  val interlineDistance = 13
  val interwordGlue = (4f, 2f, 1.33333f)

  val fp = "fonts/IBMPlexSans/"

  val ibm_plex_sans_generator: String => Typeface = (str) =>
    Typeface(
      fp + str,
      gluemap,
      interwordGlue,
      interlineDistance
    )

  val ibm_plex_sans_regular_face = ibm_plex_sans_generator(
    "IBMPlexSans-Regular.ttf"
  )
  val ibm_plex_sans_bold_face = ibm_plex_sans_generator(
    "IBMPlexSans-Bold.ttf"
  ) styleOf ibm_plex_sans_regular_face
  val ibm_plex_sans_italic_face = ibm_plex_sans_generator(
    "IBMPlexSans-Italic.ttf"
  ) styleOf ibm_plex_sans_regular_face
  val ibm_plex_sans_boldItalic_face = ibm_plex_sans_generator(
    "IBMPlexSans-BoldItalic.ttf"
  ) styleOf ibm_plex_sans_regular_face

  ibm_plex_sans_italic_face italicOf ibm_plex_sans_regular_face
  ibm_plex_sans_boldItalic_face italicOf ibm_plex_sans_bold_face
  ibm_plex_sans_bold_face boldOf ibm_plex_sans_regular_face
  ibm_plex_sans_boldItalic_face boldOf ibm_plex_sans_italic_face

  val ibm_plex_sans_regular = Font(ibm_plex_sans_regular_face, 12)
