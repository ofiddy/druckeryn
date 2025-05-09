package druckeryn.test.documentStructure.bookElements

import org.scalatest._
import flatspec._
import matchers._
import druckeryn.documentStructure.RichText.RichStringFormatting
import druckeryn.documentStructure.BookElements.numberedListFunc
import druckeryn.documentStructure.RichText.FormattedString
import druckeryn.documentStructure.BookElements.bulletToGlues
import druckeryn.documentStructure.BookElements.BulletListStyling
import druckeryn.typesettingConstructs.BoxAndGlue.ContainerHBox
import druckeryn.typesettingConstructs.BoxAndGlue.Glue

class BulletListStylingSpec extends AnyFlatSpec with should.Matchers:
  val formatting = RichStringFormatting()
  "numberedListFunc" should "produce no label with no depth" in {
    numberedListFunc(Nil, formatting) should have length 0
  }
  it should "produce just a number with a single depth" in {
    numberedListFunc(List(1), formatting) shouldBe List(
      FormattedString("1", formatting)
    )
  }
  it should "produce a . separated list of depths" in {
    numberedListFunc(List(3, 2, 7, 1), formatting) shouldBe List(
      FormattedString("3.2.7.1", formatting)
    )
  }

  "bulletToGlues" should "prepend appropriate spacing if not inlined" in {
    val style = BulletListStyling().copy(inlined = false)
    val ContainerHBox(contents) = bulletToGlues(style, List(1), formatting)
    contents.head shouldBe Glue(-style.bulletTextSpacing, 0, 0)
    contents.last should matchPattern { case Glue(x, _, _) if x > 0 => }
  }
  it should "not prepend spacing if inlined" in {
    val style = BulletListStyling().copy(inlined = true)
    val ContainerHBox(contents) = bulletToGlues(style, List(1), formatting)
    contents.head should not matchPattern { case Glue(_, _, _) => }
  }
