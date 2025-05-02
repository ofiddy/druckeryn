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
import druckeryn.RichText.given_Conversion_String_StringAwaitingFormatting
import druckeryn.Fonts.FontWeightCommands
import druckeryn.ListUtilities.mixFlatten
import druckeryn.InspectionElements.PageNumberOf
import druckeryn.Codex.Codex
import izumi.reflect.Tag
import izumi.reflect.macrortti.LightTypeTag
import druckeryn.BoxAndGlue.SectionBreak
import druckeryn.typesettingConstructs.DslAdditions._
import documentStructure.BookElements.getImageWidthAndHeight
import documentStructure.BookElements.SvgImageHelpers.ImageFromSVG
import java.awt.Graphics2D
import java.awt.image.BufferedImage
import com.github.weisj.jsvg.SVGDocument
import documentStructure.BookElements.SvgImageHelpers.ImageFromSVGString
import druckeryn.maths.ManualTexExpression
import druckeryn.maths.RegnellExp
import druckeryn.maths.given_RegnellExp_ManualTexExpression
import druckeryn.maths.NumberExpression
import druckeryn.maths.BinaryOpExpression
import druckeryn.maths.SymbolExpression
import druckeryn.maths.given_RegnellExp_NumberExpression
import druckeryn.maths.given_RegnellExp_SymbolExpression
import druckeryn.maths.given_RegnellExp_BinaryOpExpression
import druckeryn.maths.toTex

