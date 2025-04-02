package druckeryn

import java.awt.Font as awtFont
import java.io.File
import druckeryn.BoxAndGlue.PrimitiveHBox
import java.awt.font.FontRenderContext
import java.awt.geom.AffineTransform
import druckeryn.BoxAndGlue.HBox
import scala.compiletime.uninitialized
import com.lowagie.text.pdf.BaseFont
import druckeryn.BoxAndGlue.Glue

object Font {
  class Font(
      val filepath: String,
      val gluePartialMap: PartialFunction[Char, (Float, Float, Float)],
      val interwordGlue: (Float, Float, Float),
      val defaultInterlineDistance: Float
  ):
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

    def glueMap[A](c: Char): Glue[A] =
      Glue[A].apply.tupled(gluePartialMap.applyOrElse(c, _ => interwordGlue))

  val eb_garamond_gluemap: PartialFunction[Char, (Float, Float, Float)] =
    case '.' => (5f, 3.5f, 0.5f)
  val eb_garamond_interlineDistance = 14
  val eb_garamond_regular =
    Font(
      "src\\fonts\\EBGaramond-Regular.ttf",
      eb_garamond_gluemap,
      (4f, 2f, 1.33333f),
      13
    )
}
