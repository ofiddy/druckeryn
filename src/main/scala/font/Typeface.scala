package druckeryn

import com.lowagie.text.pdf.BaseFont
import java.awt.Font as awtFont
import java.io.File

case class Typeface(
    filepath: String,
    gluePartialMap: PartialFunction[Char, (Float, Float, Float)],
    size12interwordGlue: (Float, Float, Float),
    size12InterlineDistance: Float,
    toggleBoldedFace: Option[Typeface] = None,
    toggleItalicFace: Option[Typeface] = None
):
  val getAwtFont: java.awt.Font =
    awtFont.createFont(awtFont.TRUETYPE_FONT, new File(filepath))

  val getBaseTypeface: BaseFont = BaseFont.createFont(
    filepath,
    BaseFont.IDENTITY_H,
    BaseFont.EMBEDDED
  )

  def getToggleBolded = toggleBoldedFace.getOrElse(this)
  def getToggleItalic = toggleItalicFace.getOrElse(this)
