package druckeryn

import scala.collection.mutable
import druckeryn.BoxAndGlue.ContainerHBox
import druckeryn.Codex.NaiveCodex
import druckeryn.Font.Font
import druckeryn.BoxAndGlue.breakIntoLines
import druckeryn.BoxAndGlue.normalizeHboxes
import druckeryn.BoxAndGlue.PrimitiveHBox
import druckeryn.Codex.fullTemplateA4
import druckeryn.Codex.CodexPage
import druckeryn.BoxAndGlue.HBoxElem
import druckeryn.BoxAndGlue.wordFragmentToHBox
import scala.annotation.tailrec
import typesettingConstructs.Page.Page
import typesettingConstructs.Page.PageTemplate
import druckeryn.RichText.FormattedString
import druckeryn.BoxAndGlue.VBoxElem
import druckeryn.BoxAndGlue.Glue
import druckeryn.Codex.temp2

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

  def paragraphsToCodex[A >: FormattedString](
      paragraphs: List[VBoxElem[A]]
  )(using font: Font): NaiveCodex[A] =
    // Step 2: Arrange those paragraphs into lines
    val brokenLines: List[ContainerHBox[A] | Glue[A]] =
      paragraphs
        .map(p =>
          p match
            case c: ContainerHBox[A] =>
              val lines = breakIntoLines(c, lineLengths = (_) => 300)
              lines.map(l =>
                // Normalize for final content generation
                val normal = normalizeHboxes(
                  l,
                  font.getHyphenHBox.asInstanceOf[PrimitiveHBox[A]]
                )
                ContainerHBox(recombineSpaceSeperated(normal))
              )
            case g: Glue[A] => List(g)
        )
        .flatten

    // // Step 3: Normalize for final content generation
    // val normalizedLines =
    //   brokenLines.map(
    //     _.map(l =>
    //       val hs = normalizeHboxes(
    //         l,
    //         font.getHyphenHBox.asInstanceOf[PrimitiveHBox[A]]
    //       )
    //       // Step 3.5: recombine hboxes into glue-seperated chunks and reset
    //       val recombinedLine = recombineSpaceSeperated(hs)
    //       ContainerHBox(recombinedLine)
    //     ).filter(p => p.hasPrimitiveContent)
    //   )

    // Step 4: Start inserting lines into pages, starting new pages
    // if no room remains for a line
    val pages: List[Page[A]] =
      generatePagesFromLines(
        brokenLines,
        PageTemplate(List(fullTemplateA4, temp2)),
        Nil,
        CodexPage.apply[A]
      )

    NaiveCodex[A](pages.reverse)

  def recombineSpaceSeperated[A >: FormattedString](
      hboxes: List[HBoxElem[A]]
  )(using f: Font): List[HBoxElem[A]] = hboxes match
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
  def generatePagesFromLines[A](
      lines: List[ContainerHBox[A] | Glue[A]],
      template: PageTemplate,
      pages: List[Page[A]],
      newPage: Function[PageTemplate, Page[A]]
  ): List[Page[A]] =
    lines match
      case Nil => pages
      case (l: ContainerHBox[A]) :: ls =>
        pages match
          case Nil =>
            generatePagesFromLines(
              lines,
              template,
              List(newPage(template)),
              newPage
            )
          case p :: ps if !p.canFit(l.height + l.depth) =>
            generatePagesFromLines(
              l :: ls,
              template,
              newPage(template) :: p :: ps,
              newPage
            )
          case p :: ps =>
            p.addLine(l, l.height + l.depth) match
              case Right(_) => println("TODO Handle these better! 1"); Nil
              case Left(p) =>
                generatePagesFromLines(ls, template, p :: ps, newPage)

      case (Glue(i, _, _)) :: ls =>
        pages match
          // If current glue won't fit on a page template area, start the next area
          case Nil =>
            generatePagesFromLines(
              ls,
              template,
              List(newPage(template)),
              newPage
            )
          case p :: ps if !p.canFit(i) =>
            generatePagesFromLines(
              ls,
              template,
              newPage(template) :: p :: ps,
              newPage
            )
          // And if it does, just add a spacing
          case p :: ps =>
            p.addVerticalSpace(i) match
              case Right(_) => println("TODO Handle these better! 2"); Nil
              case Left(p) =>
                generatePagesFromLines(ls, template, p :: ps, newPage)
