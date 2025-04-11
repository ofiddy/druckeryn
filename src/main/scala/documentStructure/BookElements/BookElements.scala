package druckeryn.BookElements

import druckeryn.paragraphStyling.ParagraphStyling

sealed trait BookElements
// case class Section(level: Int)(val style: SectionStyling)(val text: String)
//     extends BookElements

case class ParagraphStyleSetter(style: ParagraphStyling) extends BookElements

sealed trait TextModiferElements extends BookElements

// case class Bolded(txt: TextModiferElements*) extends TextModiferElements
// case class Emphasised(txt: String) extends BookElements

def isStyleSetter(x: Any) = x match
  case y: ParagraphStyleSetter => Some(y)
  case _                       => None
