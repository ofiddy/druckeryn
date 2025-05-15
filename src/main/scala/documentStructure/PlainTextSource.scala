package druckeryn.documentStructure

import com.lowagie.text.pdf.HyphenationAuto
import com.lowagie.text.pdf.Type3Glyph
import com.lowagie.text.pdf.hyphenation.Hyphenation
import com.lowagie.text.pdf.hyphenation.Hyphenator
import druckeryn.typesettingConstructs.BoxAndGlue.ContainerHBox
import druckeryn.typesettingConstructs.BoxAndGlue.Glue
import druckeryn.typesettingConstructs.BoxAndGlue.HBox
import druckeryn.typesettingConstructs.BoxAndGlue.HBoxElem
import druckeryn.typesettingConstructs.BoxAndGlue.Penalty
import druckeryn.typesettingConstructs.BoxAndGlue.PrimitiveHBox
import druckeryn.typesettingConstructs.BoxAndGlue.finishingGlue
import druckeryn.typesettingConstructs.BoxAndGlue.finishingPenalty
import druckeryn.typesettingConstructs.BoxAndGlue.isBreakpoint
import druckeryn.typesettingConstructs.BoxAndGlue.lineAdjustmentRatio
import druckeryn.typesettingConstructs.BoxAndGlue.lineBadness
import druckeryn.typesettingConstructs.BoxAndGlue.normalizeHboxes
import druckeryn.typesettingConstructs.BoxAndGlue.totalShrink
import druckeryn.typesettingConstructs.BoxAndGlue.totalStretch
import druckeryn.typesettingConstructs.BoxAndGlue.totalWidth
import druckeryn.typesettingConstructs.BoxAndGlue.wordFragmentToHBox
import druckeryn.typesettingConstructs.CharacterStream.CharacterStream
import druckeryn.typesettingConstructs.Codex.CodexPage
import druckeryn.documentStructure.DocumentStructure.Manuscript
import druckeryn.documentStructure.DocumentStructure.paragraphsToCodex
import druckeryn.font.Fonts.Font
import druckeryn.util.IndexedSeqUtilities.getSubSlices
import druckeryn.util.StringUtilities.getSubStrings
import druckeryn.mediumCompilers.TxtCompiler.printToTxt
import druckeryn.typesettingConstructs.Page
import druckeryn.typesettingConstructs.Page.Page

import java.awt.font.FontRenderContext
import java.awt.font.GlyphVector
import java.awt.geom.AffineTransform
import scala.annotation.tailrec
import scala.collection.immutable.Queue
import scala.collection.mutable
import scala.collection.mutable.ArrayBuffer
import druckeryn.documentStructure.RichText.FormattedString
import druckeryn.documentStructure.RichText.formattedStringToHBoxes
import druckeryn.documentStructure.RichText.RichStringFormatting
import druckeryn.typesettingConstructs.InspectionElements.StringInspector
import druckeryn.typesettingConstructs.InspectionElements.Track
import druckeryn.typesettingConstructs.BoxAndGlue.VBoxElem
import druckeryn.documentStructure.DocumentStructure.manuscriptToCharacterStream
import druckeryn.documentStructure.DocumentStructure.ElementToHBoxSetter
import druckeryn.documentStructure.DocumentStructure.manuscriptToCodex
import druckeryn.documentStructure.DocumentStructure.BreakElement
import druckeryn.typesettingConstructs.Codex.CodexStyle
import druckeryn.typesettingConstructs.TextAlignment._
import druckeryn.typesettingConstructs.BoxAndGlue.Paragraph
import druckeryn.typesettingConstructs.ParagraphStyling
import druckeryn.typesettingConstructs.Codex.CodexStyleWriteHead
import druckeryn.typesettingConstructs.Codex.ManuscriptToCodexWriteHead
import druckeryn.documentStructure.DocumentStructure.ManuscriptContentsWriteHead
import druckeryn.documentStructure.RichText.StringAwaitingFormatting
import druckeryn.typesettingConstructs.InspectionElements.StringInspector
import druckeryn.documentStructure.DocumentStructure.ElementSetterWriteHead
import druckeryn.typesettingConstructs.DslAdditions.addingParagraph
import druckeryn.documentStructure.RichText.<#
import druckeryn.typesettingConstructs.BoxAndGlue.VerticalSpace
import scala.reflect.Typeable
import scala.reflect.TypeTest

object PlainTextSource:
  type Elements = BreakElement | String | StringInspector | Track |
    FormattedString | StringAwaitingFormatting
  given [A: Typeable]: Typeable[A | Elements] with
    def unapply(x: Any): Option[x.type & (A | Elements)] = x match
      case a: A        => summon[Typeable[A]].unapply(x)
      case b: Elements => summon[Typeable[Elements]].unapply(x)
      case _           => None

  class PlainTextSource[A: Typeable, P <: PlainTextSource[A, P]]
      extends Manuscript[A | Elements, P]:
    this: P =>
    def defaultStyle = CodexStyle()

  class PlainTextConcrete[A: Typeable]
      extends PlainTextSource[A, PlainTextConcrete[A]]
  type TextResult[A] = PlainTextSource[A, PlainTextConcrete[A]]

  def defaultCodexSet(cs: ManuscriptToCodexWriteHead[Elements]) =
    manuscriptToCodex[Elements, ManuscriptToCodexWriteHead[Elements]](
      elementToHBox[Elements, ManuscriptToCodexWriteHead[Elements]]
    )

  def elementToHBox[
      A >: Elements <: AnyRef,
      P <: CodexStyleWriteHead[A, P] & ManuscriptContentsWriteHead[A] &
        ElementSetterWriteHead[A, P]
  ]: ElementToHBoxSetter[Elements, A, P] =
    (wh, x) =>
      x match

        case BreakElement(size) =>
          given ps: ParagraphStyling = wh.getCodexWriteHead.paragraphStyling
          wh updatingSetting (_ addingParagraph (wh.unfinishedParagraph :+ PrimitiveHBox(
            0,
            0,
            0,
            BreakElement(size)
          )) withSpaceAfter VerticalSpace(
            size,
            Some(ps)
          )) startingNewParagraphWith Nil

        case (s: String) =>
          wh :++ (s <# wh.getCodexWriteHead.paragraphStyling.formatting)
            .setAmong[A]

        case StringInspector(t, f) =>
          val locationString = for
            c <- wh.previousCodexSetting
            s <- f(c)
          yield s
          if locationString.isDefined then
            wh :++ (locationString.get <# wh.currentFormatting).setAmong[A]
          else wh

        case (t: Track) =>
          wh :+ PrimitiveHBox(0, 0, 0, t)

        case f: FormattedString =>
          wh :++ f.setAmong

        case StringAwaitingFormatting(text, transformer) =>
          wh :++ (text <# transformer(wh.currentFormatting)).setAmong[A]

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
