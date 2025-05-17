package druckeryn.html

import druckeryn.documentStructure.BookManuscript.CombinedElements
import druckeryn.documentStructure.BookElements.BookElements
import scala.reflect.Typeable
import druckeryn.documentStructure.BookManuscript.BookConcrete
import druckeryn.util.TypeTestHelpers.UnionTypeable
import druckeryn.documentStructure.BookElements.SectionTitle
import druckeryn.documentStructure.BookElements.ParagraphStyleSetter
import druckeryn.documentStructure.BookElements.Emphasis
import druckeryn.documentStructure.BookElements.WithFormatting
import druckeryn.documentStructure.BookElements.ListBulletpoint
import druckeryn.documentStructure.BookElements.ListStyleBeginning
import druckeryn.documentStructure.BookElements.Bibliography
import druckeryn.documentStructure.BookElements.CitationElement
import druckeryn.documentStructure.BookElements.TableOfContents
import druckeryn.documentStructure.BookElements.Image
import druckeryn.documentStructure.BookElements.WithBackground
import druckeryn.documentStructure.BookElements.WithBorder
import druckeryn.documentStructure.BookElements.BorderBeginning
import druckeryn.documentStructure.BookElements.BorderEnding
import druckeryn.documentStructure.BookElements.Table
import druckeryn.documentStructure.PlainTextSource.Elements
import druckeryn.documentStructure.DocumentStructure.ManuscriptContentsWriteHead
import druckeryn.util.TypeTestHelpers.given_Typeable_Nothing

trait BookToHTML[A <: AnyRef: Typeable]
    extends PlainTextToHTML[A | CombinedElements]:
  def toHtml(b: BookConcrete[A]) =
    given Typeable[A | CombinedElements] = UnionTypeable[A, CombinedElements]
    val wh =
      PlainTextToHTMLWriteHead(getManuscriptContents = b.contents.toList)
    super.apply(wh)

  def bookElementsSourceGenerator[
      M <: ManuscriptContentsWriteHead[A | CombinedElements] &
        HtmlGeneratorWriteHead[A | CombinedElements, M]
  ](wh: M, element: CombinedElements): M = element match
    case e: Elements => plainTextSourceGenerator(wh, e)

    // ALL BELOW UNIMPLEMENTED
    case SectionTitle(level)             => wh
    case ParagraphStyleSetter(styleFunc) => wh
    case Emphasis(text)                  => wh
    case WithFormatting(f)               => wh
    case ListBulletpoint(depths)         => wh
    case ListStyleBeginning()            => wh
    case Bibliography()                  => wh
    case _: CitationElement              => wh
    case _: TableOfContents              => wh
    case Image(img, caption, background) => wh
    case WithBackground(colour, borders) => wh
    case WithBorder(args)                => wh
    case BorderBeginning(args)           => wh
    case BorderEnding(args)              => wh
    case Table(rows)                     => wh

class UnextendedBookToHtml(using UnionTypeable[Nothing, CombinedElements])
    extends BookToHTML[Nothing]:
  override def htmlGenerator[
      M <: ManuscriptContentsWriteHead[CombinedElements] &
        HtmlGeneratorWriteHead[CombinedElements, M]
  ](writeHead: M, element: CombinedElements): M =
    bookElementsSourceGenerator(writeHead, element)
