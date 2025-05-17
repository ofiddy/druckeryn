package druckeryn.html
import scala.reflect.Typeable
import scala.collection.immutable.Queue
import druckeryn.documentStructure.RichText.RichStringFormatting

trait HtmlGeneratorWriteHead[A: Typeable, M <: HtmlGeneratorWriteHead[A, M]]:
  def currentFormatting: RichStringFormatting

  def previousAttemptHtml: Option[GeneratedHTMLDoc[A]]
  def prevBlocks: Queue[FormattedBlock[A]]
  def currentBlock: List[A]

  def addingBlock(b: List[A]): M
  def addingElem(a: A): M
  infix def withElems(as: List[A]): M

  def :# = addingBlock
  def :+ = addingElem
  def :++(as: List[A]) = as.foldLeft(this)((wh, a) => wh :+ a)

  def safeFinal = ((this :# this.currentBlock) withElems Nil).prevBlocks
