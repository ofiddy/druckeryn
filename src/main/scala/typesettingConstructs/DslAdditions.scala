package druckeryn.typesettingConstructs

import druckeryn.typesettingConstructs.BoxAndGlue.HBoxElem
import druckeryn.typesettingConstructs.ParagraphStyling
import scala.collection.immutable.Queue
import druckeryn.typesettingConstructs.BoxAndGlue.VBoxElem
import druckeryn.typesettingConstructs.BoxAndGlue.Paragraph
import druckeryn.typesettingConstructs.BoxAndGlue.ContainerHBox
import druckeryn.typesettingConstructs.BoxAndGlue.finishingGlue
import druckeryn.typesettingConstructs.BoxAndGlue.finishingPenalty
import druckeryn.typesettingConstructs.BoxAndGlue.Glue
import druckeryn.typesettingConstructs.BoxAndGlue.PrimitiveHBox
import druckeryn.typesettingConstructs.BoxAndGlue.VerticalSpace
import scala.reflect.Typeable

object DslAdditions:
  extension [A: Typeable](q: Queue[VBoxElem[A]])
    infix def addingParagraph(hs: List[HBoxElem[A]])(using
        styling: ParagraphStyling
    ): ParagraphRequiringSkip[A] =
      if hs.isEmpty then ParagraphRequiringSkip(q, false)
      else
        ParagraphRequiringSkip(
          q enqueue Paragraph(
            ContainerHBox(hs :+ finishingGlue :+ finishingPenalty),
            styling
          ),
          true
        )

  def ghostElement[A: Typeable](a: A) = PrimitiveHBox[A](0, 0, 0, a)

  case class ParagraphRequiringSkip[A](
      internalQueue: Queue[VBoxElem[A]],
      willAddSkip: Boolean
  ):
    infix def withSpaceAfter(
        space: Float
    )(using p: Option[ParagraphStyling]): Queue[VBoxElem[A]] =
      if willAddSkip && space != 0 then
        internalQueue enqueue Glue(space, 0, 0)(p)
      else internalQueue
    def withNoSpaceAfter = internalQueue
    infix def withSpaceAfter(
        space: Glue
    ): Queue[VBoxElem[A]] =
      if willAddSkip && (space != VerticalSpace(0)) then
        internalQueue enqueue space
      else internalQueue
