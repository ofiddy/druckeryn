package druckeryn.test.fonts

import org.scalatest._
import flatspec._
import matchers._
import druckeryn.font.presetFonts.EB_Garamond_Font.eb_garamond_regular
import druckeryn.typesettingConstructs.BoxAndGlue.Glue
import druckeryn.font.Fonts.FontWeightCommands
import java.awt.Color

class FontSpec extends AnyFlatSpec with should.Matchers:
  "font glueMap" should "apply different glue for certain punctuation" in {
    eb_garamond_regular.glueMap(
      '.'
    ) should not equal List(
      Glue.apply.tupled(eb_garamond_regular.justifiedInterwordGlue)
    )
  }
  it should "apply default glue for non-punctuation characters" in {
    eb_garamond_regular.glueMap(
      'c'
    ) shouldBe List(
      Glue.apply.tupled(eb_garamond_regular.justifiedInterwordGlue)
    )
  }
  "font matchingMonospaceFont" should "match the size of the previous font" in {
    (eb_garamond_regular printed FontWeightCommands.UnstyledMono).pointSize shouldBe eb_garamond_regular.pointSize
  }
  "font printed" should "toggle italic styles" in {
    (eb_garamond_regular printed FontWeightCommands.Italic).face.getToggleItalic shouldBe eb_garamond_regular.face
  }
  it should "toggle bold styles" in {
    (eb_garamond_regular printed FontWeightCommands.Bold).face.getToggleBolded shouldBe eb_garamond_regular.face
  }
  it should "reflect to the base font when printing unstyled" in {
    (eb_garamond_regular printed FontWeightCommands.Bold printed FontWeightCommands.Italic printed FontWeightCommands.Unstyled).face shouldBe eb_garamond_regular.face
  }

  "font changeSizeBy" should "create font with size modifier" in {
    val increment = -5
    (eb_garamond_regular changeSizeBy increment).pointSize shouldBe eb_garamond_regular.pointSize + increment
  }
  "font withSize" should "overwrite previous size" in {
    val target = 4
    (eb_garamond_regular withSize target).pointSize shouldBe target
  }
  "font withColour" should "overwrite font colour" in {
    val target = Color(255, 0, 0)
    (eb_garamond_regular withColour target).colour shouldBe target
  }
