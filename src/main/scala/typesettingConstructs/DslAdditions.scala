package druckeryn.typesettingConstructs

import druckeryn.BoxAndGlue.HBoxElem
import druckeryn.paragraphStyling.ParagraphStyling
import scala.collection.immutable.Queue
import druckeryn.BoxAndGlue.VBoxElem
import druckeryn.BoxAndGlue.Paragraph
import druckeryn.BoxAndGlue.ContainerHBox
import druckeryn.BoxAndGlue.finishingGlue
import druckeryn.BoxAndGlue.finishingPenalty
import scala.compiletime.ops.float
import druckeryn.BoxAndGlue.Glue
import druckeryn.BoxAndGlue.PrimitiveHBox

object DslAdditions:
  extension [A](q: Queue[VBoxElem[A]])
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

  def directElement[A](a: A) = PrimitiveHBox[A](0, 0, 0, a)

  case class ParagraphRequiringSkip[A](
      internalQueue: Queue[VBoxElem[A]],
      willAddSkip: Boolean
  ):
    infix def withSpaceAfter(space: Float): Queue[VBoxElem[A]] =
      if willAddSkip && space != 0 then internalQueue enqueue Glue(space, 0, 0)
      else internalQueue
    infix def withNoSpaceAfter = internalQueue
