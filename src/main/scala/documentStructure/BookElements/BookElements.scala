package druckeryn.documentStructure.BookElements

import druckeryn.documentStructure.InlinableElements
import druckeryn.documentStructure.HoldsOtherElements
import druckeryn.typesettingConstructs.ParagraphStyling
import druckeryn.documentStructure.RichText.RichStringFormatting
import druckeryn.citation.Citation
import com.github.weisj.jsvg.SVGDocument
import scala.reflect.Typeable
import scala.reflect.TypeTest
import druckeryn.util.TypeTestHelpers.IterableTypeable
import druckeryn.util.TypeTestHelpers.IntersectTypeable

sealed trait BookElements
case class SectionTitle[A](val level: Int)(
    val titleBody: List[InlinableElements & A]
) extends BookElements
    with HoldsOtherElements[A]:
  def subElems: List[A] = titleBody

case class ParagraphStyleSetter(
    styleFunc: ParagraphStyling => ParagraphStyling
) extends BookElements

given [A: Typeable]: Typeable[InlinableElements & A] =
  IntersectTypeable[A, InlinableElements]
given [A: Typeable]: Typeable[List[InlinableElements & A]] =
  IterableTypeable[InlinableElements & A, List[InlinableElements & A]]

given [A: Typeable]: Typeable[HoldsOtherElements[A]] with
  def unapply(x: Any): Option[x.type & HoldsOtherElements[A]] =
    x match
      case es: HoldsOtherElements[?] =>
        val text = es.subElems
        text match
          case Nil         => Some(x.asInstanceOf[x.type & Emphasis[A]])
          case (_: A) :: _ => Some(x.asInstanceOf[x.type & Emphasis[A]])
          case _           => None
      case _ => None

// The formatted strings composing the emphasis text are assumed to be of the surrounding style
case class Emphasis[A: Typeable](text: List[InlinableElements & A])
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
    with HoldsOtherElements[A]:
  def subElems = is

case class ListBulletpoint(depths: List[Int]) extends BookElements
case class ListStyleBeginning() extends BookElements

case class Bibliography() extends BookElements
class CitationElement(
    val citation: Citation,
    val annotation: Option[String] = None
) extends BookElements
    with InlinableElements

class TableOfContents() extends BookElements

class SvgImage(val source: AnyRef, val doc: SVGDocument):
  override def equals(that: Any): Boolean = that match
    case i2: SvgImage => i2.source == source
    case _            => false
  override def hashCode(): Int = source.hashCode()

given Conversion[SvgImage, SVGDocument] with
  def apply(x: SvgImage): SVGDocument = x.doc

case class Image[+A](
    img: com.lowagie.text.Image | SvgImage,
    caption: List[InlinableElements & A]
) extends BookElements:
  def size: (Float, Float) = img match
    case i: com.lowagie.text.Image => (i.getPlainWidth(), i.getPlainHeight())
    case s: SvgImage =>
      (s.size().getWidth().toFloat, s.size().getHeight().toFloat)

def isStyleSetter(x: Any) = x match
  case y: ParagraphStyleSetter => Some(y)
  case _                       => None

// Tables are under construction and somewhat experimental
// Expect bugs and edge cases with complex / edge case page layouts
final case class Row[A](cols: List[List[InlinableElements & A]])

final case class Table[A](rows: List[Row[A]]) extends BookElements
