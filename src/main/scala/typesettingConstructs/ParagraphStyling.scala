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
    interParagraphSkip: Float = 8, // TODO
    marginLeft: Float = 0, // TODO
    marginRight: Float = 0, // TODO
    formatting: RichStringFormatting = RichStringFormatting(
      font = eb_garamond_regular
    ), // TODO
    indentationScheme: [A] => ( // TODO
        Queue[VBoxElem[A]],
        List[HBoxElem[A]]
    ) => List[Glue[A]] = [A] => (q, l) => noIndent[A](q, l)
)

def noIndent[A](
    overall: Any,
    current: Any
): List[Glue[A]] = List()

def ParagraphDefaultStyling = ParagraphStyling()
