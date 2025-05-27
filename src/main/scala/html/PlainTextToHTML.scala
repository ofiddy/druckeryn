package druckeryn.html

import druckeryn.documentStructure.PlainTextSource.Elements
import scalatags.Text.TypedTag
import scalatags.Text.all.*
import scala.reflect.Typeable
import druckeryn.documentStructure.DocumentStructure.BreakElement
import druckeryn.typesettingConstructs.InspectionElements.StringInspector
import druckeryn.documentStructure.DocumentStructure.ManuscriptContentsWriteHead
import druckeryn.typesettingConstructs.InspectionElements.Track
import druckeryn.documentStructure.RichText.<#
import druckeryn.documentStructure.RichText.FormattedString
import druckeryn.documentStructure.RichText.StringAwaitingFormatting
import druckeryn.util.TypeTestHelpers.given_Typeable_Nothing
import druckeryn.util.TypeTestHelpers.UnionTypeable
import scala.collection.immutable.Queue
import druckeryn.documentStructure.RichText.RichStringFormatting
import druckeryn.typesettingConstructs.ParagraphStyling
import druckeryn.typesettingConstructs.ParagraphDefaultStyling
import druckeryn.documentStructure.PlainTextSource.PlainTextConcrete

// val x = div(p("hello!"))

trait PlainTextToHTML[A <: AnyRef: Typeable]
    extends ManuscriptToHTML[A | Elements]:
  type PlainTextElements = A | Elements
  given Typeable[A | Elements] = UnionTypeable[A, Elements]
  def plainTextSourceToHtml(
      pts: PlainTextConcrete[A],
      style: ParagraphStyling = ParagraphDefaultStyling
  ) =
    val wh =
      PlainTextToHTMLWriteHead(
        getManuscriptContents = pts.contents.toList,
        currentStyling = style
      )
    super.apply(wh)

  def plainTextSourceGenerator[
      M <: ManuscriptContentsWriteHead[A | PlainTextElements] &
        HtmlGeneratorWriteHead[A | PlainTextElements, M]
  ](
      writeHead: M,
      element: Elements
  ): M =
    element match
      case BreakElement(size) =>
        if !writeHead.workingBlock.isEmpty then
          (writeHead :# FormattedBlock(
            writeHead.workingBlock,
            writeHead.currentStyling,
            writeHead.getStyledDiv()
          )) withWorkingElements Nil
        else writeHead
      case s: String =>
        writeHead :+ (s <# writeHead.currentFormatting)

      case StringInspector(anchorTrack, f) =>
        writeHead.previousAttemptHtml match
          case Some(prev) =>
            f(prev) match
              case None        => writeHead
              case Some(value) => writeHead :+ value
          case None => writeHead

      case t: Track =>
        writeHead :+ t

      case f: FormattedString => writeHead :+ f

      case StringAwaitingFormatting(text, f) =>
        writeHead :+ (text <# f(writeHead.currentFormatting))

class UnextendedPlainTextToHtml(using UnionTypeable[Nothing, Elements])
    extends PlainTextToHTML[Nothing]:
  override def htmlGenerator[
      M <: ManuscriptContentsWriteHead[Elements] &
        HtmlGeneratorWriteHead[Elements, M]
  ](writeHead: M, element: Elements): M =
    plainTextSourceGenerator(writeHead, element)

case class PlainTextToHTMLWriteHead[A <: AnyRef: Typeable](
    currentStyling: ParagraphStyling = ParagraphDefaultStyling,
    finishedBlocks: Queue[FormattedBlock[A]] = Queue(),
    workingBlock: List[A | TaggedElement[A]] = Nil,
    previousAttemptHtml: Option[GeneratedHTMLDoc[A]] = None,
    getManuscriptContents: List[A] = Nil,
    htmlOnly: HtmlOnlyStyling = HtmlOnlyStyling()
) extends HtmlGeneratorWriteHead[A, PlainTextToHTMLWriteHead[A]]
    with ManuscriptContentsWriteHead[A]:

  override def currentFormatting: RichStringFormatting =
    currentStyling.formatting

  override def setStyling(ps: ParagraphStyling): PlainTextToHTMLWriteHead[A] =
    copy(currentStyling = ps)

  override def withNewContents(
      q: Queue[FormattedBlock[A]],
      l: List[A | TaggedElement[A]]
  ) =
    copy(finishedBlocks = q, workingBlock = l)

  override def getHtmlOnlyStyling: HtmlOnlyStyling = htmlOnly
  override def setHtmlOnlyStyling(f: HtmlOnlyStyling => HtmlOnlyStyling) =
    copy(htmlOnly = f(htmlOnly))
