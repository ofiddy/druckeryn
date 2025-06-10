package druckeryn.typesettingConstructs

import druckeryn.typesettingConstructs.BoxAndGlue.ContainerHBox
import druckeryn.typesettingConstructs.BoxAndGlue.Glue
import druckeryn.typesettingConstructs.BoxAndGlue.HBox
import druckeryn.typesettingConstructs.BoxAndGlue.HBoxElem
import druckeryn.typesettingConstructs.SemanticChannels.Hyperlinks
import druckeryn.typesettingConstructs.SemanticChannels.ImageContent
import druckeryn.typesettingConstructs.SemanticChannels.Paginated
import druckeryn.typesettingConstructs.SemanticChannels.PositionedHBox
import druckeryn.typesettingConstructs.SemanticChannels.TextualContent

import java.awt.font.GlyphVector
import scala.collection.immutable.Queue
import druckeryn.typesettingConstructs.Page.Page
import java.awt.Rectangle
import druckeryn.typesettingConstructs.pageConstants.PageSizes.A4Portrait
import druckeryn.typesettingConstructs.Page.ContentTemplate
import druckeryn.typesettingConstructs.Page.PageTemplate
import druckeryn.font.Fonts.Font
import druckeryn.documentStructure.RichText.FormattedString
import druckeryn.documentStructure.RichText.RichStringFormatting
import druckeryn.font.presetFonts.EB_Garamond_Font.eb_garamond_regular
import druckeryn.typesettingConstructs.SemanticChannels.Paragraphed
import druckeryn.util.ListUtilities.splitByDelimiter
import druckeryn.documentStructure.DocumentStructure.BreakElement
import druckeryn.typesettingConstructs.BoxAndGlue.Penalty
import druckeryn.typesettingConstructs.BoxAndGlue.PrimitiveHBox
import druckeryn.typesettingConstructs.ParagraphStyling
import druckeryn.typesettingConstructs.Page.CompletePageInspection
import druckeryn.documentStructure.RichText.formattedStringToHBoxes
import druckeryn.font.presetFonts.EB_Garamond_Font.eb_garamond_italic_face
import java.text.Normalizer.Form
import druckeryn.typesettingConstructs.BoxAndGlue.wordToHBox
import druckeryn.typesettingConstructs.BoxAndGlue.normalizeHboxes
import druckeryn.font.Fonts.FontWeightCommands
import druckeryn.font.presetFonts.EB_Garamond_Font.eb_garamond_regular_face
import druckeryn.documentStructure.BookElements.ChapterDefaultStyle
import druckeryn.documentStructure.BookElements.SectionDefaultStyle
import druckeryn.documentStructure.BookElements.SubSectionDefaultStyle
import druckeryn.documentStructure.BookElements.SectionStyling
import druckeryn.documentStructure.DocumentStructure.ManuscriptContentsWriteHead
import druckeryn.documentStructure.DocumentStructure.WriteHead
import druckeryn.documentStructure.BookElements.BulletListDefaultStyling
import druckeryn.documentStructure.BookElements.BulletListStyling
import druckeryn.documentStructure.RichText.<#
import java.awt.Color
import druckeryn.citation.Citation
import druckeryn.citation.citationNumber
import druckeryn.citation.unsrtnat_citationToFormattedStrings
import druckeryn.documentStructure.RichText.StringAwaitingFormatting
import druckeryn.documentStructure.BookElements.TableOfContentsStyling
import izumi.reflect.Tag
import druckeryn.documentStructure.BookElements.ImageStyling
import druckeryn.documentStructure.BookElements.DefaultImageStyling
import druckeryn.documentStructure.DocumentStructure.ElementToHBoxSetter
import druckeryn.documentStructure.DocumentStructure.ElementSetterWriteHead
import druckeryn.typesettingConstructs.BoxAndGlue.VBoxElem
import druckeryn.typesettingConstructs.ManuscriptPress
import druckeryn.typesettingConstructs.DefaultManuscriptPress
import druckeryn.documentStructure.DocumentStructure.PressWriteHead
import druckeryn.typesettingConstructs.BoxAndGlue.finishingGlue
import druckeryn.documentStructure.InlinableElements
import druckeryn.typesettingConstructs.pageConstants.ProvidedPageTemplates.A4SingleColumnPageWithNumbers
import druckeryn.typesettingConstructs.pageConstants.PageSetup.given_Conversion_PageSize_PageSetup
import druckeryn.typesettingConstructs.BoxAndGlue.Paragraph
import druckeryn.typesettingConstructs.BoxAndGlue.VerticalSpace
import druckeryn.documentStructure.BookElements.TableStyling
import druckeryn.documentStructure.BookElements.DefaultTableStyling
import druckeryn.maths.TexPredefinedSymbols.max
import druckeryn.util.MathUtilities.rotateAboutPoint
import java.awt.Shape
import java.awt.geom.Rectangle2D
import java.awt.Graphics2D
import scala.reflect.Typeable
import druckeryn.util.TypeTestHelpers.UnionTypeable
import java.awt.geom.Line2D
import java.awt.Stroke
import java.awt.BasicStroke
import druckeryn.documentStructure.BookElements.BorderArgs
import druckeryn.documentStructure.BookElements.SectionTitle
import druckeryn.util.ToRoman.toRoman

