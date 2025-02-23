package druckeryn

import examples.jekyllAndHyde
import druckeryn.examples.longWords
import com.lowagie.text.pdf.hyphenation.Hyphenator

@main def basicPress(): Unit =
  jekyllAndHyde.genBook()
