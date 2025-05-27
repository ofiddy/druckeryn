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
import druckeryn.font.Typeface
import druckeryn.font.presetFonts.EB_Garamond_Font.eb_garamond_regular_face
import druckeryn.font.presetFonts.EB_Garamond_Font.eb_garamond_italic_face
import druckeryn.font.presetFonts.EB_Garamond_Font.eb_garamond_bold_face
import druckeryn.font.presetFonts.EB_Garamond_Font.eb_garamond_boldItalic_face
import druckeryn.typesettingConstructs.ParagraphStyling
import druckeryn.typesettingConstructs.TextAlignment
import druckeryn.font.presetFonts.Computer_Modern_Typewriter.cmu_typewriter_regular
import druckeryn.font.presetFonts.Computer_Modern_Typewriter.cmu_typewriter_regular_face
import druckeryn.font.presetFonts.Computer_Modern_Typewriter.cmu_typewriter_italic_face
import druckeryn.font.presetFonts.Computer_Modern_Typewriter.cmu_typewriter_bold_face
import druckeryn.font.presetFonts.Computer_Modern_Typewriter.cmu_typewriter_boldItalic_face
import druckeryn.font.presetFonts.IBM_Plex_Sans.ibm_plex_sans_regular
import druckeryn.font.presetFonts.IBM_Plex_Sans.ibm_plex_sans_regular_face
import druckeryn.font.presetFonts.IBM_Plex_Sans.ibm_plex_sans_bold_face
import druckeryn.font.presetFonts.IBM_Plex_Sans.ibm_plex_sans_italic_face
import druckeryn.font.presetFonts.IBM_Plex_Sans.ibm_plex_sans_boldItalic_face
import druckeryn.font.presetFonts.Galdeano.galdeano_regular_face
import java.awt.Color
import druckeryn.typesettingConstructs.PaddingNESW

trait CouldBeTagged[A]
final case class TaggedElement[A](
    elements: List[A | CouldBeTagged[A]],
    htmlTag: TypedTag[String]
) extends CouldBeTagged[A]

