package druckeryn

import druckeryn.ContentElements.TextElement
import druckeryn.ContentElements.BreakElement
import druckeryn.CharacterStream.CharacterStream
import scala.collection.mutable.ArrayBuffer

object PlainTextSource:
  // Text Source contains just an ordered list of textual elements
  class PlainTextSource:
    val contents = new ArrayBuffer[Either[TextElement, BreakElement]]
    def add(t: TextElement) = contents += Left(t)
    def add(b: BreakElement) = contents += Right(b)

  def text(init: PlainTextSource ?=> Unit) =
    given pts: PlainTextSource = PlainTextSource()
    init
    pts

  def P(using pts: PlainTextSource) =
    pts.add(BreakElement())

  def line(str: String)(using pts: PlainTextSource) =
    pts.add(TextElement(str))

  given Conversion[String, PlainTextSource ?=> ArrayBuffer[
    Either[TextElement, BreakElement]
  ]] =
    val pts = summon[PlainTextSource]
    (str: String) => line(str)

  def plainTextToCharacterStream(pts: PlainTextSource): CharacterStream =
    def contentsToElem(content: Either[TextElement, BreakElement]) =
      content match
        case Left(TextElement(txt)) => txt + "\n"
        case Right(_)               => "\n-----\n\n"
    CharacterStream(pts.contents.flatMap(contentsToElem).toList)
