package druckeryn.html

import druckeryn.typesettingConstructs.ParagraphStyling
import druckeryn.typesettingConstructs.ParagraphDefaultStyling

final case class HtmlStyling(
    currentStyling: ParagraphStyling = ParagraphDefaultStyling
)
