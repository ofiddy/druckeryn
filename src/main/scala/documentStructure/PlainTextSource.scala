package druckeryn

import druckeryn.ContentElements.TextElement
import druckeryn.ContentElements.BreakElement
import druckeryn.CharacterStream.CharacterStream
import scala.collection.mutable.ArrayBuffer
import druckeryn.DocumentStructure.Manuscript
import druckeryn.DocumentStructure.Manuscript
import druckeryn.TxtCompiler.printToTxt
import druckeryn.ContentElements.PageInspectionElement
import druckeryn.BoxAndGlue.ContainerHBox
import druckeryn.Codex.CodexStructure
import druckeryn.BoxAndGlue.HBox
import scala.collection.immutable.Queue
import scala.annotation.tailrec
import druckeryn.BoxAndGlue.HBoxElem
import druckeryn.BoxAndGlue.finishingGlue
import druckeryn.BoxAndGlue.interwordGlue
import druckeryn.BoxAndGlue.PrimitiveHBox
import com.lowagie.text.pdf.HyphenationAuto
import com.lowagie.text.pdf.hyphenation.Hyphenator
import druckeryn.StringUtilities.getSubStrings
import druckeryn.IndexedSeqUtilities.getSubSlices
import druckeryn.Font.Font
import druckeryn.Font.eb_garamond_regular
import com.lowagie.text.pdf.Type3Glyph
import java.awt.font.GlyphVector
import java.awt.font.FontRenderContext
import java.awt.geom.AffineTransform
import druckeryn.BoxAndGlue.Glue
import com.lowagie.text.pdf.hyphenation.Hyphenation
import druckeryn.BoxAndGlue.Penalty
import druckeryn.BoxAndGlue.totalWidth
import druckeryn.BoxAndGlue.totalShrink
import druckeryn.BoxAndGlue.totalStretch
import druckeryn.BoxAndGlue.isBreakpoint
import scala.collection.mutable
import druckeryn.BoxAndGlue.isPenalty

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

  val setToCodex: PlainTextSource => CodexStructure[Elements] =
    (p) =>
      // Step 1: Make a list of paragraphs, themselves HBox lists
      val paragraphs =
        contentsToHBoxes(
          p.contents.toList,
          Queue(),
          Nil
        )
      // println(paragraphs.map(p => p.toString() + "\nPARAGRAPH END\n"))
      // Step 2: Arrange those paragraphs into pages
      // TODO
      val brokenLines =
        paragraphs.map(p => breakIntoLines(p, lineLengths = (_) => 30))
      ???

  @tailrec
  def contentsToHBoxes(
      xs: List[Elements],
      overall: Queue[ContainerHBox[Elements]],
      currentParagraph: List[HBoxElem[Elements]]
  ): List[ContainerHBox[Elements]] = xs match

    case (x: BreakElement) :: xs2 =>
      contentsToHBoxes(
        xs2,
        overall enqueue ContainerHBox(
          currentParagraph :+ finishingGlue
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
        currentParagraph :+ finishingGlue
      )).toList

  def stringToHBoxes[A >: String](s: String): List[HBoxElem[A]] =
    // 1: Split the strings into words (including grammar)
    // 2: Proccess each word into lists of characters and penalties/potential breakpoints
    // 3: Then add the appropriate glue at the end of each word (changes based on ending punctuation).
    // Trim to ensure no leading/trailing whitespace
    s.trim
      .split(" ")
      .toList
      .map(wordToHBox[A])
      .map(addFinalCharGlue)

  // Takes a single word and creates a single HBox to encompass its glyphs AND PENALTIES
  // Returns (HBox‚ Final character in the word)
  def wordToHBox[A >: String](w: String): (HBox[A], Character) =
    Hyphenator.setHyphenDir("hyphendir")
    val hyphenator = new Hyphenator("en", "GB", 2, 2);
    val hyphenPoints = hyphenator.hyphenate(w) match
      case null => Nil
      case h: Hyphenation =>
        (0 :: (h.getHyphenationPoints().toList)) :+ w.length()
    // Taking a word-fragment approach means the measurements will be slightly off w.r.t. ligatures
    // and kerning should those be across penalties. In addition, re-glyphing will be needed in
    // the final render - which should restore these artifacts.
    val wordFragments = w.getSubStrings(hyphenPoints)
    val subBoxes = wordFragments.map(s => wordFragmentToHBox[A](s, font))
    val penaltiesApplied = intersperseHBoxesWithPenalties(subBoxes)
    (ContainerHBox(penaltiesApplied), w.last)

  // Adds the appropriate glue to the HBox based on its final character
  def addFinalCharGlue[A >: String](h: HBox[A], c: Character): HBox[A] =
    val glue: Glue[A] = c match
      case '.' => Glue(5, 5.5, 0.5)
      case _   => interwordGlue
    h match
      case PrimitiveHBox(height, width, depth, contents) =>
        ContainerHBox(List(h, glue))
      case ContainerHBox(contents) => ContainerHBox(contents :+ glue)

  def wordFragmentToHBox[A >: String](s: String, f: Font): HBox[A] =
    val awtFont = f.getAwtFont
    val ctx = new FontRenderContext(new AffineTransform(), true, true)
    val glyphs =
      awtFont.layoutGlyphVector(ctx, s.toCharArray(), 0, s.length(), 0)
    val bounds = glyphs.getVisualBounds()
    PrimitiveHBox[A](
      bounds.getHeight().toFloat,
      bounds.getWidth().toFloat,
      0,
      s
    )

  def intersperseHBoxesWithPenalties[A](hs: List[HBox[A]]): List[HBoxElem[A]] =
    hs match
      case h1 :: h2 :: hs2 =>
        h1 :: Penalty(50, true, 1) :: intersperseHBoxesWithPenalties(h2 :: hs2)
      case h :: Nil => List(h)
      case Nil      => Nil

  val press = printToTxt compose setToCharacterStream

  // Calculates r_i as dictated in the Knuth-Plass algorithm
  def lineAdjustmentRatio(
      contents: List[HBoxElem[?]],
      desiredLineLength: Float
  ): Float =
    val width = totalWidth(contents)
    val shrink = totalShrink(contents)
    val stretch = totalStretch(contents)
    if (width > desiredLineLength)
      (desiredLineLength - width) / shrink
    else
      (desiredLineLength - width) / stretch

  def lineBadness(lineAdjustmentRatio: Float): Float =
    if lineAdjustmentRatio < -1 then Integer.MAX_VALUE
    else 100 * math.pow(math.abs(lineAdjustmentRatio), 3).toFloat

  // Implements the Knuth-Plass linebreaking algorithm on a single arbirtarily long ContainerHBox.
  // Initial values taken from the TeX algorithm used for the TeXbook
  // This is a disgusting and non-functional version
  // TODO: Groundbreaking awesome functional version
  // TODO: Two passes, first without hyphenation
  def breakIntoLines[A](
      paragraph: ContainerHBox[?],
      consecutiveDemerit: Float = 3000,
      looseness: Int = 0,
      threshold: Float = 1.26,
      lineLengths: Function[Int, Float]
  ): List[List[HBoxElem[?]]] =
    case class Breakpoint(
        e: Glue[?] | Penalty[?],
        lineNum: Int,
        totalDemerits: Float,
        index: Option[Int],
        previous: Option[
          Breakpoint
        ] // If None, then this is the beginning "Node"
    ):
      def getIndex = index.getOrElse(-1)
      def followIndices: List[Int] = previous match
        case None    => List(getIndex)
        case Some(b) => getIndex :: b.followIndices

    val hboxes = paragraph.contents.flatMap(_.flattenedContents).toIndexedSeq

    def getGlueOrPenalty(i: Int): Glue[?] | Penalty[?] = hboxes(i) match
      case p: Penalty[_] => p
      case g: Glue[_]    => g
      case _             => ??? // TODO: Handle this nicer

    val activeNodes =
      mutable.ArrayBuffer[Breakpoint](
        Breakpoint(Glue(0, 0, 0), 0, 0, None, None)
      ) // -1 is the initial "active" position

    val breakpointIndices =
      hboxes.filter(isBreakpoint).map(b => hboxes.indexWhere(h => h eq b))

    breakpointIndices.foreach(b => {
      val feasibleBreaks =
        mutable.ArrayBuffer[(Breakpoint, List[HBoxElem[?]])]()
      val toDeactivate = mutable.ArrayBuffer[Breakpoint]()

      activeNodes.foreach(a => {
        val proposedLine = hboxes.slice(a.getIndex + 1, b)
        val adjustmentRatio =
          lineAdjustmentRatio(proposedLine.toList, lineLengths(a.lineNum))

        if (adjustmentRatio < -1) then toDeactivate.addOne(a)
        else if (adjustmentRatio < threshold) then
          feasibleBreaks.addOne((a, proposedLine.toList))
      })

      activeNodes --= toDeactivate
      val demeritedBreaks = feasibleBreaks.map((a, l) => {
        val r = lineAdjustmentRatio(l, lineLengths(a.lineNum))
        val badness = lineBadness(r)
        val additionalDemerit = hboxes(b) match
          case Penalty(value, consequentTag, _) =>
            if value >= 0 then Math.pow(1 + badness + value, 2)
            else if value != Integer.MIN_VALUE then
              Math.pow(1 + badness, 2) - Math.pow(value, 2)
            else Math.pow(1 + badness, 2)
          // TODO: Rage against adjacent demerits

          case _ => Math.pow(1 + badness, 2)
        (a, additionalDemerit.floatValue + a.totalDemerits)
      })
      // Select the break with the fewest total demerits
      demeritedBreaks.sortBy((_, d) => d).headOption match
        case Some((a, d)) =>
          val newActive =
            Breakpoint(getGlueOrPenalty(b), a.lineNum + 1, d, Some(b), Some(a))
          activeNodes.addOne(newActive)

        case None =>
    })

    println("\n\n\nEND LOOP\n\n\n")
    activeNodes.sortBy((b => b.totalDemerits)).headOption match
      case None                   => List()
      case Some(leastDemeritNode) =>
        // Tail to ignore the "initial node"
        val breakIndices =
          leastDemeritNode.followIndices.tail.reverse.map(_ + 1)
        val lines = hboxes.getSubSlices(breakIndices :+ hboxes.size)
        lines
          .foreach(l =>
            print(l)
            println(
              // s":  ${totalWidth(l.filterNot(isPenalty))} shrinking ${{ totalShrink(l.filterNot(isPenalty)) }}"
              s":    ${{ lineBadness(lineAdjustmentRatio(l, 30)) }}"
            )
          )
        lines
