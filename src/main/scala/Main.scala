package druckeryn

import druckeryn.TxtCompiler.printToTxt
import druckeryn.PlainTextSource.PlainTextSource

@main def basicPress(): Unit =
  val manuscript = new PlainTextSource()
  import manuscript.unary_-
  type Macro = manuscript.Macro
  def > : manuscript.MacroFactory = manuscript.>

  val P: Macro = > { -"\n" }

  val text = manuscript write {
    -"Number 1"
    P
    -"Number 2"
  }

  println(text.contents)
