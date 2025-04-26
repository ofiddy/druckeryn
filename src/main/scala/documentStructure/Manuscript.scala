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

object DocumentStructure:
  trait WriteHead
  trait ManuscriptContentsWriteHead[A] extends WriteHead:
    val log =
      collection.mutable.ArrayBuffer[String]()
    def getManuscriptContents: List[A]
    def logError(s: String): Unit = log.addOne(s)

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

  type ElementToHBoxSetter[E, A >: E, M <: ManuscriptContentsWriteHead[A]] =
    M ?=> (
        E,
        Queue[VBoxElem[A]],
        List[HBoxElem[A]]
    ) => (Queue[VBoxElem[A]], List[HBoxElem[A]], M)

  val manuscriptToCodex =
    [
        A >: FormattedString <: AnyRef,
        M <: ManuscriptContentsWriteHead[A] & CodexStyleWriteHead[A, M]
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
                val (overall2, currentParagraph2, newWriteHead) =
                  setter(using writeHead)(x, overall, currentParagraph)
                contentsToHBoxes(xs2, overall2, currentParagraph2, newWriteHead)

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
        keepWithLookahead: Int
    ): List[Page[A]] = vs match
      case Nil => pagesAcc
      case e :: vs2 => {
        val plainSet = e match

          case g @ Glue(ideal, shrink, stretch) =>
            fillPagesFromLines(List(g), pagesAcc)(using None)

          case Paragraph(contents, styling) if contents.hasPrimitiveContent =>
            val getLineWidth =
              pagesAcc.head.predictTextWidth

            val lines = breakIntoLines(
              contents,
              lineLengths = getLineWidth,
              paragraphStyle = styling
            ).map(l =>
              // Normalize for final content generation
              val normal = normalizeHboxes(l)
              ContainerHBox(recombineSpaceSeperated(normal))
            )
            fillPagesFromLines(lines, pagesAcc)(using Some(styling))

          case KeepWith() =>
            // Generally encountered after processing a maximal keepWithLookahead
            pagesAcc
          case Paragraph(contents, styling) => pagesAcc

        val nextConcrete = vs2.collect {
          case k @ KeepWith()      => k
          case p @ Paragraph(_, _) => p
        }
        nextConcrete.headOption match
          case Some(KeepWith()) if keepWithLookahead > 0 =>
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
              setParagraph(plainSet, searchChain, keepWithLookahead)
            if exploratoryFutureSet.head isBrokenPostPageOf plainSet.head then
              // KeepWith promise is broken, so break preemptively
              setParagraph(
                pagesAcc,
                SectionBreak :: e :: vs2.drop(1),
                keepWithLookahead
              )
            else
              setParagraph(exploratoryFutureSet, remainder, keepWithLookahead)

          case _ => setParagraph(plainSet, vs2, keepWithLookahead)
      }

    val setPages = setParagraph(initialPages, paragraphs, 5)
    // paragraphs
    // .foldLeft(initialPages)((pages, vbox) =>
    //   val (brokenElements, style) = vbox match
    //     case p: Paragraph[A] if p.contents.hasPrimitiveContent =>
    //       val getLineWidth =
    //         pages.head.predictTextWidth

    //       val lines = breakIntoLines(
    //         p.contents,
    //         lineLengths = getLineWidth,
    //         paragraphStyle = p.styling
    //       )
    //       (
    //         lines.map(l =>
    //           // Normalize for final content generation
    //           val normal = normalizeHboxes(l)
    //           ContainerHBox(recombineSpaceSeperated(normal))
    //         ),
    //         Some(p.styling)
    //       )
    //     case g: Glue[A] => (List(g), None)
    //     case _          => (List(), None)
    //   fillPagesFromLines(brokenElements, pages)(using style)
    // )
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
      lines: List[ContainerHBox[A] | Glue[A]],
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
                // println(s"TODO Handle these better! ${l}")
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
