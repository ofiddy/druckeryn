package druckeryn.html

import scalatags.Text.all.*
import druckeryn.typesettingConstructs.SemanticChannels.SemanticChannel
import druckeryn.typesettingConstructs.SemanticChannels.TextualContent
import druckeryn.typesettingConstructs.SemanticChannels.Paragraphed
import druckeryn.documentStructure.RichText.FormattedString
import druckeryn.typesettingConstructs.SemanticChannels.Blocked
import java.io.File
import java.io.FileWriter
import scalatags.Text.TypedTag

final case class FormattedBlock[A](
    elements: List[A],
    htmlTag: TypedTag[String] = div
):
  override def toString(): String =
    "\n\n\n" + elements.mkString("\n") + "\n\n\n"

final case class GeneratedHTMLDoc[A](contents: List[FormattedBlock[A]])
    extends SemanticChannel
    with TextualContent
    with Paragraphed[A]
    with Blocked[FormattedBlock[A]]:

  def getSourceContentSegments: List[List[A]] = ???
  def getSourcePlainText: String = ???
  def getBlocks: List[FormattedBlock[A]] = contents

object HtmlCompiler:
  def toHtml[A >: FormattedString](
      path: String,
      doc: Blocked[FormattedBlock[A]]
  ): Unit =
    var topDiv = div()
    doc.getBlocks.foreach(b =>
      var thisDiv = b.htmlTag
      b.elements.foreach(_ match
        // TODO Styling
        case FormattedString(text, f) => thisDiv = thisDiv.apply(span(text))
        case _                        =>
      )
      topDiv = topDiv.apply(thisDiv)
    )
    val str = "<!DOCTYPE html>" + html(body(topDiv)).toString
    val file = FileWriter(path)
    file.write(str)
    file.close()
