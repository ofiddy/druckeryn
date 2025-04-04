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
import typesettingConstructs.Page.ContentTemplate
import typesettingConstructs.Page.PageTemplate
import druckeryn.Codex.CodexPage.defaultPage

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
        (PageSize.A4.getWidth(), PageSize.A4.getHeight())
  ) extends Page[A]:
    def getOrderedAndPositionedContent: List[PositionedHBox[A]] =
      currentContent.toList

    def canFit(neededHeight: Float): Boolean = canFit(neededHeight, false)

    def canFit(
        neededHeight: Float,
        constrainToSingleArea: Boolean = false
    ): Boolean =
      remainingAreas match
        case Nil => false
        case ContentTemplate((_, ty), (_, height)) :: ts =>
          val verticalSpaceNeeded = neededHeight
          val (_, y) = writeHead
          val spaceAvailable = (ty + height) - y
          spaceAvailable >= verticalSpaceNeeded || (!constrainToSingleArea && !ts.isEmpty)

    def addLine(
        l: ContainerHBox[A],
        neededHeight: Float
    ): Either[CodexPage[A], Error] =
      remainingAreas match
        case Nil =>
          Right(Error("No space remaining to add line on Page"))
        case (t @ ContentTemplate((_, ty), (width, height))) :: ts =>
          val verticalSpaceNeeded = neededHeight
          val (x, y) = writeHead
          val spaceAvailable = (ty + height) - y
          if spaceAvailable > verticalSpaceNeeded then
            val newHead = (x, y + neededHeight)
            Left(
              CodexPage(
                newHead,
                currentContent enqueue PositionedHBox(
                  newHead,
                  width,
                  l
                ),
                t :: ts
              )
            )
          else
            ts match
              case Nil =>
                Right(Error("No space remaining to add line on Page"))
              case ContentTemplate(pos, size) :: ts2 =>
                val newPos = CodexPage(pos, currentContent, ts)
                newPos.addLine(l, neededHeight)

    def addVerticalSpace(space: Float): Either[Page[A], Error] =
      remainingAreas match
        case Nil =>
          Right(Error("No space remaining to add vertical space on Page"))
        case (t @ ContentTemplate((_, ty), (width, height))) :: ts =>
          val verticalSpaceNeeded = space
          val (x, y) = writeHead
          val spaceAvailable = (ty + height) - y
          if spaceAvailable > verticalSpaceNeeded then
            val newHead = (x, y + space)
            Left(
              CodexPage(
                newHead,
                currentContent,
                t :: ts
              )
            )
          else
            ts match
              case Nil => Right(Error("No space remaining to add line on Page"))
              case ContentTemplate(pos, size) :: ts2 =>
                val newPos = CodexPage(pos, currentContent, ts)
                newPos.addVerticalSpace(space)

    override def toString(): String = currentContent.mkString("\n")

    def generateSuccessor: Page[A] = defaultPage[A]

    def predictTextWidth(
        candidateHeights: List[Float],
        requiredSpace: Float
    ): Float =
      val heightToFit = candidateHeights.headOption.getOrElse(requiredSpace)
      remainingAreas match
        case Nil =>
          generateSuccessor.predictTextWidth(candidateHeights, requiredSpace)
        case t :: ts if canFit(heightToFit, true) =>
          candidateHeights match
            case Nil =>
              val (width, _) = t.size
              width
            case h :: hs =>
              val (x, y) = writeHead
              CodexPage((x, y + h), currentContent, remainingAreas)
                .predictTextWidth(hs, requiredSpace)

        // Implicitly cannot fit, must generate new template area
        case t :: ts =>
          ts match
            case Nil =>
              generateSuccessor.predictTextWidth(
                candidateHeights,
                requiredSpace
              )
            case ContentTemplate(pos, size) :: _ =>
              CodexPage(pos, currentContent, ts).predictTextWidth(
                candidateHeights,
                requiredSpace
              )

  object CodexPage:
    def apply[A](template: PageTemplate) =
      val PageTemplate(areas) = template
      areas match
        case Nil =>
          new CodexPage[A](
            (20, 10),
            Queue(),
            List(fullTemplateA4)
          )
        case a :: as =>
          val ContentTemplate(pos, _) = a
          new CodexPage[A](pos, Queue(), a :: as)

    def defaultPage[A] = CodexPage[A](
      PageTemplate(List(fullTemplateA4, temp2))
    )

  val fullTemplateA4 =
    ContentTemplate((20, 10), (200, 200)) // Actual width is 595
  val temp2 = ContentTemplate((230, 300), (300, 300))