final case class FormattedBlock[A: Typeable](
    elements: List[A | TaggedElement[A] | FormattedBlock[A]],
    style: ParagraphStyling,
    htmlTag: TypedTag[String]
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
  val defaultFontToCssMap = Map[Typeface, TypedTag[String] => TypedTag[String]](
    (
      eb_garamond_regular_face,
      _(fontFamily := "\"EB Garamond\", serif")(
        fontWeight := 500
      )(fontStyle := "normal")
    ),
    (
      eb_garamond_italic_face,
      _(fontFamily := "\"EB Garamond\", serif")(
        fontWeight := 500
      )(fontStyle := "italic")
    ),
    (
      eb_garamond_bold_face,
      _(fontFamily := "\"EB Garamond\", serif")(
        fontWeight := 700
      )(fontStyle := "normal")
    ),
    (
      eb_garamond_boldItalic_face,
      _(fontFamily := "\"EB Garamond\", serif")(
        fontWeight := 700
      )(fontStyle := "italic")
    ),
    (
      cmu_typewriter_regular_face,
      _(fontFamily := "\"Reddit Mono\", monospace")(
        fontWeight := 400
      )(fontStyle := "normal")
    ),
    (
      cmu_typewriter_italic_face,
      _(fontFamily := "\"Reddit Mono\", monospace")(
        fontWeight := 400
      )(fontStyle := "italic")
    ),
    (
      cmu_typewriter_bold_face,
      _(fontFamily := "\"Reddit Mono\", monospace")(
        fontWeight := 700
      )(fontStyle := "normal")
    ),
    (
      cmu_typewriter_boldItalic_face,
      _(fontFamily := "\"Reddit Mono\", monospace")(
        fontWeight := 700
      )(fontStyle := "italic")
    ),
    (
      ibm_plex_sans_regular_face,
      _(fontFamily := "\"IBM Plex Sans\", sans-serif")(
        fontWeight := 400
      )(fontStyle := "normal")
    ),
    (
      ibm_plex_sans_bold_face,
      _(fontFamily := "\"IBM Plex Sans\", sans-serif")(
        fontWeight := 700
      )(fontStyle := "normal")
    ),
    (
      ibm_plex_sans_italic_face,
      _(fontFamily := "\"IBM Plex Sans\", sans-serif")(
        fontWeight := 400
      )(fontStyle := "italic")
    ),
    (
      ibm_plex_sans_boldItalic_face,
      _(fontFamily := "\"IBM Plex Sans\", sans-serif")(
        fontWeight := 700
      )(fontStyle := "normal")
    ),
    (
      galdeano_regular_face,
      _(fontFamily := "\"Galdeano\", sans-serif")(
        fontWeight := 400
      )(fontStyle := "normal")
    )
  ).withDefault(face =>
    _(fontFamily := "\"EB Garamond\", serif")(
      fontWeight := 500
    )(fontStyle := "normal")
  )

  def elementToHtml[A](
      divToAdd: TypedTag[String],
      element: A | TaggedElement[A] | FormattedBlock[A]
  )(using
      Map[Typeface, TypedTag[String] => TypedTag[String]]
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
  )(using
      Map[Typeface, TypedTag[String] => TypedTag[String]]
  ): TypedTag[String] =
    var thisDiv = justifying(block.htmlTag, block.style.justification)(
      marginTop := s"${block.style.interParagraphSkip}pt"
    )(marginBottom := s"${block.style.interParagraphSkip}pt")(
      // backgroundColor := (block.bg match
      //   case None => ""
      //   case Some(col, _) =>
      //     s"rgb(${col.getRed()},${col.getGreen()},${col.getBlue()})"
      // )
    )(paddingLeft := block.style.marginLeft)
    (paddingRight := block.style.marginRight)

    block.elements.foreach(e => thisDiv = elementToHtml(thisDiv, e))
    divToAdd.apply(thisDiv)

  def toHtml[A >: FormattedString](
      path: String,
      doc: Blocked[FormattedBlock[A]],
      fontMap: Map[Typeface, TypedTag[String] => TypedTag[String]] =
        defaultFontToCssMap,
      topLevelDiv: TypedTag[String] = div
  ): Unit =
    var topDiv = topLevelDiv
    doc.getBlocks.foreach(b => topDiv = blockToHtml(topDiv, b)(using fontMap))
    val str = "<!DOCTYPE html>" + html(
      head(link(rel := "preconnect")(href := "https://fonts.googleapis.com"))(
        link(rel := "preconnect")(href := "https://fonts.gstatic.com")(
          crossorigin := true
        )
      )
    )(
      body(topDiv)
    ).toString
    val file = FileWriter(path)
    file.write(str)
    file.close()

  def richTextFormattingToSpan(rsf: RichStringFormatting)(using
      fontMap: Map[Typeface, TypedTag[String] => TypedTag[String]]
  ): TypedTag[String] =
    var acc = span()
    // if rsf.kerning != 0 then acc = acc(letterSpacing := s"${rsf.kerning}pt")
    if rsf.smallCaps then acc = acc(css("font-variant-caps") := "small-caps")
    if rsf.underlined then acc = acc(textDecoration := "underline")

    acc = acc(color := s"rgb(${rsf.font.colour.getRed()},${rsf.font.colour
        .getGreen()},${rsf.font.colour.getBlue()})")
    acc = acc(fontSize := rsf.font.pointSize + "pt")
    acc = fontMap(rsf.font.face)(acc)
    acc

  def justifying(t: TypedTag[String], ta: TextAlignment): TypedTag[String] =
    ta match
      case TextAlignment.LeftRagged    => t(textAlign := "right")
      case TextAlignment.RightRagged   => t(textAlign := "left")
      case TextAlignment.CentreAligned => t(textAlign := "center")
      case TextAlignment.Justified     => t(textAlign := "justify")
