package druckeryn

import druckeryn.Fonts.Font
import druckeryn.BoxAndGlue.HBoxElem
import druckeryn.BoxAndGlue.wordToHBox
import druckeryn.BoxAndGlue.addFinalCharGlue
import druckeryn.BoxAndGlue.ContainerHBox
import druckeryn.BoxAndGlue.PrimitiveHBox
import druckeryn.BoxAndGlue.Glue
import druckeryn.BoxAndGlue.Penalty
import druckeryn.presetFonts.EB_Garamond_Font.eb_garamond_regular

object RichText:
  case class FormattedString(text: String, formatting: RichStringFormatting):
    // Concatenates two formatted strings, overwriting the formatting of the second with the first's
    def +(f: FormattedString): FormattedString =
      FormattedString(text + f.text, formatting)

  case class RichStringFormatting(
      font: Font = eb_garamond_regular
  )

  def formattedStringToHBoxes[A >: FormattedString](
      f: FormattedString
  ): List[HBoxElem[A]] =
    // 1: Split the strings into words (including grammar)
    // 2: Proccess each word into lists of characters and penalties/potential breakpoints
    // 3: Then add the appropriate glue at the end of each word (changes based on ending punctuation).
    // Trim to ensure no leading/trailing whitespace
    val FormattedString(s, formatting) = f
    given font: Font = formatting.font
    s match
      case "" => List(Glue(0, 0, 0))
      case s =>
        s.split(" ")
          .toList
          .filter(_.size > 0)
          .map(str => wordToHBox[A](FormattedString(str, formatting)))
          .map((h, c) => addFinalCharGlue(h, c, font.glueMap))
