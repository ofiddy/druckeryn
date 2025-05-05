package druckeryn

import examples.jekyllAndHyde
import druckeryn.examples.longWords
import com.lowagie.text.pdf.hyphenation.Hyphenator
import druckeryn.StringUtilities.getSubStrings
import druckeryn.examples.mastersThesis
import druckeryn.presetFonts.EB_Garamond_Font.eb_garamond_regular
import druckeryn.examples.CitationsExample
import druckeryn.BoxAndGlue.wordFragmentToHBox
import druckeryn.RichText.RichStringFormatting
import druckeryn.RichText.<#
import druckeryn.BoxAndGlue.wordToHBox
import druckeryn.RichText.formattedStringToHBoxes
import druckeryn.Codex.ManuscriptToCodexWriteHead
import druckeryn.Codex.CodexStyle
import druckeryn.RichText.FormattedString
import druckeryn.RichText.given_Conversion_String_StringAwaitingFormatting
import druckeryn.maths.given_RegnellExp_ManualTexExpression
import druckeryn.examples.MathsPlayground
import com.whitemagicsoftware.keentype.lib.KeenType

@main def basicPress(): Unit =
  val typesetter = new KeenType(false)
  // jekyllAndHyde.genBook("Jekyll and Hyde.pdf")
  mastersThesis.genBook("Master's Thesis.pdf", typesetter)
  // CitationsExample.genBook("Citation Example.pdf")
  // MathsPlayground.genBook(typesetter)
