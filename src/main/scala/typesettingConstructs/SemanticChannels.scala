package druckeryn.typesettingConstructs

import druckeryn.typesettingConstructs.BoxAndGlue.HBox
import druckeryn.typesettingConstructs.BoxAndGlue.ContainerHBox
import druckeryn.typesettingConstructs.Page.Page
import scala.reflect.Typeable

object SemanticChannels:
  trait SemanticChannel

  trait TextualContent extends SemanticChannel:
    def getSourcePlainText: String

  trait Paginated[A <: AnyRef] extends SemanticChannel:
    def getPages: List[Page[A]]

  trait Paragraphed[A] extends SemanticChannel:
    def getSourceContentSegments: List[List[A]]

  trait Blocked[B] extends SemanticChannel:
    def getBlocks: List[B]

  trait ImageContent extends SemanticChannel
  trait Hyperlinks extends SemanticChannel

  case class PositionedHBox[A: Typeable](
      pos: (Float, Float),
      intendedWidth: Float,
      contents: ContainerHBox[A],
      nonTextStyling: Option[ParagraphStyling]
  )
  given [A: Typeable]: Typeable[PositionedHBox[A]] with
    def unapply(x: Any): Option[x.type & PositionedHBox[A]] =
      import druckeryn.typesettingConstructs.BoxAndGlue.given_Typeable_ContainerHBox
      x match
        case PositionedHBox(
              _,
              _,
              contents,
              _
            )
            if summon[Typeable[ContainerHBox[A]]].unapply(contents).isDefined =>
          Some(x.asInstanceOf[x.type & PositionedHBox[A]])
        case _ => None
