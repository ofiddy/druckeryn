package druckeryn

import druckeryn.ContentElements.TextElement
import druckeryn.ContentElements.BreakElement
import druckeryn.CharacterStream.CharacterStream
import scala.collection.mutable.ArrayBuffer

object PlainTextSource:
  // Text Source contains just an ordered list of textual elements
  class PlainTextSource:
    val contents = new ArrayBuffer[Either[TextElement, BreakElement]]
    def add(t: TextElement) =
      contents += Left(t)
      this
    def add(b: BreakElement) =
      contents += Right(b)
      this

  def text(init: PlainTextSource ?=> Unit) =
    given pts: PlainTextSource = PlainTextSource()
    init
    pts

  def P(using pts: PlainTextSource) =
    pts.add(BreakElement())

  def line(str: String)(using pts: PlainTextSource) =
    pts.add(TextElement(str))

  extension (s: String)
    def unary_-(using pts: PlainTextSource) = line(s)
    def >(f2: PlainTextSource ?=> PlainTextSource)(using pts: PlainTextSource) =
      line(s); f2
    def >(s2: String)(using pts: PlainTextSource) =
      line(s); line(s2)

  extension (f1: PlainTextSource ?=> PlainTextSource)
    def >(f2: PlainTextSource ?=> PlainTextSource)(using pts: PlainTextSource) =
      f1; f2
    def >(s: String)(using pts: PlainTextSource) =
      f1; line(s)

  def plainTextToCharacterStream(pts: PlainTextSource): CharacterStream =
    def contentsToElem(content: Either[TextElement, BreakElement]) =
      content match
        case Left(TextElement(txt)) => txt + "\n"
        case Right(_)               => "\n-----\n\n"
    CharacterStream(pts.contents.flatMap(contentsToElem).toList)
