package druckeryn.BookElements

import druckeryn.paragraphStyling.ParagraphStyling
import druckeryn.citation.Citation
import druckeryn.RichText.FormattedString

sealed trait BookElements
case class SectionTitle(level: Int)(val styling: SectionStyling)(
    val text: String,
    val calculatedSectionPath: List[Int]
) extends BookElements

case class ParagraphStyleSetter(style: ParagraphStyling) extends BookElements

// The formatted strings composing the emphasis text are assumed to be of the surrounding style
case class Emphasis(text: List[FormattedString]) extends BookElements

case class ListBulletpoint(styling: BulletListStyling, depths: List[Int])
    extends BookElements

def isStyleSetter(x: Any) = x match
  case y: ParagraphStyleSetter => Some(y)
  case _                       => None
