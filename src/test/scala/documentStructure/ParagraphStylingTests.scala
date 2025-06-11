package druckeryn.test.documentStructure

import org.scalatest._
import flatspec._
import matchers._
import druckeryn.typesettingConstructs.ParagraphDefaultStyling
import druckeryn.font.Fonts.FontWeightCommands
import druckeryn.font.presetFonts.EB_Garamond_Font.eb_garamond_regular
import druckeryn.typesettingConstructs.ParagraphStyling
import druckeryn.documentStructure.RichText.RichStringFormatting
import druckeryn.font.presetFonts.EB_Garamond_Font.eb_garamond_bold_face
import druckeryn.font.Fonts.Font
import druckeryn.typesettingConstructs.CommonIndents.noIndent
import druckeryn.documentStructure.RichText.FormattedString
import druckeryn.typesettingConstructs.BoxAndGlue.PrimitiveHBox
import druckeryn.typesettingConstructs.CommonIndents.firstLineLeftIndent
import druckeryn.typesettingConstructs.paragraphOps

class ParagraphStylingSpec extends AnyFlatSpec with should.Matchers:
  val font = eb_garamond_regular
  val style =
    ParagraphStyling(formatting = RichStringFormatting(font))

  "font change" should "apply the identity function without effects" in {
    style.fontChange(identity) shouldBe style
  }
  it should "apply transforming functions correctly" in {
    style
      .fontChange(_ printed FontWeightCommands.Bold)
      .formatting shouldBe RichStringFormatting(
      Font(eb_garamond_bold_face, 12)
    )
  }

  // "noIndent" should "leave lines unaffected" in {
  //   val input =
  //     List(PrimitiveHBox(8, 0, 0, "Test"), PrimitiveHBox(8, 0, 0, "Test2"))
  //   noIndent[String](
  //     0,
  //     input
  //   ) shouldBe input
  // }

  // "firstLineLeftIndent" should "affect only first line" in {
  //   val input =
  //     List(PrimitiveHBox(8, 0, 0, "Test"), PrimitiveHBox(8, 0, 0, "Test2"))
  //   firstLineLeftIndent(12)[String](0, input) should not equal input
  //   firstLineLeftIndent(12)[String](1, input) shouldBe input
  // }
