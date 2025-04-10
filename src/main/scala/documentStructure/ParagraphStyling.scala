package druckeryn.paragraphStyling

enum TextAlignment:
  case LeftRagged
  case RightRagged
  case CentreAligned
  case Justified

case class ParagraphStyling(
    justification: TextAlignment = TextAlignment.Justified
)

def ParagraphDefaultStyling = ParagraphStyling()
