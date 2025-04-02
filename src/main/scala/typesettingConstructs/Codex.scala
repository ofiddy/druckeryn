package druckeryn

import druckeryn.BoxAndGlue.ContainerHBox
import druckeryn.BoxAndGlue.ContainerVBox
import druckeryn.BoxAndGlue.Glue
import druckeryn.BoxAndGlue.HBox
import druckeryn.BoxAndGlue.HBoxElem
import druckeryn.SemanticChannels.Hyperlinks
import druckeryn.SemanticChannels.ImageContent
import druckeryn.SemanticChannels.Paginated
import druckeryn.SemanticChannels.PositionedHBox
import druckeryn.SemanticChannels.TextualContent

import java.awt.font.GlyphVector
import scala.collection.immutable.Queue
import typesettingConstructs.Page.Page
import java.awt.Rectangle
import com.lowagie.text.PageSize

object Codex:

  sealed case class NaiveCodex[A](
      pages: List[Page[A]],
      pageTemplate: PageTemplate = PageTemplate(
        List(ContentTemplate((10, 10), (30, 30)))
      )
  ) extends Paginated[A]
      with TextualContent:
    override def getSourcePlainText: String = ""
    def getPages = pages

  case class CodexPage[A](
      writeHead: (Float, Float),
      currentContent: Queue[PositionedHBox[A]],
      remainingAreas: List[ContentTemplate],
      sizeInPoints: (Float, Float) =
        (PageSize.A4.getWidth() - 100, PageSize.A4.getHeight())
  ) extends Page[A]:
    def getOrderedAndPositionedContent: List[PositionedHBox[A]] =
      currentContent.toList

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
    ): Either[CodexPage[A], Error] =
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
              CodexPage(
                newHead,
                currentContent enqueue PositionedHBox((x, y), width, l),
                t :: ts
              )
            )
          else
            ts match
              case Nil => Right(Error("No space remaining to add line on Page"))
              case ContentTemplate(pos, size) :: ts2 =>
                val newPos = CodexPage(pos, currentContent, ts)
                newPos.addLine(l, baselineHeight)

    override def toString(): String = currentContent.mkString("\n")

  object CodexPage:
    def apply[A](template: PageTemplate) =
      val PageTemplate(areas) = template
      areas match
        case Nil =>
          new CodexPage[A](
            (0, 0),
            Queue(),
            List(fullTemplateA4)
          )
        case a :: as =>
          val ContentTemplate(pos, _) = a
          new CodexPage[A](pos, Queue(), a :: as)

  case class PageTemplate(contentAreas: List[ContentTemplate])
  case class ContentTemplate(pos: (Float, Float), size: (Float, Float))

  val fullTemplateA4 =
    ContentTemplate((20, 20), (300, 800)) // Actual width is 595
