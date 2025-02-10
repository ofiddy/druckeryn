package druckeryn

import druckeryn.TxtCompiler.printToTxt
import druckeryn.PlainTextSource.PlainTextSource

@main def basicPress(): Unit =
  val context = new PlainTextSource()
  import context.unary_-
  type Macro = context.Macro
  def > : context.MacroFactory = context.>

  val P: Macro = > { -"\n" }

  val text = context source {
    -"Number 1"
    P
    -"Number 2"
  }

  println(text.contents)
