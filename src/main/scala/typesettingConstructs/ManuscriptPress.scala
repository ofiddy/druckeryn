package druckeryn.typesettingConstructs

import druckeryn.documentStructure.RichText.FormattedString
import druckeryn.documentStructure.DocumentStructure.ManuscriptContentsWriteHead
import druckeryn.typesettingConstructs.Codex.CodexStyleWriteHead
import druckeryn.documentStructure.DocumentStructure.ElementSetterWriteHead
import druckeryn.typesettingConstructs.BoxAndGlue.VBoxElem
import druckeryn.typesettingConstructs.BoxAndGlue.Paragraph
import druckeryn.typesettingConstructs.BoxAndGlue.ContainerHBox
import druckeryn.typesettingConstructs.BoxAndGlue.finishingGlue
import druckeryn.typesettingConstructs.ParagraphStyling
import scala.annotation.meta.setter
import druckeryn.documentStructure.DocumentStructure.ElementToHBoxSetter
import druckeryn.typesettingConstructs.BoxAndGlue.finishingPenalty
import scala.annotation.tailrec
import druckeryn.documentStructure.DocumentStructure.PressWriteHead
import druckeryn.typesettingConstructs.Page.Page
import druckeryn.typesettingConstructs.BoxAndGlue.breakIntoLines
import druckeryn.typesettingConstructs.BoxAndGlue.normalizeHboxes
import druckeryn.documentStructure.DocumentStructure.recombineSpaceSeperated
import druckeryn.typesettingConstructs.BoxAndGlue.HBoxElem
import druckeryn.typesettingConstructs.BoxAndGlue.Glue
import druckeryn.typesettingConstructs.BoxAndGlue.KeepWith
import druckeryn.typesettingConstructs.BoxAndGlue.Penalty
import druckeryn.typesettingConstructs.Codex.CodexPage
import druckeryn.typesettingConstructs.BoxAndGlue.SectionBreak
import druckeryn.typesettingConstructs.CommonIndents.noIndent
import druckeryn.documentStructure.DocumentStructure.alternatingKeepWithAndParagraph
import druckeryn.typesettingConstructs.BoxAndGlue.TableRow
import scala.reflect.Typeable

final case class ManuscriptPress[
    A >: FormattedString <: AnyRef: Typeable,
    M <: ManuscriptContentsWriteHead[A] & CodexStyleWriteHead[A, M] &
      ElementSetterWriteHead[A, M]
](
    contentsToHBoxes: (
        ElementToHBoxSetter[A, A, M],
        List[A],
        M
    ) => List[VBoxElem[A]],
    paragraphsToVBoxes: (
        ElementToHBoxSetter[A, A, M],
        List[A],
        M
    ) => List[VBoxElem[A]],
    setParagraph: (
        M,
        List[Page[A]],
        List[VBoxElem[A]],
        Int,
        (List[Page[A]], List[VBoxElem[A]])
    ) => List[Page[A]],
    fillPagesFromLines: (
        M,
        List[ContainerHBox[A] | Glue],
        List[Page[A]]
    ) => List[Page[A]],
    breakIntoLines: (
        ContainerHBox[A],
        (List[Float], Float) => Float,
        ParagraphStyling
    ) => List[List[HBoxElem[A]]]
)

@tailrec
def defaultContentsToHBoxes[
    A >: FormattedString <: AnyRef: Typeable,
    M <: ManuscriptContentsWriteHead[A] & CodexStyleWriteHead[A, M] &
      ElementSetterWriteHead[A, M]
](
    setter: ElementToHBoxSetter[A, A, M],
    xs: List[A],
    writeHead: M
): List[VBoxElem[A]] =
  val currentParagraph = writeHead.unfinishedParagraph
  val overall = writeHead.setContents
  xs match
    case Nil if !currentParagraph.isEmpty =>
      (overall enqueue Paragraph(
        ContainerHBox(
          currentParagraph :+ finishingGlue :+ finishingPenalty
        ),
        ParagraphStyling()
      )).toList

    case Nil => overall.toList

    case x :: xs2 =>
      val newWriteHead =
        setter(writeHead, x)
      defaultContentsToHBoxes(
        setter,
        xs2,
        newWriteHead
      )

