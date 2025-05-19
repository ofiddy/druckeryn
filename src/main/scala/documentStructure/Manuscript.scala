package druckeryn.documentStructure

import scala.reflect.Typeable
import scala.collection.mutable
import druckeryn.typesettingConstructs.BoxAndGlue.ContainerHBox
import druckeryn.typesettingConstructs.Codex.Codex
import druckeryn.font.Fonts.Font
import druckeryn.typesettingConstructs.BoxAndGlue.breakIntoLines
import druckeryn.typesettingConstructs.BoxAndGlue.normalizeHboxes
import druckeryn.typesettingConstructs.BoxAndGlue.PrimitiveHBox
import druckeryn.typesettingConstructs.Codex.CodexPage
import druckeryn.typesettingConstructs.BoxAndGlue.HBoxElem
import druckeryn.typesettingConstructs.BoxAndGlue.wordFragmentToHBox
import scala.annotation.tailrec
import druckeryn.typesettingConstructs.Page.Page
import druckeryn.typesettingConstructs.Page.PageTemplate
import druckeryn.documentStructure.RichText.FormattedString
import druckeryn.typesettingConstructs.BoxAndGlue.VBoxElem
import druckeryn.typesettingConstructs.BoxAndGlue.Glue
import druckeryn.documentStructure.PlainTextSource.Elements
import druckeryn.typesettingConstructs.CharacterStream.CharacterStream
import druckeryn.typesettingConstructs.InspectionElements.InspectionElement
import scala.collection.immutable.Queue
import druckeryn.typesettingConstructs.BoxAndGlue.finishingGlue
import druckeryn.typesettingConstructs.BoxAndGlue.finishingPenalty
import druckeryn.typesettingConstructs.ParagraphStyling
import druckeryn.typesettingConstructs.ParagraphDefaultStyling
import druckeryn.typesettingConstructs.BoxAndGlue.Paragraph
import druckeryn.typesettingConstructs.TextAlignment._
import druckeryn.typesettingConstructs.Codex.CodexStyle
import druckeryn.typesettingConstructs.Codex.CodexStyleWriteHead
import druckeryn.typesettingConstructs.BoxAndGlue.KeepWith
import druckeryn.typesettingConstructs.BoxAndGlue.SectionBreak
import java.awt.Container
import druckeryn.typesettingConstructs.CommonIndents.noIndent
import druckeryn.typesettingConstructs.BoxAndGlue.EmptyGlue
import druckeryn.typesettingConstructs.BoxAndGlue.Penalty
import druckeryn.typesettingConstructs.ManuscriptPress
import druckeryn.typesettingConstructs.DslAdditions.addingParagraph
import druckeryn.typesettingConstructs.BoxAndGlue.VerticalSpace
import druckeryn.typesettingConstructs.BoxAndGlue.VerticalSpaceStyle
import druckeryn.util.TypeTestHelpers.IterableTypeable
import druckeryn.documentStructure.DocumentStructure.ManuscriptContentsWriteHead
import druckeryn.documentStructure.DocumentStructure.ElementSetterWriteHead
import druckeryn.documentStructure.DocumentStructure.PressWriteHead

