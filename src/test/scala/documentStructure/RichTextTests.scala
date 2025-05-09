package druckeryn.test.documentStructure

import org.scalatest._
import flatspec._
import matchers._
import druckeryn.documentStructure.RichText.RichStringFormatting
import druckeryn.documentStructure.RichText.FormattedString
import druckeryn.font.Fonts.FontWeightCommands
import druckeryn.documentStructure.RichText.<#
import druckeryn.documentStructure.RichText.formattedStringToHBoxes
import druckeryn.typesettingConstructs.BoxAndGlue.PrimitiveHBox
import druckeryn.typesettingConstructs.BoxAndGlue.ContainerHBox
import druckeryn.typesettingConstructs.BoxAndGlue.Glue

class RichTextSpec extends AnyFlatSpec with should.Matchers:
  "FormattedString addition" should "combine text of both elements" in {
    val rsf = RichStringFormatting()
    FormattedString("1", rsf) + FormattedString(
      "2",
      rsf
    ) shouldBe FormattedString("12", rsf)
  }
  it should "overwrite formatting of second element" in {
    val rsf = RichStringFormatting()
    val rsf2 = rsf -> (_ withSize 4)
    FormattedString("1", rsf) + FormattedString(
      "2",
      rsf2
    ) shouldBe FormattedString("12", rsf)
  }

  "RichStringFormatting ->" should "perform no change with the identity function" in {
    (RichStringFormatting() -> identity) shouldBe RichStringFormatting()
  }
  it should "apply the function transformation" in {
    (RichStringFormatting() -> (_ printed FontWeightCommands.Bold)).font.face.getToggleBolded shouldBe RichStringFormatting().font.face
  }

  "String <#" should "produce a FormattedString" in {
    val word = "word"
    val rsf = RichStringFormatting()
    (word <# rsf) shouldBe FormattedString(word, rsf)
  }

  "formattedStringToHBoxes" should "produce a single HBox" in {
    val rsf = RichStringFormatting()
    val word = "hey"
    formattedStringToHBoxes(Nil, word, rsf) should matchPattern {
      case List(
            ContainerHBox(
              List(PrimitiveHBox(_, _, _, FormattedString(w, r)))
            )
          ) if w == word && r == rsf =>
    }
  }
  it should "produce a chain of HBoxes" in {
    val rsf = RichStringFormatting()
    val word1 = "hey"
    val word2 = "hi"
    formattedStringToHBoxes(Nil, s"$word1 $word2", rsf) should matchPattern {
      case List(
            ContainerHBox(
              List(PrimitiveHBox(_, _, _, FormattedString(w1, r1)))
            ),
            Glue(_, _, _),
            ContainerHBox(List(PrimitiveHBox(_, _, _, FormattedString(w2, r2))))
          ) if w1 == word1 && w2 == word2 && r1 == rsf && r2 == rsf =>
    }
  }
  it should "preserve space at the front of a string" in {
    val rsf = RichStringFormatting()
    val word = "hey"
    formattedStringToHBoxes(Nil, " " + word, rsf) should matchPattern {
      case List(
            Glue(_, _, _),
            ContainerHBox(
              List(PrimitiveHBox(_, _, _, FormattedString(w, r)))
            )
          ) if w == word && r == rsf =>
    }
  }
  it should "preserve space at the end of a string" in {
    val rsf = RichStringFormatting()
    val word = "hey"
    formattedStringToHBoxes(Nil, word + " ", rsf) should matchPattern {
      case List(
            ContainerHBox(
              List(PrimitiveHBox(_, _, _, FormattedString(w, r)))
            ),
            Glue(_, _, _)
          ) if w == word && r == rsf =>
    }
  }
  it should "return empty output on empty input" in {
    val rsf = RichStringFormatting()
    formattedStringToHBoxes(Nil, "", rsf) shouldBe List()
  }