object BookManuscript:

  val defaultChapterFont = Font(eb_garamond_regular_face, 24)

  type CombinedElements = BookElements | Elements

  class Book[A, B <: Book[A, B]]
      extends PlainTextSource[A | CombinedElements, B]:
    this: B =>
    type Macro = B ?=> B
    type Inlinable = InlinableElements & (A | CombinedElements)
    type MixedInline = Inlinable | List[Inlinable]

    extension (is: List[StringAwaitingFormatting])
      def unary_-(using m: B) =
        is.foreach(m.add(_))
        ""

    extension (sc: StringContext)
      def set(args: MixedInline*): Macro =
        val inlinableParts =
          sc.parts.map(s => StringAwaitingFormatting(s, identity))
        val composedList = inlinableParts.zipWithIndex
          .dropRight(1)
          .flatMap((s, i) => List(s) ++ mixFlatten(Seq(args(i))))
          :+ inlinableParts.last;
        > {
          composedList.foreach(-_)
        }

    // trait RegnellWrappable[E]:
    //   def wrap(e: E): RegnellEquationWrapper[E]
    // extension [E: RegnellWrappable](e: E)
    //   def wrap = summon[RegnellWrappable[E]].wrap(e)

    // given RegnellWrappable[ManualTexExpression] with
    //   def wrap(e: ManualTexExpression) = RegnellEquationWrapper(e)

    // given RegnellWrappable[NumberExpression] with
    //   def wrap(e: NumberExpression) = RegnellEquationWrapper(e)

    // val x = RegnellEquationWrapper(
    //   BinaryOpExpression(
    //     SymbolExpression("+"),
    //     NumberExpression(2),
    //     NumberExpression(2)
    //   )
    // )

    // Encapsulated to prevent other potential ArrayBuffers being used as list depths
    case class ListDepth(ds: mutable.ArrayBuffer[Int])

    given stringToInline: Conversion[String, MixedInline] with
      def apply(s: String) = StringAwaitingFormatting(s, identity)

    type SectionTitlingFunc =
      B ?=> SectionTitle[A | CombinedElements]

    def SectionTitleFactory(level: Int)(
        text: MixedInline*
    ): B ?=> SectionTitle[A | CombinedElements] =
      (b: B) ?=>
        val s =
          SectionTitle[A | CombinedElements](level)(mixFlatten(text).toList)
        b.add(s)
        s
    // Section Presets
    def Chapter(t: MixedInline*): SectionTitlingFunc =
      SectionTitleFactory(1)(t*)
    def Section(t: MixedInline*): SectionTitlingFunc =
      SectionTitleFactory(2)(t*)
    def SubSection(t: MixedInline*): SectionTitlingFunc =
      SectionTitleFactory(3)(t*)
    def SubSubSection(t: MixedInline*): SectionTitlingFunc =
      SectionTitleFactory(4)(t*)

    def Justify(j: TextAlignment): Macro = > {
      -ParagraphStyleSetter(_.copy(justification = j))
    }
    def JustifiedText: Macro = Justify(TextAlignment.Justified)
    def CentredText: Macro = Justify(TextAlignment.CentreAligned)
    def LeftRaggedText: Macro = Justify(TextAlignment.LeftRagged)
    def RightRaggedText: Macro = Justify(TextAlignment.RightRagged)

    def LeftMargin(f: Float): Macro = > {
      -ParagraphStyleSetter(_.copy(marginLeft = f))
    }
    def RightMargin(f: Float): Macro = > {
      -ParagraphStyleSetter(_.copy(marginRight = f))
    }
    def TextFormatting(f: RichStringFormatting): Macro =
      > {
        -ParagraphStyleSetter(_.copy(formatting = f))
      }

    def Indent(i: IndentationFunc): Macro = > {
      -ParagraphStyleSetter(p => p.copy(indentationScheme = i))
    }
    def NoIndent: Macro = Indent(noIndent)
    def StartIndent(f: Float): Macro = Indent(
      firstLineLeftIndent(f)
    )

    def ParagraphSpace(f: Float): Macro = > {
      -ParagraphStyleSetter(
        _.copy(interParagraphSkip = f)
      )
    }

    def em(text: MixedInline*) =
      Emphasis(mixFlatten(text).toList)
    def underlined(text: String) =
      StringAwaitingFormatting(text, _.copy(underlined = true))

    def P(init: B ?=> Unit): B ?=> ParagraphStyleSetter =
      (b: B) ?=>
        val savedStyle = SettableOnce[ParagraphStyling]()
        b.add(ParagraphStyleSetter(p => { savedStyle.set(p); p }))
        val styleHook = ParagraphStyleSetter(identity)
        b.add(styleHook)
        init
        b.add(BreakElement(0))
        b.add(ParagraphStyleSetter(p => { savedStyle.getOrElse(p) }))
        styleHook

    // NOTE: As stands, only for Justified / Right-Ragged
    def StartList(init: ListDepth ?=> B ?=> Unit)(using
        depths: ListDepth = ListDepth(mutable.ArrayBuffer())
    ): Macro =
      given b: B = this
      depths.ds += 0
      b.add(BreakElement(0))
      val savedStyle = SettableOnce[ParagraphStyling]()
      b.add(ParagraphStyleSetter(p => { savedStyle.set(p); p }))
      b.add(ListStyleBeginning())
      init
      b.add(BreakElement(0))
      b.add(ParagraphStyleSetter(p => { savedStyle.getOrElse(p) }))
      b

    def BulletPoint(using
        depths: ListDepth
    ): Macro =
      val lastDepth = depths.ds.last
      depths.ds.dropRightInPlace(1).addOne(lastDepth + 1);
      > { -ListBulletpoint(depths.ds.toList) }

    def +(using depths: ListDepth): Macro =
      BulletPoint

    def ChangeFont(f: Font => Font): Macro =
      > {
        -ParagraphStyleSetter(p => p.fontChange(f))
      }

    def Font(f: Font => Font)(
        is: MixedInline*
    ): WithFormatting[A | CombinedElements] =
      WithFormatting(_ -> f)(mixFlatten(is).toList)

    def Bolded(is: MixedInline*) = Font(_ printed Bold)(is*)
    def Italicised(is: MixedInline*) = Font(_ printed Italic)(is*)
    def b(is: MixedInline*) = Bolded(is*)
    // def i(is: MixedInline*) = Italicised(is*)
    def Monospace(is: MixedInline*) = Font(_ printed UnstyledMono)(is*)
    def SmallCaps(is: MixedInline*) =
      WithFormatting(_.copy(smallCaps = true))(
        mixFlatten(is).toList
      )

    def BitmapImageFromSource(
        filepath: String
    ): B ?=> Image[A | CombinedElements] =
      val img = Image[A | CombinedElements](
        com.lowagie.text.Image.getInstance(filepath),
        Nil
      );
      > { -img }
      img

    def VectorImageFromSource(
        filepath: String
    ): B ?=> Image[A | CombinedElements] =
      val img = ImageFromSVG[A | CombinedElements](filepath);
      > { -img }
      img

    def VectorImageFromString(str: String): B ?=> Image[A | CombinedElements] =
      val img = ImageFromSVGString[A | CombinedElements](str);
      > { -img }
      img

    def TeX: List[StringAwaitingFormatting] = List(
      "T",
      StringAwaitingFormatting(
        "E",
        rsf =>
          rsf.copy(
            yPointOffset = rsf.font.pointSize * 0.175f,
            kerning = -rsf.font.pointSize * 0.15f,
            xPointOffset = -rsf.font.pointSize * 0.15f
          )
      ),
      "X"
    )

    def LaTeX: List[StringAwaitingFormatting] = (List(
      "L",
      StringAwaitingFormatting(
        "A",
        rsf =>
          rsf.copy(
            font = rsf.font changeSizeBy -(rsf.font.pointSize * 0.2f),
            xPointOffset = -rsf.font.pointSize * 0.2f,
            yPointOffset = -rsf.font.pointSize * 0.2f,
            kerning = -0.4f * rsf.font.pointSize
          )
      )
    ): List[StringAwaitingFormatting]) ++ TeX

    def Druckeryn =
      StringAwaitingFormatting(
        "Druckeryn",
        rsf =>
          rsf.copy(font =
            druckeryn.Fonts.Font(galdeano_regular_face, rsf.font.pointSize)
          )
      )

    def Cite(c: Citation, annotate: Option[String] = None): B ?=> Inlinable =
      val cite = CitationElement(c, annotate);
      cite

  class BookConcrete[A] extends Book[A, BookConcrete[A]]
  type BookResult[A] = Book[A, BookConcrete[A]]

  def defaultCodexSet(
      book: BookResult[Nothing],
      startStyle: CodexStyle[CombinedElements]
  ) =
    manuscriptToCodex[CombinedElements, BookToCodexWriteHead[
      CombinedElements
    ]](
      elementToHBox[CombinedElements, BookToCodexWriteHead[
        CombinedElements
      ]]
    )(
      BookToCodexWriteHead(
        ManuscriptToCodexWriteHead(startStyle, book.contents.toList)
      )
    )

  def elementToHBox[
      A >: CombinedElements <: AnyRef,
      B <: CodexStyleWriteHead[A, B] & ManuscriptContentsWriteHead[A] &
        InlinableTextElementResolverWriteHead[A]
  ]: ElementToHBoxSetter[CombinedElements, A, B] =
    writeHead ?=>
      (x, overall, currentParagraph) =>
        x match
          case p: ParagraphStyleSetter =>
            (
              overall,
              currentParagraph,
              writeHead.updateCodexWriteHead(
                writeHead.getCodexWriteHead.copy(paragraphStyling =
                  p.styleFunc(writeHead.getCodexWriteHead.paragraphStyling)
                )
              )
            )

          // Should override PlainTextSource's behaviour
          case BreakElement(size) =>
            given style: ParagraphStyling =
              writeHead.getCodexWriteHead.paragraphStyling
            val ps =
              if currentParagraph.isEmpty then Nil
              else currentParagraph :+ ghostElement(BreakElement(size))
            (
              overall addingParagraph ps withSpaceAfter style.interParagraphSkip,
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

          case s2: SectionTitle[?] =>
            val s = s2.asInstanceOf[SectionTitle[A]]
            val styling =
              writeHead.getCodexWriteHead.sectionStyleMap
                .getOrElse(s.level, SubSubSectionDefaultStyle)
            styling.displayFunc[A, B](styling)(
              s,
              overall,
              currentParagraph
            )

          case lb: ListBulletpoint =>
            given style: ParagraphStyling =
              writeHead.getCodexWriteHead.paragraphStyling
            val bulletAndGlues =
              bulletToGlues[A](
                writeHead.getCodexWriteHead.listBulletStyling,
                lb.depths,
                style.formatting
              )
            (
              overall addingParagraph currentParagraph withSpaceAfter style.interParagraphSkip,
              List(bulletAndGlues),
              writeHead
            )

          case bib: Bibliography =>
            val citations: List[Citation] =
              writeHead.getManuscriptContents.collect {
                case c: CitationElement => c.citation
              }.distinct
            val cs = writeHead.getCodexWriteHead
            val paragraphStyling =
              cs.paragraphStyling.copy(marginLeft =
                cs.paragraphStyling.marginLeft + cs.listTextIndent
              )
            val cs2 =
              cs.copy(
                listBulletStyling = cs.bibliographyCitationLabel,
                paragraphStyling = paragraphStyling
              )
            val writeHead2 = writeHead.updateCodexWriteHead(cs2)
            val bibList =
              citations.zipWithIndex.flatMap((cite, i) =>
                ListBulletpoint(List(i + 1)) +: cs2.citationStyle(
                  cite,
                  cs2.paragraphStyling.formatting
                ) :+ BreakElement(0)
              )
            val (finalOverall, finalPara) = bibList.foldLeft(
              (overall enqueue SectionBreak, currentParagraph)
            )((q_p, elem) =>
              val (overall, para) = q_p
              val (overall2, para2, _) =
                elementToHBox(using writeHead2)(
                  elem,
                  overall,
                  para
                )
              (overall2, para2)
            )
            (finalOverall, finalPara, writeHead)

          case c: CitationElement =>
            val distinctCitations: List[Citation] =
              writeHead.getManuscriptContents.collect {
                case c: CitationElement =>
                  c.citation
              }.distinct
            val citationInline =
              writeHead.getCodexWriteHead.inlineCitationLabel(
                c.citation,
                distinctCitations,
                writeHead.getCodexWriteHead.paragraphStyling.formatting,
                c.annotation
              )
            (
              overall,
              citationInline.foldLeft(currentParagraph)((p, fs) =>
                formattedStringToHBoxes(p, fs.text, fs.formatting)
              ),
              writeHead
            )

          case lb: ListStyleBeginning =>
            (
              overall,
              currentParagraph,
              writeHead.updateCodexWriteHead(
                writeHead.getCodexWriteHead.copy(paragraphStyling =
                  writeHead.getCodexWriteHead.paragraphStyling.copy(marginLeft =
                    writeHead.getCodexWriteHead.paragraphStyling.marginLeft + writeHead.getCodexWriteHead.listTextIndent
                  )
                )
              )
            )

          case i: InlinableElements =>
            (
              overall,
              currentParagraph ++ writeHead.resolve(i),
              writeHead
            )

          case Image(src, caption) =>
            given pStyle: ParagraphStyling =
              writeHead.getCodexWriteHead.paragraphStyling
            val imgStyle = writeHead.getCodexWriteHead.imageStyle

            val dims = src match
              case i: com.lowagie.text.Image =>
                (i.getPlainWidth(), i.getPlainHeight())
              case g: SVGDocument =>
                (g.size().width, g.size().height)

            val (width, height) = getImageWidthAndHeight(
              dims,
              imgStyle.size,
              writeHead.getCodexWriteHead.pageTemplate
            )
            (
              overall addingParagraph currentParagraph withSpaceAfter 0 enqueue imgStyle
                .spaceBefore() enqueue Paragraph(
                ContainerHBox(
                  List(
                    imgStyle.spacingLeft(),
                    PrimitiveHBox(height, width, 0, Image(src, caption)),
                    imgStyle.spacingRight(),
                    finishingPenalty
                  )
                ),
                summon[ParagraphStyling]
              ) enqueue imgStyle.spaceAfter(),
              Nil,
              writeHead
            )

          case e: Elements =>
            druckeryn.PlainTextSource
              .elementToHBox[A, B](e, overall, currentParagraph)

          case t: TableOfContents =>
            val style = writeHead.getCodexWriteHead.tableOfContentsStyling
            val sections = writeHead.getManuscriptContents.collect {
              case s: SectionTitle[?] => s.asInstanceOf[SectionTitle[A]]
            }
            val (withToc, last, wh) = sections.foldLeft(
              (overall, currentParagraph, writeHead)
            )((o_cp_wh, section) =>
              val (o, cp, wh) = o_cp_wh
              style.stylingFunc(wh, section, o, cp)
            )
            (withToc enqueue SectionBreak, last, writeHead)

  case class BookToCodexWriteHead[A >: FormattedString <: AnyRef](
      manuWriteHead: ManuscriptToCodexWriteHead[A],
      emphasisFunc: RichStringFormatting => RichStringFormatting =
        _ -> (_ printed FontWeightCommands.Italic)
  ) extends CodexStyleWriteHead[A, BookToCodexWriteHead[A]]
      with ManuscriptContentsWriteHead[A]
      with InlinableTextElementResolverWriteHead[A]:

    def resolve(
        i: InlinableElements & A
    ): List[HBoxElem[A]] = i match
      case e @ Emphasis(is) =>
        val is2 = is.asInstanceOf[List[InlinableElements & A]]
        val writeHead = updateCodexWriteHead(
          getCodexWriteHead.copy(paragraphStyling =
            getCodexWriteHead.paragraphStyling.copy(formatting =
              emphasisFunc(getCodexWriteHead.paragraphStyling.formatting)
            )
          )
        )
        is2.flatMap(i => writeHead.resolve(i))

      case w2: WithFormatting[?] =>
        val w = w2.asInstanceOf[WithFormatting[A & InlinableElements]]
        val writeHead = updateCodexWriteHead(
          getCodexWriteHead.copy(paragraphStyling =
            getCodexWriteHead.paragraphStyling.copy(formatting =
              w.f(getCodexWriteHead.paragraphStyling.formatting)
            )
          )
        )
        w.is.flatMap(i => writeHead.resolve(i))

      case c: CitationElement =>
        manuWriteHead.logError(
          "WARNING: Citations cannot be enclosed in any styling: move to body text"
        )
        List()

      case _ => manuWriteHead.resolve(i)

    override def getCodexWriteHead: CodexStyle[A] =
      manuWriteHead.getCodexWriteHead
    override def updateCodexWriteHead(
        cs: CodexStyle[A]
    ): BookToCodexWriteHead[A] = BookToCodexWriteHead(
      manuWriteHead = manuWriteHead.updateCodexWriteHead(cs),
      emphasisFunc
    )
    override def previousCodexSetting: Option[Codex[A]] =
      manuWriteHead.previousCodexSetting
    override def recordCodexSetting(c: Codex[A]): BookToCodexWriteHead[A] =
      copy(manuWriteHead = manuWriteHead.recordCodexSetting(c))

    override def getManuscriptContents: List[A] =
      manuWriteHead.getManuscriptContents
