package druckeryn

import druckeryn.ContentElements.TextElement
import druckeryn.ContentElements.BreakElement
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
