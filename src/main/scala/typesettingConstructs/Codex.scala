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
import druckeryn.PageSizes.A4Portrait
import typesettingConstructs.Page.ContentTemplate
import typesettingConstructs.Page.PageTemplate
import druckeryn.Codex.CodexPage.defaultPage
import druckeryn.Fonts.Font
import druckeryn.RichText.FormattedString
import druckeryn.RichText.RichStringFormatting
import druckeryn.presetFonts.EB_Garamond_Font.eb_garamond_regular
import druckeryn.SemanticChannels.Paragraphed
import druckeryn.ListUtilities.splitByDelimiter
import druckeryn.DocumentStructure.BreakElement
import druckeryn.BoxAndGlue.Penalty
import druckeryn.BoxAndGlue.PrimitiveHBox
import druckeryn.paragraphStyling.ParagraphStyling

object Codex:
  case class CodexStyle(
      pageTemplate: PageTemplate = PageTemplate(
        List(ContentTemplate((10, 10), (585, 842)))
      ),
      defaultFont: Font = eb_garamond_regular,
      paragraphStyling: ParagraphStyling = ParagraphStyling()
  ):
    def defaultFormatting = RichStringFormatting(font = defaultFont)

  val defaultCodexStyle = CodexStyle()

  case class Codex[A](
      pages: List[Page[A]]
  )(factory: CodexStyle = CodexStyle())
      extends Paginated[A]
      with Paragraphed[A]
      with TextualContent:
    override def getSourcePlainText: String =
      getSourceContentSegments.map(_.mkString(" ")).mkString("\n")

    def getPages = pages

    override def getSourceContentSegments: List[List[A]] =
      val unpagedContents = pages.map(_.getOrderedAndPositionedContent).flatten
      val unpositionedContents =
        unpagedContents.map(hb => hb.contents.contents).flatten
      def getBoxContents(hb: HBoxElem[A]): List[A] = hb match
        case PrimitiveHBox(height, width, depth, contents) => List(contents)
        case Glue(ideal, shrink, stretch)                  => Nil
        case Penalty(value, consequentTag, insertionHBox)  => Nil
        case c: ContainerHBox[A] => c.flattenedContents.flatMap(getBoxContents)

      val unboxedContents = unpositionedContents.flatMap(getBoxContents)

      def isBreakElem(x: Any) = x match
        case BreakElement(_) => true
        case _               => false
      splitByDelimiter(unboxedContents, Nil, isBreakElem)

  case class CodexPage[A](
      writeHead: (Float, Float),
      currentContent: Queue[PositionedHBox[A]],
      remainingAreas: List[ContentTemplate],
      sizeInPoints: (Float, Float)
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

    // TODO: Can definitely patternise this repeated 3-branch code somehow
    def addLine(
        l: ContainerHBox[A],
        neededHeight: Float,
        leftMargin: Float,
        rightMargin: Float
    ): Either[CodexPage[A], Error] =
      remainingAreas match
        case Nil =>
          Right(Error("No space remaining to add line on Page"))
        case (t @ ContentTemplate((_, ty), (width, height))) :: ts =>
          val verticalSpaceNeeded = neededHeight
          val (x, y) = writeHead
          val spaceAvailable = (ty + height) - y
          if spaceAvailable >= verticalSpaceNeeded then
            val newHead = (x, y + neededHeight)
            val contentHead = (x + leftMargin, y + neededHeight)
            Left(
              CodexPage(
                newHead,
                currentContent enqueue PositionedHBox(
                  contentHead,
                  width - leftMargin - rightMargin,
                  l
                ),
                t :: ts,
                sizeInPoints
              )
            )
          else
            ts match
              case Nil =>
                Right(Error("No space remaining to add line on Page"))
              case ContentTemplate(pos, _) :: ts2 =>
                val newPos = CodexPage(pos, currentContent, ts, sizeInPoints)
                newPos.addLine(l, neededHeight, leftMargin, rightMargin)

    def addVerticalSpace(space: Float): Either[Page[A], Error] =
      remainingAreas match
        case Nil =>
          Right(Error("No space remaining to add vertical space on Page"))
        case (t @ ContentTemplate((_, ty), (width, height))) :: ts =>
          val verticalSpaceNeeded = space
          val (x, y) = writeHead
          val spaceAvailable = (ty + height) - y
          if spaceAvailable >= verticalSpaceNeeded then
            val newHead = (x, y + space)
            Left(
              CodexPage(
                newHead,
                currentContent,
                t :: ts,
                sizeInPoints
              )
            )
          else
            ts match
              case Nil => Right(Error("No space remaining to add line on Page"))
              case ContentTemplate(pos, size) :: ts2 =>
                val newPos = CodexPage(pos, currentContent, ts, sizeInPoints)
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
              CodexPage(
                (x, y + h),
                currentContent,
                remainingAreas,
                sizeInPoints
              )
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
              CodexPage(pos, currentContent, ts, size).predictTextWidth(
                candidateHeights,
                requiredSpace
              )

  object CodexPage:
    def apply[A](template: PageTemplate) =
      val PageTemplate(areas, size) = template
      areas match
        case Nil =>
          new CodexPage[A](
            (20, 10),
            Queue(),
            List(leftCol),
            size
          )
        case a :: as =>
          val ContentTemplate(pos, _) = a
          new CodexPage[A](pos, Queue(), a :: as, size)

    def defaultPage[A] = CodexPage[A](
      PageTemplate(List(leftCol, rightCol), A4Portrait)
    )

  val leftCol =
    ContentTemplate((20, 10), (250, 800)) // Actual width is 595
  val rightCol = ContentTemplate((300, 10), (250, 800))
