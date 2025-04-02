package druckeryn

import druckeryn.Font.Font
import druckeryn.Font.eb_garamond_regular

object RichText:
  case class FormattedString(text: String, formatting: RichStringFormatting)

  case class RichStringFormatting(
      typeface: Font = eb_garamond_regular,
      baselineHeightOverride: Option[Float] = None
  )
