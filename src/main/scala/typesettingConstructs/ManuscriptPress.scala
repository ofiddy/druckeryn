package druckeryn.typesettingConstructs

import druckeryn.RichText.FormattedString
import druckeryn.DocumentStructure.ManuscriptContentsWriteHead
import druckeryn.Codex.CodexStyleWriteHead
import druckeryn.DocumentStructure.ElementSetterWriteHead
import druckeryn.BoxAndGlue.VBoxElem
import druckeryn.BoxAndGlue.Paragraph
import druckeryn.BoxAndGlue.ContainerHBox
import druckeryn.BoxAndGlue.finishingGlue
import druckeryn.paragraphStyling.ParagraphStyling
import scala.annotation.meta.setter
import druckeryn.DocumentStructure.ElementToHBoxSetter
import druckeryn.BoxAndGlue.finishingPenalty
import scala.annotation.tailrec

final case class ManuscriptPress[
    A >: FormattedString <: AnyRef,
    M <: ManuscriptContentsWriteHead[A] & CodexStyleWriteHead[A, M] &
      ElementSetterWriteHead[A, M]
](
    contentsToHBoxes: (
        ElementToHBoxSetter[A, A, M],
        List[A],
        M
    ) => List[VBoxElem[A]]
)

@tailrec
def defaultContentsToHBoxes[
    A >: FormattedString <: AnyRef,
    M <: ManuscriptContentsWriteHead[A] & CodexStyleWriteHead[A, M] &
      ElementSetterWriteHead[A, M]
](
    setter: ElementToHBoxSetter[A, A, M],
    xs: List[A],
    writeHead: M
): List[VBoxElem[A]] =
  val currentParagraph = writeHead.unfinishedParagraph
  val overall = writeHead.setContents
  xs match
    case Nil if !currentParagraph.isEmpty =>
      (overall enqueue Paragraph(
        ContainerHBox(
          currentParagraph :+ finishingGlue :+ finishingPenalty
        ),
        ParagraphStyling()
      )).toList

    case Nil => overall.toList

    case x :: xs2 =>
      val newWriteHead =
        setter(writeHead, x)
      defaultContentsToHBoxes(
        setter,
        xs2,
        newWriteHead
      )

def DefaultManuscriptPress[
    A >: FormattedString <: AnyRef,
    M <: ManuscriptContentsWriteHead[A] & CodexStyleWriteHead[A, M] &
      ElementSetterWriteHead[A, M]
] =
  ManuscriptPress[A, M](contentsToHBoxes = defaultContentsToHBoxes)
