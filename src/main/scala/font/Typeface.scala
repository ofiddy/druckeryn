package druckeryn.font

import com.lowagie.text.pdf.BaseFont
import java.awt.Font as awtFont
import java.io.File
import druckeryn.util.SettableOnce

case class Typeface(
    filepath: String,
    gluePartialMap: PartialFunction[Char, (Float, Float, Float)],
    size12interwordGlue: (Float, Float, Float),
    size12InterlineDistance: Float
):
  val getAwtFont: java.awt.Font =
    awtFont.createFont(awtFont.TRUETYPE_FONT, new File(filepath))

  val getBaseTypeface: BaseFont = BaseFont.createFont(
    filepath,
    BaseFont.IDENTITY_H,
    BaseFont.EMBEDDED
  )

  private val toggleBoldedFace: SettableOnce[Typeface] = SettableOnce()
  private val toggleItalicFace: SettableOnce[Typeface] = SettableOnce()
  private val unstyledFace: SettableOnce[Typeface] = SettableOnce()
  private val unstyledMathsFace: SettableOnce[Typeface] = SettableOnce()

  infix def styleOf(t: Typeface) =
    unstyledFace.set(t)
    this

  def getToggleBolded = toggleBoldedFace.getOrElse(this)
  def getToggleItalic = toggleItalicFace.getOrElse(this)
  def getUnstyled = unstyledFace.getOrElse(this)
  def getUnstyledMaths = unstyledMathsFace.getOrElse(this)

  infix def italicOf(t2: Typeface) =
    this.toggleItalicFace.set(t2)
    t2.toggleItalicFace.set(this)

  infix def boldOf(t2: Typeface) =
    this.toggleBoldedFace.set(t2)
    t2.toggleBoldedFace.set(this)

  infix def mathsOf(t2: Typeface) =
    t2.unstyledMathsFace.set(this)
    this
