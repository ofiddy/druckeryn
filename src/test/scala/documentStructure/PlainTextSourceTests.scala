package druckeryn.test.documentStructure

import org.scalatest._
import flatspec._
import matchers._
import druckeryn.typesettingConstructs.BoxAndGlue.VBoxElem
import druckeryn.documentStructure.PlainTextSource.Elements
import scala.collection.immutable.Queue
import druckeryn.typesettingConstructs.BoxAndGlue.PrimitiveHBox
import druckeryn.documentStructure.RichText.FormattedString
import druckeryn.documentStructure.RichText.RichStringFormatting
import druckeryn.documentStructure.BookManuscript.BookToCodexWriteHead
import druckeryn.typesettingConstructs.Codex.ManuscriptToCodexWriteHead
import druckeryn.typesettingConstructs.Codex.CodexStyle
import druckeryn.documentStructure.PlainTextSource.elementToHBox
import druckeryn.typesettingConstructs.BoxAndGlue.HBoxElem
import druckeryn.documentStructure.DocumentStructure.BreakElement
import druckeryn.typesettingConstructs.BoxAndGlue.ContainerHBox
import druckeryn.typesettingConstructs.ParagraphDefaultStyling
import druckeryn.typesettingConstructs.BoxAndGlue.Paragraph
import druckeryn.typesettingConstructs.BoxAndGlue.finishingGlue
import druckeryn.typesettingConstructs.BoxAndGlue.finishingPenalty
import druckeryn.typesettingConstructs.BoxAndGlue.Glue
import druckeryn.typesettingConstructs.ParagraphStyling
import druckeryn.font.presetFonts.EB_Garamond_Font.eb_garamond_bold_face
import druckeryn.font.Fonts.Font
import druckeryn.font.Fonts.FontWeightCommands
import druckeryn.typesettingConstructs.InspectionElements.Track
import druckeryn.documentStructure.RichText.StringAwaitingFormatting

class PlainTextSourceSpec extends AnyFlatSpec with should.Matchers:
  "elementToHBox" should "split a paragraph on a BreakElem" in {
    val currentParagraph = List[HBoxElem[Elements]](
      PrimitiveHBox(1, 1, 1, FormattedString("Test", RichStringFormatting()))
    )
    val writeHead = ManuscriptToCodexWriteHead[Elements](
      CodexStyle(),
      List()
    ) startingNewParagraphWith currentParagraph

    val newWh = elementToHBox[Elements, ManuscriptToCodexWriteHead[Elements]](
      writeHead,
      BreakElement(5)
    )
    newWh.setContents should matchPattern {
      case (
            Queue(
              Paragraph(
                ContainerHBox(
                  List(
                    PrimitiveHBox(
                      1,
                      1,
                      1,
                      FormattedString("Test", _)
                    ),
                    PrimitiveHBox(0, 0, 0, BreakElement(5))
                  ) :+ finishingGlue :+ finishingPenalty
                ),
                _
              ),
              Glue(5, 0, 0)
            )
          ) =>
    }
    newWh.unfinishedParagraph shouldBe Nil
  }
  it should "format a pure string with the given formatting" in {
    val overall = Queue[VBoxElem[Elements]]()
    val formatting =
      RichStringFormatting() -> (_ printed FontWeightCommands.Bold)

    val writeHead = ManuscriptToCodexWriteHead[Elements](
      CodexStyle().copy(paragraphStyling =
        CodexStyle().paragraphStyling.copy(
          formatting = formatting
        )
      ),
      List()
    )
    val elem = "Pure"

    elementToHBox[Elements, ManuscriptToCodexWriteHead[Elements]](
      writeHead,
      elem
    ).unfinishedParagraph should matchPattern {
      case (
            List(
              ContainerHBox(List(PrimitiveHBox(_, _, _, FormattedString(e, f))))
            )
          ) if e == elem && f == formatting =>
    }
  }
  it should "add a track directly" in {
    val overall = Queue[VBoxElem[Elements]]()
    val writeHead = ManuscriptToCodexWriteHead[Elements](CodexStyle(), List())

    elementToHBox[Elements, ManuscriptToCodexWriteHead[Elements]](
      writeHead,
      Track()
    ).unfinishedParagraph should matchPattern {
      case List(PrimitiveHBox(0, 0, 0, Track())) =>
    }
  }
  it should "add a formattedString directly" in {
    val overall = Queue[VBoxElem[Elements]]()
    val writeHead = ManuscriptToCodexWriteHead[Elements](CodexStyle(), List())
    val rsf = RichStringFormatting() -> (_ withSize 24)
    val fString = FormattedString("text", rsf)

    elementToHBox[Elements, ManuscriptToCodexWriteHead[Elements]](
      writeHead,
      fString
    ).unfinishedParagraph should matchPattern {
      case List(ContainerHBox(List(PrimitiveHBox(_, _, _, f))))
          if f == fString =>
    }
  }
  it should "apply transformation when encountering stringAwaitingFormatting" in {
    val overall = Queue[VBoxElem[Elements]]()
    val writeHead = ManuscriptToCodexWriteHead[Elements](CodexStyle(), List())
    val aString = StringAwaitingFormatting("text", _ -> (_ withSize 24))

    elementToHBox[Elements, ManuscriptToCodexWriteHead[Elements]](
      writeHead,
      aString
    ).unfinishedParagraph should matchPattern {
      case List(
            ContainerHBox(
              List(PrimitiveHBox(_, _, _, FormattedString(t, rsf)))
            )
          ) if t == aString.text && rsf.font.pointSize == 24 =>
    }
  }
