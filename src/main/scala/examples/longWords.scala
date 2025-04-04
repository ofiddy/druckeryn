package druckeryn.examples

import druckeryn.PlainTextSource.PlainTextSource
import druckeryn.ContentElements.BreakElement
import druckeryn.PdfCompiler.paragraphedToPdf
import druckeryn.PlainTextSource.setToCharacterStream
import com.lowagie.text.PageSize

object longWords {
  def genBook() =
    val manuscript = new PlainTextSource()
    import manuscript.unary_-
    import druckeryn.PlainTextSource.defaultFormatting
    type Macro = manuscript.Macro
    def > : manuscript.MacroFactory = manuscript.>

    val P: Macro = > { -BreakElement(12) }
    def hundredTimes: String => Macro = (str) =>
      > {
        for (i <- 0 to 100)
          -str; -" "
      }

    val text = manuscript write {
      -"Magnitude Exfoliation Loquaicious and Impossible Explosion"; P
      hundredTimes("Magnitude")
      P

      -"WA"
    }

    val press = paragraphedToPdf(PageSize.A4) compose setToCharacterStream
    press(text)
}
