package druckeryn.test.fonts

import org.scalatest._
import flatspec._
import matchers._
import druckeryn.font.Typeface

class TypefaceSpec extends AnyFlatSpec with should.Matchers:
  val gluemap: PartialFunction[Char, (Float, Float, Float)] =
    case '.' => (5f, 3f, 0.5f)

  val interline = 13
  val interword =
    (4f, 2f, 1.33333f) // All heuristically determined

  val fp = "src\\fonts\\EB Garamond\\"

  "Typeface getUnstyled" should "return self if no style is set" in {
    val face =
      Typeface(fp + "EBGaramond-Regular.ttf", gluemap, interword, interline)
    face.getUnstyled shouldBe face
  }
  it should "return original font if style is set" in {
    val face1 =
      Typeface(fp + "EBGaramond-Regular.ttf", gluemap, interword, interline)
    val face2 =
      Typeface(
        fp + "EBGaramond-Bold.ttf",
        gluemap,
        interword,
        interline
      ) styleOf face1
    face2.getUnstyled shouldBe face1
  }
  "Typeface togglebolded" should "return self if no bold is set" in {
    val face =
      Typeface(fp + "EBGaramond-Regular.ttf", gluemap, interword, interline)
    face.getToggleBolded shouldBe face
  }
  it should "reciprocate when bold is set" in {
    val face1 =
      Typeface(fp + "EBGaramond-Regular.ttf", gluemap, interword, interline)
    val face2 =
      Typeface(
        fp + "EBGaramond-Bold.ttf",
        gluemap,
        interword,
        interline
      ) styleOf face1
    face1 boldOf face2
    face1.getToggleBolded shouldBe face2
    face2.getToggleBolded shouldBe face1
  }
  "Typeface toggleItalic" should "return self if no italic is set" in {
    val face =
      Typeface(fp + "EBGaramond-Regular.ttf", gluemap, interword, interline)
    face.getToggleItalic shouldBe face
  }
  it should "reciprocate when italic is set" in {
    val face1 =
      Typeface(fp + "EBGaramond-Regular.ttf", gluemap, interword, interline)
    val face2 =
      Typeface(
        fp + "EBGaramond-Bold.ttf",
        gluemap,
        interword,
        interline
      ) styleOf face1
    face1 italicOf face2
    face1.getToggleItalic shouldBe face2
    face2.getToggleItalic shouldBe face1
  }
