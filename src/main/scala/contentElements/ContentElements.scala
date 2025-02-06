package druckeryn

object ContentElements {
  sealed trait ContentElement
  sealed case class TextElement(txt: String) extends ContentElement
  sealed case class BreakElement() extends ContentElement
}
