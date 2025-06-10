package druckeryn.html

import druckeryn.documentStructure.BookManuscript.CombinedElements
import druckeryn.documentStructure.BookElements.BookElements
import scala.reflect.Typeable
import druckeryn.documentStructure.BookManuscript.BookConcrete
import druckeryn.util.TypeTestHelpers.UnionTypeable
import druckeryn.documentStructure.BookElements.*
import druckeryn.documentStructure.PlainTextSource.Elements
import druckeryn.documentStructure.DocumentStructure.ManuscriptContentsWriteHead
import druckeryn.util.TypeTestHelpers.given_Typeable_Nothing
import scalatags.Text.all.*
import druckeryn.documentStructure.InlinableElements
import druckeryn.documentStructure.HoldsOtherElements
import druckeryn.documentStructure.BookManuscript.BookPlate
import scala.collection.immutable.Queue
import java.util.Base64
import java.nio.file.Files
import java.nio.file.Paths
import druckeryn.documentStructure.RichText.<#
import java.awt.Color
import druckeryn.citation.unsrtnat_citationToFormattedStrings
import druckeryn.typesettingConstructs.ParagraphStyling
import druckeryn.font.Fonts.FontWeightCommands
import druckeryn.typesettingConstructs.PaddingNESW
import druckeryn.typesettingConstructs.ParagraphDefaultStyling
import druckeryn.typesettingConstructs.paragraphOps

