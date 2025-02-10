package druckeryn

import druckeryn.ContentElements.TextElement
import druckeryn.ContentElements.BreakElement
import druckeryn.CharacterStream.CharacterStream
import scala.collection.mutable.ArrayBuffer
import druckeryn.DocumentStructure.Manuscript
import druckeryn.DocumentStructure.Manuscript

object PlainTextSource:
  type Elements = String
  class PlainTextSource extends Manuscript[Elements]
