package druckeryn

import druckeryn.SemanticChannels.{Paginated, TextualContent}
import druckeryn.SemanticChannels.Hyperlinks
import druckeryn.SemanticChannels.ImageContent
import druckeryn.BoxAndGlue.ContainerVBox
import java.awt.font.GlyphVector
import druckeryn.BoxAndGlue.Glue

object Codex:
  val INTERWORD_GLUE = Glue[Any](3.33333, 1.66666, 1.11111)

  type CodexContents = GlyphVector

  sealed case class CodexStructure[A](pages: List[Page[CodexContents | A]])
      extends Paginated
      with TextualContent:
    override def getSourcePlainText: String = ""

  type Page[T] = ContainerVBox[T]
