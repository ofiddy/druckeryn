package druckeryn.typesettingConstructs

import druckeryn.SemanticChannels.PositionedHBox
import druckeryn.BoxAndGlue.ContainerHBox
import druckeryn.Codex.CodexPage
import druckeryn.RichText.RichStringFormatting
import druckeryn.PageSizes.A4Portrait
import druckeryn.PageSizes.PageSize

object Page:
  trait Page[A]:
    def getOrderedAndPositionedContent: List[PositionedHBox[A]]
    def canFit(neededHeight: Float): Boolean
    def addLine(
        l: ContainerHBox[A],
        neededHeight: Float,
        leftMargin: Float = 0,
        rightMargin: Float = 0
    ): Either[Page[A], Error]
    def addVerticalSpace(space: Float): Either[Page[A], Error]
    def getCurrentSpacing: Float
    def sizeInPoints: (Float, Float)
    def generateSuccessor: Page[A]
    def predictTextWidth(
        candidateHeights: List[Float],
        consideredHeight: Float
    ): Float
    def getStyledContent(allPages: List[Page[A]]): List[PositionedHBox[A]]
    infix def isBrokenPostPageOf(p: Page[A]): Boolean

  type CompletePageInspection[A] = List[Page[A]] => Page[A] => List[
    PositionedHBox[A]
  ]

  case class PageTemplate[A](
      contentAreas: List[ContentTemplate],
      size: PageSize = A4Portrait,
      pageContentFunc: CompletePageInspection[A] = (ps: List[Page[A]]) =>
        (p: Page[A]) => p.getOrderedAndPositionedContent
  )
  case class ContentTemplate(
      pos: (Float, Float),
      size: (Float, Float)
  )
