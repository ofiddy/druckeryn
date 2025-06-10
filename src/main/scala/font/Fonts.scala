package druckeryn.font

import java.awt.Font as awtFont
import java.io.File
import druckeryn.typesettingConstructs.BoxAndGlue.PrimitiveHBox
import java.awt.font.FontRenderContext
import java.awt.geom.AffineTransform
import druckeryn.typesettingConstructs.BoxAndGlue.HBox
import scala.compiletime.uninitialized
import com.lowagie.text.pdf.BaseFont
import druckeryn.typesettingConstructs.BoxAndGlue.Glue
import druckeryn.documentStructure.RichText.FormattedString
import druckeryn.documentStructure.RichText.RichStringFormatting
import druckeryn.font.Fonts.FontWeightCommands._
import druckeryn.typesettingConstructs.BoxAndGlue.HBoxElem
import druckeryn.typesettingConstructs.BoxAndGlue.Penalty
import druckeryn.font.presetFonts.Computer_Modern_Typewriter.cmu_typewriter_regular
import druckeryn.font.presetFonts.Computer_Modern_Typewriter.cmu_typewriter_regular_face
import com.lowagie.text.pdf.PdfColor
import java.awt.Color
import java.awt.geom.Rectangle2D
import druckeryn.util.SettableOnce
import scala.reflect.Typeable

object Fonts:
  enum FontWeightCommands:
    case Italic
    case Bold
    case Unstyled
    case UnstyledMono

  trait FontTransformable[A]:
    extension (a: A)
      infix def fontTransform(f: Font => Font): A
      infix def withColour(c: Color): A = fontTransform(_.copy(colour = c))
      infix def withSize(i: Float): A = fontTransform(_.copy(pointSize = i))
      infix def changeSizeBy(i: Float): A =
        fontTransform(f => f.copy(pointSize = f.pointSize + i))
      infix def withFace(f: Typeface): A = fontTransform(_.copy(face = f))
      infix def printed(c: FontWeightCommands): A = c match
        case Italic => fontTransform(f => f.copy(face = f.face.getToggleItalic))
        case Bold   => fontTransform(f => f.copy(face = f.face.getToggleBolded))
        case Unstyled => fontTransform(f => f.copy(face = f.face.getUnstyled))
        case UnstyledMono => matchingMono
      def matchingMono: A = fontTransform(
        _.copy(face = cmu_typewriter_regular_face)
      )

  given FontTransformable[Font] with
    extension (font: Font) def fontTransform(f: Font => Font): Font = f(font)

  case class Font(
      face: Typeface,
      pointSize: Float,
      colour: Color = Color(0, 0, 0)
  ):
    def glueMap[A](
        c: Char
    ): List[HBoxElem[A]] =
      List(
        Glue.apply.tupled(
          face.gluePartialMap.applyOrElse(c, _ => justifiedInterwordGlue)
        )
      )

    def getAwtFont = face.getAwtFont
    val hyphenHBox = SettableOnce[Rectangle2D](None)

    def getHyphenHBox[A >: FormattedString: Typeable]: PrimitiveHBox[A] =
      if !hyphenHBox.get.isDefined then
        val awtFont = getAwtFont
        val sizedTransform = new AffineTransform()
        sizedTransform.setToScale(pointSize, pointSize)
        val ctx = new FontRenderContext(sizedTransform, true, true)
        val glyphs =
          awtFont.layoutGlyphVector(ctx, Array('-'), 0, 1, 0)
        val bounds = glyphs.getVisualBounds()
        hyphenHBox.set(bounds)
      val bounds = hyphenHBox.get.get
      PrimitiveHBox[A](
        bounds.getHeight().toFloat,
        bounds.getWidth().toFloat,
        0,
        FormattedString("-", RichStringFormatting(font = this))
      )

    def justifiedInterwordGlue =
      val (x, y, z) = face.size12interwordGlue
      (x * pointSize / 12, y * pointSize / 12, z * pointSize / 2)

    def interlineDistance = face.size12InterlineDistance * pointSize / 12

    // infix def printed(c: FontWeightCommands) = c match
    //   case Italic       => copy(face = face.getToggleItalic)
    //   case Bold         => copy(face = face.getToggleBolded)
    //   case Unstyled     => copy(face = face.getUnstyled)
    //   case UnstyledMono => matchingMono

    // infix def withSize(i: Float) = copy(pointSize = i)
    // infix def changeSizeBy(i: Float) = copy(pointSize = pointSize + i)
    // infix def withColour(c: Color) = copy(colour = c)
    // infix def withFace(f: Typeface) = copy(face = f)