trait BookToHTML[A <: AnyRef: Typeable]
    extends PlainTextToHTML[A | CombinedElements]:
  def bookToHtml(
      b: BookConcrete[A],
      style: ParagraphStyling = ParagraphDefaultStyling
  ): GeneratedHTMLDoc[A | CombinedElements] =
    given Typeable[A | CombinedElements] = UnionTypeable[A, CombinedElements]
    val wh =
      PlainTextToHTMLWriteHead(
        getManuscriptContents = b.contents.toList,
        currentStyling = style
      )
    super.apply(wh)

  def SectionStylingMap = Map[Int, ParagraphStyling => ParagraphStyling](
    (
      1,
      _.withFormatting(_ -> (_ withSize 24 printed FontWeightCommands.Bold))
        .copy(interParagraphSkip = 24)
    ),
    (
      2,
      _.withFormatting(_ -> (_ withSize 18 printed FontWeightCommands.Bold))
        .copy(interParagraphSkip = 12)
    ),
    (
      3,
      _.withFormatting(_ -> (_ withSize 18)).copy(interParagraphSkip = 12)
    ),
    (
      4,
      _.withFormatting(_ -> (_ withSize 16))
        .copy(interParagraphSkip = 12)
    )
  ).withDefault(_ => identity[ParagraphStyling])

  def bookElementsSourceGenerator[
      M <: ManuscriptContentsWriteHead[A | CombinedElements] &
        HtmlGeneratorWriteHead[A | CombinedElements, M]
  ](wh: M, element: CombinedElements): M =
    import druckeryn.documentStructure.BookElements.given
    given Typeable[HoldsOtherElements[A | CombinedElements]] =
      druckeryn.documentStructure.given_Typeable_HoldsOtherElements
    given (A | CombinedElements => M => M) = e => htmlGenerator(_, e)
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
        given ParagraphStyling = wh.currentStyling
        given bg: Option[(Color, PaddingNESW)] = wh.getBg
        val f = SectionStylingMap(level)
        val setContents =
          wh.safeFinal
            .withParagraphStyling(f)
            .mapWorking(s.titleBody)((e) => htmlGenerator(_, e))
        wh.safeFinal :# FormattedBlock(
          setContents,
          f(wh.currentStyling),
          wh.getStyledDiv(tag)
        )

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
        given ps: ParagraphStyling = wh.currentStyling
        given bg: Option[(Color, PaddingNESW)] = wh.getBg
        val blocks = htmlGenerator(
          wh.safeFinal.contextless,
          contents
        ).safeFinal.finishedBlocks
        wh.safeFinal :# FormattedBlock(blocks.toList, ps, wh.getStyledDiv(ul))

      case summon[Typeable[HoldsOtherElements[A | CombinedElements]]](
            l @ ListBulletpoint(depths)
          ) =>
        given ps: ParagraphStyling = wh.currentStyling
        given bg: Option[(Color, PaddingNESW)] = wh.getBg
        val blocks = htmlGenerator(
          wh.safeFinal.withNewContents(Queue(), Nil),
          l.innerPlate
        ).safeFinal.finishedBlocks
        wh.safeFinal :# FormattedBlock(blocks.toList, ps, wh.getStyledDiv(li))

      case summon[Typeable[HoldsOtherElements[A | CombinedElements]]](
            BookPlate(contents)
          ) =>
        wh =<= (_ thenSet contents)

      case Image(image, caption, background) =>
        image match
          case i: SvgImage =>
            given ps: ParagraphStyling = wh.currentStyling
            given bg: Option[(Color, PaddingNESW)] = wh.getBg
            wh.safeFinal :# FormattedBlock(
              Nil,
              ps,
              wh.getStyledDiv(
                img(
                  src := ("data:image/svg+xml;base64," + Base64
                    .getEncoder()
                    .encodeToString(i.source.toString().getBytes()))
                )(width := 200)(alt := "TODO")
              )
            )

          case i: com.lowagie.text.Image =>
            given ps: ParagraphStyling = wh.currentStyling
            given bg: Option[(Color, PaddingNESW)] = wh.getBg
            val url = i.getUrl()
            val extension =
              url.toString().substring(url.toString().lastIndexOf('.'))
            val supportedTypes = List("png", "gif", "jpg", "jpeg")
            if supportedTypes.contains(extension.toLowerCase())
            then
              wh.safeFinal :# FormattedBlock(
                elements = Nil,
                ps,
                wh.getStyledDiv(
                  img(
                    src := (s"data:image/${extension.toLowerCase()};base64," + Base64
                      .getEncoder()
                      .encodeToString(
                        Files.readString(Paths.get(url.toURI())).getBytes()
                      ))
                  )(width := 200)(alt := "TODO")
                )
              )
            else
              wh.logError(
                "Unsupported image extension for HTML render: " + url.toString()
              ); wh

      case c: CitationElement =>
        val style = wh.currentFormatting
        val num = wh.getExpandedContents
          .collect { case c: CitationElement =>
            c.citation
          }
          .distinct
          .indexOf(c.citation) + 1
        wh :+ ("[" <# style) :+ (num.toString <# (style -> (_ withColour Color(
          0,
          0,
          255
        )))) :+ ("]" <# style)

      case Bibliography() =>
        given ps: ParagraphStyling = wh.currentStyling
        given bg: Option[(Color, PaddingNESW)] = wh.getBg
        val wh2 = wh.safeFinal :# FormattedBlock(Nil, ps, hr)
        wh2.getExpandedContents
          .collect { case c: CitationElement =>
            c.citation
          }
          .distinct
          .zipWithIndex
          .foldLeft(wh2)((wh, c_i) =>
            val (citation, i) = c_i
            (wh :++ (s"[${i + 1}] " <# wh.currentFormatting -> (_ withColour Color(
              0,
              0,
              255
            ))) +: unsrtnat_citationToFormattedStrings(
              citation,
              wh.currentFormatting
            )).safeFinal
          )
          .safeFinal

      case ParagraphStyleSetter(styleFunc) => wh.withParagraphStyling(styleFunc)
      case WithBackground(colour, borders) => wh.setBg(Some(colour, borders))

      case summon[Typeable[HoldsOtherElements[A | CombinedElements]]](
            b @ BorderAround(
              BorderArgs(colour, (n, e, s, w), (padN, padE, padS, padW))
            )
          ) =>
        given ps: ParagraphStyling = wh.currentStyling
        given bg: Option[(Color, PaddingNESW)] = wh.getBg
        val safe = wh.safeFinal
        val blocks = htmlGenerator(
          safe.withNewContents(Queue(), Nil),
          b.innerPlate
        ).safeFinal.finishedBlocks
        safe :# FormattedBlock(
          blocks.toList,
          ps,
          wh.getStyledDiv(
            div(
              borderStyle := "solid",
              borderWidth := s"$n, $e, $s, $w",
              margin := s"-$padN, -$padE, -$padS, -$padW"
            )
          )
        )

      case summon[Typeable[HoldsOtherElements[A | CombinedElements]]](
            w @ WithFormatting(f)
          ) =>
        wh =<= (_ changeFormatting f thenSet w.subElems)

      case summon[Typeable[Table[A | CombinedElements]]](bookTable) =>
        given ps: ParagraphStyling = wh.currentStyling
        given bg: Option[(Color, PaddingNESW)] = wh.getBg
        val rows = bookTable.rows
        val safe = wh.safeFinal
        val tagRows = rows.map(r =>
          val tagCols = r.cols.map(c =>
            FormattedBlock[A | CombinedElements](
              wh.contextless
                .mapOver(c)((e: InlinableElements & (A | CombinedElements)) =>
                  htmlGenerator(_, e)
                )
                .safeFinal
                .finishedBlocks
                .toList,
              ps,
              td
            )
          )
          FormattedBlock[A | CombinedElements](tagCols, ps, tr)
        )
        safe :# FormattedBlock(tagRows, ps, table)
      case Table(_) => wh

      // ALL BELOW UNIMPLEMENTED
      case _: TableOfContents => wh // Purposefully so, in this case

class UnextendedBookToHtml(using UnionTypeable[Nothing, CombinedElements])
    extends BookToHTML[Nothing]:
  override def htmlGenerator[
      M <: ManuscriptContentsWriteHead[CombinedElements] &
        HtmlGeneratorWriteHead[CombinedElements, M]
  ](writeHead: M, element: CombinedElements): M =
    bookElementsSourceGenerator(writeHead, element)
