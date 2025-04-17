package druckeryn

import druckeryn.Fonts.Font
import druckeryn.PlainTextSource.PlainTextSource
import druckeryn.DocumentStructure.manuscriptToCodex
import druckeryn.PlainTextSource.Elements
import druckeryn.PlainTextSource.elementToHBox
import druckeryn.DocumentStructure.ElementToHBoxSetter
import druckeryn.RichText.formattedStringToHBoxes
import druckeryn.RichText.FormattedString
import druckeryn.RichText.StringAwaitingFormatting
import druckeryn.RichText.RichStringFormatting
import druckeryn.BoxAndGlue.ContainerHBox
import druckeryn.BoxAndGlue.finishingGlue
import druckeryn.BoxAndGlue.finishingPenalty
import druckeryn.DocumentStructure.Manuscript
import druckeryn.BoxAndGlue.Glue
import druckeryn.Codex.CodexStyle
import druckeryn.presetFonts.EB_Garamond_Font.eb_garamond_regular_face
import druckeryn.Fonts.FontWeightCommands._
import druckeryn.BookElements._
import druckeryn.BoxAndGlue.Paragraph
import druckeryn.paragraphStyling.ParagraphStyling
import druckeryn.BoxAndGlue.PrimitiveHBox
import druckeryn.DocumentStructure.BreakElement
import druckeryn.BoxAndGlue.HBoxElem
import druckeryn.BoxAndGlue.VBoxElem
import scala.collection.immutable.Queue
import druckeryn.paragraphStyling.TextAlignment
import druckeryn.BookElements.isStyleSetter
import druckeryn.paragraphStyling.IndentationFunc
import druckeryn.paragraphStyling.CommonIndents.noIndent
import druckeryn.paragraphStyling.CommonIndents.firstLineLeftIndent
import scala.compiletime.ops.int
import druckeryn.presetFonts.EB_Garamond_Font.eb_garamond_italic_face
import druckeryn.typesettingConstructs.Page.Page
import druckeryn.typesettingConstructs.Page.ContentTemplate
import druckeryn.typesettingConstructs.Page.PageTemplate
import druckeryn.SemanticChannels.PositionedHBox
import druckeryn.PageSizes.A4Portrait
import druckeryn.typesettingConstructs.Page.CompletePageInspection
import druckeryn.Codex.CodexPage
import druckeryn.Codex.TwoColumnPageWithNumbers
import druckeryn.Codex.SingleColumnPageWithNumbers
import scala.collection.mutable
import druckeryn.SmallCaps.toSmallCaps
import druckeryn.citation.Citation
import druckeryn.citation.unsrtnat_citationToFormattedStrings
import druckeryn.presetFonts.Galdeano.galdeano_regular_face
import druckeryn.Codex.CodexStyleWriteHead
import druckeryn.Codex.ManuscriptToCodexWriteHead
import druckeryn.DocumentStructure.ManuscriptContentsWriteHead

