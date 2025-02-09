package druckeryn

import druckeryn.PlainTextSource.text
import druckeryn.PlainTextSource.line
import druckeryn.PlainTextSource.P
import druckeryn.PlainTextSource.plainTextToCharacterStream
import druckeryn.TxtCompiler.printToTxt

@main def basicPress(): Unit =
  val source = text {
    line("Number 1")
    line("Number 2")
    P
    line("Number 3")
  }

  val stream = plainTextToCharacterStream(source)
  val output = printToTxt(stream)
  println(output)
