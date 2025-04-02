package typesettingConstructs

import druckeryn.SemanticChannels.PositionedHBox
import druckeryn.BoxAndGlue.ContainerHBox
import druckeryn.Codex.CodexPage
import druckeryn.RichText.RichStringFormatting

object Page:
  trait Page[A]:
    def getOrderedAndPositionedContent: List[PositionedHBox[A]]
    def canFit(l: ContainerHBox[A], baselineHeight: Float): Boolean
    def addLine(
        l: ContainerHBox[A],
        baselineHeight: Float
    ): Either[Page[A], Error]
    def sizeInPoints: (Float, Float)

  case class PageTemplate(contentAreas: List[ContentTemplate])
  case class ContentTemplate(
      pos: (Float, Float),
      size: (Float, Float),
      defaultStringFormatting: RichStringFormatting = RichStringFormatting()
  )
