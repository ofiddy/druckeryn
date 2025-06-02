package druckeryn

import examples.jekyllAndHyde
import druckeryn.examples.longWords
import com.lowagie.text.pdf.hyphenation.Hyphenator
import druckeryn.util.StringUtilities.getSubStrings
import druckeryn.font.presetFonts.EB_Garamond_Font.eb_garamond_regular
import druckeryn.examples.CitationsExample
import druckeryn.typesettingConstructs.BoxAndGlue.wordFragmentToHBox
import druckeryn.documentStructure.RichText.RichStringFormatting
import druckeryn.documentStructure.RichText.<#
import druckeryn.typesettingConstructs.BoxAndGlue.wordToHBox
import druckeryn.documentStructure.RichText.formattedStringToHBoxes
import druckeryn.typesettingConstructs.Codex.ManuscriptToCodexWriteHead
import druckeryn.typesettingConstructs.Codex.CodexStyle
import druckeryn.documentStructure.RichText.FormattedString
import druckeryn.documentStructure.RichText.given_Conversion_String_StringAwaitingFormatting
import druckeryn.maths.given_RegnellExp_ManualTexExpression
import druckeryn.examples.MathsPlayground
import com.whitemagicsoftware.keentype.lib.KeenType
import druckeryn.examples.VirgilAntionScene
import druckeryn.examples.generateTabletopGameBook
import druckeryn.examples.HouseOfComplexLayout
import druckeryn.examples.mastersThesis.mastersExample
import druckeryn.examples.mastersThesis.MastersTitle

@main def basicPress(): Unit =
  val typesetter = new KeenType(false)
  // jekyllAndHyde.genBook("Jekyll and Hyde.pdf")
  mastersExample.genBook("Druckeryn - A Typesetting DSL for Scala", typesetter)
  // MastersTitle.titlePage
  // VirgilAntionScene.genBook()
  // CitationsExample.genBook("Citation Example.pdf")
  // MathsPlayground.genBook(typesetter)
  // generateTabletopGameBook("Tabletop Game Book.pdf")
  // HouseOfComplexLayout.generate("House of Complex Layout.pdf")
  // longWords.genBook()
