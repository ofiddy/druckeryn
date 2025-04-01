package druckeryn

import druckeryn.ContentElements.ContentElement
import druckeryn.BoxAndGlue.HBox
import druckeryn.BoxAndGlue.ContainerHBox

object SemanticChannels:
  trait SemanticChannel

  trait TextualContent extends SemanticChannel:
    def getSourcePlainText: String

  trait Paginated[A] extends SemanticChannel:
    def getPages: List[Page[A]]
  trait Page[A]:
    def getOrderedAndPositionedContent: List[PositionedHBox[A]]

  trait Paragraphed extends SemanticChannel:
    def getSourceContentSegments: List[List[ContentElement]]

  trait ImageContent extends SemanticChannel
  trait Hyperlinks extends SemanticChannel

  case class PositionedHBox[A](
      pos: (Float, Float),
      intendedWidth: Float,
      contents: ContainerHBox[A]
  )
