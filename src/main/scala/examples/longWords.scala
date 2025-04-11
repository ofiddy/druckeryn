package druckeryn.examples

import druckeryn.PlainTextSource.PlainTextSource
import druckeryn.PlainTextSource.defaultCharacterStreamSet
import druckeryn.DocumentStructure.BreakElement
import druckeryn.PdfCompiler.paragraphedToPdf
import com.lowagie.text.PageSize
import druckeryn.PlainTextSource.PlainTextConcrete

object longWords {
  def genBook() =
    val manuscript = new PlainTextConcrete[Nothing]()
    import manuscript.unary_-
    val style = manuscript.defaultStyle
    import style.defaultFormatting
    type Macro = manuscript.Macro
    def > : manuscript.MacroFactory = manuscript.>

    val EOP: Macro = > { -BreakElement(12) }
    def hundredTimes: String => Macro = (str) =>
      > {
        for (i <- 0 to 100)
          -str; -" "
      }

    val text = manuscript write {
      -"Magnitude Exfoliation Loquaicious and Impossible Explosion"; EOP
      hundredTimes("Magnitude")
      EOP

      -"WA"
    }

    val press =
      paragraphedToPdf(PageSize.A4) compose defaultCharacterStreamSet
    press(text)
}
