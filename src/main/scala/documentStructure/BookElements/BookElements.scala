package druckeryn.BookElements

sealed trait BookElements
case class Section(level: Int)(val style: SectionStyling)(val text: String)
    extends BookElements

case class Bolded(txt: String) extends BookElements
case class Emphasised(txt: String) extends BookElements
