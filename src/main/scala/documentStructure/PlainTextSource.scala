package druckeryn

import druckeryn.ContentElements.TextElement
import druckeryn.ContentElements.BreakElement
import druckeryn.CharacterStream.CharacterStream
import scala.collection.mutable.ArrayBuffer

object PlainTextSource:

  case class PlainTextSource(
      contents: List[Either[TextElement, BreakElement]]
  ):
    def consume(e: TextElement | BreakElement) = e match
      case t: TextElement  => PlainTextSource(Left(t) :: contents)
      case b: BreakElement => PlainTextSource(Right(b) :: contents)

    def > = consume

  def text = PlainTextSource(Nil)

  def P = BreakElement()

  given easyText: Conversion[String, TextElement] = (str: String) =>
    TextElement(str)

  def plainTextToCharacterStream(pts: PlainTextSource): CharacterStream =
    def contentsToElem(content: Either[TextElement, BreakElement]) =
      content match
        case Left(TextElement(txt)) => txt + "\n"
        case Right(_)               => "\n-----\n\n"
    CharacterStream(pts.contents.reverse.flatMap(contentsToElem).toList)

  def macroify[T](f: T => T): (T ?=> T) =
    f(summon[T])
