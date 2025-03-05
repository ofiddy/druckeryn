package druckeryn

import druckeryn.ContentElements.TextElement
import druckeryn.ContentElements.BreakElement
import druckeryn.CharacterStream.CharacterStream
import scala.collection.mutable.ArrayBuffer
import druckeryn.DocumentStructure.Manuscript
import druckeryn.DocumentStructure.Manuscript
import druckeryn.TxtCompiler.printToTxt
import druckeryn.ContentElements.PageInspectionElement
import druckeryn.BoxAndGlue.ContainerHBox
import druckeryn.Codex.CodexStructure
import druckeryn.BoxAndGlue.HBox
import scala.collection.immutable.Queue
import scala.annotation.tailrec
import druckeryn.BoxAndGlue.HBoxElem
import druckeryn.BoxAndGlue.finishingGlue
import druckeryn.BoxAndGlue.finishingPenalty
import druckeryn.BoxAndGlue.PrimitiveHBox

object PlainTextSource:
  type Elements = String | BreakElement | PageInspectionElement
  class PlainTextSource extends Manuscript[Elements, PlainTextSource]

  val setToCharacterStream: PlainTextSource => CharacterStream[Elements] =
    (p) =>
      CharacterStream(
        p.contents.toList
          .flatMap(_ match
            case s: String                => List(TextElement(s))
            case b: BreakElement          => List(b)
            case p: PageInspectionElement => Nil
          )
      )

  val setToCodex: PlainTextSource => CodexStructure[Elements] = (p) =>
    // Step 1: Make a list of paragraphs, themselves HBox lists
    val paragraphs =
      contentsToHBoxes(p.contents.toList, Queue(), Nil)
    // Step 2: Arrange those paragraphs into pages
    ???

  @tailrec
  def contentsToHBoxes(
      xs: List[Elements],
      overall: Queue[ContainerHBox[Elements]],
      currentParagraph: List[HBoxElem[Elements]]
  ): List[ContainerHBox[Elements]] = xs match

    case (x: BreakElement) :: xs2 =>
      contentsToHBoxes(
        xs2,
        overall enqueue ContainerHBox(
          (finishingPenalty :: finishingGlue :: currentParagraph).reverse
        ),
        List()
      )

    case (x: PageInspectionElement) :: xs2 =>
      contentsToHBoxes(
        xs2,
        overall,
        PrimitiveHBox(0, 0, 0, x) :: currentParagraph
      )

    case (x: String) :: xs2 =>
      contentsToHBoxes(
        xs2,
        overall,
        stringToHBoxes[Elements](x) ++ currentParagraph
      )

    case Nil =>
      (overall enqueue ContainerHBox(
        (finishingPenalty :: finishingGlue :: currentParagraph).reverse
      )).toList

  def stringToHBoxes[A](s: String): List[HBoxElem[A]] = ???

  val press = printToTxt compose setToCharacterStream
