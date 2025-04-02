package druckeryn

import com.lowagie.text.pdf.HyphenationAuto
import com.lowagie.text.pdf.Type3Glyph
import com.lowagie.text.pdf.hyphenation.Hyphenation
import com.lowagie.text.pdf.hyphenation.Hyphenator
import druckeryn.BoxAndGlue.ContainerHBox
import druckeryn.BoxAndGlue.Glue
import druckeryn.BoxAndGlue.HBox
import druckeryn.BoxAndGlue.HBoxElem
import druckeryn.BoxAndGlue.Penalty
import druckeryn.BoxAndGlue.PrimitiveHBox
import druckeryn.BoxAndGlue.breakIntoLines
import druckeryn.BoxAndGlue.finishingGlue
import druckeryn.BoxAndGlue.finishingPenalty
import druckeryn.BoxAndGlue.interwordGlue
import druckeryn.BoxAndGlue.isBreakpoint
import druckeryn.BoxAndGlue.isPenalty
import druckeryn.BoxAndGlue.lineAdjustmentRatio
import druckeryn.BoxAndGlue.lineBadness
import druckeryn.BoxAndGlue.normalizeHboxes
import druckeryn.BoxAndGlue.stringToHBoxes
import druckeryn.BoxAndGlue.totalShrink
import druckeryn.BoxAndGlue.totalStretch
import druckeryn.BoxAndGlue.totalWidth
import druckeryn.BoxAndGlue.wordFragmentToHBox
import druckeryn.CharacterStream.CharacterStream
import druckeryn.Codex.CodexPage
import druckeryn.Codex.NaiveCodex
import druckeryn.Codex.PageTemplate
import druckeryn.Codex.fullTemplateA4
import druckeryn.ContentElements.BreakElement
import druckeryn.ContentElements.PageInspectionElement
import druckeryn.ContentElements.TextElement
import druckeryn.DocumentStructure.Manuscript
import druckeryn.Font.Font
import druckeryn.Font.eb_garamond_regular
import druckeryn.IndexedSeqUtilities.getSubSlices
import druckeryn.StringUtilities.getSubStrings
import druckeryn.TxtCompiler.printToTxt

import java.awt.font.FontRenderContext
import java.awt.font.GlyphVector
import java.awt.geom.AffineTransform
import scala.annotation.tailrec
import scala.collection.immutable.Queue
import scala.collection.mutable
import scala.collection.mutable.ArrayBuffer
import typesettingConstructs.Page.Page
import typesettingConstructs.Page
import druckeryn.DocumentStructure.setToCodex2

object PlainTextSource:
  type Elements = String | BreakElement | PageInspectionElement
  class PlainTextSource extends Manuscript[Elements, PlainTextSource]

  val font = eb_garamond_regular

  val setToCharacterStream: PlainTextSource => CharacterStream[Elements] =
    (p) =>
      CharacterStream(
        p.contents.toList
          .flatMap(_ match
            case s: String                => List(TextElement(s))
            case b: BreakElement          => List(b)
            case p: PageInspectionElement => Nil
          )
      )

  val press = printToTxt compose setToCharacterStream

  def setToCodex[M <: Manuscript[Elements, M]](
      p: Manuscript[Elements, M]
  ): NaiveCodex[Elements] =
    given Font = font
    // Step 1: Make a list of paragraphs, themselves HBox lists
    val paragraphs =
      contentsToHBoxes(
        p.contents.toList,
        Queue(),
        Nil
      )
    setToCodex2(paragraphs)

  @tailrec
  def contentsToHBoxes(
      xs: List[Elements],
      overall: Queue[ContainerHBox[Elements]],
      currentParagraph: List[HBoxElem[Elements]]
  )(using Font): List[ContainerHBox[Elements]] = xs match

    case (x: BreakElement) :: xs2 =>
      contentsToHBoxes(
        xs2,
        overall enqueue ContainerHBox(
          currentParagraph :+ finishingGlue :+ finishingPenalty
        ),
        List()
      )

    case (x: PageInspectionElement) :: xs2 =>
      contentsToHBoxes(
        xs2,
        overall,
        PrimitiveHBox(0, 0, 0, x) :: currentParagraph
      )

    case (x: String) :: xs2 =>
      contentsToHBoxes(
        xs2,
        overall,
        currentParagraph ++ stringToHBoxes[Elements](x)
      )

    case Nil =>
      (overall enqueue ContainerHBox(
        currentParagraph :+ finishingGlue :+ finishingPenalty
      )).toList
