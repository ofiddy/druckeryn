package druckeryn

import examples.jekyllAndHyde
import druckeryn.examples.longWords
import com.lowagie.text.pdf.hyphenation.Hyphenator
import druckeryn.StringUtilities.getSubStrings
import druckeryn.examples.mastersThesis

@main def basicPress(): Unit =
  // jekyllAndHyde.genBook("Jekyll and Hyde.pdf")
  mastersThesis.genBook("Master's Thesis.pdf")
