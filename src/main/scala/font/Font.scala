package druckeryn

import java.awt.Font as awtFont
import java.io.File
import druckeryn.BoxAndGlue.PrimitiveHBox
import java.awt.font.FontRenderContext
import java.awt.geom.AffineTransform
import druckeryn.BoxAndGlue.HBox
import scala.compiletime.uninitialized
import com.lowagie.text.pdf.BaseFont

object Font {
  class Font(val filepath: String):
    val getAwtFont: java.awt.Font =
      awtFont.createFont(awtFont.TRUETYPE_FONT, new File(filepath))

    val getBaseTypeface: BaseFont = BaseFont.createFont(
      filepath,
      BaseFont.IDENTITY_H,
      BaseFont.EMBEDDED
    )

    private var hyphenHBox: Option[PrimitiveHBox[String]] = None

    def getHyphenHBox: PrimitiveHBox[String] =
      if hyphenHBox.isEmpty then
        val awtFont = getAwtFont
        val ctx = new FontRenderContext(new AffineTransform(), true, true)
        val glyphs =
          awtFont.layoutGlyphVector(ctx, Array('-'), 0, 1, 0)
        val bounds = glyphs.getVisualBounds()
        hyphenHBox = Some(
          PrimitiveHBox[String](
            bounds.getHeight().toFloat,
            bounds.getWidth().toFloat,
            0,
            "-"
          )
        )
      hyphenHBox.get

  val eb_garamond_regular = Font("src\\fonts\\EBGaramond-Regular.ttf")
}
