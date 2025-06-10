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
import druckeryn.documentStructure.RichText.FormattingTransformable

enum TextAlignment:
  case LeftRagged
  case RightRagged
  case CentreAligned
  case Justified

case class IndentationFunc(f: Int => Float):
  def apply(i: Int) = f(i)
  override def equals(that: Any): Boolean = that match
    case IndentationFunc(f) => true
    case _                  => false

type PaddingNESW = (Float, Float, Float, Float)
type WeightsNESW = (Float, Float, Float, Float)

trait ParagraphStylingTransformable[A] extends FormattingTransformable[A]:
  extension (a: A)
    infix def changeStyling(f: ParagraphStyling => ParagraphStyling): A
    override infix def changeFormatting(
        f: RichStringFormatting => RichStringFormatting
    ): A = changeStyling(p => p.copy(formatting = f(p.formatting)))

    infix def fontChange(f: Font => Font) = a fontTransform f
    infix def withIndent(i: IndentationFunc): A = changeStyling(
      _.copy(indentationScheme = i)
    )
    infix def withMarginLeft(f: Float): A = changeStyling(
      _.copy(marginLeft = f)
    )
    infix def changeMarginLeftBy(f: Float): A =
      changeStyling(p => p.copy(marginLeft = p.marginLeft + f))
    infix def withMarginRight(f: Float): A = changeStyling(
      _.copy(marginRight = f)
    )
    infix def changeMarginRightBy(f: Float): A =
      changeStyling(p => p.copy(marginRight = p.marginRight + f))

    infix def withFormatting = a.changeFormatting
    infix def withSkip(skip: Float): A = changeStyling(
      _.copy(interParagraphSkip = skip)
    )
    infix def appendGraphicsOperation(
        g: ContentGraphicsFunc => ContentGraphicsFunc
    ): A =
      changeStyling(p =>
        p.copy(contentGraphicsFunc =
          ContentGraphicsWrapper(g(p.contentGraphicsFunc.f))
        )
      )

given paragraphOps: ParagraphStylingTransformable[ParagraphStyling] with
  extension (a: ParagraphStyling)
    def changeStyling(
        f: ParagraphStyling => ParagraphStyling
    ): ParagraphStyling = f(a)

case class ParagraphStyling(
    justification: TextAlignment = TextAlignment.Justified,
    interParagraphSkip: Float = 12,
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
)

object CommonIndents:
  val noIndent: IndentationFunc = IndentationFunc(_ => 0)

  def firstLineLeftIndent(indentDistance: Float) =
    IndentationFunc((n: Int) => if n == 0 then indentDistance else 0)

  def allIndent(indentDistance: Float): IndentationFunc =
    IndentationFunc(_ => indentDistance)

def ParagraphDefaultStyling = ParagraphStyling()