def defaultParagraphsToVBoxes[
    A >: FormattedString <: AnyRef: Typeable,
    M <: ManuscriptContentsWriteHead[A] & CodexStyleWriteHead[A, M] &
      ElementSetterWriteHead[A, M] & PressWriteHead[A, M]
](
    setter: ElementToHBoxSetter[A, A, M],
    ps: List[A],
    writeHead: M
): List[VBoxElem[A]] = writeHead.manuscriptPress.contentsToHBoxes(
  setter,
  ps,
  writeHead
)

def defaultSetParagraph[
    A >: FormattedString <: AnyRef: Typeable,
    M <: ManuscriptContentsWriteHead[A] & CodexStyleWriteHead[A, M] &
      ElementSetterWriteHead[A, M] & PressWriteHead[A, M]
](
    wh: M,
    pagesAcc: List[Page[A]],
    vs: List[VBoxElem[A]],
    keepWithLookahead: Int,
    lastState: (List[Page[A]], List[VBoxElem[A]])
)(using pageWidthModifier: Float => Float): List[Page[A]] = vs match
  case Nil => pagesAcc
  case e :: vs2 => {
    val (plainSet, overwriteLastState) = e match
      case summon[Typeable[TableRow[A]]](unsetCols, style) =>
        val pagesWithSetColumns = unsetCols
          .foldLeft(List(pagesAcc.head))((pages, p_wf) =>
            val (para, widthFunc) = p_wf
            val originPage = pages.last
            given (Float => Float) = widthFunc
            val asIfSetNormally = defaultSetParagraph(
              wh,
              List(originPage),
              List(para),
              keepWithLookahead,
              lastState
            )
            val newElems = asIfSetNormally.reverse.zipWithIndex
              .foldLeft(List(originPage))((setPages, p_i) =>
                val (page, i) = p_i
                val matchingPage =
                  setPages.lift(i).getOrElse(setPages(i - 1).generateSuccessor)
                val pageWithColumn = matchingPage.addColumnContents(
                  page.getOrderedAndPositionedContent diff matchingPage.getOrderedAndPositionedContent,
                  widthFunc
                )
                if i >= setPages.length then setPages :+ pageWithColumn
                else setPages.updated(i, pageWithColumn)
              )
            pages.dropRight(1) ++ newElems
          )
          .map(_.finishTableRow)
          .reverse

        (pagesWithSetColumns ++ pagesAcc.tail, false)
      case _: TableRow[?] => (pagesAcc, false)

      case g @ Glue(ideal, shrink, stretch) =>
        (
          wh.manuscriptPress.fillPagesFromLines(wh, List(g), pagesAcc),
          false
        )

      case Paragraph(summon[Typeable[ContainerHBox[A]]](contents), styling)
          if contents.hasPrimitiveContent =>
        val getLineWidth =
          pagesAcc.head.predictTextWidth
        val wh2 = wh.withParagraphStyling(_ => styling)

        val lines1 = wh.manuscriptPress.breakIntoLines(
          ContainerHBox(
            contents.contents.filter(c =>
              c match
                case Penalty(_, true, _) => false
                case _                   => true
            )
          ),
          (l, f) => pageWidthModifier(getLineWidth(l, f)),
          styling
        )
        val lines = (if lines1.isEmpty then
                       wh.manuscriptPress.breakIntoLines(
                         contents,
                         (l, f) => pageWidthModifier(getLineWidth(l, f)),
                         styling
                       )
                     else lines1)
          .map(l =>
            // Normalize for final content generation
            val normal = normalizeHboxes(l)
            ContainerHBox(recombineSpaceSeperated(normal))
          )

        lines match
          case Nil =>
            wh.logError(s"Failed to set ${contents.prettyPrint}")
            (pagesAcc, false)

          case l1 :: l2 :: Nil
              if styling.preventOrphans || styling.preventWidows =>
            val firstResult =
              wh.manuscriptPress.fillPagesFromLines(wh2, List(l1), pagesAcc)
            val secondResult =
              wh.manuscriptPress.fillPagesFromLines(wh2, List(l2), firstResult)
            if secondResult.head isBrokenPostPageOf firstResult.head then
              (
                defaultSetParagraph(
                  wh,
                  lastState._1,
                  (SectionBreak :: lastState._2).takeWhile(_ ne e) :+ e,
                  keepWithLookahead,
                  (lastState._1, SectionBreak :: lastState._2)
                ),
                true
              )
            else (secondResult, true)

          case l1 :: l2 :: l3 :: Nil
              if styling.preventOrphans && styling.preventWidows =>
            val firstResult =
              wh.manuscriptPress.fillPagesFromLines(wh2, List(l1), pagesAcc)
            val secondResult =
              wh.manuscriptPress.fillPagesFromLines(wh2, List(l2), firstResult)
            val thirdResult =
              wh.manuscriptPress.fillPagesFromLines(wh2, List(l3), secondResult)
            if (thirdResult.head isBrokenPostPageOf secondResult.head) || (secondResult.head isBrokenPostPageOf firstResult.head)
            then
              (
                defaultSetParagraph(
                  wh,
                  lastState._1,
                  (SectionBreak :: lastState._2).takeWhile(_ ne e) :+ e,
                  keepWithLookahead,
                  (lastState._1, SectionBreak :: lastState._2)
                ),
                true
              )
            else (thirdResult, true)

          case _ :: _ :: _ :: _ // 4 or more elements, or 3 elements and only 1 prevention
              if styling.preventOrphans || styling.preventWidows =>
            val firstResult =
              wh.manuscriptPress.fillPagesFromLines(
                wh2,
                List(lines.head),
                pagesAcc
              )
            val secondResult =
              wh.manuscriptPress.fillPagesFromLines(
                wh2,
                if styling.preventOrphans then List(lines(1)) else Nil,
                firstResult
              )

            val orphanPreventedSetting =
              if (secondResult.head isBrokenPostPageOf firstResult.head) && styling.preventOrphans
              then
                defaultSetParagraph(
                  wh,
                  lastState._1,
                  (SectionBreak :: lastState._2).takeWhile(_ ne e) :+ Paragraph(
                    ContainerHBox(
                      lines
                        .take(2)
                        .flatMap(
                          _.flattenedContents :+ finishingPenalty // Reinsert glue so original breakpoints can be used
                        )
                    ),
                    styling
                  ),
                  keepWithLookahead,
                  (lastState._1, SectionBreak :: lastState._2)
                )
              else secondResult

            val startConsidered = if styling.preventOrphans then 2 else 1
            val intermediateResults =
              wh.manuscriptPress.fillPagesFromLines(
                wh2,
                lines.drop(startConsidered).dropRight(2),
                orphanPreventedSetting
              )
            val penultimateResult = wh.manuscriptPress.fillPagesFromLines(
              wh2,
              lines
                .drop(startConsidered)
                .dropRight(1)
                .lastOption
                .map(h => List(h))
                .getOrElse(Nil),
              intermediateResults
            )
            val lastResult =
              wh.manuscriptPress.fillPagesFromLines(
                wh2,
                List(lines.last),
                penultimateResult
              )

            val widowPreventedSetting =
              if (lastResult.head isBrokenPostPageOf penultimateResult.head) && styling.preventWidows
              then
                defaultSetParagraph(
                  wh,
                  intermediateResults,
                  List(
                    SectionBreak,
                    Paragraph(
                      ContainerHBox(
                        lines
                          .takeRight(2)
                          .flatMap(
                            _.flattenedContents :+ finishingPenalty // Reinsert glue so original breakpoints can be used
                          )
                      ),
                      styling.copy(indentationScheme = noIndent)
                    )
                  ),
                  keepWithLookahead,
                  lastState
                )
              else lastResult
            (widowPreventedSetting, true)

          case _ =>
            (wh.manuscriptPress.fillPagesFromLines(wh2, lines, pagesAcc), true)

      case KeepWith() =>
        // Generally encountered after processing a maximal keepWithLookahead
        (pagesAcc, false)
      case Paragraph(contents, styling) => (pagesAcc, false)

    val nextConcrete = vs2.collect {
      case k @ KeepWith()      => k
      case p @ Paragraph(_, _) => p
    }
    val nextSavedState =
      if overwriteLastState then (plainSet, vs2) else lastState
    nextConcrete.headOption match
      case Some(KeepWith()) =>
        val finalElemInChain = alternatingKeepWithAndParagraph(
          nextConcrete.take(keepWithLookahead)
        ).lastOption
        val (searchChainRough, remainderRough) =
          if finalElemInChain.isDefined then vs2.span(_ ne finalElemInChain.get)
          else (Nil, Nil)
        val (searchChain, remainder) =
          if !remainderRough.isEmpty then
            (
              searchChainRough :+ remainderRough.head,
              remainderRough.drop(1)
            )
          else (searchChainRough, remainderRough)
        val exploratoryFutureSet =
          defaultSetParagraph(
            wh,
            plainSet,
            searchChain,
            keepWithLookahead,
            lastState
          )
        if exploratoryFutureSet.length > plainSet.length || (exploratoryFutureSet.head isBrokenPostPageOf plainSet.head)
        then
          // KeepWith promise is broken, so break preemptively
          defaultSetParagraph(
            wh,
            lastState._1,
            SectionBreak :: lastState._2,
            keepWithLookahead,
            (lastState._1, SectionBreak :: lastState._2)
          )
        else
          defaultSetParagraph(
            wh,
            exploratoryFutureSet,
            remainder,
            keepWithLookahead,
            (exploratoryFutureSet, remainder)
          )

      case _ =>
        defaultSetParagraph(
          wh,
          plainSet,
          vs2,
          keepWithLookahead,
          nextSavedState
        )
  }

