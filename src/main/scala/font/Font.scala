package druckeryn

import java.awt.Font as awtFont
import java.io.File

object Font {
  case class Font(filepath: String):
    val getAwtFont: java.awt.Font =
      awtFont.createFont(awtFont.TRUETYPE_FONT, new File(filepath))

  val eb_garamond_regular = Font("src\\fonts\\EBGaramond-Regular.ttf")
}
