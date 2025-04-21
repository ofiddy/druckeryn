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

@main def basicPress(): Unit =
  // jekyllAndHyde.genBook("Jekyll and Hyde.pdf")
  mastersThesis.genBook("Master's Thesis.pdf")
  // CitationsExample.genBook("Citation Example.pdf")
  println(wordFragmentToHBox("app" <# RichStringFormatting(smallCaps = true)))