object DocumentStructure:
  trait WriteHead
  trait ManuscriptContentsWriteHead[+A: Typeable] extends WriteHead:
    val log =
      collection.mutable.ArrayBuffer[String]()
    def getManuscriptContents: List[A]
    def getExpandedContents: List[A] =
      def getExpandedContentsHelper(a: A): List[A] =
        val align =
          druckeryn.documentStructure.given_Typeable_HoldsOtherElements
        a match
          case align(a2: HoldsOtherElements[A]) =>
            a :: a2.subElems
              .flatMap(getExpandedContentsHelper)
          case _ => List(a)
      getManuscriptContents.flatMap(getExpandedContentsHelper)

    def logError(s: String): Unit = log.addOne(s)

  trait QueueAndWorkingWriteHead[Q, L, W <: QueueAndWorkingWriteHead[Q, L, W]] extends WriteHead:
    this: W =>
    def finishedBlocks: Queue[Q]
    def workingBlock: List[L]
    def withNewContents(q: Queue[Q], l: List[L]): W

    def mapWorking[A](elems: Iterable[A])(f: A => W => W): List[L] =
      mapOver(elems)(f).workingBlock
    def addWorking[A](elems: Iterable[A])(f: A => W => W): W =
      :++(mapWorking(elems)(f))
    infix def mapOver[A](elems: Iterable[A])(f: A => W => W): W =
      elems.foldLeft(withNewContents(finishedBlocks, Nil))((wh, e) => f(e)(wh))
    infix def integrate[A](elems: Iterable[A])(f: A => W => W): W =
      elems.foldLeft(this)((wh, e) => f(e)(wh))
    infix def thenSet[A](elems: Iterable[A])(using f: A => W =>W): W = integrate(elems)(f)
    infix def =<=(f: W => W): W =
      this takingElementsFrom (f(this))
    infix def =<-(f: W => W): W =
      this takingElementsFrom (f(this.contextless))

    def contextless: W = withNewContents(Queue(), Nil)

    infix def updatingSetting(f: Queue[Q] => Queue[Q]): W =
      withNewContents(f(finishedBlocks), workingBlock)

    infix def :#(e: Q): W =
      withNewContents(finishedBlocks enqueue e, workingBlock)
    infix def :##(es: List[Q]): W =
      withNewContents(finishedBlocks enqueueAll es, workingBlock)

    infix def addingElement(l: L): W =
      withNewContents(finishedBlocks, workingBlock :+ l)
    infix def addingElements(ls: List[L]): W =
      withNewContents(finishedBlocks, workingBlock ++ ls)
    infix def :+ = addingElement
    infix def :++ = addingElements

    infix def withWorkingElements(ls: List[L]): W = withNewContents(finishedBlocks, ls)

    infix def takingElementsFrom(e: W): W =
      withNewContents(e.finishedBlocks, e.workingBlock)

  trait ElementSetterWriteHead[
      A <: AnyRef: Typeable,
      E <: ElementSetterWriteHead[A, E]
  ] extends QueueAndWorkingWriteHead[VBoxElem[A], HBoxElem[A], E]:
    this: E =>
    def setContents: Queue[VBoxElem[A]] = finishedBlocks
    def unfinishedParagraph: List[HBoxElem[A]] = workingBlock

    infix def commitWithStyle(style: ParagraphStyling) =
      given ParagraphStyling = style
      withNewContents(
        setContents addingParagraph unfinishedParagraph withSpaceAfter VerticalSpaceStyle(style.interParagraphSkip),
        Nil
      )

    infix def startingNewParagraphWith(p: List[HBoxElem[A]]): E =
      withNewContents(setContents, p)

  trait PressWriteHead[
      A >: FormattedString <: AnyRef,
      M <: ManuscriptContentsWriteHead[A] & CodexStyleWriteHead[A, M] &
        ElementSetterWriteHead[A, M]
  ]:
    def manuscriptPress: ManuscriptPress[A, M]
    def withManuscriptPress(m: ManuscriptPress[A, M]): M

  case class BreakElement(size: Float):
    override def toString(): String = ""

  trait Manuscript[A: Typeable, M <: Manuscript[A, M]]:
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
      A >: E <: AnyRef,
      M <: ManuscriptContentsWriteHead[A] & ElementSetterWriteHead[A, M]
  ] =
    (M, E) => M

  val manuscriptToCodex =
    [
        A >: FormattedString <: AnyRef: Typeable,
        M <: ManuscriptContentsWriteHead[A] & CodexStyleWriteHead[A, M] &
          ElementSetterWriteHead[A, M] & PressWriteHead[A, M]
    ] =>
      (
        setter: ElementToHBoxSetter[A, A, M]
      ) =>
        (writeHead: M) =>
          val paragraphs = writeHead.manuscriptPress.paragraphsToVBoxes(
            setter,
            writeHead.getManuscriptContents,
            writeHead
          )

          val LOCATION_ATTEMPT_LIMIT = 5

          @tailrec
          def attemptFilledGeneration(
              attemptsLeft: Int,
              latestCodex: Codex[A],
              writeHead: M
          ): Codex[A] =
            val writeHead2 = writeHead.recordCodexSetting(latestCodex)
            val newCodex = paragraphsToCodex(
              writeHead2,
              writeHead2.manuscriptPress.paragraphsToVBoxes(
                setter,
                writeHead2.getManuscriptContents,
                writeHead2
              )
            )
            if (newCodex == latestCodex || attemptsLeft <= 0) then latestCodex
            else attemptFilledGeneration(attemptsLeft - 1, newCodex, writeHead2)

          val codex = attemptFilledGeneration(
            LOCATION_ATTEMPT_LIMIT,
            paragraphsToCodex(writeHead, paragraphs),
            writeHead
          )
          println(writeHead.log.mkString("\n")); codex

  def paragraphsToCodex[
      A >: FormattedString <: AnyRef: Typeable,
      M <: ManuscriptContentsWriteHead[A] & CodexStyleWriteHead[A, M] &
        ElementSetterWriteHead[A, M] & PressWriteHead[A, M]
  ](
      wh: M,
      paragraphs: List[VBoxElem[A]]
  ): Codex[A] =
    given t: PageTemplate[A] = wh.getCodexWriteHead.pageTemplate
    val initialPages: List[Page[A]] = List(CodexPage(t))

    val setPages = wh.manuscriptPress.setParagraph(
      wh,
      initialPages,
      paragraphs,
      5,
      (initialPages, paragraphs)
    )
    Codex[A](setPages.reverse)(wh.getCodexWriteHead)

  def recombineSpaceSeperated[A >: FormattedString: Typeable](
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

  def alternatingKeepWithAndParagraph[A](
      cs: List[VBoxElem[A]]
  ): List[VBoxElem[A]] = cs match
    case (k @ KeepWith()) :: (p @ Paragraph(_, _)) :: cs2 =>
      k :: p :: alternatingKeepWithAndParagraph(cs2)
    case _ => Nil

trait ManuscriptToCodex[A >: FormattedString <: AnyRef: Typeable,
      M <: ManuscriptContentsWriteHead[A] & CodexStyleWriteHead[A, M] &
          ElementSetterWriteHead[A, M] & PressWriteHead[A, M]]:
  def writeHeadToCodex(
      writeHead: M
  ): Codex[A] =
    val paragraphs = writeHead.manuscriptPress.paragraphsToVBoxes(
            hboxGenerator,
            writeHead.getManuscriptContents,
            writeHead
          )

          val LOCATION_ATTEMPT_LIMIT = 5

          @tailrec
          def attemptFilledGeneration(
              attemptsLeft: Int,
              latestCodex: Codex[A],
              writeHead: M
          ): Codex[A] =
            val writeHead2 = writeHead.recordCodexSetting(latestCodex)
            val newCodex = paragraphsToCodex(
              writeHead2,
              writeHead2.manuscriptPress.paragraphsToVBoxes(
                hboxGenerator,
                writeHead2.getManuscriptContents,
                writeHead2
              )
            )
            if (newCodex == latestCodex || attemptsLeft <= 0) then latestCodex
            else attemptFilledGeneration(attemptsLeft - 1, newCodex, writeHead2)

          val codex = attemptFilledGeneration(
            LOCATION_ATTEMPT_LIMIT,
            paragraphsToCodex(writeHead, paragraphs),
            writeHead
          )
          println(writeHead.log.mkString("\n")); codex

  def hboxGenerator(
      writeHead: M,
      element: A
  ): M

  def paragraphsToCodex[
      A >: FormattedString <: AnyRef: Typeable,
      M <: ManuscriptContentsWriteHead[A] & CodexStyleWriteHead[A, M] &
        ElementSetterWriteHead[A, M] & PressWriteHead[A, M]
  ](
      wh: M,
      paragraphs: List[VBoxElem[A]]
  ): Codex[A] =
    given t: PageTemplate[A] = wh.getCodexWriteHead.pageTemplate
    val initialPages: List[Page[A]] = List(CodexPage(t))

    val setPages = wh.manuscriptPress.setParagraph(
      wh,
      initialPages,
      paragraphs,
      5,
      (initialPages, paragraphs)
    )
    Codex[A](setPages.reverse)(wh.getCodexWriteHead)