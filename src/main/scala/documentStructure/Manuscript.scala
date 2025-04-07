package druckeryn

import scala.collection.mutable
import druckeryn.BoxAndGlue.ContainerHBox
import druckeryn.Codex.NaiveCodex
import druckeryn.Font.Font
import druckeryn.BoxAndGlue.breakIntoLines
import druckeryn.BoxAndGlue.normalizeHboxes
import druckeryn.BoxAndGlue.PrimitiveHBox
import druckeryn.Codex.leftCol
import druckeryn.Codex.CodexPage
import druckeryn.BoxAndGlue.HBoxElem
import druckeryn.BoxAndGlue.wordFragmentToHBox
import scala.annotation.tailrec
import typesettingConstructs.Page.Page
import typesettingConstructs.Page.PageTemplate
import druckeryn.RichText.FormattedString
import druckeryn.BoxAndGlue.VBoxElem
import druckeryn.BoxAndGlue.Glue
import druckeryn.Codex.rightCol
import druckeryn.PlainTextSource.Elements
import druckeryn.CharacterStream.Contents
import druckeryn.CharacterStream.CharacterStream
import druckeryn.InspectionElements.InspectionElement
import druckeryn.InspectionElements.FormattedStringInspector
import scala.collection.immutable.Queue
import druckeryn.BoxAndGlue.finishingGlue
import druckeryn.BoxAndGlue.finishingPenalty

object DocumentStructure:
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
        a

  val manuscriptToCharacterStream = [A, M <: Manuscript[A, M]] =>
    (setter: A => List[Contents]) =>
      (manuscript: M) =>
        CharacterStream[A](manuscript.contents.toList.flatMap(setter))

  type ElementToHBoxSetter[E, A >: E] =
    (E, Queue[VBoxElem[A]], List[HBoxElem[A]]) => (
        Queue[VBoxElem[A]],
        List[HBoxElem[A]]
    )

  val manuscriptToCodex =
    [
        A >: (FormattedString | FormattedStringInspector),
        M <: Manuscript[A, M]
    ] =>
      (setter: ElementToHBoxSetter[A, A]) =>
        (manuscript: M) =>

          @tailrec
          def contentsToHBoxes(
              xs: List[A],
              overall: Queue[VBoxElem[A]],
              currentParagraph: List[HBoxElem[A]]
          ): List[VBoxElem[A]] = xs match
            case Nil if !currentParagraph.isEmpty =>
              (overall enqueue ContainerHBox(
                currentParagraph :+ finishingGlue :+ finishingPenalty
              )).toList

            case Nil => overall.toList

            case x :: xs2 =>
              val (overall2, currentParagraph2) =
                setter(x, overall, currentParagraph)
              contentsToHBoxes(xs2, overall2, currentParagraph2)

          def paragraphsToVBoxes(
              ps: List[A]
          ): List[VBoxElem[A]] = contentsToHBoxes(
            ps,
            Queue(),
            Nil
          )

          val paragraphs = paragraphsToVBoxes(manuscript.contents.toList)

          val ATTEMPT_LIMIT = 5

          @tailrec
          def attemptFilledGeneration(
              attemptsLeft: Int,
              latestCodex: NaiveCodex[A]
          ): NaiveCodex[A] =
            val filledInSource = manuscript.contents.map(e =>
              e match
                // TODO: Genericise this better (somehow)
                case FormattedStringInspector(e, t, f) =>
                  FormattedStringInspector(f(latestCodex), t, f)
                case e => e
            )

            val newCodex = paragraphsToCodex(
              paragraphsToVBoxes(filledInSource.toList)
            )
            if (newCodex == latestCodex || attemptsLeft <= 0) then latestCodex
            else attemptFilledGeneration(attemptsLeft - 1, newCodex)
          attemptFilledGeneration(
            ATTEMPT_LIMIT,
            paragraphsToCodex(paragraphs)
        )

  def paragraphsToCodex[A >: FormattedString](
      paragraphs: List[VBoxElem[A]]
  ): NaiveCodex[A] =
    // TODO: Illegal Var
    val initialPages: List[Page[A]] = List(CodexPage.defaultPage)
    val setPages = paragraphs
      .foldLeft(initialPages)((pages, paragraph) =>
        val brokenElements = paragraph match
          case c: ContainerHBox[A] if c.hasPrimitiveContent =>
            val getLineWidth =
              pages.head.predictTextWidth

            val lines = breakIntoLines(c, lineLengths = getLineWidth)
            lines.map(l =>
              // Normalize for final content generation
              val normal = normalizeHboxes(l)
              ContainerHBox(recombineSpaceSeperated(normal))
            )
          case g: Glue[A] => List(g)
          case _          => List()
        fillPagesFromLines(brokenElements, pages)
      )
    NaiveCodex[A](setPages.reverse)()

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
  ): List[Page[A]] =
    lines match
      case Nil => pages
      case (l: ContainerHBox[A]) :: ls =>
        pages match
          case Nil =>
            fillPagesFromLines(
              lines,
              List(CodexPage.defaultPage)
            )
          case p :: ps if !p.canFit(l.overallHeightNeeded) =>
            fillPagesFromLines(
              l :: ls,
              p.generateSuccessor :: p :: ps
            )
          case p :: ps =>
            p.addLine(l, l.overallHeightNeeded) match
              case Right(_) =>
                println(s"TODO Handle these better! ${l}")
                fillPagesFromLines(
                  l :: ls,
                  p.generateSuccessor :: p :: ps
                )
              case Left(p) =>
                fillPagesFromLines(ls, p :: ps)

      case (Glue(i, _, _)) :: ls =>
        pages match
          // If current glue won't fit on a page template area, start the next area
          case Nil =>
            fillPagesFromLines(
              ls,
              List(CodexPage.defaultPage)
            )
          case p :: ps if !p.canFit(i) =>
            fillPagesFromLines(
              ls,
              p.generateSuccessor :: p :: ps
            )
          // And if it does, just add a spacing
          case p :: ps =>
            p.addVerticalSpace(i) match
              case Right(_) => println("TODO Handle these better! 2"); Nil
              case Left(p) =>
                fillPagesFromLines(ls, p :: ps)
