package druckeryn

import druckeryn.PlainTextSource.text
import druckeryn.PlainTextSource.P
import druckeryn.PlainTextSource.plainTextToCharacterStream
import druckeryn.TxtCompiler.printToTxt
import druckeryn.ContentElements.TextElement
import druckeryn.PlainTextSource.PlainTextSource
import druckeryn.PlainTextSource.easyText

@main def basicPress(): Unit =
  val source: PlainTextSource = text
    > "Number 1"
    > "Number 2"
    > P
    > "Number 3"

  val basicPress = printToTxt compose plainTextToCharacterStream
  println(basicPress(source))
