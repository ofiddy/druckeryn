package druckeryn

import druckeryn.PlainTextSource.text
import druckeryn.PlainTextSource.P
import druckeryn.PlainTextSource.plainTextToCharacterStream
import druckeryn.TxtCompiler.printToTxt
import druckeryn.ContentElements.TextElement
import druckeryn.PlainTextSource.PlainTextSource
import druckeryn.PlainTextSource.easyText
import druckeryn.PlainTextSource.macroify

@main def basicPress(): Unit =
  val txt = text
  given context: PlainTextSource = txt

  val bingoBongo = (text: PlainTextSource) =>
    text
      > "Bingo"
      > P
      > "Bongo"

  val source: PlainTextSource = {
    txt
      > "Number 1"
      > "Number 2"
    macroify(bingoBongo)
      > "Number 3"
  }

  val basicPress = printToTxt compose plainTextToCharacterStream
  println(basicPress(source))
