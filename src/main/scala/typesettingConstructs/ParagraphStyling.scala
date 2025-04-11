package druckeryn.paragraphStyling

import druckeryn.RichText.RichStringFormatting
import druckeryn.presetFonts.EB_Garamond_Font.eb_garamond_regular
import druckeryn.BoxAndGlue.Paragraph
import scala.collection.immutable.Queue
import druckeryn.BoxAndGlue.VBoxElem
import druckeryn.BoxAndGlue.Glue
import druckeryn.BoxAndGlue.HBoxElem

enum TextAlignment:
  case LeftRagged
  case RightRagged
  case CentreAligned
  case Justified

case class ParagraphStyling(
    justification: TextAlignment = TextAlignment.Justified,
    interParagraphSkip: Float = 0,
    marginLeft: Float = 0, // TODO
    marginRight: Float = 0, // TODO
    formatting: RichStringFormatting = RichStringFormatting(
      font = eb_garamond_regular
    ),
    indentationScheme: [A] => (Int, List[HBoxElem[A]]) => List[HBoxElem[A]] =
      firstLineLeftIndent(12)
)

def noIndent[A](x: Int) = List()

def firstLineLeftIndent(
    indentDistance: Float
): [A] => (n: Int, existingLine: List[HBoxElem[A]]) => List[HBoxElem[A]] =
  [A] => (n, e) => if n == 0 then Glue(indentDistance, 0, 0) +: e else e

def ParagraphDefaultStyling = ParagraphStyling()
