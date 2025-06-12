package druckeryn.documentStructure

import druckeryn.font.Fonts.Font
import druckeryn.documentStructure.PlainTextSource.PlainTextSource
import druckeryn.documentStructure.PlainTextSource.Elements
import druckeryn.documentStructure.PlainTextSource.elementToHBox
import druckeryn.documentStructure.DocumentStructure.ElementToHBoxSetter
import druckeryn.documentStructure.RichText.formattedStringToHBoxes
import druckeryn.documentStructure.RichText.FormattedString
import druckeryn.documentStructure.RichText.StringAwaitingFormatting
import druckeryn.documentStructure.RichText.RichStringFormatting
import druckeryn.typesettingConstructs.BoxAndGlue.ContainerHBox
import druckeryn.typesettingConstructs.BoxAndGlue.finishingGlue
import druckeryn.typesettingConstructs.BoxAndGlue.finishingPenalty
import druckeryn.documentStructure.DocumentStructure.Manuscript
import druckeryn.typesettingConstructs.BoxAndGlue.Glue
import druckeryn.typesettingConstructs.Codex.CodexStyle
import druckeryn.font.presetFonts.EB_Garamond_Font.eb_garamond_regular_face
import druckeryn.font.Fonts.FontWeightCommands._
import druckeryn.documentStructure.BookElements._
import druckeryn.typesettingConstructs.BoxAndGlue.Paragraph
import druckeryn.typesettingConstructs.ParagraphStyling
import druckeryn.typesettingConstructs.BoxAndGlue.PrimitiveHBox
import druckeryn.documentStructure.DocumentStructure.BreakElement
import druckeryn.typesettingConstructs.BoxAndGlue.HBoxElem
import druckeryn.typesettingConstructs.BoxAndGlue.VBoxElem
import scala.collection.immutable.Queue
import druckeryn.typesettingConstructs.TextAlignment
import druckeryn.documentStructure.BookElements.isStyleSetter
import druckeryn.typesettingConstructs.IndentationFunc
import druckeryn.typesettingConstructs.CommonIndents.noIndent
import druckeryn.typesettingConstructs.CommonIndents.firstLineLeftIndent
import scala.compiletime.ops.int
import druckeryn.font.presetFonts.EB_Garamond_Font.eb_garamond_italic_face
import druckeryn.typesettingConstructs.Page.Page
import druckeryn.typesettingConstructs.Page.ContentTemplate
import druckeryn.typesettingConstructs.Page.PageTemplate
import druckeryn.typesettingConstructs.SemanticChannels.PositionedHBox
import druckeryn.typesettingConstructs.pageConstants.PageSizes.A4Portrait
import druckeryn.typesettingConstructs.Page.CompletePageInspection
import druckeryn.typesettingConstructs.Codex.CodexPage
import scala.collection.mutable
import druckeryn.util.SmallCaps.toSmallCaps
import druckeryn.citation.Citation
import druckeryn.citation.unsrtnat_citationToFormattedStrings
import druckeryn.font.presetFonts.Galdeano.galdeano_regular_face
import druckeryn.typesettingConstructs.Codex.CodexStyleWriteHead
import druckeryn.typesettingConstructs.Codex.ManuscriptToCodexWriteHead
import druckeryn.documentStructure.DocumentStructure.ManuscriptContentsWriteHead
import druckeryn.documentStructure.RichText.given_Conversion_String_StringAwaitingFormatting
import druckeryn.font.Fonts.FontWeightCommands
import druckeryn.util.ListUtilities.mixFlatten
import druckeryn.typesettingConstructs.InspectionElements.PageNumberOf
import druckeryn.typesettingConstructs.Codex.Codex
import izumi.reflect.Tag
import izumi.reflect.macrortti.LightTypeTag
import druckeryn.typesettingConstructs.BoxAndGlue.SectionBreak
import druckeryn.typesettingConstructs.DslAdditions._
import druckeryn.documentStructure.BookElements.getImageWidthAndHeight
import druckeryn.documentStructure.BookElements.SvgImageHelpers.ImageFromSVG
import java.awt.Graphics2D
import java.awt.image.BufferedImage
import com.github.weisj.jsvg.SVGDocument
import druckeryn.documentStructure.BookElements.SvgImageHelpers.ImageFromSVGString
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
import druckeryn.documentStructure.DocumentStructure.ElementSetterWriteHead
import druckeryn.documentStructure.RichText.<#
import druckeryn.typesettingConstructs.ManuscriptPress
import druckeryn.documentStructure.DocumentStructure.PressWriteHead
import druckeryn.typesettingConstructs.DefaultManuscriptPress
import druckeryn.util.SettableOnce
import druckeryn.typesettingConstructs.TableRowStyling
import druckeryn.typesettingConstructs.BoxAndGlue.TableRow
import druckeryn.typesettingConstructs.BoxAndGlue.VerticalSpaceStyle
import scala.reflect.Typeable
import scala.reflect.TypeTest
import druckeryn.util.TypeTestHelpers.given
import druckeryn.util.TypeTestHelpers.*
import java.awt.Color
import java.awt.geom.Rectangle2D
import java.awt.BasicStroke
import java.awt.geom.Line2D
import druckeryn.typesettingConstructs.Codex.borderGraphicsGenerator
import druckeryn.typesettingConstructs.BoxAndGlue.KeepWith
import druckeryn.documentStructure.BookManuscript.CombinedElements
import druckeryn.documentStructure.BookManuscript.BookToCodexWriteHead
import druckeryn.documentStructure.BookManuscript.BookConcrete
import druckeryn.documentStructure.BookManuscript.BookPlate
import druckeryn.documentStructure.DocumentStructure.WriteHead
import druckeryn.documentStructure.BookManuscript.BookElementsWriteHead
import scala.annotation.implicitNotFound
import druckeryn.typesettingConstructs.paragraphOps
import druckeryn.typesettingConstructs.BoxAndGlue.GuaranteedVerticalSpaceAboveStyle

