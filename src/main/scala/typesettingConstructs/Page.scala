package druckeryn.typesettingConstructs

import druckeryn.typesettingConstructs.SemanticChannels.PositionedHBox
import druckeryn.typesettingConstructs.BoxAndGlue.ContainerHBox
import druckeryn.typesettingConstructs.Codex.CodexPage
import druckeryn.documentStructure.RichText.RichStringFormatting
import druckeryn.typesettingConstructs.pageConstants.PageSizes.A4Portrait
import druckeryn.typesettingConstructs.pageConstants.PageSizes.PageSize
import druckeryn.typesettingConstructs.Codex.GraphicsFunc
import druckeryn.typesettingConstructs.Codex.ContentGraphicsFunc

object Page:
  trait Page[A]:
    def getOrderedAndPositionedContent: List[PositionedHBox[A]]
    def getFinalDisplayContents: List[PositionedHBox[A | GraphicsFunc]]
    def canFit(neededHeight: Float): Boolean
    def addLine(
        l: ContainerHBox[A],
        neededHeight: Float,
        leftMargin: Float = 0,
        rightMargin: Float = 0,
        nonTextStyling: Option[ParagraphStyling]
    ): Either[Page[A], Error]
    def addVerticalSpace(
        space: Float,
        style: Option[ParagraphStyling] = None
    ): Either[Page[A], Error]
    def getCurrentSpacing: Float
    def sizeInPoints: (Float, Float)
    def generateSuccessor: Page[A]
    def predictTextWidth(
        candidateHeights: List[Float],
        consideredHeight: Float
    ): Float
    def getStyledContent(
        allPages: List[Page[A]]
    ): List[PositionedHBox[A | GraphicsFunc]]
    infix def isBrokenPostPageOf(p: Page[A]): Boolean
    def addColumnContents(
        pHboxes: List[PositionedHBox[A]],
        widthTransform: Float => Float
    ): Page[A]
    def finishTableRow: Page[A]

  type CompletePageInspection[A] = List[Page[A]] => Page[A] => List[
    PositionedHBox[A | GraphicsFunc]
  ]

  final case class PageTemplate[A](
      contentAreas: List[ContentTemplate],
      size: PageSize = A4Portrait,
      pageContentFunc: CompletePageInspection[A] = (ps: List[Page[A]]) =>
        (p: Page[A]) => p.getFinalDisplayContents,
      successor: Option[() => PageTemplate[A]] = None
  ):
    override def equals(that: Any): Boolean = that match
      case PageTemplate(contentAreas2, size2, _, _) =>
        contentAreas2 == contentAreas && size2 == size
      case _ => false
    override def hashCode(): Int = (contentAreas, size).hashCode()

  final case class ContentTemplate(
      pos: (Float, Float),
      size: (Float, Float),
      clockwiseRotationInRadians: Float = 0
  )

  object ContentTemplate:
    def unapply(ct: ContentTemplate): Option[((Float, Float), (Float, Float))] =
      Some(ct.pos, ct.size)
