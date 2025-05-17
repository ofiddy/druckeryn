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

trait PlainTextToHTML[A](using
    UnionTypeable[A, Elements]
) extends ManuscriptToHTML[A | Elements]:
  type PlainTextElements = A | Elements
  def toHtml(pts: PlainTextConcrete[A]) =
    val wh =
      PlainTextToHTMLWriteHead(getManuscriptContents = pts.contents.toList)
    super.apply(wh)

  def plainTextSourceGenerator[
      M <: ManuscriptContentsWriteHead[PlainTextElements] &
        HtmlGeneratorWriteHead[PlainTextElements, M]
  ](
      writeHead: M,
      element: Elements
  ): M =
    element match
      case BreakElement(size) =>
        (writeHead :# writeHead.currentBlock) withElems Nil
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

case class PlainTextToHTMLWriteHead[A: Typeable](
    currentStyling: ParagraphStyling = ParagraphDefaultStyling,
    prevBlocks: Queue[FormattedBlock[A]] = Queue(),
    currentBlock: List[A] = Nil,
    previousAttemptHtml: Option[GeneratedHTMLDoc[A]] = None,
    getManuscriptContents: List[A] = Nil
) extends HtmlGeneratorWriteHead[A, PlainTextToHTMLWriteHead[A]]
    with ManuscriptContentsWriteHead[A]:

  override def currentFormatting: RichStringFormatting =
    currentStyling.formatting

  override def addingBlock(b: List[A]): PlainTextToHTMLWriteHead[A] =
    copy(prevBlocks = prevBlocks enqueue FormattedBlock(b))

  override def addingElem(a: A): PlainTextToHTMLWriteHead[A] =
    copy(currentBlock = currentBlock :+ a)

  override def withElems(as: List[A]): PlainTextToHTMLWriteHead[A] =
    copy(currentBlock = as)
