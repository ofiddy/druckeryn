package druckeryn.test.typesettingConstructs

import org.scalatest._
import flatspec._
import matchers._
import druckeryn.typesettingConstructs.Codex.ManuscriptToCodexWriteHead
import druckeryn.typesettingConstructs.Codex.defaultCodexStyle
import druckeryn.documentStructure.RichText.FormattedString
import druckeryn.documentStructure.RichText.StringAwaitingFormatting
import druckeryn.typesettingConstructs.BoxAndGlue.PrimitiveHBox
import druckeryn.font.Fonts.FontWeightCommands
import druckeryn.typesettingConstructs.BoxAndGlue.ContainerHBox
import druckeryn.documentStructure.BookElements.Emphasis
import druckeryn.documentStructure.RichText.given_Conversion_String_StringAwaitingFormatting

class ManuscriptToCodexWriteHeadSpec extends AnyFlatSpec with should.Matchers:
  val codexStyle =
    defaultCodexStyle[FormattedString | StringAwaitingFormatting]
  "ManuscriptToCodexWriteHead.resolve" should "resolve strings awaiting formatting to default style" in {
    val head = ManuscriptToCodexWriteHead(codexStyle, Nil)
    val rsf = codexStyle.paragraphStyling.formatting
    head.resolve(
      StringAwaitingFormatting("Test", identity)
    ) should matchPattern {
      case List(
            ContainerHBox(
              List(PrimitiveHBox(_, _, _, FormattedString("Test", rsf)))
            )
          ) =>
    }
  }
  it should "resolve formatted strings using the given formatting" in {
    val head = ManuscriptToCodexWriteHead(codexStyle, Nil)
    val rsf =
      codexStyle.paragraphStyling.formatting -> (_ printed FontWeightCommands.Bold)
    head
      .resolve(
        FormattedString("Test", rsf)
      ) should matchPattern {
      case List(
            ContainerHBox(
              List(PrimitiveHBox(_, _, _, FormattedString("Test", rsf)))
            )
          ) =>
    }
  }
