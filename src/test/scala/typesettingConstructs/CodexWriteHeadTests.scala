package druckeryn.test.typesettingConstructs

import org.scalatest._
import flatspec._
import matchers._
import druckeryn.Codex.ManuscriptToCodexWriteHead
import druckeryn.Codex.defaultCodexStyle
import druckeryn.RichText.FormattedString
import druckeryn.RichText.StringAwaitingFormatting
import druckeryn.BoxAndGlue.PrimitiveHBox
import druckeryn.Fonts.FontWeightCommands
import druckeryn.BoxAndGlue.ContainerHBox
import druckeryn.BookElements.Emphasis
import druckeryn.RichText.given_Conversion_String_StringAwaitingFormatting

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
  it should "avoid formatting unrecognised inputs" in {
    val head = ManuscriptToCodexWriteHead(codexStyle, Nil)
    val rsf =
      codexStyle.paragraphStyling.formatting -> (_ printed FontWeightCommands.Bold)
    head
      .resolve(
        Emphasis(List("illegal!"))
      ) shouldBe Nil
  }
