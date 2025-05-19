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
import scalatags.Text.RawFrag
import scala.reflect.Typeable
import druckeryn.documentStructure.RichText.RichStringFormatting

trait CouldBeTagged[A]
final case class TaggedElement[A](
    elements: List[A | CouldBeTagged[A]],
    htmlTag: TypedTag[String]
) extends CouldBeTagged[A]

final case class FormattedBlock[A: Typeable](
    elements: List[A | TaggedElement[A] | FormattedBlock[A]],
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
  def elementToHtml[A](
      divToAdd: TypedTag[String],
      element: A | TaggedElement[A] | FormattedBlock[A]
  ): TypedTag[String] =
    element match
      // TODO Styling
      case FormattedString(text, f) =>
        divToAdd.apply(richTextFormattingToSpan(f)(text))

      case TaggedElement(e, htmlTag) =>
        divToAdd(e.foldLeft(htmlTag)((d, e) => d.apply(elementToHtml(d, e))))
      case b: FormattedBlock[?] =>
        blockToHtml(divToAdd, b.asInstanceOf[FormattedBlock[A]])
      case _ => divToAdd

  def blockToHtml[A](
      divToAdd: TypedTag[String],
      block: FormattedBlock[A]
  ): TypedTag[String] =
    var thisDiv = block.htmlTag
    block.elements.foreach(e => thisDiv = elementToHtml(thisDiv, e))
    divToAdd.apply(thisDiv)

  def toHtml[A >: FormattedString](
      path: String,
      doc: Blocked[FormattedBlock[A]]
  ): Unit =
    var topDiv = div()
    doc.getBlocks.foreach(b =>
      var thisDiv = b.htmlTag
      b.elements.foreach(e => thisDiv = elementToHtml(thisDiv, e))
      topDiv = topDiv.apply(thisDiv)
    )
    val str = "<!DOCTYPE html>" + html(body(topDiv)).toString
    val file = FileWriter(path)
    file.write(str)
    file.close()

  def richTextFormattingToSpan(rsf: RichStringFormatting): TypedTag[String] =
    var acc = span()
    if rsf.kerning != 0 then acc = acc(letterSpacing := s"${rsf.kerning}pt")
    if rsf.smallCaps then acc = acc(css("font-variant-caps") := "small-caps")
    if rsf.underlined then acc = acc(textDecoration := "underline")
    if (rsf.xPointOffset != 0 || rsf.yPointOffset != 0) then
      acc = acc(
        css("offset-position") := s"${rsf.xPointOffset}pt ${rsf.yPointOffset}pt"
      )
    acc(color := s"rgb(${rsf.font.colour.getRed()},${rsf.font.colour
        .getGreen()},${rsf.font.colour.getBlue()})")
    acc
