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
import druckeryn.Codex.NaiveCodex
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
import druckeryn.BoxAndGlue.finishingPenalty
import druckeryn.Codex.PageTemplate
import druckeryn.Codex.A4Page
import druckeryn.Codex.INTERLINE_DISTANCE
import druckeryn.Codex.fullTemplateA4
import druckeryn.Codex.INTERWORD_GLUE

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

  val setToCodex: PlainTextSource => NaiveCodex[Elements] =
    given Font = font
    (p) =>
      // Step 1: Make a list of paragraphs, themselves HBox lists
      val paragraphs =
        contentsToHBoxes(
          p.contents.toList,
          Queue(),
          Nil
        )
      // Step 2: Arrange those paragraphs into lines
      val brokenLines =
        paragraphs.map(p => breakIntoLines(p, lineLengths = (_) => 300))

      // Step 3: Normalize for final content generation
      val normalizedLines =
        brokenLines.map(
          _.map(l =>
            val hs = normalizeHboxes(
              l,
              font.getHyphenHBox.asInstanceOf[PrimitiveHBox[Elements]]
            )
            // Step 3.5: recombine hboxes into glue-seperated chunks and reset
            val recombinedLine = recombineSpaceSeperated(hs)
            ContainerHBox(recombinedLine)
          ).filter(p => p.hasPrimitiveContent)
        )

      // Step 4: Start inserting lines into pages, starting new pages
      // if no room remains for a line
      val pages: List[A4Page[Elements]] =
        generatePagesFromLines(
          normalizedLines.flatten,
          PageTemplate(List(fullTemplateA4)),
          Nil
        )
      println(pages.reverse.mkString("\n"))

      NaiveCodex[Elements](pages.reverse)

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
      case '.' => Glue(5, 3.5, 0.5)
      case _   => INTERWORD_GLUE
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
      bounds.getHeight().toFloat * 12,
      bounds.getWidth().toFloat * 12,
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
      paragraph: ContainerHBox[A],
      consecutiveDemerit: Float = 3000,
      looseness: Int = 0,
      threshold: Float = 1.26,
      lineLengths: Function[Int, Float]
  ): List[List[HBoxElem[A]]] =
    case class Breakpoint(
        e: Glue[A] | Penalty[A],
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

    def getGlueOrPenalty(i: Int): Glue[A] | Penalty[A] = hboxes(i) match
      case p: Penalty[A] => p
      case g: Glue[A]    => g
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
        val proposedLine = hboxes.slice(a.getIndex + 1, b + 1)
        val adjustmentRatio =
          lineAdjustmentRatio(proposedLine.toList, lineLengths(a.lineNum))

        if (adjustmentRatio < -1 || hboxes(b) == finishingPenalty) then
          toDeactivate.addOne(a)
        if (adjustmentRatio < threshold) then
          feasibleBreaks.addOne((a, proposedLine.toList))
      })

      // Remove inactive nodes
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
    activeNodes.sortBy((b => b.totalDemerits)).headOption match
      case None                   => List()
      case Some(leastDemeritNode) =>
        // Tail to ignore the "initial node"
        val breakIndices =
          leastDemeritNode.followIndices.tail.reverse.map(_ + 1)
        val lines = hboxes.getSubSlices(breakIndices :+ hboxes.size)
        lines

  // Normalize: combine adjacent glue and ensure any broken penalties are replaced with hyphens where appropriate,
  // and strip glue from line endings
  def normalizeHboxes[A](
      hs: List[HBoxElem[A]],
      hyphenBox: PrimitiveHBox[A]
  ): List[HBoxElem[A]] =
    hs match
      case (g1: Glue[_]) :: (g2: Glue[_]) :: hs2 =>
        normalizeHboxes((g1 + g2) :: hs2, hyphenBox)
      case (g: Glue[_]) :: Nil => Nil

      case (Penalty(_, true, _)) :: Nil => List(hyphenBox)
      case (p: Penalty[_]) :: hs2       => normalizeHboxes(hs2, hyphenBox)

      case h :: hs2 => h :: normalizeHboxes(hs2, hyphenBox)
      case Nil      => List()

  @tailrec
  def generatePagesFromLines[A >: String](
      lines: List[ContainerHBox[A]],
      template: PageTemplate,
      pages: List[A4Page[A]]
  ): List[A4Page[A]] =
    lines match
      case Nil => pages
      case l :: ls =>
        pages match
          case Nil =>
            generatePagesFromLines(lines, template, List(A4Page[A](template)))
          case p :: ps if !p.canFit(l, INTERLINE_DISTANCE) =>
            generatePagesFromLines(
              l :: ls,
              template,
              A4Page[A](template) :: p :: ps
            )
          case p :: ps =>
            p.addLine(l, INTERLINE_DISTANCE) match
              case Right(_) => println("TODO Handle this better!"); Nil
              case Left(p)  => generatePagesFromLines(ls, template, p :: ps)

  def recombineSpaceSeperated(
      hboxes: List[HBoxElem[Elements]]
  )(using f: Font): List[HBoxElem[Elements]] = hboxes match
    case h1 :: h2 :: hs =>
      (h1, h2) match
        case (
              PrimitiveHBox(h1, w1, d1, s1: String),
              PrimitiveHBox(h2, w2, d2, s2: String)
            ) =>
          recombineSpaceSeperated(
            wordFragmentToHBox[Elements](s1 + s2, f) :: hs
          )
        case _ => h1 :: recombineSpaceSeperated(h2 :: hs)

    case h1 :: hs => h1 :: recombineSpaceSeperated(hs)
    case Nil      => Nil
