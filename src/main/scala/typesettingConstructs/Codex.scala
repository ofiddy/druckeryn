package druckeryn

import druckeryn.SemanticChannels.{Paginated, TextualContent}
import druckeryn.SemanticChannels.Hyperlinks
import druckeryn.SemanticChannels.ImageContent

sealed case class CodexStructure(pages: List[Page])
    extends Paginated
    with TextualContent
    with Hyperlinks
    with ImageContent:
  override def getSourcePlainText: String = ""

sealed case class Page() extends TextualContent:
  override def getSourcePlainText: String = ""
