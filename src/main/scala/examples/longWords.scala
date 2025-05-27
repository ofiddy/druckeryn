package druckeryn.examples

import druckeryn.documentStructure.PlainTextSource.PlainTextSource
import druckeryn.documentStructure.PlainTextSource.defaultCharacterStreamSet
import druckeryn.documentStructure.DocumentStructure.BreakElement
import druckeryn.mediumCompilers.PdfCompiler.paragraphedToPdf
import com.lowagie.text.PageSize
import druckeryn.documentStructure.PlainTextSource.PlainTextConcrete
import scala.reflect.TypeTest
import druckeryn.util.TypeTestHelpers.given_Typeable_Nothing
import druckeryn.html.UnextendedPlainTextToHtml
import druckeryn.documentStructure.PlainTextSource.Elements
import scala.reflect.Typeable
import druckeryn.util.TypeTestHelpers.UnionTypeable
import druckeryn.html.PlainTextToHTMLWriteHead

object longWords {
  def genBook() =
    val manuscript = new PlainTextConcrete[Nothing]()
    import manuscript.unary_-
    val style = manuscript.defaultStyle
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

    // val press =
    //   paragraphedToPdf(PageSize.A4) compose defaultCharacterStreamSet
    // press(text)

    val generator =
      UnextendedPlainTextToHtml(using UnionTypeable[Nothing, Elements])
    println(generator.plainTextSourceToHtml(text).toString())
}
