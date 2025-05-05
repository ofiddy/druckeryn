package druckeryn

import scala.collection.mutable
import druckeryn.BoxAndGlue.ContainerHBox
import druckeryn.Codex.Codex
import druckeryn.Fonts.Font
import druckeryn.BoxAndGlue.breakIntoLines
import druckeryn.BoxAndGlue.normalizeHboxes
import druckeryn.BoxAndGlue.PrimitiveHBox
import druckeryn.Codex.CodexPage
import druckeryn.BoxAndGlue.HBoxElem
import druckeryn.BoxAndGlue.wordFragmentToHBox
import scala.annotation.tailrec
import typesettingConstructs.Page.Page
import typesettingConstructs.Page.PageTemplate
import druckeryn.RichText.FormattedString
import druckeryn.BoxAndGlue.VBoxElem
import druckeryn.BoxAndGlue.Glue
import druckeryn.PlainTextSource.Elements
import druckeryn.CharacterStream.CharacterStream
import druckeryn.InspectionElements.InspectionElement
import scala.collection.immutable.Queue
import druckeryn.BoxAndGlue.finishingGlue
import druckeryn.BoxAndGlue.finishingPenalty
import druckeryn.paragraphStyling.ParagraphStyling
import druckeryn.paragraphStyling.ParagraphDefaultStyling
import druckeryn.BoxAndGlue.Paragraph
import druckeryn.paragraphStyling.TextAlignment._
import druckeryn.Codex.CodexStyle
import druckeryn.Codex.CodexStyleWriteHead
import druckeryn.BoxAndGlue.KeepWith
import druckeryn.BoxAndGlue.SectionBreak
import java.awt.Container
import druckeryn.paragraphStyling.CommonIndents.noIndent
import druckeryn.BoxAndGlue.EmptyGlue
import druckeryn.BoxAndGlue.Penalty

