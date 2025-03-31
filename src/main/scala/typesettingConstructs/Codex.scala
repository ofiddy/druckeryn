package druckeryn

import druckeryn.SemanticChannels.{Paginated, TextualContent}
import druckeryn.SemanticChannels.Hyperlinks
import druckeryn.SemanticChannels.ImageContent
import druckeryn.BoxAndGlue.ContainerVBox
import java.awt.font.GlyphVector
import druckeryn.BoxAndGlue.Glue
import druckeryn.BoxAndGlue.HBox

object Codex:
  val INTERWORD_GLUE = Glue[Any](3.33333, 1.66666, 1.11111)
  val INTERLINE_DISTANCE = 5

  type CodexContents = GlyphVector

  sealed case class NaiveCodex[A](
      pages: List[A4Page[CodexContents | A]],
      pageTemplate: PageTemplate = PageTemplate(
        List(ContentTemplate((10, 10), (30, 30)))
      )
  ) extends Paginated
      with TextualContent:
    override def getSourcePlainText: String = ""

  case class A4Page[A](writeHead: (Float, Float), currentContent: List[HBox[A]])
  case class PageTemplate(contentAreas: List[ContentTemplate])
  case class ContentTemplate(pos: (Float, Float), size: (Float, Float))