object BookManuscript:

  val defaultChapterFont = Font(eb_garamond_regular_face, 24)

  sealed trait UntypedBookPlate
  case class BookPlate[A](contents: List[A])
      extends UntypedBookPlate
      with HoldsOtherElements[A]:
    def subElems: List[A] = contents

  given [A: Typeable]: Typeable[BookPlate[A]] with
    def unapply(x: Any): Option[x.type & BookPlate[A]] = x match
      case BookPlate(IterableTypeable[A, List[A]](contents)) =>
        Some(x.asInstanceOf[x.type & BookPlate[A]])
      case _ => None

  type CombinedElements = BookElements | Elements | UntypedBookPlate

  class Book[A, B <: Book[A, B]](using
      Typeable[A],
      UnionTypeable[A, CombinedElements]
  ) extends PlainTextSource[A | CombinedElements, B](using
        UnionTypeable[A | CombinedElements, Elements]
      ):
    this: B =>
    type Macro = B ?=> B
    type Inlinable = InlinableElements & (A | CombinedElements)
    given Typeable[Inlinable] =
      IntersectTypeable[InlinableElements, A | CombinedElements]

    type MixedInline = Inlinable | List[Inlinable]
    given Typeable[MixedInline] =
      given Typeable[List[Inlinable]] =
        IterableTypeable[Inlinable, List[Inlinable]]
      UnionTypeable[Inlinable, List[Inlinable]]

    extension (is: List[StringAwaitingFormatting])
      def unary_-(using m: B) =
        is.foreach(m.add(_))
        ""

    extension (sc: StringContext)
      def set(args: MixedInline*): Macro =
        > {
          mix(args*).foreach(-_)
        }
      def mix(args: MixedInline*): List[Inlinable] =
        val inlinableParts =
          sc.parts.map(s => StringAwaitingFormatting(s, identity))
        (inlinableParts.zipWithIndex
          .dropRight(1)
          .flatMap((s, i) => List(s) ++ mixFlatten(Seq(args(i))))
          :+ inlinableParts.last).toList

    // Encapsulated to prevent other potential ArrayBuffers being used as list depths
    @implicitNotFound(
      "'lb' must be used within a list context: a 'StartList { ... }' may be missing"
    )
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
    def underlined(text: MixedInline*) =
      WithFormatting(_.copy(underlined = true))(mixFlatten(text).toList)

    def P(init: B ?=> Unit): B ?=> Unit =
      Plate {
        > {
          init
          -BreakElement(0)
        }
      }

    def Plate(init: B ?=> Unit): B ?=> Unit =
      (b: B) ?=>
        val plate = BookPlate(runInit(init))
        b.contents.append(plate)

    def runInit(init: B ?=> Unit): B ?=> List[A | CombinedElements] =
      (b: B) ?=>
        val stackContents = b.contents.toList
        b.contents.clear()
        init
        val result = b.contents.toList
        b.contents.clear()
        b.contents.appendAll(stackContents)
        result

    def withBorder(
        ba: BorderArgs
    )(init: B ?=> Unit): B ?=> Unit =
      -BorderAround(ba)(BookPlate(runInit(init)))

    // NOTE: As stands, only for Justified / Right-Ragged
    def StartList(init: ListDepth ?=> B ?=> Unit)(using
        depths: ListDepth = ListDepth(mutable.ArrayBuffer())
    ): Macro =
      given b: B = this
      depths.ds += 0
      b.add(BookList(BookPlate(runInit(init))))
      b

    def BulletPoint(using
        depths: ListDepth
    )(init: B ?=> ?): B ?=> ? = (b: B) ?=>
      val lastDepth = depths.ds.last
      depths.ds.dropRightInPlace(1).addOne(lastDepth + 1)
      b.add(ListBulletpoint(depths.ds.toList)(BookPlate(runInit(init))))

    def lb(using depths: ListDepth)(init: B ?=> ?): B ?=> ? =
      BulletPoint(init)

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
    def it(is: MixedInline*) = Italicised(is*)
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
            xPointOffset = -rsf.font.pointSize * 0.26f,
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
            druckeryn.font.Fonts.Font(galdeano_regular_face, rsf.font.pointSize)
          )
      )

    def Cite(c: Citation, annotate: Option[String] = None): B ?=> Inlinable =
      val cite = CitationElement(c, annotate);
      cite

  class BookConcrete[A: Typeable]
      extends Book[A, BookConcrete[A]](using
        summon[Typeable[A]],
        UnionTypeable[A, CombinedElements]
      )
  class BasicBook extends BookConcrete[Nothing]
  type BookResult[A] = Book[A, BookConcrete[A]]

  trait BookElementsWriteHead[A, M <: BookElementsWriteHead[A, M]]
      extends WriteHead:
    def getEmphasisFunc: RichStringFormatting => RichStringFormatting =
      (_ -> (_ printed Italic))
    def setEmphasisFunc(f: RichStringFormatting => RichStringFormatting): M

  case class BookToCodexWriteHead[A >: FormattedString <: AnyRef: Typeable](
      manuWriteHead: ManuscriptToCodexWriteHead[A],
      emphasisFunc: RichStringFormatting => RichStringFormatting =
        _ -> (_ printed FontWeightCommands.Italic),
      untypedPress: (
          Typeable[A]
      ) => ManuscriptPress[A, BookToCodexWriteHead[A]] = (tt) =>
        DefaultManuscriptPress[A, BookToCodexWriteHead[A]](using tt)
  ) extends CodexStyleWriteHead[A, BookToCodexWriteHead[A]]
      with ManuscriptContentsWriteHead[A]
      with ElementSetterWriteHead[A, BookToCodexWriteHead[A]]
      with PressWriteHead[A, BookToCodexWriteHead[A]]
      with BookElementsWriteHead[A, BookToCodexWriteHead[A]]:
    val manuscriptPress = untypedPress(summon[Typeable[A]])

    def setEmphasisFunc(
        f: RichStringFormatting => RichStringFormatting
    ): BookToCodexWriteHead[A] = copy(emphasisFunc = f)
    override def getEmphasisFunc: RichStringFormatting => RichStringFormatting =
      emphasisFunc

    override def getCodexWriteHead: CodexStyle[A] =
      manuWriteHead.getCodexWriteHead
    override def updateCodexWriteHead(
        cs: CodexStyle[A]
    ): BookToCodexWriteHead[A] = copy(
      manuWriteHead = manuWriteHead.updateCodexWriteHead(cs)
    )
    override def previousCodexSetting: Option[Codex[A]] =
      manuWriteHead.previousCodexSetting
    override def recordCodexSetting(c: Codex[A]): BookToCodexWriteHead[A] =
      copy(manuWriteHead = manuWriteHead.recordCodexSetting(c))

    val getManuscriptContents: List[A] =
      manuWriteHead.getManuscriptContents

    export manuWriteHead.finishedBlocks
    export manuWriteHead.workingBlock
    def withNewContents(
        q: Queue[VBoxElem[A]],
        p: List[HBoxElem[A]]
    ): BookToCodexWriteHead[A] =
      copy(manuWriteHead = manuWriteHead.withNewContents(q, p))

    override def withManuscriptPress(
        m: ManuscriptPress[A, BookToCodexWriteHead[A]]
    ): BookToCodexWriteHead[A] =
      copy(untypedPress = (tt) => m)