object DocumentStructure:
  trait WriteHead
  trait ManuscriptContentsWriteHead[+A] extends WriteHead:
    val log =
      collection.mutable.ArrayBuffer[String]()
    def getManuscriptContents: List[A]
    def getExpandedContents: List[A] =
      def getExpandedContentsHelper(a: A): List[A] = a match
        case a2: HoldsOtherElements[?] =>
          a :: a2
            .asInstanceOf[HoldsOtherElements[A]]
            .subElems
            .flatMap(getExpandedContentsHelper)
        case _ => List(a)
      getManuscriptContents.flatMap(getExpandedContentsHelper)

    def logError(s: String): Unit = log.addOne(s)

  trait ElementSetterWriteHead[A, E <: ElementSetterWriteHead[A, E]]
      extends WriteHead:
    this: E =>
    def setContents: Queue[VBoxElem[A]]
    def unfinishedParagraph: List[HBoxElem[A]]

    infix def withNewContents(q: Queue[VBoxElem[A]], p: List[HBoxElem[A]]): E

    infix def updatingSetting(f: Queue[VBoxElem[A]] => Queue[VBoxElem[A]]): E =
      withNewContents(f(setContents), unfinishedParagraph)
    infix def :#(e: VBoxElem[A]): E =
      withNewContents(setContents enqueue e, unfinishedParagraph)

    infix def startingNewParagraphWith(p: List[HBoxElem[A]]): E =
      withNewContents(setContents, p)

    infix def addingElement(h: HBoxElem[A]): E =
      withNewContents(setContents, unfinishedParagraph :+ h)
    infix def addingElements(hs: List[HBoxElem[A]]): E =
      withNewContents(setContents, unfinishedParagraph ++ hs)
    infix def :+ = addingElement
    infix def :++ = addingElements

    infix def takingElementsFrom(e: E): E =
      withNewContents(e.setContents, e.unfinishedParagraph)

  case class BreakElement(size: Float):
    override def toString(): String = ""

  trait Manuscript[A, M <: Manuscript[A, M]]:
    this: M =>

    val contents = new mutable.ArrayBuffer[A]
    def add(e: A) =
      contents += e
      this

    def write(init: M ?=> Unit): M =
      given m: M = this
      init
      m

    type Macro = M ?=> M
    type MacroFactory = (M ?=> Unit) => Macro

    def >(init: M ?=> Unit): Macro =
      (m: M) ?=>
        init
        m

    extension (a: A)
      def unary_-(using m: M) =
        m.add(a)
        ""

  val manuscriptToCharacterStream = [A, M <: Manuscript[A, M]] =>
    (setter: A => List[A]) =>
      (manuscript: M) =>
        CharacterStream[A](manuscript.contents.toList.flatMap(setter))

  type ElementToHBoxSetter[
      E,
      A >: E,
      M <: ManuscriptContentsWriteHead[A] & ElementSetterWriteHead[A, M]
  ] =
    (M, E) => M

  val manuscriptToCodex =
    [
        A >: FormattedString <: AnyRef,
        M <: ManuscriptContentsWriteHead[A] & CodexStyleWriteHead[A, M] &
          ElementSetterWriteHead[A, M]
    ] =>
      (
        setter: ElementToHBoxSetter[A, A, M]
      ) =>
        (writeHead: M) =>
          @tailrec
          def contentsToHBoxes(
              xs: List[A],
              overall: Queue[VBoxElem[A]],
              currentParagraph: List[HBoxElem[A]],
              writeHead: M
          ): List[VBoxElem[A]] =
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
                contentsToHBoxes(
                  xs2,
                  newWriteHead.setContents,
                  newWriteHead.unfinishedParagraph,
                  newWriteHead
                )

          def paragraphsToVBoxes(
              ps: List[A],
              writeHead: M
          ): List[VBoxElem[A]] = contentsToHBoxes(
            ps,
            Queue(),
            Nil,
            writeHead
          )

          val paragraphs = paragraphsToVBoxes(
            writeHead.getManuscriptContents,
            writeHead
          )

          val LOCATION_ATTEMPT_LIMIT = 5
          given PageTemplate[A] = writeHead.getCodexWriteHead.pageTemplate
          given CodexStyle[A] = writeHead.getCodexWriteHead

          @tailrec
          def attemptFilledGeneration(
              attemptsLeft: Int,
              latestCodex: Codex[A],
              writeHead: M
          ): Codex[A] =
            val writeHead2 = writeHead.recordCodexSetting(latestCodex)
            val newCodex = paragraphsToCodex(
              paragraphsToVBoxes(writeHead2.getManuscriptContents, writeHead2)
            )(using writeHead2.getCodexWriteHead, writeHead2.logError)
            if (newCodex == latestCodex || attemptsLeft <= 0) then latestCodex
            else attemptFilledGeneration(attemptsLeft - 1, newCodex, writeHead2)

          val codex = attemptFilledGeneration(
            LOCATION_ATTEMPT_LIMIT,
            paragraphsToCodex(paragraphs)(using
              writeHead.getCodexWriteHead,
              writeHead.logError
            ),
            writeHead
          )
          println(writeHead.log.mkString("\n")); codex

  def paragraphsToCodex[A >: FormattedString <: AnyRef](
      paragraphs: List[VBoxElem[A]]
  )(using cs: CodexStyle[A], errorLogger: String => Unit): Codex[A] =
    given t: PageTemplate[A] = cs.pageTemplate
    val initialPages: List[Page[A]] = List(CodexPage(t))

    def alternatingKeepWithAndParagraph(
        cs: List[VBoxElem[A]]
    ): List[VBoxElem[A]] = cs match
      case (k @ KeepWith()) :: (p @ Paragraph(_, _)) :: cs2 =>
        k :: p :: alternatingKeepWithAndParagraph(cs2)
      case _ => Nil

    def setParagraph(
        pagesAcc: List[Page[A]],
        vs: List[VBoxElem[A]],
        keepWithLookahead: Int,
        lastState: (List[Page[A]], List[VBoxElem[A]])
    ): List[Page[A]] = vs match
      case Nil => pagesAcc
      case e :: vs2 => {
        val (plainSet, overwriteLastState) = e match

          case g @ Glue(ideal, shrink, stretch) =>
            (fillPagesFromLines(List(g), pagesAcc)(using None), false)

          case Paragraph(contents, styling) if contents.hasPrimitiveContent =>
            val getLineWidth =
              pagesAcc.head.predictTextWidth

            val lines1 = breakIntoLines(
              ContainerHBox(
                contents.contents.filter(c =>
                  c match
                    case Penalty(_, true, _) => false
                    case _                   => true
                )
              ),
              lineLengths = getLineWidth,
              paragraphStyle = styling
            )
            val lines = (if lines1.isEmpty then
                           breakIntoLines(
                             contents,
                             lineLengths = getLineWidth,
                             paragraphStyle = styling
                           )
                         else lines1)
              .map(l =>
                // Normalize for final content generation
                val normal = normalizeHboxes(l)
                ContainerHBox(recombineSpaceSeperated(normal))
              )

            lines match
              case l1 :: l2 :: Nil
                  if styling.preventOrphans || styling.preventWidows =>
                val firstResult =
                  fillPagesFromLines(List(l1), pagesAcc)(using Some(styling))
                val secondResult =
                  fillPagesFromLines(List(l2), firstResult)(using Some(styling))
                if secondResult.head isBrokenPostPageOf firstResult.head then
                  (
                    setParagraph(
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
                  fillPagesFromLines(List(l1), pagesAcc)(using Some(styling))
                val secondResult =
                  fillPagesFromLines(List(l2), firstResult)(using Some(styling))
                val thirdResult = fillPagesFromLines(List(l3), secondResult)(
                  using Some(styling)
                )
                if (thirdResult.head isBrokenPostPageOf secondResult.head) || (secondResult.head isBrokenPostPageOf firstResult.head)
                then
                  (
                    setParagraph(
                      lastState._1,
                      (SectionBreak :: lastState._2).takeWhile(_ ne e) :+ e,
                      keepWithLookahead,
                      (lastState._1, SectionBreak :: lastState._2)
                    ),
                    true
                  )
                else (thirdResult, true)

              case _ :: _ :: _ :: _ // 4 or more elements
                  if styling.preventOrphans || styling.preventWidows =>
                val firstResult =
                  fillPagesFromLines(List(lines.head), pagesAcc)(using
                    Some(styling)
                  )
                val secondResult =
                  fillPagesFromLines(
                    if styling.preventOrphans then List(lines(1)) else Nil,
                    firstResult
                  )(using
                    Some(styling)
                  )

                val orphanPreventedSetting =
                  if (secondResult.head isBrokenPostPageOf firstResult.head) && styling.preventOrphans
                  then
                    setParagraph(
                      lastState._1,
                      (SectionBreak :: lastState._2).takeWhile(_ ne e) :+ e,
                      keepWithLookahead,
                      (lastState._1, SectionBreak :: lastState._2)
                    )
                  else secondResult

                val startConsidered = if styling.preventOrphans then 2 else 1
                val intermediateResults =
                  fillPagesFromLines(
                    lines.drop(startConsidered).dropRight(2),
                    orphanPreventedSetting
                  )(using
                    Some(styling)
                  )
                val penultimateResult = fillPagesFromLines(
                  lines
                    .drop(startConsidered)
                    .dropRight(1)
                    .lastOption
                    .map(h => List(h))
                    .getOrElse(Nil),
                  intermediateResults
                )(using
                  Some(styling)
                )
                val lastResult =
                  fillPagesFromLines(List(lines.last), penultimateResult)(using
                    Some(styling)
                  )

                val widowPreventedSetting =
                  if (lastResult.head isBrokenPostPageOf penultimateResult.head) && styling.preventWidows
                  then
                    setParagraph(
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
                (fillPagesFromLines(lines, pagesAcc)(using Some(styling)), true)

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
            ).last
            val (searchChainRough, remainderRough) =
              vs2.span(_ ne finalElemInChain)
            val (searchChain, remainder) =
              if !remainderRough.isEmpty then
                (
                  searchChainRough :+ remainderRough.head,
                  remainderRough.drop(1)
                )
              else (searchChainRough, remainderRough)
            val exploratoryFutureSet =
              setParagraph(
                plainSet,
                searchChain,
                keepWithLookahead,
                nextSavedState
              )
            if exploratoryFutureSet.head isBrokenPostPageOf plainSet.head then
              // KeepWith promise is broken, so break preemptively
              setParagraph(
                lastState._1,
                SectionBreak :: lastState._2,
                keepWithLookahead,
                (lastState._1, SectionBreak :: lastState._2)
              )
            else
              setParagraph(
                exploratoryFutureSet,
                remainder,
                keepWithLookahead,
                (exploratoryFutureSet, remainder)
              )

          case _ =>
            setParagraph(
              plainSet,
              vs2,
              keepWithLookahead,
              nextSavedState
            )
      }

    val setPages = setParagraph(
      initialPages,
      paragraphs,
      5,
      (initialPages, paragraphs)
    )
    Codex[A](setPages.reverse)(cs)

  def recombineSpaceSeperated[A >: FormattedString](
      hboxes: List[HBoxElem[A]]
  ): List[HBoxElem[A]] = hboxes match
    case h1 :: h2 :: hs =>
      (h1, h2) match
        case (
              PrimitiveHBox(h1, w1, d1, s1: FormattedString),
              PrimitiveHBox(h2, w2, d2, s2: FormattedString)
            ) if s1.formatting == s2.formatting =>
          recombineSpaceSeperated(
            wordFragmentToHBox[A](s1 + s2) :: hs
          )
        case _ => h1 :: recombineSpaceSeperated(h2 :: hs)

    case h1 :: hs => h1 :: recombineSpaceSeperated(hs)
    case Nil      => Nil

  @tailrec
  def fillPagesFromLines[A](
      lines: List[ContainerHBox[A] | Glue],
      pages: List[Page[A]]
  )(using
      style: Option[ParagraphStyling],
      initialPageTemplate: PageTemplate[A],
      errorLogger: String => Unit
  ): List[Page[A]] =
    lines match
      case Nil => pages
      case (l: ContainerHBox[A]) :: ls =>
        pages match
          case Nil =>
            fillPagesFromLines(
              lines,
              List(CodexPage(initialPageTemplate))
            )
          case p :: ps if !p.canFit(l.overallHeightNeeded) =>
            fillPagesFromLines(
              l :: ls,
              p.generateSuccessor :: p :: ps
            )
          case p :: ps =>
            val (leftMargin, rightMargin) = style match
              case None    => (0f, 0f)
              case Some(s) => (s.marginLeft, s.marginRight)
            p.addLine(l, l.overallHeightNeeded, leftMargin, rightMargin) match
              case Right(_) =>
                errorLogger(s"Failed to set line ${l}")
                fillPagesFromLines(
                  l :: ls,
                  p.generateSuccessor :: p :: ps
                )
              case Left(p) =>
                fillPagesFromLines(ls, p :: ps)

      case (g @ (Glue(i, shrink, stretch))) :: ls =>
        pages match
          // If current glue won't fit on a page template area, start the next area
          case Nil =>
            fillPagesFromLines(
              g :: ls,
              List(CodexPage(initialPageTemplate))
            )
          case p :: ps if {
                val usedShrink = Math.min(p.getCurrentSpacing, shrink)
                !p.canFit(i - usedShrink + stretch)
              } =>
            fillPagesFromLines(
              Glue(i, 0, 0) +: ls,
              p.generateSuccessor :: p :: ps
            )
          // And if it does, just add a spacing
          case p :: ps =>
            val usedShrink = Math.min(p.getCurrentSpacing, shrink)
            p.addVerticalSpace(i - usedShrink + stretch) match
              case Right(_) => errorLogger(s"Failed to insert space ${i}"); Nil
              case Left(p) =>
                if p.getCurrentSpacing == 0 && i != 0
                then // Indicating a new section has been started
                  fillPagesFromLines(Glue(i, 0, 0) +: ls, p :: ps)
                else fillPagesFromLines(ls, p :: ps)
