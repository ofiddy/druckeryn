package druckeryn

import druckeryn.TxtCompiler.printToTxt
import druckeryn.PlainTextSource.PlainTextSource
import druckeryn.ContentElements.BreakElement
import druckeryn.PdfCompiler.paragraphedToA4Pdf
import druckeryn.PlainTextSource.setter

@main def basicPress(): Unit =
  val manuscript = new PlainTextSource()
  import manuscript.unary_-
  type Macro = manuscript.Macro
  def > : manuscript.MacroFactory = manuscript.>

  val P: Macro = > { -BreakElement() }

  val text = manuscript write {
    -"Number 1"
    P

    -"Number 2"
  }

  val press = paragraphedToA4Pdf compose setter
  press(text)
