package druckeryn.typesettingConstructs

import druckeryn.typesettingConstructs.BoxAndGlue.HBox
import druckeryn.typesettingConstructs.BoxAndGlue.ContainerHBox
import druckeryn.typesettingConstructs.Page.Page

object SemanticChannels:
  trait SemanticChannel

  trait TextualContent extends SemanticChannel:
    def getSourcePlainText: String

  trait Paginated[A <: AnyRef] extends SemanticChannel:
    def getPages: List[Page[A]]

  trait Paragraphed[A] extends SemanticChannel:
    def getSourceContentSegments: List[List[A]]

  trait ImageContent extends SemanticChannel
  trait Hyperlinks extends SemanticChannel

  case class PositionedHBox[A](
      pos: (Float, Float),
      intendedWidth: Float,
      contents: ContainerHBox[A],
      nonTextStyling: Option[ParagraphStyling]
  )
