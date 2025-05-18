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
import druckeryn.documentStructure.BookElements.BookList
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
import scalatags.Text.all.*
import druckeryn.documentStructure.InlinableElements
import druckeryn.documentStructure.HoldsOtherElements
import druckeryn.documentStructure.BookManuscript.BookPlate
import scala.collection.immutable.Queue

trait BookToHTML[A <: AnyRef: Typeable]
    extends PlainTextToHTML[A | CombinedElements]:
  def toHtml(b: BookConcrete[A]): GeneratedHTMLDoc[A | CombinedElements] =
    given Typeable[A | CombinedElements] = UnionTypeable[A, CombinedElements]
    val wh =
      PlainTextToHTMLWriteHead(getManuscriptContents = b.contents.toList)
    super.apply(wh)

  def bookElementsSourceGenerator[
      M <: ManuscriptContentsWriteHead[A | CombinedElements] &
        HtmlGeneratorWriteHead[A | CombinedElements, M]
  ](wh: M, element: CombinedElements): M =
    import druckeryn.documentStructure.BookElements.given
    given Typeable[HoldsOtherElements[A | CombinedElements]] =
      druckeryn.documentStructure.given_Typeable_HoldsOtherElements
    element match
      case e: Elements => plainTextSourceGenerator(wh, e)
      case summon[Typeable[HoldsOtherElements[A | CombinedElements]]](
            s @ SectionTitle(level)
          ) =>
        val tag = level match
          case 1 => h1
          case 2 => h2
          case 3 => h3
          case 4 => h4
          case 5 => h5
          case _ => div
        val setContents =
          wh.safeFinal.mapWorking(s.titleBody)((e) => htmlGenerator(_, e))
        wh.safeFinal :# FormattedBlock(setContents, tag)

      case summon[Typeable[HoldsOtherElements[A | CombinedElements]]](
            Emphasis(text)
          ) =>
        wh :+ TaggedElement(
          wh.mapWorking(text)(e => htmlGenerator(_, e)),
          em
        )

      case summon[Typeable[HoldsOtherElements[A | CombinedElements]]](
            BookList(contents)
          ) =>
        val blocks = htmlGenerator(
          wh.safeFinal.withNewContents(Queue(), Nil),
          contents
        ).safeFinal.finishedBlocks
        wh.safeFinal :# FormattedBlock(blocks.toList, ul)
      case summon[Typeable[HoldsOtherElements[A | CombinedElements]]](
            l @ ListBulletpoint(depths)
          ) =>
        val blocks = htmlGenerator(
          wh.safeFinal.withNewContents(Queue(), Nil),
          l.innerPlate
        ).safeFinal.finishedBlocks
        wh.safeFinal :# FormattedBlock(blocks.toList, li)

      case summon[Typeable[HoldsOtherElements[A | CombinedElements]]](
            BookPlate(contents)
          ) =>
        wh takingElementsFrom wh.mapOver(contents)(e => htmlGenerator(_, e))

      // ALL BELOW UNIMPLEMENTED
      case ParagraphStyleSetter(styleFunc) => wh
      case WithFormatting(f)               => wh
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
