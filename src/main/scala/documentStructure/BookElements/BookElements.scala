package druckeryn.BookElements

import druckeryn.paragraphStyling.ParagraphStyling

sealed trait BookElements
case class SectionTitle(level: Int)(val styling: SectionStyling)(
    val text: String,
    val calculatedSectionPath: List[Int]
) extends BookElements

case class ParagraphStyleSetter(style: ParagraphStyling) extends BookElements

case class ListBulletpoint(styling: BulletListStyling, depths: List[Int])
    extends BookElements

sealed trait TextModiferElements extends BookElements

def isStyleSetter(x: Any) = x match
  case y: ParagraphStyleSetter => Some(y)
  case _                       => None
