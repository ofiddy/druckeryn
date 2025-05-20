package druckeryn.typesettingConstructs

import druckeryn.documentStructure.RichText.RichStringFormatting
import druckeryn.font.presetFonts.EB_Garamond_Font.eb_garamond_regular
import druckeryn.typesettingConstructs.BoxAndGlue.Paragraph
import scala.collection.immutable.Queue
import druckeryn.typesettingConstructs.BoxAndGlue.VBoxElem
import druckeryn.typesettingConstructs.BoxAndGlue.Glue
import druckeryn.typesettingConstructs.BoxAndGlue.HBoxElem
import druckeryn.typesettingConstructs.CommonIndents.firstLineLeftIndent
import druckeryn.font.presetFonts.EB_Garamond_Font.eb_garamond_regular_face
import druckeryn.font.Fonts.Font
import java.awt.Color
import druckeryn.typesettingConstructs.Codex.ContentGraphicsFunc
import druckeryn.typesettingConstructs.Codex.identityGraphicsFunc
import druckeryn.typesettingConstructs.Codex.ContentGraphicsWrapper

enum TextAlignment:
  case LeftRagged
  case RightRagged
  case CentreAligned
  case Justified

type IndentationFunc = [A] => (Int, List[HBoxElem[A]]) => List[HBoxElem[A]]

type PaddingNESW = (Float, Float, Float, Float)
type WeightsNESW = (Float, Float, Float, Float)

case class ParagraphStyling(
    justification: TextAlignment = TextAlignment.Justified,
    interParagraphSkip: Float = 0,
    marginLeft: Float = 0,
    marginRight: Float = 0,
    formatting: RichStringFormatting = RichStringFormatting(
      font = Font(eb_garamond_regular_face, 11)
    ),
    indentationScheme: IndentationFunc = firstLineLeftIndent(12),
    preventWidows: Boolean = true,
    preventOrphans: Boolean = true,
    clockwiseRotationInRadians: Float = 0,
    contentGraphicsFunc: ContentGraphicsWrapper = ContentGraphicsWrapper(
      identityGraphicsFunc
    )
):
  infix def fontChange(f: Font => Font) = copy(formatting = formatting -> f)

  infix def withMarginLeft(f: Float) = copy(marginLeft = f)
  infix def changeMarginLeftBy(f: Float) = copy(marginLeft = marginLeft + f)
  infix def withMarginRight(f: Float) = copy(marginRight = f)
  infix def changeMarginRightBy(f: Float) = copy(marginRight = marginRight + f)

  infix def withIndent(i: IndentationFunc) = copy(indentationScheme = i)

  infix def withSkip(skip: Float) = copy(interParagraphSkip = skip)

  infix def withFormatting(f: RichStringFormatting => RichStringFormatting) =
    copy(formatting = f(formatting))

  infix def appendGraphicsOperation(
      g: ContentGraphicsFunc => ContentGraphicsFunc
  ) =
    copy(contentGraphicsFunc = ContentGraphicsWrapper(g(contentGraphicsFunc.f)))

object CommonIndents:
  val noIndent: IndentationFunc = [A] => (n, e) => e

  def firstLineLeftIndent(
      indentDistance: Float
  ): [A] => (n: Int, existingLine: List[HBoxElem[A]]) => List[HBoxElem[A]] =
    [A] => (n, e) => if n == 0 then Glue(indentDistance, 0, 0) +: e else e

  def allIndent(indentDistance: Float): IndentationFunc = [A] =>
    (_, e) => Glue(indentDistance, 0, 0) +: e

def ParagraphDefaultStyling = ParagraphStyling()
