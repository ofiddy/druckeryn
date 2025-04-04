package druckeryn

object ContentElements {
  sealed trait ContentElement
  sealed case class TextElement(txt: String) extends ContentElement:
    override def toString = txt
  sealed case class BreakElement(size: Int) extends ContentElement:
    override def toString = ""
  sealed case class PageInspectionElement() extends ContentElement:
    override def toString = ""
}
