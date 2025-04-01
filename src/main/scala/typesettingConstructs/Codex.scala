package druckeryn

import druckeryn.SemanticChannels.{Paginated, TextualContent}
import druckeryn.SemanticChannels.Hyperlinks
import druckeryn.SemanticChannels.ImageContent
import druckeryn.BoxAndGlue.ContainerVBox
import java.awt.font.GlyphVector
import druckeryn.BoxAndGlue.Glue
import druckeryn.BoxAndGlue.HBox
import druckeryn.BoxAndGlue.HBoxElem
import druckeryn.BoxAndGlue.ContainerHBox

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

  case class A4Page[A](
      writeHead: (Float, Float),
      currentContent: List[HBox[A]],
      remainingAreas: List[ContentTemplate]
  ):
    def canFit(l: ContainerHBox[A], spaceAbove: Float): Boolean =
      remainingAreas match
        case Nil => false
        case ContentTemplate((_, startY), (_, heightY)) :: ts =>
          val verticalSpaceNeeded = l.height + l.depth + spaceAbove
          val (_, y) = writeHead
          val spaceAvailable = startY - y
          spaceAvailable > verticalSpaceNeeded || !ts.isEmpty

    def addLine(l: ContainerHBox[A]): A4Page[A] = ???

  object A4Page:
    def apply[A](template: PageTemplate) =
      val PageTemplate(areas) = template
      areas match
        case Nil =>
          new A4Page[A](
            (0, 0),
            Nil,
            List(ContentTemplate((0, 0), (49.6f, 70.2f)))
          )
        case a :: as =>
          val ContentTemplate(pos, _) = a
          new A4Page[A](pos, Nil, a :: as)

  case class PageTemplate(contentAreas: List[ContentTemplate])
  case class ContentTemplate(pos: (Float, Float), size: (Float, Float))
