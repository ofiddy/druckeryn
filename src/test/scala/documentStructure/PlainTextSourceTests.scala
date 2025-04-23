package druckeryn.test.documentStructure

import org.scalatest._
import flatspec._
import matchers._
import druckeryn.BoxAndGlue.VBoxElem
import druckeryn.PlainTextSource.Elements
import scala.collection.immutable.Queue
import druckeryn.BoxAndGlue.PrimitiveHBox
import druckeryn.RichText.FormattedString
import druckeryn.RichText.RichStringFormatting
import druckeryn.BookManuscript.BookToCodexWriteHead
import druckeryn.Codex.ManuscriptToCodexWriteHead
import druckeryn.Codex.CodexStyle
import druckeryn.PlainTextSource.elementToHBox
import druckeryn.BoxAndGlue.HBoxElem
import druckeryn.DocumentStructure.BreakElement
import druckeryn.BoxAndGlue.ContainerHBox
import druckeryn.paragraphStyling.ParagraphDefaultStyling
import druckeryn.BoxAndGlue.Paragraph
import druckeryn.BoxAndGlue.finishingGlue
import druckeryn.BoxAndGlue.finishingPenalty
import druckeryn.BoxAndGlue.Glue
import druckeryn.paragraphStyling.ParagraphStyling
import druckeryn.presetFonts.EB_Garamond_Font.eb_garamond_bold_face
import druckeryn.Fonts.Font
import druckeryn.Fonts.FontWeightCommands

class PlainTextSourceSpec extends AnyFlatSpec with should.Matchers:
  "elementToHBox" should "split a paragraph on a BreakElem" in {
    val overall = Queue[VBoxElem[Elements]]()
    val currentParagraph = List[HBoxElem[Elements]](
      PrimitiveHBox(1, 1, 1, FormattedString("Test", RichStringFormatting()))
    )
    val writeHead = ManuscriptToCodexWriteHead[Elements](CodexStyle(), List())

    elementToHBox[Elements, ManuscriptToCodexWriteHead[Elements]](using
      writeHead
    )(BreakElement(0), overall, currentParagraph) should matchPattern {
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
                    PrimitiveHBox(0, 0, 0, BreakElement(0))
                  ) :+ finishingGlue :+ finishingPenalty
                ),
                _
              ),
              Glue(0, 0, 0)
            ),
            Nil,
            writeHead
          ) =>
    }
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

    elementToHBox[Elements, ManuscriptToCodexWriteHead[Elements]](using
      writeHead
    )(elem, overall, Nil) should matchPattern {
      case (
            Nil,
            List(
              ContainerHBox(List(PrimitiveHBox(_, _, _, FormattedString(e, f))))
            ),
            _
          ) if e == elem && f == formatting =>
    }
  }
