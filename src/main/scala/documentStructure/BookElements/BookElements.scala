package druckeryn.BookElements

import druckeryn.paragraphStyling.ParagraphStyling
import druckeryn.citation.Citation
import druckeryn.RichText.FormattedString
import druckeryn.InlinableElements
import druckeryn.BoxAndGlue.HBoxElem
import druckeryn.RichText.RichStringFormatting
import druckeryn.RichText.StringAwaitingFormatting
import druckeryn.BookManuscript.Book
import izumi.reflect.Tag
import java.awt.Graphics2D
import com.github.weisj.jsvg.SVGDocument
import druckeryn.HoldsOtherElements

sealed trait BookElements
class SectionTitle[A](val level: Int)(
    val titleBody: List[InlinableElements & A]
) extends BookElements
    with HoldsOtherElements[A]:
  def subElems: List[A] = titleBody

case class ParagraphStyleSetter(
    styleFunc: ParagraphStyling => ParagraphStyling
) extends BookElements

// The formatted strings composing the emphasis text are assumed to be of the surrounding style
case class Emphasis[A](text: List[InlinableElements & A])
    extends BookElements
    with InlinableElements
    with HoldsOtherElements[A]:
  def subElems: List[A] = text

case class WithFormatting[A](
    f: RichStringFormatting => RichStringFormatting
)(
    val is: List[InlinableElements & A]
) extends BookElements
    with InlinableElements

case class ListBulletpoint(depths: List[Int]) extends BookElements
case class ListStyleBeginning() extends BookElements

case class Bibliography() extends BookElements
class CitationElement(
    val citation: Citation,
    val annotation: Option[String] = None
) extends BookElements
    with InlinableElements

class TableOfContents() extends BookElements

case class Image[+A](
    img: com.lowagie.text.Image | SVGDocument,
    caption: List[InlinableElements & A]
) extends BookElements:
  def size: (Float, Float) = img match
    case i: com.lowagie.text.Image => (i.getPlainWidth(), i.getPlainHeight())
    case s: SVGDocument =>
      (s.size().getWidth().toFloat, s.size().getHeight().toFloat)

def isStyleSetter(x: Any) = x match
  case y: ParagraphStyleSetter => Some(y)
  case _                       => None
