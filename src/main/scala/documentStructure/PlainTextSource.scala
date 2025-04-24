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
import druckeryn.BoxAndGlue.finishingGlue
import druckeryn.BoxAndGlue.finishingPenalty
import druckeryn.BoxAndGlue.isBreakpoint
import druckeryn.BoxAndGlue.lineAdjustmentRatio
import druckeryn.BoxAndGlue.lineBadness
import druckeryn.BoxAndGlue.normalizeHboxes
import druckeryn.BoxAndGlue.totalShrink
import druckeryn.BoxAndGlue.totalStretch
import druckeryn.BoxAndGlue.totalWidth
import druckeryn.BoxAndGlue.wordFragmentToHBox
import druckeryn.CharacterStream.CharacterStream
import druckeryn.Codex.CodexPage
import druckeryn.Codex.leftCol
import druckeryn.DocumentStructure.Manuscript
import druckeryn.DocumentStructure.paragraphsToCodex
import druckeryn.Fonts.Font
import druckeryn.IndexedSeqUtilities.getSubSlices
import druckeryn.StringUtilities.getSubStrings
import druckeryn.TxtCompiler.printToTxt
import typesettingConstructs.Page
import typesettingConstructs.Page.Page

import java.awt.font.FontRenderContext
import java.awt.font.GlyphVector
import java.awt.geom.AffineTransform
import scala.annotation.tailrec
import scala.collection.immutable.Queue
import scala.collection.mutable
import scala.collection.mutable.ArrayBuffer
import druckeryn.RichText.FormattedString
import druckeryn.RichText.formattedStringToHBoxes
import druckeryn.RichText.RichStringFormatting
import druckeryn.InspectionElements.StringInspector
import druckeryn.InspectionElements.Track
import druckeryn.BoxAndGlue.VBoxElem
import druckeryn.DocumentStructure.manuscriptToCharacterStream
import druckeryn.DocumentStructure.ElementToHBoxSetter
import druckeryn.DocumentStructure.manuscriptToCodex
import druckeryn.DocumentStructure.BreakElement
import druckeryn.Codex.CodexStyle
import druckeryn.paragraphStyling.TextAlignment._
import druckeryn.BoxAndGlue.Paragraph
import druckeryn.paragraphStyling.ParagraphStyling
import druckeryn.Codex.TwoColumnPageWithNumbers
import druckeryn.Codex.CodexStyleWriteHead
import druckeryn.Codex.ManuscriptToCodexWriteHead
import druckeryn.DocumentStructure.ManuscriptContentsWriteHead
import druckeryn.RichText.StringAwaitingFormatting
import druckeryn.InspectionElements.StringInspector

object PlainTextSource:
  type Elements = BreakElement | String | StringInspector | Track |
    FormattedString | StringAwaitingFormatting
  class PlainTextSource[A, P <: PlainTextSource[A, P]]
      extends Manuscript[A | Elements, P]:
    this: P =>
    def defaultStyle = CodexStyle()

  class PlainTextConcrete[A] extends PlainTextSource[A, PlainTextConcrete[A]]
  type TextResult[A] = PlainTextSource[A, PlainTextConcrete[A]]

  def defaultCodexSet(cs: ManuscriptToCodexWriteHead[Elements]) =
    manuscriptToCodex[Elements, ManuscriptToCodexWriteHead[Elements]](
      elementToHBox[Elements, ManuscriptToCodexWriteHead[Elements]]
    )

  def elementToHBox[
      A >: Elements <: AnyRef,
      P <: CodexStyleWriteHead[A, P] & ManuscriptContentsWriteHead[A]
  ]: ElementToHBoxSetter[Elements, A, P] =
    pts ?=>
      (x, overall, currentParagraph) =>
        x match

          case BreakElement(size) =>
            (
              overall enqueue Paragraph(
                ContainerHBox(
                  (currentParagraph :+ PrimitiveHBox(
                    0,
                    0,
                    0,
                    BreakElement(size)
                  )) :+ finishingGlue :+ finishingPenalty
                ),
                ParagraphStyling()
              ) enqueue Glue(size, 0, 0),
              List(),
              pts
            )

          case (s: String) =>
            (
              overall,
              formattedStringToHBoxes[A](
                currentParagraph,
                s,
                pts.getCodexWriteHead.paragraphStyling.formatting
              ),
              pts
            )

          case StringInspector(t, f) =>
            val locationString = for
              c <- pts.previousCodexSetting
              s <- f(c)
            yield s
            (
              overall,
              if locationString.isDefined then
                formattedStringToHBoxes[A](
                  currentParagraph,
                  locationString.get,
                  pts.getCodexWriteHead.paragraphStyling.formatting
                )
              else currentParagraph,
              pts
            )

          case (t: Track) =>
            (overall, currentParagraph :+ PrimitiveHBox(0, 0, 0, t), pts)

          case FormattedString(t, f) =>
            (overall, formattedStringToHBoxes[A](currentParagraph, t, f), pts)

          case StringAwaitingFormatting(text, transformer) =>
            val currentFormatting =
              pts.getCodexWriteHead.paragraphStyling.formatting
            (
              overall,
              formattedStringToHBoxes[A](
                currentParagraph,
                text,
                transformer(currentFormatting)
              ),
              pts
            )

  def defaultCharacterStreamSet =
    manuscriptToCharacterStream[Elements, PlainTextConcrete[Nothing]](
      ptsElementsToContentElements
    )

  val ptsElementsToContentElements = (e: Elements) =>
    e match
      case b: BreakElement                => List(b)
      case s: String                      => List(s)
      case FormattedString(s, _)          => List(s)
      case StringInspector(_, _)          => List("")
      case Track()                        => List("")
      case StringAwaitingFormatting(s, _) => List(s)

  val defaultTextPress = printToTxt compose defaultCharacterStreamSet
