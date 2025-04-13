package druckeryn

import examples.jekyllAndHyde
import druckeryn.examples.longWords
import com.lowagie.text.pdf.hyphenation.Hyphenator
import druckeryn.StringUtilities.getSubStrings
import druckeryn.examples.mastersThesis
import druckeryn.presetFonts.EB_Garamond_Font.eb_garamond_regular

@main def basicPress(): Unit =
  // jekyllAndHyde.genBook("Jekyll and Hyde.pdf")
  mastersThesis.genBook("Master's Thesis.pdf")
  println(
    eb_garamond_regular.getAwtFont.getAvailableAttributes().mkString("\n")
  )
