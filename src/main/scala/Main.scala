package druckeryn

import druckeryn.PlainTextSource.text
import druckeryn.PlainTextSource.line
import druckeryn.PlainTextSource.P
import druckeryn.PlainTextSource.plainTextToCharacterStream
import druckeryn.TxtCompiler.printToTxt
import druckeryn.PlainTextSource.unary_-
import druckeryn.PlainTextSource.PlainTextSource
import druckeryn.PlainTextSource.>
import druckeryn.PlainTextSource.Macro

@main def basicPress(): Unit =
  val delta: Macro = > { -"La "; -"Revacholiere" }
  val empathy: String => Macro = (s: String) => > { -"EMPATHY: "; -s }

  val source = text {
    -"Number 1"; -"Number 1.5"; -"Number 1.6"
    -"Number 2"; -"Number 3";
    P; delta; empathy("Oh damn")
    -"Number 3"
  }

  val stream = plainTextToCharacterStream(source)
  val output = printToTxt(stream)
  println(output)
