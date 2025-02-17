package druckeryn

import druckeryn.ContentElements.TextElement
import druckeryn.ContentElements.BreakElement
import druckeryn.CharacterStream.CharacterStream
import scala.collection.mutable.ArrayBuffer
import druckeryn.DocumentStructure.Manuscript
import druckeryn.DocumentStructure.Manuscript
import druckeryn.TxtCompiler.printToTxt

object PlainTextSource:
  type Elements = String | BreakElement
  class PlainTextSource extends Manuscript[Elements, PlainTextSource]

  val setter: PlainTextSource => CharacterStream[Elements] = (p) =>
    CharacterStream(
      p.contents
        .map(_ match
          case s: String       => TextElement(s)
          case b: BreakElement => b
        )
        .toList
    )

  val press = printToTxt compose setter
