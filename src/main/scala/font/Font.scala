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
  class Typeface(
      val filepath: String,
      val gluePartialMap: PartialFunction[Char, (Float, Float, Float)],
      val size12interwordGlue: (Float, Float, Float),
      val size12InterlineDistance: Float
  ):
    val getAwtFont: java.awt.Font =
      awtFont.createFont(awtFont.TRUETYPE_FONT, new File(filepath))

    val getBaseTypeface: BaseFont = BaseFont.createFont(
      filepath,
      BaseFont.IDENTITY_H,
      BaseFont.EMBEDDED
    )

  case class Font(face: Typeface, pointSize: Float):
    def glueMap[A](c: Char): Glue[A] =
      Glue[A].apply.tupled(
        face.gluePartialMap.applyOrElse(c, _ => interwordGlue)
      )
    def getAwtFont = face.getAwtFont

    private var hyphenHBox: Option[PrimitiveHBox[String]] = None

    def getHyphenHBox: PrimitiveHBox[String] =
      if hyphenHBox.isEmpty then
        val awtFont = getAwtFont
        val sizedTransform = new AffineTransform()
        sizedTransform.setToScale(pointSize, pointSize)
        val ctx = new FontRenderContext(sizedTransform, true, true)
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

    def interwordGlue =
      val (x, y, z) =
        face.size12interwordGlue // TODO: Calculate this based off of em size, 1/3, 1/6, 1/9
      (x * pointSize / 12, y * pointSize / 12, z * pointSize / 2)

    def interlineDistance = face.size12InterlineDistance * pointSize / 12

  val eb_garamond_gluemap: PartialFunction[Char, (Float, Float, Float)] =
    case '.' => (5f, 3f, 0.5f)
  val eb_garamond_interlineDistance = 13
  val eb_garamond_regular_face =
    Typeface(
      "src\\fonts\\EBGaramond-Regular.ttf",
      eb_garamond_gluemap,
      (4f, 2f, 1.33333f),
      eb_garamond_interlineDistance
    )
  val eb_garamond_regular = Font(eb_garamond_regular_face, 12)
}
