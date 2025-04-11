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
import druckeryn.RichText.FormattedString
import druckeryn.RichText.RichStringFormatting
import druckeryn.Fonts.FontWeightCommands._
import druckeryn.BoxAndGlue.HBoxElem
import druckeryn.BoxAndGlue.Penalty
import druckeryn.presetFonts.Computer_Modern_Typewriter.cmu_typewriter_regular
import druckeryn.presetFonts.Computer_Modern_Typewriter.cmu_typewriter_regular_face

object Fonts:
  enum FontWeightCommands:
    case Italic
    case Bold
    case Unstyled
    case UnstyledMono

  case class Font(face: Typeface, pointSize: Float):
    // TODO Intelligent justification with glue
    def glueMap[A](
        c: Char
    ): List[HBoxElem[A]] =
      List(
        Glue[A].apply.tupled(
          face.gluePartialMap.applyOrElse(c, _ => justifiedInterwordGlue)
        )
      )

    def getAwtFont = face.getAwtFont

    // TODO restore optimisation
    def getHyphenHBox[A >: FormattedString]: PrimitiveHBox[A] =
      val awtFont = getAwtFont
      val sizedTransform = new AffineTransform()
      sizedTransform.setToScale(pointSize, pointSize)
      val ctx = new FontRenderContext(sizedTransform, true, true)
      val glyphs =
        awtFont.layoutGlyphVector(ctx, Array('-'), 0, 1, 0)
      val bounds = glyphs.getVisualBounds()
      PrimitiveHBox[A](
        bounds.getHeight().toFloat,
        bounds.getWidth().toFloat,
        0,
        FormattedString("—", RichStringFormatting(font = this))
      )

    def justifiedInterwordGlue =
      val (x, y, z) = face.size12interwordGlue
      (x * pointSize / 12, y * pointSize / 12, z * pointSize / 2)

    def matchingMono = Font(cmu_typewriter_regular_face, pointSize)

    def interlineDistance = face.size12InterlineDistance * pointSize / 12

    infix def printed(c: FontWeightCommands) = c match
      case Italic       => Font(face.getToggleItalic, pointSize)
      case Bold         => Font(face.getToggleBolded, pointSize)
      case Unstyled     => Font(face.getUnstyled, pointSize)
      case UnstyledMono => matchingMono

    infix def withSize(i: Int) = Font(face, i)
    infix def changeSizeBy(i: Int) = Font(face, pointSize + i)
