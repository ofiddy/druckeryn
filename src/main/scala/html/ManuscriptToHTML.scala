package druckeryn.html
import scalatags.Text.all.*
import druckeryn.documentStructure.DocumentStructure.Manuscript
import scalatags.Text.TypedTag
import druckeryn.documentStructure.DocumentStructure.ManuscriptContentsWriteHead
import scala.reflect.Typeable
import druckeryn.html.GeneratedHTMLDoc

trait ManuscriptToHTML[A <: AnyRef: Typeable]:
  def apply[M <: ManuscriptContentsWriteHead[A] & HtmlGeneratorWriteHead[A, M]](
      manuscript: M
  ): GeneratedHTMLDoc[A] =
    val fullIteration = manuscript.getManuscriptContents
      .foldLeft(manuscript)((wh, e) => htmlGenerator(wh, e))
    GeneratedHTMLDoc(
      fullIteration.safeFinalBlocks(using fullIteration.currentStyling).toList
    )

  def htmlGenerator[
      M <: ManuscriptContentsWriteHead[A] & HtmlGeneratorWriteHead[A, M]
  ](
      writeHead: M,
      element: A
  ): M
