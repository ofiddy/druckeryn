package typesettingConstructs

import druckeryn.SemanticChannels.PositionedHBox
import druckeryn.BoxAndGlue.ContainerHBox
import druckeryn.Codex.CodexPage
import druckeryn.Codex.PageTemplate
import java.awt.Rectangle

object Page:
  trait Page[A]:
    def getOrderedAndPositionedContent: List[PositionedHBox[A]]
    def canFit(l: ContainerHBox[A], baselineHeight: Float): Boolean
    def addLine(
        l: ContainerHBox[A],
        baselineHeight: Float
    ): Either[Page[A], Error]
    def sizeInPoints: (Float, Float)
