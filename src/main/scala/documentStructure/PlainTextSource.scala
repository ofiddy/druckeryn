package druckeryn

import druckeryn.ContentElements.TextElement
import druckeryn.ContentElements.BreakElement
import druckeryn.CharacterStream.CharacterStream
import scala.collection.mutable.ArrayBuffer
import druckeryn.DocumentStructure.Manuscript
import druckeryn.DocumentStructure.Manuscript
import druckeryn.TxtCompiler.printToTxt
import druckeryn.ContentElements.PageInspectionElement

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

  val setToCodex: PlainTextSource => CodexStructure[Nothing] = (p) => ???
  // Step 1: Make a list of paragraphs
  // Step 2: Arrange those paragraphs into pages

  val press = printToTxt compose setToCharacterStream
