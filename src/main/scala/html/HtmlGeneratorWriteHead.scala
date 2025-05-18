package druckeryn.html
import scala.reflect.Typeable
import scala.collection.immutable.Queue
import druckeryn.documentStructure.RichText.RichStringFormatting
import druckeryn.documentStructure.DocumentStructure.QueueAndWorkingWriteHead

trait HtmlGeneratorWriteHead[A <: AnyRef: Typeable, M <: HtmlGeneratorWriteHead[
  A,
  M
]] extends QueueAndWorkingWriteHead[FormattedBlock[A], A | TaggedElement[A], M]:
  this: M =>
  def currentFormatting: RichStringFormatting

  def previousAttemptHtml: Option[GeneratedHTMLDoc[A]]

  def safeFinal =
    ((this :# FormattedBlock(
      this.workingBlock
    )) withWorkingElements Nil)

  def safeFinalBlocks = safeFinal.finishedBlocks