object BookManuscript:

  val defaultChapterFont = Font(eb_garamond_regular_face, 24)

  type CombinedElements = BookElements | Elements

  class Book[A, B <: Book[A, B]]
      extends PlainTextSource[A | CombinedElements, Book[A, B]]:
    this: B =>
    type StyledMacro = Macro

    opaque type ListDepth = mutable.ArrayBuffer[Int]
    opaque type ChapterDepth = mutable.ArrayBuffer[Int]

    given Conversion[String, List[InlinableElements]] with
      def apply(s: String) = List(StringAwaitingFormatting(s, identity))

    // Section Presets
    def Chapter(text: String): Macro = > {
      // val levels = getSectionOccurencesString(contents.toList, 1)
      -SectionTitle(1)(text)
    }
    def Section(text: String): Macro = > {
      // val levels = getSectionOccurencesString(contents.toList, 2)
      -SectionTitle(2)(text)
    }
    def SubSection(text: String): Macro = > {
      // val levels = getSectionOccurencesString(contents.toList, 3)
      -SectionTitle(3)(text)
    }
    def Chapter(text: InlinableElements*): Macro = > {
      -SectionTitle(1)(text.toList)
    }

    // TODO Delete
    def mostRecentStyleSetter(using b: BookStyling) = contents.toList
      .map(isStyleSetter)
      .findLast(_.isDefined)
      .flatten
      .getOrElse(ParagraphStyleSetter(b.paragraphStyle))

    def Justify(j: TextAlignment): StyledMacro = > {
      -ParagraphStyleSetter(mostRecentStyleSetter.style.copy(justification = j))
    }
    def JustifiedText: StyledMacro = Justify(TextAlignment.Justified)
    def CentredText: StyledMacro = Justify(TextAlignment.CentreAligned)
    def LeftRaggedText: StyledMacro = Justify(TextAlignment.LeftRagged)
    def RightRaggedText: StyledMacro = Justify(TextAlignment.RightRagged)

    def LeftMargin(f: Float): StyledMacro = > {
      -ParagraphStyleSetter(mostRecentStyleSetter.style.copy(marginLeft = f))
    }
    def RightMargin(f: Float): StyledMacro = > {
      -ParagraphStyleSetter(mostRecentStyleSetter.style.copy(marginRight = f))
    }
    def TextFormatting(f: RichStringFormatting): StyledMacro =
      > {
        -ParagraphStyleSetter(mostRecentStyleSetter.style.copy(formatting = f))
      }

    def Indent(i: IndentationFunc): StyledMacro = > {
      -ParagraphStyleSetter(
        mostRecentStyleSetter.style.copy(indentationScheme = i)
      )
    }
    def NoIndent: StyledMacro = Indent(noIndent)
    def StartIndent(f: Float): StyledMacro = Indent(
      firstLineLeftIndent(f)
    )

    def ParagraphSpace(f: Float): StyledMacro = > {
      -ParagraphStyleSetter(
        mostRecentStyleSetter.style.copy(interParagraphSkip = f)
      )
    }

    def Bibliography(using cs: mutable.IndexedBuffer[Citation]): StyledMacro =
      val bs = summon[BookStyling]

      > {
        -BreakElement(Float.MaxValue)
        StartList {
          cs.toList.zipWithIndex.foreach(ci =>
            val (c, i) = ci
            -ListBulletpoint(
              summon[BookStyling].bibliographyLabelStyle,
              List(i + 1)
            )
            unsrtnat_citationToFormattedStrings(c, bs.paragraphStyle.formatting)
              .foreach(f => -f)
            -BreakElement(0)
          )
        }
      }

    def em(text: String): StyledMacro = > {
      -Emphasis(
        List(FormattedString(text, mostRecentStyleSetter.style.formatting))
      )
    }

    def P(init: B ?=> Unit): B ?=> ParagraphStyleSetter =
      (b: B) ?=>
        val prevStyle: SettableOnce[ParagraphStyling] = SettableOnce()
        b.add(ParagraphStyleSetter(f =>
          prevStyle.set(f)
          f
        ))
        // Hook for user-overriding styling
        val startStyle = ParagraphStyleSetter(identity)
        b.add(startStyle)
        init
        b.add(BreakElement(0))
        b.add(ParagraphStyleSetter(_ => prevStyle.get.get))
        startStyle

    // NOTE: As stands, only for Justified / Right-Ragged
    def StartList(init: ListDepth ?=> B ?=> Unit)(using
        depths: ListDepth = mutable.ArrayBuffer()
    ): StyledMacro =
      given b: B = this
      depths += 0
      b.add(BreakElement(0))
      val prevStyleSetter = b.mostRecentStyleSetter
      val prevStyle = prevStyleSetter.style
      val indentStyle =
        prevStyle.copy(marginLeft =
          prevStyle.marginLeft + summon[BookStyling].listTextIndent
        )
      b.add(ParagraphStyleSetter(indentStyle))
      init
      b.add(BreakElement(0))
      b.add(prevStyleSetter)
      b

    def BulletPoint(using
        depths: ListDepth,
        bs: BookStyling
    ): Macro =
      given b: B = this
      val lastDepth = depths.last
      depths.dropRightInPlace(1).addOne(lastDepth + 1)

      > { -ListBulletpoint(bs.listBulletStyle, depths.toList) }
    def +(using depths: ListDepth, bs: BookStyling): Macro =
      BulletPoint

    def Font(f: Font => Font): StyledMacro =
      val prevFormatting = mostRecentStyleSetter.style.formatting
      val prevFont = prevFormatting.font

      > {
        -ParagraphStyleSetter(
          mostRecentStyleSetter.style.copy(formatting =
            prevFormatting.copy(font = f(prevFont))
          )
        )
      }

    def Font(f: Font => Font, s: String): StyledMacro =
      val prevFont = mostRecentStyleSetter.style.formatting.font;
      > {
        -FormattedString(
          s,
          RichStringFormatting(font = f(prevFont))
        )
      }
    def Bolded(s: String): StyledMacro = Font(_ printed Bold, s)
    def Italicised(s: String): StyledMacro = Font(_ printed Italic, s)
    def b: String => StyledMacro = Bolded
    def i: String => StyledMacro = Italicised
    def Monospace(s: String): StyledMacro = Font(_ printed UnstyledMono, s)
    def code: String => StyledMacro = Monospace
    def SmallCaps(s: String): StyledMacro = > { -toSmallCaps(s) }

    def TeX: StyledMacro = > {
      val font = mostRecentStyleSetter.style.formatting.font
      -"T";
      -FormattedString(
        "E",
        RichStringFormatting(font, 0, 0.225f * font.pointSize)
      );
      -"X"
    }
    def LaTeX: StyledMacro = > {
      val font = mostRecentStyleSetter.style.formatting.font
      -"L"
      -FormattedString(
        "A",
        RichStringFormatting(
          font = font changeSizeBy -(font.pointSize * 0.2f),
          -font.pointSize * 0.2f,
          -0.2f * font.pointSize,
          kerning = -0.30f * font.pointSize
        )
      )
      TeX
    }

    def Druckeryn: StyledMacro =
      val mostRecentFormat = mostRecentStyleSetter.style.formatting;
      > {
        -FormattedString(
          "Druckeryn",
          mostRecentFormat.copy(font =
            druckeryn.Fonts.Font(
              galdeano_regular_face,
              mostRecentFormat.font.pointSize
            )
          )
        )
      }

    def Cite(c: Citation, annotate: Option[String] = None)(using
        cs: mutable.IndexedBuffer[Citation]
    ): StyledMacro =
      val citeNumber =
        if cs.contains(c) then cs.indexOf(c) + 1
        else
          cs += c
          cs.length
      val style = mostRecentStyleSetter.style.formatting

      > {
        summon[BookStyling]
          .citationInlineLabel(
            c,
            cs.toList,
            style -> (_ printed Unstyled),
            annotate
          )
          .foreach(f => -f)
      }

  class BookConcrete[A] extends Book[A, BookConcrete[A]]
  type BookResult[A] = Book[A, BookConcrete[A]]

  def defaultCodexSet(
      book: BookResult[Nothing],
      startStyle: CodexStyle[CombinedElements]
  ) =
    manuscriptToCodex[CombinedElements, ManuscriptToCodexWriteHead[
      CombinedElements
    ]](
      elementToHBox[CombinedElements, ManuscriptToCodexWriteHead[
        CombinedElements
      ]]
    )(ManuscriptToCodexWriteHead(startStyle, book.contents.toList))

  def elementToHBox[
      A >: CombinedElements,
      B <: CodexStyleWriteHead[A, B] & ManuscriptContentsWriteHead[A]
  ]: ElementToHBoxSetter[CombinedElements, A, B] =
    writeHead ?=>
      (x, overall, currentParagraph) =>
        x match
          case p: ParagraphStyleSetter =>
            (
              overall,
              currentParagraph :+ PrimitiveHBox(0, 0, 0, p),
              writeHead.updateCodexWriteHead(
                writeHead.getCodexWriteHead.copy(paragraphStyling =
                  p.f(writeHead.getCodexWriteHead.paragraphStyling)
                )
              )
            )

          // Should override PlainTextSource's behaviour
          case BreakElement(size) =>
            val style = writeHead.getCodexWriteHead.paragraphStyling
            (
              overall enqueue Paragraph(
                ContainerHBox(
                  currentParagraph :+ PrimitiveHBox(
                    0,
                    0,
                    0,
                    BreakElement(size)
                  ) :+ finishingGlue :+ finishingPenalty
                ),
                style
              ) enqueue Glue(style.interParagraphSkip + size, 0, 0),
              List(),
              writeHead
            )

          case s: String =>
            (
              overall,
              formattedStringToHBoxes[A](
                currentParagraph,
                s,
                writeHead.getCodexWriteHead.paragraphStyling.formatting
              ),
              writeHead
            )

          case Emphasis(text) =>
            (
              overall,
              text.foldLeft(currentParagraph)((c, tf) =>
                val FormattedString(t, f) = tf
                formattedStringToHBoxes[A](
                  c,
                  t,
                  f -> writeHead.getCodexWriteHead.emphasis
                )
              ),
              writeHead
            )

          case s: SectionTitle =>
            val styling =
              writeHead.getCodexWriteHead.sectionStyleMap
                .getOrElse(s.level, SubSubSectionDefaultStyle)
            styling.displayFunc[A, B](styling)(
              s,
              overall,
              currentParagraph
            )

          case lb: ListBulletpoint =>
            val style = writeHead.getCodexWriteHead.paragraphStyling
            val bulletAndGlues =
              bulletToGlues[A](lb.styling, lb.depths, style.formatting)
            if currentParagraph.isEmpty then
              (overall, List(bulletAndGlues), writeHead)
            else
              (
                overall enqueue Paragraph(
                  ContainerHBox(
                    currentParagraph :+ finishingGlue :+ finishingPenalty
                  ),
                  style
                ),
                List(bulletAndGlues),
                writeHead
              )

          case e: Elements =>
            druckeryn.PlainTextSource
              .elementToHBox[A, B](e, overall, currentParagraph)
