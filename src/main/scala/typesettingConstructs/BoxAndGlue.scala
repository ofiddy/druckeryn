package druckeryn.typesettingConstructs

import java.awt.font.GlyphVector
import scala.compiletime.ops.boolean
import java.awt.font.FontRenderContext
import com.lowagie.text.pdf.hyphenation.Hyphenator
import com.lowagie.text.pdf.hyphenation.Hyphenation
import druckeryn.util.StringUtilities.getSubStrings
import druckeryn.font.Fonts.Font
import java.awt.geom.AffineTransform
import scala.collection.mutable
import druckeryn.util.IndexedSeqUtilities.getSubSlices
import scala.annotation.tailrec
import druckeryn.documentStructure.RichText.FormattedString
import druckeryn.typesettingConstructs.TextAlignment
import druckeryn.typesettingConstructs.ParagraphStyling
import druckeryn.util.SmallCaps.toSmallCaps
import druckeryn.util.ListUtilities.splitByDelimiter
import scala.reflect.Typeable
import druckeryn.util.TypeTestHelpers.IterableTypeable
import scala.util.NotGiven

object BoxAndGlue:
  // Stores all elements within it as a list of boxes, glue, or penalties
  // Implements the Knuth-Liang-Plass algorithms
  sealed trait HBoxElem[+A: Typeable]:
    def flattenedContents: List[HBoxElem[A]] = List(this)
    def prettyPrint: String
  given [A: Typeable]: Typeable[HBoxElem[A]] with
    def unapply(x: Any): Option[x.type & HBoxElem[A]] = x match
      case h: HBoxElem[?] => {
        h match
          case summon[Typeable[PrimitiveHBox[A]]](_) =>
            Some(x.asInstanceOf[x.type & HBoxElem[A]])
          case Glue(_, _, _) => Some(x.asInstanceOf[x.type & HBoxElem[A]])
          case summon[Typeable[Penalty[A]]](_) =>
            Some(x.asInstanceOf[x.type & HBoxElem[A]])
          case summon[Typeable[ContainerHBox[A]]](_) =>
            Some(x.asInstanceOf[x.type & HBoxElem[A]])
          case _ => None
      }
      case _ => None

  sealed trait HBox[+A] extends HBoxElem[A]:
    def height: Float
    def width: Float
    def depth: Float

  // For single glyphs or inseperable glyph strings: atomic but not necessarily single
  case class PrimitiveHBox[A: Typeable](
      height: Float,
      width: Float,
      depth: Float,
      contents: A
  ) extends HBox[A]:
    override def prettyPrint = contents.toString()
  // override def toString(): String = contents.toString()

  given [A: Typeable]: Typeable[PrimitiveHBox[A]] with
    def unapply(x: Any): Option[x.type & PrimitiveHBox[A]] = x match
      case PrimitiveHBox(_, _, _, _: A) =>
        Some(x.asInstanceOf[x.type & PrimitiveHBox[A]])
      case _ => None

  case class Glue(ideal: Float, shrink: Float, stretch: Float)(
      val format: Option[ParagraphStyling] = None
  ) extends HBoxElem(using
        druckeryn.util.TypeTestHelpers.given_Typeable_Nothing
      )
      with VBoxElem:
    // override def toString(): String = " "
    def +(g: Glue): Glue = Glue(
      this.ideal + g.ideal,
      this.shrink + g.shrink,
      this.stretch + g.stretch
    )
    override def prettyPrint = " "
    infix def withStyle(style: ParagraphStyling) =
      this.copy()(format = Some(style))

    def keepBg(using ps: ParagraphStyling) = copy()(Some(ps))

  object Glue:
    def apply(ideal: Float, shrink: Float, stretch: Float): Glue =
      Glue(ideal, shrink, stretch)(None)

  case class Penalty[A: Typeable](
      value: Int,
      consequentTag: Boolean,
      insertionHBox: Option[PrimitiveHBox[A]] = None
  ) extends HBoxElem[A]:
    override def prettyPrint = ""

  given [A: Typeable]: Typeable[Penalty[A]] with
    def unapply(x: Any): Option[x.type & Penalty[A]] = x match
      case p: Penalty[?] if p.insertionHBox.forall {
            _ match
              case summon[Typeable[PrimitiveHBox[A]]](_) => true
              case _                                     => false
          } =>
        Some(x.asInstanceOf[x.type & Penalty[A]])
      case _ => None

  case class ContainerHBox[A: Typeable](contents: List[HBoxElem[A]])
      extends HBox[A]:
    lazy val height: Float =
      contents
        .collect {
          case p: PrimitiveHBox[_] => p.height
          case c: ContainerHBox[_] => c.height
        }
        .maxOption
        .getOrElse(0)

    lazy val width: Float = contents
      .collect {
        case p: PrimitiveHBox[_] => p.width
        case c: ContainerHBox[_] => c.width
        case g: Glue             => g.ideal
        case p: Penalty[_]       => 0
      }
      .sum()

    lazy val depth: Float = contents
      .collect {
        case p: PrimitiveHBox[_] => p.depth
        case c: ContainerHBox[_] => c.depth
      }
      .maxOption
      .getOrElse(0)
    override def prettyPrint: String =
      contents.flatMap(c => c.prettyPrint).mkString

    def overallHeightNeeded = height + depth

    override lazy val flattenedContents: List[HBoxElem[A]] =
      contents.map(hb => hb.flattenedContents).flatten

    lazy val memoTotalStretch = totalStretch(contents)
    lazy val memoTotalShrink = totalShrink(contents)

    def hasPrimitiveContent: Boolean = contents.exists(_ match
      case _: PrimitiveHBox[?] => true
      case c: ContainerHBox[?] => c.hasPrimitiveContent
      case _                   => false
    )

  given [A: Typeable]: Typeable[ContainerHBox[A]] with
    def unapply(x: Any): Option[x.type & ContainerHBox[A]] = x match
      case ContainerHBox(contents) if contents.forall {
            _ match
              case summon[Typeable[HBoxElem[A]]](_) => true
              case _                                => false
          } =>
        Some(x.asInstanceOf[x.type & ContainerHBox[A]])
      case _ => None

  sealed trait VBoxElem[+A]

  case class Paragraph[A: Typeable](
      contents: ContainerHBox[A],
      styling: ParagraphStyling
  ) extends VBoxElem[A]
  given [A: Typeable]: Typeable[Paragraph[A]] with
    def unapply(x: Any): Option[x.type & Paragraph[A]] = x match
      case Paragraph(summon[Typeable[ContainerHBox[A]]](_), _) =>
        Some(x.asInstanceOf[x.type & Paragraph[A]])
      case _ => None

  case class KeepWith() extends VBoxElem

  case class TableRow[A: Typeable](
      unsetCols: List[(Paragraph[A], Float => Float)],
      styling: TableRowStyling
  ) extends VBoxElem[A]
  given [A: Typeable]: Typeable[TableRow[A]] with
    def unapply(x: Any): Option[x.type & TableRow[A]] =
      given lptt: Typeable[List[Paragraph[A]]] =
        IterableTypeable[Paragraph[A], List[Paragraph[A]]]
      x match
        case TableRow(lptt_f, _) if lptt.unapply(lptt_f.unzip._1).isDefined =>
          Some(x.asInstanceOf[x.type & TableRow[A]])
        case _ => None

  def finishingGlue: Glue = Glue(0, 0, 100000)

  def finishingPenalty[A: Typeable]: Penalty[A] =
    Penalty(Integer.MIN_VALUE, false)

  def totalWidth(bs: Iterable[HBoxElem[?]]): Float = bs
    .map(b =>
      b match
        case Glue(ideal, _, _) => ideal
        case p: Penalty[?]     => 0
        case h: HBox[?]        => h.width
    )
    .sum()

  def totalShrink(bs: Iterable[HBoxElem[?]]): Float = bs
    .map(b =>
      b match
        case c: ContainerHBox[?] => c.memoTotalShrink
        case Glue(_, shrink, _)  => shrink
        case _                   => 0
    )
    .sum()

  def totalStretch(bs: Iterable[HBoxElem[?]]): Float = bs
    .map(b =>
      b match
        case c: ContainerHBox[?] => c.memoTotalStretch
        case Glue(_, _, stretch) => stretch
        case _                   => 0
    )
    .sum()

  def isBreakpoint(b: HBoxElem[?]): Boolean = b match
    case _: Glue       => true
    case _: Penalty[?] => true
    case _             => false

  def GuaranteedVerticalSpaceAbove[A](space: Float)(using
      NotGiven[ParagraphStyling]
  ) = Glue(space, space, 0)
  def GuaranteedVerticalSpaceAboveStyle[A](space: Float)(using
      s: ParagraphStyling
  ) = Glue(space, space, 0)(Some(s))

  def SectionBreak(using NotGiven[ParagraphStyling]) =
    Glue(0, 0, Integer.MAX_VALUE)
  def SectionBreakStyle(using s: ParagraphStyling) =
    Glue(0, 0, Integer.MAX_VALUE)(Some(s))
  // def SectionBreak(using NotGiven[ParagraphStyling]) = Glue(0, 0, Integer.MAX_VALUE)
  // def SectionBreak(using s: ParagraphStyling) = Glue(0, 0, Integer.MAX_VALUE)(Some(s))

  def EmptyGlue = Glue(0, 0, 0)

  def VerticalSpace(space: Float)(using ng: NotGiven[ParagraphStyling]) =
    Glue(space, 0, 0)
  def VerticalSpaceStyle(space: Float)(using style: ParagraphStyling) =
    Glue(space, 0, 0)(Some(style))

  // Takes a single word and creates a single HBox to encompass its glyphs AND PENALTIES
  def wordToHBox[A >: FormattedString: Typeable](
      s: FormattedString
  ): HBox[A] =
    Hyphenator.setHyphenDir("hyphendir")
    val FormattedString(w, f) = s
    ContainerHBox(
      if w.isEmpty then Nil
      else
        val hyphenator = new Hyphenator("en", "GB", 2, 2);
        val hyphenPoints = hyphenator.hyphenate(w) match
          case null => Nil
          case h: Hyphenation =>
            (0 :: (h.getHyphenationPoints().toList)) :+ w.length()
        // Taking a word-fragment approach means the measurements will be slightly off w.r.t. ligatures
        // and kerning should those be across penalties. In addition, re-glyphing will be needed in
        // the final render - which should restore these artifacts.
        val SPLIT_AND_INCLUDE_HYPHEN = "(?<=(-|/))"
        val wordFragments =
          w.getSubStrings(hyphenPoints)
            .flatMap(s => s.split((SPLIT_AND_INCLUDE_HYPHEN)))
            .map(_.mkString)
        val subBoxes =
          wordFragments.map(s => wordFragmentToHBox[A](FormattedString(s, f)))
        intersperseHBoxesWithPenalties(subBoxes, f.font)
    )

  def wordFragmentToHBox[A >: FormattedString: Typeable](
      s: FormattedString
  ): PrimitiveHBox[A] =
    val awtFont = s.formatting.font.getAwtFont
    val ctx = new FontRenderContext(new AffineTransform(), true, true)
    val text = if s.formatting.smallCaps then toSmallCaps(s.text) else s.text
    val glyphs =
      awtFont.layoutGlyphVector(
        ctx,
        text.toCharArray(),
        0,
        s.text.length(),
        0
      )
    val bounds = glyphs.getLogicalBounds()
    PrimitiveHBox[A](
      Math.max(
        glyphs
          .getVisualBounds()
          .getHeight()
          .toFloat * s.formatting.font.pointSize,
        s.formatting.font.interlineDistance
      ),
      bounds
        .getWidth()
        .toFloat * s.formatting.font.pointSize + s.formatting.kerning,
      0,
      s.copy(text = s.text)
    )

  def intersperseHBoxesWithPenalties[A >: FormattedString: Typeable](
      hs: List[HBox[A]],
      f: Font
  ): List[HBoxElem[A]] =
    val SPLITTABLE_CHARS = "/-"
    hs match
      case (p @ (PrimitiveHBox(_, _, _, FormattedString(t, _)))) :: hs
          if SPLITTABLE_CHARS.contains(t.last) =>
        p :: Penalty[A](10, false, None) :: intersperseHBoxesWithPenalties(
          hs,
          f
        )

      case h1 :: h2 :: hs2 =>
        h1 :: Penalty[A](
          130,
          true,
          Some(f.getHyphenHBox)
        ) :: intersperseHBoxesWithPenalties(h2 :: hs2, f)
      case h :: Nil => List(h)
      case Nil      => Nil

  // Calculates r_i as dictated in the Knuth-Plass algorithm
  def lineAdjustmentRatio[A: Typeable](
      contents: List[HBoxElem[A]],
      desiredLineLength: Float
  ): Float =
    val width = totalWidth(contents)
    val shrink = totalShrink(contents)
    val stretch = totalStretch(contents)
    // This hews closer to the Plass algorithm but also produces less pleasant results overall
    // if (width > desiredLineLength) then
    //   if shrink > 0 then (desiredLineLength - width) / shrink
    //   else Float.MinValue
    // else if (width < desiredLineLength)
    //   (if stretch > 0 then (desiredLineLength - width) / stretch
    //    else Float.MinValue)
    // else 0
    lineAdjustmentRatio(width, stretch, shrink, desiredLineLength)

  def lineAdjustmentRatio(
      knownTotalWidth: Float,
      knownTotalStretch: Float,
      knownTotalShrink: Float,
      desiredLineLength: Float
  ) =
    if knownTotalWidth > desiredLineLength then
      (desiredLineLength - knownTotalWidth) / knownTotalShrink
    else (desiredLineLength - knownTotalWidth) / knownTotalStretch

  def lineBadness(lineAdjustmentRatio: Float): Float =
    if lineAdjustmentRatio < -1 then Integer.MAX_VALUE
    else 100 * math.pow(math.abs(lineAdjustmentRatio), 3).toFloat

  // Normalize: combine adjacent glue and ensure any broken penalties are replaced with hyphens where appropriate,
  // and strip glue from line endings
  def normalizeHboxes[A >: FormattedString](
      hs: List[HBoxElem[A]]
  ): List[HBoxElem[A]] =
    hs match
      case (g1: Glue) :: (g2: Glue) :: hs2 =>
        normalizeHboxes((g1 + g2) :: hs2)

      case (Penalty(_, true, Some(w))) :: Nil =>
        List(w)
      case (p: Penalty[_]) :: hs2 => normalizeHboxes(hs2)

      case h :: hs2 => h :: normalizeHboxes(hs2)
      case Nil      => List()

  // Implements the Knuth-Plass linebreaking algorithm on a single arbirtarily long ContainerHBox.
  // Initial values taken from the TeX algorithm used for the TeXbook
  def breakIntoLines[A: Typeable](
      paragraph: ContainerHBox[A],
      consecutiveDemerit: Float = 3000,
      threshold: Float = 1.26,
      lineLengths: (List[Float], Float) => Float,
      paragraphStyle: ParagraphStyling,
      logger: String => Unit = (_) => (),
      thresholdDelta: Option[Float] = Some(0.3f)
  ): List[List[HBoxElem[A]]] =
    case class Breakpoint(
        e: Glue | Penalty[A],
        lineHeight: Float,
        totalDemerits: Float,
        index: Option[Int],
        previous: Option[
          Breakpoint
        ] // If None, then this is the beginning "Node",
    ):
      def getIndex = index.getOrElse(-1)
      def followIndices: List[Int] = previous match
        case None    => List(getIndex)
        case Some(b) => getIndex :: b.followIndices
      def requiredLineHeights: List[Float] = previous match
        case None    => List(lineHeight)
        case Some(b) => lineHeight :: b.requiredLineHeights
      def getLineNum: Int = previous match
        case None    => 0
        case Some(a) => 1 + a.getLineNum

    val hboxes = paragraph.contents.toArray.flatMap(_.flattenedContents)
    def optimisedRequiredHeight(hbs: Array[HBoxElem[A]]): Float =
      var biggestHeight = 0f
      var biggestDepth = 0f
      hbs.foreach {
        _ match
          case hb: HBox[?] =>
            biggestHeight = Math.max(biggestHeight, hb.height)
            biggestDepth = Math.max(biggestDepth, hb.depth)
          case _ =>
      }
      biggestHeight + biggestDepth

    val penaltyAlign = summon[Typeable[Penalty[A]]]
    def getGlueOrPenalty(i: Int): Glue | Penalty[A] = hboxes(i) match
      case penaltyAlign(p) => p
      case g: Glue         => g
      case _ =>
        logger(
          "Attempted to index into non-breakpoint: ensure hboxes list in your line-breaking function is not mutated"
        ); Glue(0, 0, 0)

    val breakpointIndices =
      hboxes.filter(isBreakpoint).map(b => hboxes.indexWhere(h => h eq b))

    val completeLineMap: Map[Int, ContainerHBox[A]] =
      breakpointIndices
        .map(i => (i, ContainerHBox(hboxes.slice(0, i + 1).toList)))
        .appended((-1, ContainerHBox(Nil)))
        .toMap

    var lastBreakIndex = -1
    // val shrinkMap: Int => Float =
    //   completeLineMap(_).memoTotalShrink
    // val stretchMap: Int => Float = completeLineMap(_).memoTotalStretch
    // val widthMap: Int => Float = completeLineMap(_).width
    var shrinkMap = mutable.HashMap((-1, 0f))
    var stretchMap = mutable.HashMap((-1, 0f))
    var widthMap = mutable.HashMap((-1, 0f))
    breakpointIndices.foreach(i =>
      val slice = hboxes.slice(lastBreakIndex + 1, i + 1)
      shrinkMap += ((i, shrinkMap(lastBreakIndex) + totalShrink(slice)))
      stretchMap += ((i, stretchMap(lastBreakIndex) + totalStretch(slice)))
      widthMap += ((i, widthMap(lastBreakIndex) + totalWidth(slice)))
      lastBreakIndex = i
    )

    def indexToPenaltyWidth(i: Int) = getGlueOrPenalty(i) match
      case Penalty(_, _, Some(p)) => p.width
      case _                      => 0

    val activeNodes = breakpointIndices.foldLeft(
      List(Breakpoint(Glue(0, 0, 0), 0, 0, None, None))
    )((activeNodes, b) => {
      val feasibleBreaksInit: List[(Breakpoint, Array[HBoxElem[A]])] = Nil
      val toDeactivateInit: List[Breakpoint] = Nil

      // Fold toDeactivate and feasibleBreaks in here
      val (feasibleBreaks, toDeactivate) =
        activeNodes.foldLeft((feasibleBreaksInit, toDeactivateInit))((bs, a) =>
          val (feasibleBreaks, toDeactivate) = bs
          val lineNum = a.getLineNum
          val indent = Glue(paragraphStyle.indentationScheme(lineNum), 0, 0)
          val proposedLine =
            indent +: hboxes.slice(a.getIndex + 1, b + 1)
          val proposedLineHeight =
            optimisedRequiredHeight(proposedLine)
          val adjustmentRatio =
            lineAdjustmentRatio(
              (widthMap(b) - widthMap(a.getIndex)) + indexToPenaltyWidth(
                b
              ) + indent.ideal,
              (stretchMap(b) - stretchMap(a.getIndex)),
              (shrinkMap(b) - (shrinkMap(a.getIndex))),
              lineLengths(
                a.requiredLineHeights.reverse,
                proposedLineHeight
              ) - paragraphStyle.marginLeft - paragraphStyle.marginRight
            )
          val newDeactive =
            if (adjustmentRatio < -1 || hboxes(b) == finishingPenalty) then
              a :: toDeactivate
            else toDeactivate
          val newFeasible =
            if (adjustmentRatio < threshold && adjustmentRatio >= -1)
            then (a, proposedLine) :: feasibleBreaks
            else feasibleBreaks
          (newFeasible, newDeactive)
        )

      // Remove inactive nodes
      val cleanedActiveNodes = activeNodes diff toDeactivate

      val demeritedBreaks = feasibleBreaks.map((a, l) => {
        val lineHeight = optimisedRequiredHeight(l)
        val indent = paragraphStyle.indentationScheme(a.getLineNum)
        val r =
          lineAdjustmentRatio(
            (widthMap(b) - widthMap(a.getIndex)) + indexToPenaltyWidth(
              b
            ) + indent,
            (stretchMap(b) - stretchMap(a.getIndex)),
            (shrinkMap(b) - (shrinkMap(a.getIndex))),
            lineLengths(
              a.requiredLineHeights.reverse,
              lineHeight
            ) - paragraphStyle.marginLeft - paragraphStyle.marginRight
          )
        val badness = lineBadness(r)
        val additionalDemerit = hboxes(b) match
          case Penalty(value, consequentTag, _) =>
            if value >= 0 then Math.pow(1 + badness + value, 2)
            else if value >= 0 && consequentTag
              && a.previous.isDefined
              && penaltyAlign
                .unapply(a.previous)
                .map(_.consequentTag)
                .getOrElse(false)
            then consecutiveDemerit.toDouble
            else if value != Integer.MIN_VALUE then
              Math.pow(1 + badness, 2) - Math.pow(value, 2)
            else Math.pow(1 + badness, 2)

          case _ => Math.pow(1 + badness, 2)
        (a, additionalDemerit.floatValue + a.totalDemerits, lineHeight)
      })

      // Select the break with the fewest total demerits
      demeritedBreaks.sortBy((_, d, _) => d).headOption match
        case Some((a, d, h)) =>
          val bpHbox = getGlueOrPenalty(b)
          val newActive =
            Breakpoint(bpHbox, h, d, Some(b), Some(a))
          newActive :: cleanedActiveNodes

        case None => cleanedActiveNodes
    })
    activeNodes.sortBy((b => b.totalDemerits)).headOption match
      case None =>
        if thresholdDelta.isDefined then
          logger(
            s"Failed to find suitable breakpoint ${paragraph.prettyPrint}: text requires editing. Increasing threshold..."
          )
          breakIntoLines(
            paragraph,
            lineLengths = lineLengths,
            paragraphStyle = paragraphStyle,
            threshold = threshold + thresholdDelta.get,
            thresholdDelta = None
          )
        else
          logger(s"Second attempt failed: rewrite required")
          List()
      case Some(leastDemeritNode) =>
        // Tail to ignore the "initial node"
        val breakIndices =
          leastDemeritNode.followIndices.tail.reverse.map(_ + 1)
        val lines =
          hboxes
            .getSubSlices(breakIndices :+ hboxes.size, excludeSliced = false)
            .map(l =>
              l.lastOption match
                case Some(Penalty(_, true, Some(insertionHBox))) =>
                  l :+ insertionHBox
                case Some(Glue(_, _, _))    => l.dropRight(1)
                case Some(Penalty(_, _, _)) => l.dropRight(1)
                case None =>
                  logger(
                    s"Failed to find any breakpoints to set line $paragraph"
                  ); l
                case _ => l
            )
            .zipWithIndex
            .map((l, i) => Glue(paragraphStyle.indentationScheme(i), 0, 0) +: l)
        paragraphStyle.justification match
          case TextAlignment.LeftRagged =>
            lines.map(l => Glue(0, 0, Int.MaxValue) +: l)
          case TextAlignment.RightRagged =>
            lines.map(l => l :+ Glue(0, 0, Int.MaxValue))
          case TextAlignment.CentreAligned =>
            lines.map(l =>
              Glue(0, 0, Int.MaxValue) +: l :+ Glue(0, 0, Int.MaxValue)
            )
          case TextAlignment.Justified =>
            lines
