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
import druckeryn.typesettingConstructs.PaddingNESW
import java.awt.Color
import druckeryn.typesettingConstructs.WeightsNESW
import druckeryn.documentStructure.DocumentStructure.Manuscript
import druckeryn.documentStructure.BookManuscript.BookConcrete
import druckeryn.documentStructure.BookManuscript.BookPlate
import druckeryn.documentStructure.RichText.StringAwaitingFormatting

sealed trait BookElements
case class SectionTitle[A: Typeable](val level: Int)(
    val titleBody: List[InlinableElements & A]
) extends BookElements
    with HoldsOtherElements[A]:
  def subElems: List[A] = titleBody
given [A: Typeable]: Typeable[SectionTitle[A]] with
  def unapply(x: Any): Option[x.type & SectionTitle[A]] =
    x match
      case s: SectionTitle[?]
          if summon[Typeable[List[InlinableElements & A]]]
            .unapply(s.titleBody)
            .isDefined =>
        Some(x.asInstanceOf[x.type & SectionTitle[A]])
      case _ => None

object SectionTitle:
  def apply[A >: StringAwaitingFormatting: Typeable](level: Int)(
      body: String
  ): SectionTitle[A] =
    SectionTitle[A](level)(List(StringAwaitingFormatting(body, identity)))
  val CHAPTER_LEVEL = 1
  val SECTION_LEVEL = 2
  val SUBSECTION_LEVEL = 3
  val SUBSUBSECTION_LEVEL = 4

case class ParagraphStyleSetter(
    styleFunc: ParagraphStyling => ParagraphStyling
) extends BookElements

given [A: Typeable]: Typeable[InlinableElements & A] =
  IntersectTypeable[A, InlinableElements]
given [A: Typeable]: Typeable[List[InlinableElements & A]] =
  IterableTypeable[InlinableElements & A, List[InlinableElements & A]]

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
  override def toString(): String = super.toString()

case class ListBulletpoint[A](depths: List[Int])(val innerPlate: BookPlate[A])
    extends BookElements
    with HoldsOtherElements[A]:
  def subElems: List[A] = innerPlate.subElems
case class BookList[A](innerPlate: BookPlate[A])
    extends BookElements
    with HoldsOtherElements[A]:
  def subElems: List[A] = innerPlate.subElems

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
    caption: List[InlinableElements & A],
    background: Boolean = false
) extends BookElements:
  def size: (Float, Float) = img match
    case i: com.lowagie.text.Image => (i.getPlainWidth(), i.getPlainHeight())
    case s: SvgImage =>
      (s.size().getWidth().toFloat, s.size().getHeight().toFloat)

case class BorderArgs(colour: Color, weights: WeightsNESW, borders: PaddingNESW)

case class WithBackground[A](colour: Color, borders: PaddingNESW)
    extends BookElements

case class BorderAround[A](args: BorderArgs)(val innerPlate: BookPlate[A])
    extends BookElements
    with HoldsOtherElements[A]:
  def subElems: List[A] = innerPlate.subElems

def isStyleSetter(x: Any) = x match
  case y: ParagraphStyleSetter => Some(y)
  case _                       => None

// Tables are under construction and somewhat experimental
// Expect bugs and edge cases with complex / edge case page layouts
final case class Row[A](cols: List[List[InlinableElements & A]])
given [A: Typeable]: Typeable[Row[A]] with
  def unapply(x: Any): Option[x.type & Row[A]] = x match
    case Row(cols) if cols.forall(_.forall {
          _ match
            case _: A => true
            case _    => false
        }) =>
      Some(x.asInstanceOf[x.type & Row[A]])
    case _ => None

final case class Table[A](rows: List[Row[A]]) extends BookElements
given [A: Typeable]: Typeable[Table[A]] with
  def unapply(x: Any): Option[x.type & Table[A]] =
    val tt = summon[Typeable[Row[A]]]
    x match
      case Table(rows) if rows.forall {
            _ match
              case tt(_) => true
              case _     => false
          } =>
        Some(x.asInstanceOf[x.type & Table[A]])
      case _ => None
