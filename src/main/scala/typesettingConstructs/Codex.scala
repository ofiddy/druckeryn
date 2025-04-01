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
import scala.collection.immutable.Queue

object Codex:
  val INTERWORD_GLUE = Glue[Any](3.33333, 1.66666, 1.11111)
  val INTERLINE_DISTANCE = 2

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
      currentContent: Queue[PositionedHBox[A]],
      remainingAreas: List[ContentTemplate]
  ):
    def canFit(l: ContainerHBox[A], baselineHeight: Float): Boolean =
      remainingAreas match
        case Nil => false
        case ContentTemplate(_, (_, height)) :: ts =>
          val verticalSpaceNeeded = l.depth + baselineHeight
          val (_, y) = writeHead
          val spaceAvailable = height - y
          spaceAvailable > verticalSpaceNeeded || !ts.isEmpty

    def addLine(
        l: ContainerHBox[A],
        baselineHeight: Float
    ): Either[A4Page[A], Error] =
      remainingAreas match
        case Nil => Right(Error("No space remaining to add line on Page"))
        case (t @ ContentTemplate(_, (width, height))) :: ts =>
          val verticalSpaceNeeded = l.depth + baselineHeight
          val (x, y) = writeHead
          val spaceAvailable = height - y
          if spaceAvailable > verticalSpaceNeeded then
            val newHead = (x, y + l.depth + baselineHeight)
            println(newHead)
            Left(
              A4Page(
                newHead,
                currentContent enqueue PositionedHBox((x, y), width, l),
                t :: ts
              )
            )
          else
            ts match
              case Nil => Right(Error("No space remaining to add line on Page"))
              case ContentTemplate(pos, size) :: ts2 =>
                val newPos = A4Page(pos, currentContent, ts)
                newPos.addLine(l, baselineHeight)

    override def toString(): String = currentContent.mkString("\n")

  object A4Page:
    def apply[A](template: PageTemplate) =
      val PageTemplate(areas) = template
      areas match
        case Nil =>
          new A4Page[A](
            (0, 0),
            Queue(),
            List(fullTemplateA4)
          )
        case a :: as =>
          val ContentTemplate(pos, _) = a
          new A4Page[A](pos, Queue(), a :: as)

  case class PageTemplate(contentAreas: List[ContentTemplate])
  case class ContentTemplate(pos: (Float, Float), size: (Float, Float))
  case class PositionedHBox[A](
      pos: (Float, Float),
      intendedWidth: Float,
      contents: HBox[A]
  )

  val fullTemplateA4 = ContentTemplate((0, 0), (49.6f, 70.2f))