object Codex:
  type ContentGraphicsFunc =
    (xOrigin: Float, yOrigin: Float, width: Float, Height: Float) => (
        (g: Graphics2D) => Unit
    )
  class ContentGraphicsWrapper(val f: ContentGraphicsFunc):
    def apply(a: Float, b: Float, c: Float, d: Float) = f(a, b, c, d)
    override def equals(that: Any): Boolean = that match
      case _: ContentGraphicsWrapper => true
      case _                         => false
    override def hashCode(): Int = "ContentGraphicsFunc".hashCode()

  def borderGraphicsGenerator(ba: BorderArgs): (ContentGraphicsFunc) =
    val BorderArgs(colour, (n, e, s, w), (padN, padE, padS, padW)) = ba
    (xOrigin, yOrigin, width, height) =>
      (g2d) =>
        g2d.setColor(colour)
        if n > 0 then
          g2d.setStroke(BasicStroke(n))
          g2d.draw(
            Line2D.Float(
              xOrigin - padW,
              yOrigin - padN - height,
              xOrigin + padE + width,
              yOrigin - padN - height
            )
          )
        if e > 0 then
          g2d.setStroke(BasicStroke(e))
          g2d.draw(
            Line2D.Float(
              xOrigin + padE + width,
              yOrigin - height - padN,
              xOrigin + padE + width,
              yOrigin + padS
            )
          )
        if w > 0 then
          g2d.setStroke(BasicStroke(w))
          g2d.draw(
            Line2D.Float(
              xOrigin - padW,
              yOrigin - height - padN,
              xOrigin - padW,
              yOrigin + padS
            )
          )
        if s > 0 then
          g2d.setStroke(BasicStroke(s))
          g2d.draw(
            Line2D.Float(
              xOrigin - padW,
              yOrigin + padS,
              xOrigin + width + padE,
              yOrigin + padS
            )
          )

  val identityGraphicsFunc: ContentGraphicsFunc = (_, _, _, _) => (_) => ()

  trait ParagraphStyleWriteHead[P <: ParagraphStyleWriteHead[P]]
      extends WriteHead:
    def currentStyling: ParagraphStyling
    def setStyling(ps: ParagraphStyling): P

    infix def withParagraphStyling(f: ParagraphStyling => ParagraphStyling) =
      setStyling(
        f(currentStyling)
      )
    def currentFormatting: RichStringFormatting =
      currentStyling.formatting
    infix def changeFormatting(
        f: RichStringFormatting => RichStringFormatting
    ) = withParagraphStyling(p => p.copy(formatting = f(p.formatting)))
    infix def changeFont(f: Font => Font) = changeFormatting(_ -> f)

  given writeHeadStylingOps: [P <: ParagraphStyleWriteHead[P]] => ParagraphStylingTransformable[P]:
    extension (a: P) override infix def changeStyling(f: ParagraphStyling => ParagraphStyling): P = a withParagraphStyling f

  trait CodexStyleWriteHead[
      A <: AnyRef,
      W <: CodexStyleWriteHead[A, W]
  ] extends ParagraphStyleWriteHead[W]:
    this: W =>
    def getCodexWriteHead: CodexStyle[A]
    def updateCodexWriteHead(cs: CodexStyle[A]): W
    infix def changingCodexStyle(f: CodexStyle[A] => CodexStyle[A]): W =
      updateCodexWriteHead(f(getCodexWriteHead))
    def previousCodexSetting: Option[Codex[A]]
    def recordCodexSetting(c: Codex[A]): W
    override def currentFormatting: RichStringFormatting =
      getCodexWriteHead.paragraphStyling.formatting
    def currentStyling: ParagraphStyling = getCodexWriteHead.paragraphStyling
    override infix def withParagraphStyling(
        f: ParagraphStyling => ParagraphStyling
    ): W =
      updateCodexWriteHead(
        getCodexWriteHead.copy(paragraphStyling =
          f(getCodexWriteHead.paragraphStyling)
        )
      )
    override def setStyling(ps: ParagraphStyling): W =
      withParagraphStyling(_ => ps)
    infix def appendGraphicsOperation(
        f: ContentGraphicsFunc => ContentGraphicsFunc
    ) = withParagraphStyling(p =>
      p.copy(contentGraphicsFunc =
        ContentGraphicsWrapper(f(p.contentGraphicsFunc.f))
      )
    )

  case class CodexStyle[A](
      pageTemplate: PageTemplate[A] =
        (A4Portrait withMargins (30, 50, 82, 50)).asEmptyTemplate[A],
      defaultFont: Font = eb_garamond_regular,
      paragraphStyling: ParagraphStyling = ParagraphStyling(),
      emphasis: Font => Font = _ printed FontWeightCommands.Italic,
      sectionStyleMap: Map[Int, SectionStyling] = Map(
        (1, ChapterDefaultStyle),
        (2, SectionDefaultStyle),
        (3, SubSectionDefaultStyle)
      ).withDefaultValue(SubSectionDefaultStyle),
      listBulletStyling: BulletListStyling = BulletListDefaultStyling,
      bibliographyCitationLabel: BulletListStyling = BulletListStyling(
        bulletFunc = (depths, f) =>
          List(
            "[" <# f,
            (depths.last).toString() <# f -> (_ withColour Color(0, 0, 255)),
            "]" <# f
          ),
        bulletTextSpacing = 36,
        inlined = false
      ),
      inlineCitationLabel: (
          Citation,
          List[Citation],
          RichStringFormatting,
          Option[String]
      ) => List[FormattedString] = citationNumber,
      citationStyle: (Citation, RichStringFormatting) => List[FormattedString] =
        unsrtnat_citationToFormattedStrings,
      listTextIndent: Float = 48,
      tableOfContentsStyling: TableOfContentsStyling = TableOfContentsStyling(),
      imageStyle: ImageStyling = DefaultImageStyling,
      tableStyling: TableStyling = DefaultTableStyling,
      fixedPrependedPages: List[Page[A]] = Nil
  ):
    def changeWorkingStyle(f: RichStringFormatting => RichStringFormatting) =
      copy(paragraphStyling =
        paragraphStyling.copy(formatting = f(paragraphStyling.formatting))
      )
    infix def changingImageStyling(f: ImageStyling => ImageStyling) =
      copy(imageStyle = f(imageStyle))
    infix def changingBulletStyling(f: BulletListStyling => BulletListStyling) =
      copy(listBulletStyling = f(listBulletStyling))
    infix def changingSectionStyling(
        level: Int,
        f: SectionStyling => SectionStyling
    ) =
      copy(sectionStyleMap =
        sectionStyleMap + ((level, f(sectionStyleMap(level))))
      )
    infix def changingToCStyling(
        f: TableOfContentsStyling => TableOfContentsStyling
    ) = copy(tableOfContentsStyling = f(tableOfContentsStyling))

  def defaultCodexStyle[A]: CodexStyle[A] = CodexStyle[A]()

  case class ManuscriptToCodexWriteHead[
      A >: FormattedString <: AnyRef: Typeable
  ](
      codexStyle: CodexStyle[A],
      entireContents: List[A],
      prevAttempt: Option[Codex[A]] = None,
      finishedBlocks: Queue[VBoxElem[A]] = Queue(),
      workingBlock: List[HBoxElem[A]] = Nil,
      untypedPress: (
          Typeable[A]
      ) => ManuscriptPress[A, ManuscriptToCodexWriteHead[A]] = (tt) =>
        DefaultManuscriptPress[A, ManuscriptToCodexWriteHead[A]](using tt)
  ) extends CodexStyleWriteHead[A, ManuscriptToCodexWriteHead[A]]
      with ManuscriptContentsWriteHead[A]
      with ElementSetterWriteHead[A, ManuscriptToCodexWriteHead[A]]
      with PressWriteHead[A, ManuscriptToCodexWriteHead[A]]:

    def manuscriptPress: ManuscriptPress[A, ManuscriptToCodexWriteHead[A]] =
      untypedPress(summon[Typeable[A]])

    override def previousCodexSetting: Option[Codex[A]] = prevAttempt

    override def recordCodexSetting(
        c: Codex[A]
    ): ManuscriptToCodexWriteHead[A] =
      copy(prevAttempt = Some(c))

    def getCodexWriteHead: CodexStyle[A] = codexStyle
    def updateCodexWriteHead(cs: CodexStyle[A]) =
      copy(
        codexStyle = cs,
        entireContents = entireContents,
        prevAttempt
      )
    override val getManuscriptContents: List[A] = entireContents
    override lazy val getExpandedContents: List[A] = super.getExpandedContents

    def resolve(i: InlinableElements & A): List[HBoxElem[A]] =
      i match
        case f: FormattedString =>
          formattedStringToHBoxes[A](Nil, f.text, f.formatting)
        case s: StringAwaitingFormatting =>
          formattedStringToHBoxes[A](
            Nil,
            s.text,
            s.transformer(getCodexWriteHead.paragraphStyling.formatting)
          )
        case _ =>
          logError(
            s"WARNING: Cannot handle element ${i}: Update WriteHead to include"
          ); Nil

    def withNewContents(q: Queue[VBoxElem[A]], p: List[HBoxElem[A]]) =
      copy(finishedBlocks = q, workingBlock = p)

    override def withManuscriptPress(
        m: ManuscriptPress[A, ManuscriptToCodexWriteHead[A]]
    ): ManuscriptToCodexWriteHead[A] =
      copy(untypedPress = (tt) => m)

  case class Codex[A <: AnyRef: Typeable](
      pages: List[Page[A]]
  )(factory: CodexStyle[A] = CodexStyle[A]())
      extends Paginated[A]
      with Paragraphed[A]
      with TextualContent:
    override def getSourcePlainText: String =
      getSourceContentSegments.map(_.mkString(" ")).mkString("\n")

    def getPages = factory.fixedPrependedPages ++ pages

    override def getSourceContentSegments: List[List[A]] =
      val unpagedContents = pages.map(_.getOrderedAndPositionedContent).flatten
      val unpositionedContents =
        unpagedContents.map(hb => hb.contents.contents).flatten
      def getBoxContents(hb: HBoxElem[A]): List[A] = hb match
        case PrimitiveHBox(height, width, depth, contents) => List(contents)
        case Glue(ideal, shrink, stretch)                  => Nil
        case Penalty(value, consequentTag, insertionHBox)  => Nil
        case summon[Typeable[ContainerHBox[A]]](c) =>
          c.flattenedContents
            .flatMap(getBoxContents)
        case _: ContainerHBox[?] => Nil

      val unboxedContents = unpositionedContents.flatMap(getBoxContents)

      def isBreakElem(x: Any) = x match
        case BreakElement(_) => true
        case _               => false
      splitByDelimiter(unboxedContents, Nil, isBreakElem)

  case class GraphicsFunc(f: Graphics2D => Unit):
    override def equals(that: Any): Boolean = that match
      case GraphicsFunc(f) => true
      case _               => false
    override def hashCode(): Int = "function".hashCode()

  case class ContentSegment[A: Typeable](
      origin: (Float, Float),
      contents: List[PositionedHBox[A] | PositionedHBox[GraphicsFunc] | Glue],
      internalHeight: Float,
      clockwiseRotationInRadians: Float = 0
  ):
    def startY = origin._2
    def contentHeightUsed: Float = internalHeight
    def yOfLatest: Float = startY + internalHeight
    def positionContents: List[PositionedHBox[A]] =
      var y = startY
      contents
        .filter {
          _ match
            case PositionedHBox(
                  _,
                  _,
                  ContainerHBox(List(GraphicsFunc(_))),
                  _
                ) =>
              false
            case _ => true
        }
        .reverse
        .collect { case summon[Typeable[PositionedHBox[A]]](p) =>
          p
        }
    def rotatedAndPositionedContents: List[PositionedHBox[A | GraphicsFunc]] =
      given Typeable[A | GraphicsFunc] = UnionTypeable[A, GraphicsFunc]
      val phbtt: Typeable[PositionedHBox[A | GraphicsFunc]] =
        druckeryn.typesettingConstructs.SemanticChannels.given_Typeable_PositionedHBox
      val unrotated = contents.reverse.collect { case phbtt(p) =>
        p
      }
      if clockwiseRotationInRadians != 0 then
        unrotated.map(phb1 =>
          val phb = phb1 match
            case PositionedHBox(
                  _,
                  i,
                  ContainerHBox(
                    List(PrimitiveHBox(h, w, d, GraphicsFunc(f)))
                  ),
                  _
                ) if clockwiseRotationInRadians != 0 =>
              phb1.copy(contents =
                ContainerHBox(
                  List(
                    PrimitiveHBox(
                      h,
                      w,
                      d,
                      GraphicsFunc((g) => {
                        g.rotate(
                          clockwiseRotationInRadians,
                          origin._1,
                          origin._2
                        ); f(g)
                      })
                    )
                  )
                )
              )
            case _ => phb1

          val newPos =
            rotateAboutPoint(origin, phb.pos, clockwiseRotationInRadians)
          phb.copy(
            pos = newPos,
            nonTextStyling = Some(
              phb.nonTextStyling
                .getOrElse(ParagraphDefaultStyling)
                .copy(clockwiseRotationInRadians = clockwiseRotationInRadians)
            )
          )
        )
      else unrotated

    def addLine(l: PositionedHBox[A]) =
      val spaceGap = l.pos._2 - (startY + contentHeightUsed + l.contents.height)
      val newInternalHeight = l.pos._2 - startY
      if spaceGap != 0 then
        copy(
          contents = l :: Glue(spaceGap, 0, 0) :: contents,
          internalHeight = newInternalHeight
        )
      else copy(contents = l :: contents, internalHeight = newInternalHeight)
    def addFloatingShape(gf: PositionedHBox[GraphicsFunc]) =
      copy(contents = gf :: contents)
    def addSpace(
        f: Float
    ) =
      copy(
        contents = VerticalSpace(f) :: contents,
        internalHeight = f + internalHeight
      )

  final case class CodexPage[A: Typeable](
      currentContent: List[ContentSegment[A]],
      templateAreas: List[ContentTemplate],
      sizeInPoints: (Float, Float),
      pageContentFunc: CompletePageInspection[A],
      successorTemplate: PageTemplate[A],
      currentTableRowColumns: List[(List[PositionedHBox[A]], Float => Float)] =
        Nil,
      generateSuccessorOverride: Option[Page[A] => Page[A]] = None
  ) extends Page[A]:

    override def equals(that: Any): Boolean = that match
      case CodexPage(cc2, ta2, sp2, _, st2, cco2, _) =>
        currentContent == cc2 && templateAreas == ta2 && sizeInPoints == sp2 && st2 == successorTemplate
    override def hashCode(): Int =
      (
        currentContent,
        templateAreas,
        sizeInPoints,
        successorTemplate
      )
        .hashCode()

    def getNearestTemplate: ContentTemplate = templateAreas(
      currentContent.length - 1
    )
    def getCurrentArea: ContentSegment[A] = currentContent.head
    def canGenerateArea: Boolean = currentContent.length < templateAreas.length
    def getSpaceRemainingInHotSegment: Float =
      getNearestTemplate.size._2 - getCurrentArea.contentHeightUsed
    def withNewArea: CodexPage[A] =
      copy(
        currentContent = ContentSegment(
          templateAreas(currentContent.length).pos,
          Nil,
          0,
          clockwiseRotationInRadians =
            templateAreas(currentContent.length).clockwiseRotationInRadians
        ) :: currentContent
      )

    override def isBrokenPostPageOf(p: Page[A]): Boolean = p match
      case p @ (_: CodexPage[?]) =>
        p.currentContent.length != currentContent.length || currentContent
          .zip(p.currentContent)
          .exists((ourSegment, theirSegment) =>
            theirSegment.contents.exists(c => !ourSegment.contents.contains(c))
          )
      case _ => false

    override def getCurrentSpacing: Float =
      getCurrentArea.contents.headOption match
        case Some(Glue(s, _, _)) => s
        case _                   => 0

    def getOrderedAndPositionedContent: List[PositionedHBox[A]] =
      currentContent.reverse.flatMap(_.positionContents)
    override def getFinalDisplayContents
        : List[PositionedHBox[A | GraphicsFunc]] =
      currentContent.reverse.flatMap(_.rotatedAndPositionedContents)

    def getStyledContent(
        allPages: List[Page[A]]
    ): List[PositionedHBox[A | GraphicsFunc]] =
      pageContentFunc(allPages)(this)

    def canFit(neededHeight: Float): Boolean = canFit(neededHeight, false)

    def canFit(
        neededHeight: Float,
        constrainToSingleArea: Boolean = false
    ): Boolean =
      (getSpaceRemainingInHotSegment >= neededHeight) || (
        !constrainToSingleArea && canGenerateArea
      )

    def addLine(
        l: ContainerHBox[A],
        neededHeight: Float,
        leftMargin: Float,
        rightMargin: Float,
        nonTextStyling: Option[ParagraphStyling] = None
    ): Either[CodexPage[A], Error] =
      if (getSpaceRemainingInHotSegment >= neededHeight) then
        val postShape = nonTextStyling match
          case Some(style)
              if style.contentGraphicsFunc.f != identityGraphicsFunc =>
            val width =
              getNearestTemplate.size._1 - leftMargin - rightMargin
            val height = neededHeight
            val yOrigin = getCurrentArea.yOfLatest + height
            val xOrigin = getNearestTemplate.pos._1 + leftMargin
            val func = GraphicsFunc(
              style.contentGraphicsFunc(
                xOrigin,
                yOrigin,
                width,
                height
              )
            )

            currentContent.head
              .addFloatingShape(
                PositionedHBox(
                  (xOrigin, yOrigin),
                  width,
                  ContainerHBox(
                    List(
                      PrimitiveHBox[GraphicsFunc](
                        height,
                        width,
                        0,
                        func
                      )
                    )
                  ),
                  nonTextStyling // WARNING: Is this really no longer needed?
                )
              )
          case _ => currentContent.head
        val box = PositionedHBox(
          (
            getNearestTemplate.pos._1 + leftMargin,
            getNearestTemplate.pos._2 + neededHeight + getCurrentArea.contentHeightUsed
          ),
          getNearestTemplate.size._1 - leftMargin - rightMargin,
          l,
          nonTextStyling
        )
        Left(
          copy(currentContent =
            postShape
              .addLine(box) :: currentContent.tail
          )
        )
      else if canGenerateArea then
        val newPage = withNewArea
        newPage.addLine(
          l,
          neededHeight,
          leftMargin,
          rightMargin,
          nonTextStyling
        )
      else Right(Error("No space remaining to add line to page"))

    def addVerticalSpace(
        space: Float,
        style: Option[ParagraphStyling] = None
    ): Either[CodexPage[A], Error] =
      if space == 0 then Left(this)
      else if (getSpaceRemainingInHotSegment >= space) then
        val postShape = (style) match
          case (Some(defStyle))
              if defStyle.contentGraphicsFunc.f != identityGraphicsFunc =>
            val defStyle = style.get
            val defFunc = defStyle.contentGraphicsFunc
            val width =
              getNearestTemplate.size._1 - defStyle.marginLeft - defStyle.marginRight
            val height = space
            val yOrigin = getCurrentArea.yOfLatest + space
            val xOrigin = getNearestTemplate.pos._1 + defStyle.marginLeft
            val wrapped =
              GraphicsFunc(
                defFunc(
                  xOrigin,
                  yOrigin,
                  width,
                  height
                )
              )

            currentContent.head
              .addFloatingShape(
                PositionedHBox(
                  (xOrigin, yOrigin),
                  width,
                  ContainerHBox(
                    List(
                      PrimitiveHBox[GraphicsFunc](
                        height,
                        width,
                        0,
                        wrapped
                      )
                    )
                  ),
                  style
                )
              )
          case _ => currentContent.head
        Left(
          copy(currentContent =
            postShape
              .addSpace(space) :: currentContent.tail
          )
        )
      else if canGenerateArea then Left(withNewArea)
      else Right(Error("No space remaining to add vertical space on page"))

    // override def toString(): String = currentContent.mkString("\n")

    def generateSuccessor: Page[A] = generateSuccessorOverride match
      case Some(f) => f(this)
      case None    => CodexPage.apply(successorTemplate)

    val firstWidth = templateAreas.headOption.map(_.size._1).getOrElse(0f)
    val allTextAreasSameWidth: Boolean =
      templateAreas.forall(_.size._1 == firstWidth)

    override def predictTextWidth(
        candidateHeights: List[Float],
        consideredHeight: Float
    ): Float = predictTextWidth(candidateHeights, consideredHeight, false)

    def predictTextWidth(
        candidateHeights: List[Float],
        requiredSpace: Float,
        freshPage: Boolean
    ): Float =
      if allTextAreasSameWidth then firstWidth
      else
        (candidateHeights :+ requiredSpace)
          .foldLeft(this)((page, line) =>
            if page.canFit(line, true) then page.addVerticalSpace(line).left.get
            else if !page.canGenerateArea || page.withNewArea
                .addVerticalSpace(line)
                .isRight
            then
              val newPage = CodexPage.apply(page.successorTemplate)
              if newPage.templateAreas.exists(_.size._2 > line) then newPage
              else
                // If the contents cant possibly fit on the next page, add a dummy page that can fit any contents but always has width 0
                newPage.copy(templateAreas =
                  List(ContentTemplate((0, 0), (0, Integer.MAX_VALUE)))
                )
            else
              page.withNewArea
                .addVerticalSpace(line)
                .left
                .get
          )
          .getNearestTemplate
          .size
          ._1

    override def addColumnContents(
        pHboxes: List[PositionedHBox[A]],
        widthFunc: Float => Float
    ): Page[A] =
      copy(currentTableRowColumns =
        currentTableRowColumns :+ (pHboxes.map(hb =>
          hb.copy(intendedWidth = widthFunc(hb.intendedWidth))
        ), widthFunc)
      )

    override def finishTableRow: Page[A] =
      currentTableRowColumns
        .foldLeft((this, (f: Float) => 0f))((page_mf, column_f) =>
          val (accPage, marginFunc) = page_mf
          val (column, widthFunc) = column_f
          val setSegments = column
            .foldLeft(this)((page, pbox) =>
              val added = page.currentContent.head
                .addLine(pbox)
              val requiresNewArea =
                !page.canFit(
                  pbox.contents.height,
                  true
                )
              val newPage =
                if requiresNewArea then page.withNewArea else page
              newPage.copy(currentContent =
                newPage.currentContent.head.addLine(
                  pbox.copy(pos =
                    (
                      marginFunc(
                        newPage.getNearestTemplate.size._1
                      ) + newPage.getNearestTemplate.pos._1,
                      pbox.pos._2
                    )
                  )
                ) :: newPage.currentContent.tail
              )
            )
            .currentContent
            .reverse
          val extantSegments = accPage.currentContent.reverse

          val withNewColumn = setSegments.zipWithIndex.map((segment, i) =>
            val extantSegment = extantSegments
              .lift(i)
              .getOrElse(
                ContentSegment(
                  segment.origin,
                  Nil,
                  0,
                  clockwiseRotationInRadians =
                    segment.clockwiseRotationInRadians
                )
              )
            val greatestY =
              Math.max(segment.internalHeight, extantSegment.internalHeight)
            val segmentDiff =
              segment.contents diff extantSegment.contents
            // println(segmentDiff)
            extantSegment.copy(
              contents = extantSegment.contents ++ segmentDiff,
              internalHeight = greatestY
            )
          )
          (
            accPage.copy(currentContent = withNewColumn.reverse),
            (width) => marginFunc(width) + widthFunc(width)
          )
        )
        ._1
        .copy(currentTableRowColumns = Nil)

  object CodexPage:
    def apply[A: Typeable](template: PageTemplate[A]) =
      val PageTemplate(areas, size, pageContentFunc, succ) = template
      areas match
        case Nil => ???
        case a :: as =>
          new CodexPage[A](
            List(
              ContentSegment(
                a.pos,
                Nil,
                0,
                clockwiseRotationInRadians = a.clockwiseRotationInRadians
              )
            ),
            a :: as,
            size,
            pageContentFunc,
            succ.map(_()).getOrElse(template)
          )

  def getDisplayPageNumber[A](
      absPageNum: Int,
      pages: List[Page[A]]
  ): String =
    val originPageNum =
      pages.indexWhere(_.getOrderedAndPositionedContent.exists {
        _ match
          case PositionedHBox(_, _, c, _) if c.flattenedContents.exists {
                _ match
                  case PrimitiveHBox(_, _, _, SectionTitle(1)) => true
                  case _                                       => false
              } =>
            true
          case _ => false
      })
    if absPageNum < originPageNum then toRoman(absPageNum + 1).toLowerCase()
    else (absPageNum - originPageNum + 1).toString()

  def withFolio(
      folioCentredPos: (Float, Float),
      formatting: RichStringFormatting
  )[A >: FormattedString: Typeable]: CompletePageInspection[A] =
    given Typeable[A | GraphicsFunc] = UnionTypeable[A, GraphicsFunc]
    (pages: List[Page[A]]) =>
      (
        thisPage: Page[A]
      ) =>
        val (x, y) = folioCentredPos
        val regularContent = thisPage.getFinalDisplayContents
        val thisPageNum = pages.indexWhere(p => p eq thisPage)
        val pageNum: String = getDisplayPageNumber(thisPageNum, pages)

        val folioHBox = ContainerHBox(
          normalizeHboxes(
            List(
              wordToHBox[A | GraphicsFunc](
                FormattedString(pageNum, formatting)
              )
            )
          )
        )
        val positionedFolioBox =
          PositionedHBox[A | GraphicsFunc](
            (x - (folioHBox.width / 2), y),
            folioHBox.width,
            folioHBox,
            None
          )
        positionedFolioBox +: regularContent
