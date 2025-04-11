package druckeryn.paragraphStyling

import druckeryn.RichText.RichStringFormatting
import druckeryn.presetFonts.EB_Garamond_Font.eb_garamond_regular
import druckeryn.BoxAndGlue.Paragraph
import scala.collection.immutable.Queue
import druckeryn.BoxAndGlue.VBoxElem
import druckeryn.BoxAndGlue.Glue
import druckeryn.BoxAndGlue.HBoxElem
import druckeryn.paragraphStyling.CommonIndents.firstLineLeftIndent

enum TextAlignment:
  case LeftRagged
  case RightRagged
  case CentreAligned
  case Justified

type IndentationFunc = [A] => (Int, List[HBoxElem[A]]) => List[HBoxElem[A]]

case class ParagraphStyling(
    justification: TextAlignment = TextAlignment.Justified,
    interParagraphSkip: Float = 0,
    marginLeft: Float = 0,
    marginRight: Float = 0,
    formatting: RichStringFormatting = RichStringFormatting(
      font = eb_garamond_regular
    ),
    indentationScheme: IndentationFunc = firstLineLeftIndent(12)
)

object CommonIndents:
  val noIndent: IndentationFunc = [A] => (n, e) => e

  def firstLineLeftIndent(
      indentDistance: Float
  ): [A] => (n: Int, existingLine: List[HBoxElem[A]]) => List[HBoxElem[A]] =
    [A] => (n, e) => if n == 0 then Glue(indentDistance, 0, 0) +: e else e

def ParagraphDefaultStyling = ParagraphStyling()
