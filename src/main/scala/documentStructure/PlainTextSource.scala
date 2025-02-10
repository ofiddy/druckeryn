package druckeryn

import druckeryn.ContentElements.TextElement
import druckeryn.ContentElements.BreakElement
import druckeryn.CharacterStream.CharacterStream
import scala.collection.mutable.ArrayBuffer

object PlainTextSource:
  // Text Source contains just an ordered list of textual elements
  class PlainTextSource:
    val contents = new ArrayBuffer[TextElement | BreakElement]
    def add(t: TextElement) =
      contents += t
      this
    def add(b: BreakElement) =
      contents += b
      this

  type Macro = PlainTextSource ?=> PlainTextSource

  def text(init: PlainTextSource ?=> Unit) =
    given pts: PlainTextSource = PlainTextSource()
    init
    pts

  def P(using pts: PlainTextSource) =
    pts.add(BreakElement())

  def line(str: String)(using pts: PlainTextSource) =
    pts.add(TextElement(str))

  def >(init: PlainTextSource ?=> Unit): Macro =
    (pts: PlainTextSource) ?=>
      init
      pts

  extension (s: String) def unary_-(using pts: PlainTextSource) = line(s)

  def plainTextToCharacterStream(pts: PlainTextSource): CharacterStream =
    def contentsToElem(content: TextElement | BreakElement) =
      content match
        case TextElement(txt) => txt + "\n"
        case _                => "\n-----\n\n"
    CharacterStream(pts.contents.flatMap(contentsToElem).toList)
