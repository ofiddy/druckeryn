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

  def setToCodex1[M <: Manuscript[Elements, M]](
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

  def setToCodex2[A >: String](
      paragraphs: List[ContainerHBox[A]]
  )(using font: Font): NaiveCodex[A] =
    // // Step 1: Make a list of paragraphs, themselves HBox lists
    // val paragraphs =
    //   contentsToHBoxes(
    //     p.contents.toList,
    //     Queue(),
    //     Nil
    //   )
    // Step 2: Arrange those paragraphs into lines
    val brokenLines =
      paragraphs.map(p => breakIntoLines(p, lineLengths = (_) => 300))

    // Step 3: Normalize for final content generation
    val normalizedLines =
      brokenLines.map(
        _.map(l =>
          val hs = normalizeHboxes(
            l,
            font.getHyphenHBox.asInstanceOf[PrimitiveHBox[A]]
          )
          // Step 3.5: recombine hboxes into glue-seperated chunks and reset
          val recombinedLine = recombineSpaceSeperated(hs)
          ContainerHBox(recombinedLine)
        ).filter(p => p.hasPrimitiveContent)
      )

    // Step 4: Start inserting lines into pages, starting new pages
    // if no room remains for a line
    val pages: List[Page[A]] =
      generatePagesFromLines(
        normalizedLines.flatten,
        PageTemplate(List(fullTemplateA4)),
        Nil,
        CodexPage.apply[A]
      )
    println(pages.reverse.mkString("\n"))

    NaiveCodex[A](pages.reverse)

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

  val press = printToTxt compose setToCharacterStream

  def recombineSpaceSeperated[A >: String](
      hboxes: List[HBoxElem[A]]
  )(using f: Font): List[HBoxElem[A]] = hboxes match
    case h1 :: h2 :: hs =>
      (h1, h2) match
        case (
              PrimitiveHBox(h1, w1, d1, s1: String),
              PrimitiveHBox(h2, w2, d2, s2: String)
            ) =>
          recombineSpaceSeperated(
            wordFragmentToHBox[A](s1 + s2, f) :: hs
          )
        case _ => h1 :: recombineSpaceSeperated(h2 :: hs)

    case h1 :: hs => h1 :: recombineSpaceSeperated(hs)
    case Nil      => Nil

  @tailrec
  def generatePagesFromLines[A](
      lines: List[ContainerHBox[A]],
      template: PageTemplate,
      pages: List[Page[A]],
      newPage: Function[PageTemplate, Page[A]]
  )(using font: Font): List[Page[A]] =
    lines match
      case Nil => pages
      case l :: ls =>
        pages match
          case Nil =>
            generatePagesFromLines(
              lines,
              template,
              List(newPage(template)),
              newPage
            )
          case p :: ps if !p.canFit(l, font.defaultInterlineDistance) =>
            generatePagesFromLines(
              l :: ls,
              template,
              newPage(template) :: p :: ps,
              newPage
            )
          case p :: ps =>
            p.addLine(l, font.defaultInterlineDistance) match
              case Right(_) => println("TODO Handle this better!"); Nil
              case Left(p) =>
                generatePagesFromLines(ls, template, p :: ps, newPage)