trait BookToCodexExtensible[A <: AnyRef: Typeable, M <: CodexStyleWriteHead[
  A | CombinedElements,
  M
] & ManuscriptContentsWriteHead[A | CombinedElements] & ElementSetterWriteHead[A | CombinedElements, M] & BookElementsWriteHead[A | CombinedElements, M] & PressWriteHead[A | CombinedElements, M]]
    extends PlainTextSourceToCodex[A | CombinedElements, M]:
  type BookTypes = A | CombinedElements

  def bookGenerator(writeHead: M, x: CombinedElements): M =
    given Typeable[BookTypes] = UnionTypeable[A, CombinedElements]
    given Typeable[HoldsOtherElements[BookTypes]] =
      druckeryn.documentStructure.given_Typeable_HoldsOtherElements
    import druckeryn.documentStructure.BookElements.given
    x match
      case p: ParagraphStyleSetter =>
        writeHead.updateCodexWriteHead(
          writeHead.getCodexWriteHead.copy(paragraphStyling =
            p.styleFunc(writeHead.getCodexWriteHead.paragraphStyling)
          )
        )

      // Should override PlainTextSource's behaviour
      case BreakElement(size) =>
        given style: ParagraphStyling =
          writeHead.getCodexWriteHead.paragraphStyling
        val ps =
          if writeHead.unfinishedParagraph.isEmpty then Nil
          else writeHead.unfinishedParagraph :+ ghostElement(BreakElement(size))
        writeHead updatingSetting (_ addingParagraph ps withSpaceAfter VerticalSpaceStyle(
          style.interParagraphSkip
        )) startingNewParagraphWith Nil

      case s: String =>
        writeHead :++ (s <# writeHead.currentFormatting)
          .setAmong[BookTypes]

      case t: Table[?] =>
        summon[Typeable[Table[BookTypes]]].unapply(t) match
          case None => writeHead
          case Some(Table[BookTypes](contentRows)) =>
            val safe =
              writeHead commitWithStyle writeHead.getCodexWriteHead.paragraphStyling
            val tableStyle = writeHead.getCodexWriteHead.tableStyling
            val unsetRows = contentRows.zipWithIndex
              .map((r, i) =>
                val style = tableStyle.rowStyles(i)
                val paras = r.cols.zipWithIndex.map((c, i) =>
                  val set = writeHead.mapWorking(c)(e => hboxGenerator(_, e))
                  (
                    Paragraph[BookTypes](
                      ContainerHBox[BookTypes](
                        set :+ finishingGlue :+ finishingPenalty[
                          BookTypes
                        ]
                      ),
                      style._1(writeHead.getCodexWriteHead.paragraphStyling)
                    ),
                    tableStyle.getColumnWidthTransformer(
                      i,
                      r.cols.length,
                      writeHead.getCodexWriteHead.pageTemplate.size._1
                    )
                  )
                )
                TableRow[BookTypes](paras, TableRowStyling())
              )
            writeHead :## unsetRows :# VerticalSpaceStyle(
              writeHead.currentStyling.interParagraphSkip
            )(using writeHead.currentStyling)

      case s2: SectionTitle[?] =>
        summon[Typeable[SectionTitle[BookTypes]]].unapply(s2) match
          case None => writeHead
          case Some(s) =>
            val styling =
              writeHead.getCodexWriteHead.sectionStyleMap
                .getOrElse(s.level, SubSubSectionDefaultStyle)
            styling.displayFunc[BookTypes, M](styling)(hboxGenerator)(
              writeHead,
              s
            )

      case summon[Typeable[HoldsOtherElements[BookTypes]]](
            lb: ListBulletpoint[BookTypes]
          ) =>
        given style: ParagraphStyling =
          writeHead.getCodexWriteHead.paragraphStyling
        val bulletAndGlues =
          bulletToGlues[BookTypes](
            writeHead.getCodexWriteHead.listBulletStyling,
            lb.depths,
            style.formatting
          )
        val wh2 =
          (writeHead updatingSetting (_ addingParagraph writeHead.unfinishedParagraph withSpaceAfter VerticalSpaceStyle(
            style.interParagraphSkip
          )) startingNewParagraphWith (bulletAndGlues.flattenedContents))
        wh2.addWorking(lb.subElems)(e =>
          hboxGenerator(_, e)
        ) commitWithStyle (style)

      case bib: Bibliography =>
        val overall = writeHead.setContents
        val currentParagraph = writeHead.unfinishedParagraph
        val citations: List[Citation] =
          writeHead.getExpandedContents.collect { case c: CitationElement =>
            c.citation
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
            List(
              ListBulletpoint(List(i + 1))(
                BookPlate(
                  cs2.citationStyle(
                    cite,
                    cs2.paragraphStyling.formatting
                  )
                )
              ),
              BreakElement(0)
            )
          )
        writeHead takingElementsFrom bibList.foldLeft(
          (writeHead2)
        )((wh, elem) => hboxGenerator(wh, elem))

      case summon[Typeable[HoldsOtherElements[BookTypes]]](
            BookList(contents)
          ) =>
        val withStyle =
          writeHead commitWithStyle writeHead.currentStyling withParagraphStyling (_ changeMarginLeftBy writeHead.getCodexWriteHead.listTextIndent)
        writeHead takingElementsFrom hboxGenerator(withStyle, contents)

      case summon[Typeable[HoldsOtherElements[BookTypes]]](
            BookPlate(contents)
          ) =>
        writeHead takingElementsFrom contents.foldLeft(writeHead)((wh, e) =>
          hboxGenerator(wh, e)
        )
      case BookPlate(_) => writeHead

      case Image(src, caption, bg) =>
        given pStyle: ParagraphStyling =
          writeHead.getCodexWriteHead.paragraphStyling
        val imgStyle = writeHead.getCodexWriteHead.imageStyle

        val dims = src match
          case i: com.lowagie.text.Image =>
            (i.getPlainWidth(), i.getPlainHeight())
          case g2: SvgImage =>
            val g = g2.doc
            (g.size().width, g.size().height)

        val (width, height) = getImageWidthAndHeight(
          dims,
          imgStyle.size,
          writeHead.getCodexWriteHead.pageTemplate
        )

        ((((writeHead updatingSetting (
          _ addingParagraph writeHead.unfinishedParagraph withSpaceAfter VerticalSpaceStyle(
            0
          )
        )) :# (imgStyle.spaceBefore withStyle pStyle)) :# Paragraph(
          ContainerHBox(
            List(
              imgStyle.spacingLeft,
              PrimitiveHBox[A | CombinedElements](
                height,
                width,
                0,
                Image(src, caption, bg)
              ),
              imgStyle.spacingRight,
              finishingPenalty[A | CombinedElements]
            )
          ),
          summon[ParagraphStyling]
        )) :# (imgStyle.spaceAfter withStyle pStyle)) startingNewParagraphWith Nil

      case e: Elements =>
        plainTextSourceGenerator(writeHead, e)

      case t: TableOfContents =>
        val style = writeHead.getCodexWriteHead.tableOfContentsStyling
        val tt = summon[Typeable[SectionTitle[A | CombinedElements]]]
        val sections = writeHead.getManuscriptContents.collect { case tt(s) =>
          s
        }
        val wh = sections.foldLeft(
          writeHead
        )((wh, section) =>
          style.stylingFunc[BookTypes, M](hboxGenerator)(wh, section)
        )
        wh :# (SectionBreak withStyle writeHead.getCodexWriteHead.paragraphStyling)

      case WithBackground(colour, (n, e, s, w)) =>
        writeHead.appendGraphicsOperation((gf) =>
          (x, y, width, height) =>
            (g2d) =>
              gf(x, y, width, height)(g2d)
              g2d.setColor(colour)
              g2d.fill(
                Rectangle2D.Float(
                  x - w,
                  y - height - n,
                  width + e + w,
                  height + n + s
                )
              )
        )

      case summon[Typeable[HoldsOtherElements[BookTypes]]](
            b @ BorderAround(
              BorderArgs(colour, (n, e, s, w), (padN, padE, padS, padW))
            )
          ) =>
        val top = writeHead :# Glue(n + padN, 0, 0)(
          Some(
            writeHead.currentStyling appendGraphicsOperation ((gf) =>
              (x, y, width, height) =>
                (g2d) =>
                  gf(x, y, width, height)(g2d)
                  borderGraphicsGenerator(
                    BorderArgs(colour, (n, e, 0, w), (padN, padE, padS, padW))
                  )(x, y, width, height)(g2d)
            )
          )
        ) :# KeepWith()
        val body = hboxGenerator(
          top.appendGraphicsOperation((gf) =>
            (xOrigin, yOrigin, width, height) =>
              (g2d) =>
                gf(xOrigin, yOrigin, width, height)(g2d)
                borderGraphicsGenerator(
                  BorderArgs(colour, (0, e, 0, w), (padN, padE, padS, padW))
                )(xOrigin, yOrigin, width, height)(g2d)
          ),
          b.innerPlate
        )
        val bottom = body :# KeepWith() :# Glue(s + padS, 0, 0)(
          Some(
            writeHead.currentStyling appendGraphicsOperation ((gf) =>
              (x, y, width, height) =>
                (g2d) =>
                  gf(x, y, width, height)(g2d)
                  borderGraphicsGenerator(
                    BorderArgs(colour, (0, e, s, w), (padN, padE, padS, padW))
                  )(x, y, width, height)(g2d)
            )
          )
        )
        writeHead takingElementsFrom bottom

      case summon[Typeable[HoldsOtherElements[BookTypes]]](Emphasis(text)) =>
        writeHead takingElementsFrom writeHead
          .changeFormatting(writeHead.getEmphasisFunc)
          .integrate(text)(e => hboxGenerator(_, e))

      case summon[Typeable[HoldsOtherElements[BookTypes]]](
            a @ WithFormatting(f)
          ) =>
        given (A | CombinedElements => M => M) = e => hboxGenerator(_, e)
        writeHead =<= (_
          changeFormatting f
          thenSet a.is)

      case c: CitationElement =>
        val distinctCitations: List[Citation] =
          writeHead.getExpandedContents.collect { case c: CitationElement =>
            c.citation
          }.distinct
        val citationInline =
          writeHead.getCodexWriteHead.inlineCitationLabel(
            c.citation,
            distinctCitations,
            writeHead.getCodexWriteHead.paragraphStyling.formatting,
            c.annotation
          )
        writeHead :++ citationInline.flatMap(_.setAmong[BookTypes])

trait BookToCodex[A <: AnyRef: Typeable]
    extends BookToCodexExtensible[
      A,
      BookToCodexWriteHead[A | CombinedElements]
    ]:
  def toCodex(
      b: BookConcrete[A],
      style: CodexStyle[A | CombinedElements] = CodexStyle()
  ): Codex[BookTypes] =
    given Typeable[A | CombinedElements] = UnionTypeable[A, CombinedElements]
    val wh = BookToCodexWriteHead[A | CombinedElements](
      ManuscriptToCodexWriteHead(
        style,
        b.contents.toList
      ),
      untypedPress = (tt) =>
        DefaultManuscriptPress[A | CombinedElements, BookToCodexWriteHead[
          A | CombinedElements
        ]]
    )
    super.writeHeadToCodex(wh)

class UnextendedBookToCodex extends BookToCodex[Nothing]:
  override def hboxGenerator(
      writeHead: BookToCodexWriteHead[CombinedElements],
      element: CombinedElements
  ): BookToCodexWriteHead[CombinedElements] =
    bookGenerator(writeHead, element)