@tailrec
def defaultFillPagesFromLines[
    A >: FormattedString <: AnyRef: Typeable,
    M <: ManuscriptContentsWriteHead[A] & CodexStyleWriteHead[A, M] &
      ElementSetterWriteHead[A, M] & PressWriteHead[A, M]
](
    writeHead: M,
    lines: List[ContainerHBox[A] | Glue],
    pages: List[Page[A]]
): List[Page[A]] =
  lines match
    case Nil => pages
    case (l: ContainerHBox[A]) :: ls =>
      pages match
        case Nil =>
          defaultFillPagesFromLines(
            writeHead,
            lines,
            List(CodexPage(writeHead.getCodexWriteHead.pageTemplate))
          )
        case p :: ps if !p.canFit(l.overallHeightNeeded) =>
          defaultFillPagesFromLines(
            writeHead,
            l :: ls,
            p.generateSuccessor :: p :: ps
          )
        case p :: ps =>
          val (leftMargin, rightMargin) = (
            writeHead.getCodexWriteHead.paragraphStyling.marginLeft,
            writeHead.getCodexWriteHead.paragraphStyling.marginRight
          )

          p.addLine(
            l,
            l.overallHeightNeeded,
            leftMargin,
            rightMargin,
            Some(writeHead.currentStyling)
          ) match
            case Right(_) =>
              writeHead.logError(s"Failed to set line ${l}")
              defaultFillPagesFromLines(
                writeHead,
                l :: ls,
                p.generateSuccessor :: p :: ps
              )
            case Left(p) =>
              defaultFillPagesFromLines(writeHead, ls, p :: ps)

    case (g @ (Glue(i, shrink, stretch))) :: ls =>
      pages match
        // If current glue won't fit on a page template area, start the next area
        case Nil =>
          defaultFillPagesFromLines(
            writeHead,
            g :: ls,
            List(CodexPage(writeHead.getCodexWriteHead.pageTemplate))
          )
        case p :: ps if {
              val usedShrink = Math.min(p.getCurrentSpacing, shrink)
              !p.canFit(i - usedShrink + stretch)
            } =>
          defaultFillPagesFromLines(
            writeHead,
            Glue(i, 0, 0) +: ls,
            p.generateSuccessor :: p :: ps
          )
        // And if it does, just add a spacing
        case p :: ps =>
          val usedShrink = Math.min(p.getCurrentSpacing, shrink)
          p.addVerticalSpace(
            i - usedShrink + stretch,
            g.format
          ) match
            case Right(_) =>
              writeHead.logError(s"Failed to insert space ${i}"); Nil
            case Left(p) =>
              if p.getCurrentSpacing == 0 && i != 0
              then // Indicating a new section has been started
                defaultFillPagesFromLines(
                  writeHead,
                  Glue(i, 0, 0)(g.format) +: ls,
                  p :: ps
                )
              else defaultFillPagesFromLines(writeHead, ls, p :: ps)

def DefaultManuscriptPress[
    A >: FormattedString <: AnyRef,
    M <: ManuscriptContentsWriteHead[A] & CodexStyleWriteHead[A, M] &
      ElementSetterWriteHead[A, M] & PressWriteHead[A, M]
](using Typeable[A]) =
  ManuscriptPress[A, M](
    contentsToHBoxes = defaultContentsToHBoxes,
    paragraphsToVBoxes = defaultParagraphsToVBoxes[A, M],
    fillPagesFromLines = defaultFillPagesFromLines,
    setParagraph = defaultSetParagraph,
    breakIntoLines =
      (p, ll, ps) => breakIntoLines(p, lineLengths = ll, paragraphStyle = ps)
  )
