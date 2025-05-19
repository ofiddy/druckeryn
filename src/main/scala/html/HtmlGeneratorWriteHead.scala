package druckeryn.html
import scala.reflect.Typeable
import scala.collection.immutable.Queue
import druckeryn.documentStructure.RichText.RichStringFormatting
import druckeryn.documentStructure.DocumentStructure.QueueAndWorkingWriteHead
import druckeryn.typesettingConstructs.Codex.ParagraphStyleWriteHead
import druckeryn.typesettingConstructs.PaddingNESW
import java.awt.Color
import druckeryn.documentStructure.BookElements.BorderArgs
import druckeryn.typesettingConstructs.ParagraphStyling

trait HtmlGeneratorWriteHead[A <: AnyRef: Typeable, M <: HtmlGeneratorWriteHead[
  A,
  M
]] extends QueueAndWorkingWriteHead[FormattedBlock[A], A | TaggedElement[A], M]
    with ParagraphStyleWriteHead[M]:
  this: M =>
  def currentFormatting: RichStringFormatting

  def previousAttemptHtml: Option[GeneratedHTMLDoc[A]]

  def safeFinal(using
      ps: ParagraphStyling,
      bg: Option[(java.awt.Color, druckeryn.typesettingConstructs.PaddingNESW)]
  ) =
    ((this :# FormattedBlock(
      this.workingBlock,
      ps,
      bg
    )) withWorkingElements Nil)

  def safeFinalBlocks(using
      ps: ParagraphStyling,
      bg: Option[(java.awt.Color, druckeryn.typesettingConstructs.PaddingNESW)]
  ) = safeFinal.finishedBlocks

  def getHtmlOnlyStyling: HtmlOnlyStyling
  def setHtmlOnlyStyling(f: HtmlOnlyStyling => HtmlOnlyStyling): M
  def getBg = getHtmlOnlyStyling.background
  def setBg(bg: Option[(Color, PaddingNESW)]) = setHtmlOnlyStyling(
    _.copy(background = bg)
  )
  def getBorder = getHtmlOnlyStyling.margin
  def setBorder(border: Option[BorderArgs]) = setHtmlOnlyStyling(
    _.copy(margin = border)
  )

case class HtmlOnlyStyling(
    background: Option[(Color, PaddingNESW)] = None,
    margin: Option[BorderArgs] = None
)
