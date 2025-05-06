package druckeryn

import druckeryn.BoxAndGlue.ContainerHBox
import druckeryn.BoxAndGlue.Glue
import druckeryn.BoxAndGlue.HBox
import druckeryn.BoxAndGlue.HBoxElem
import druckeryn.SemanticChannels.Hyperlinks
import druckeryn.SemanticChannels.ImageContent
import druckeryn.SemanticChannels.Paginated
import druckeryn.SemanticChannels.PositionedHBox
import druckeryn.SemanticChannels.TextualContent

import java.awt.font.GlyphVector
import scala.collection.immutable.Queue
import druckeryn.typesettingConstructs.Page.Page
import java.awt.Rectangle
import druckeryn.PageSizes.A4Portrait
import typesettingConstructs.Page.ContentTemplate
import typesettingConstructs.Page.PageTemplate
import druckeryn.Fonts.Font
import druckeryn.RichText.FormattedString
import druckeryn.RichText.RichStringFormatting
import druckeryn.presetFonts.EB_Garamond_Font.eb_garamond_regular
import druckeryn.SemanticChannels.Paragraphed
import druckeryn.ListUtilities.splitByDelimiter
import druckeryn.DocumentStructure.BreakElement
import druckeryn.BoxAndGlue.Penalty
import druckeryn.BoxAndGlue.PrimitiveHBox
import druckeryn.paragraphStyling.ParagraphStyling
import druckeryn.typesettingConstructs.Page.CompletePageInspection
import druckeryn.RichText.formattedStringToHBoxes
import druckeryn.presetFonts.EB_Garamond_Font.eb_garamond_italic_face
import java.text.Normalizer.Form
import druckeryn.BoxAndGlue.wordToHBox
import druckeryn.BoxAndGlue.normalizeHboxes
import druckeryn.Fonts.FontWeightCommands
import druckeryn.presetFonts.EB_Garamond_Font.eb_garamond_regular_face
import druckeryn.BookElements.ChapterDefaultStyle
import druckeryn.BookElements.SectionDefaultStyle
import druckeryn.BookElements.SubSectionDefaultStyle
import druckeryn.BookElements.SectionStyling
import druckeryn.DocumentStructure.ManuscriptContentsWriteHead
import druckeryn.DocumentStructure.WriteHead
import druckeryn.BookElements.BulletListDefaultStyling
import druckeryn.BookElements.BulletListStyling
import druckeryn.RichText.<#
import java.awt.Color
import druckeryn.citation.Citation
import druckeryn.citation.citationNumber
import druckeryn.citation.unsrtnat_citationToFormattedStrings
import druckeryn.RichText.StringAwaitingFormatting
import druckeryn.BookElements.Emphasis
import documentStructure.BookElements.TableOfContentsStyling
import izumi.reflect.Tag
import documentStructure.BookElements.ImageStyling
import documentStructure.BookElements.DefaultImageStyling
import druckeryn.DocumentStructure.ElementToHBoxSetter
import druckeryn.DocumentStructure.ElementSetterWriteHead
import druckeryn.BoxAndGlue.VBoxElem
import druckeryn.typesettingConstructs.ManuscriptPress
import druckeryn.typesettingConstructs.DefaultManuscriptPress
import druckeryn.DocumentStructure.PressWriteHead

object Codex:
  trait CodexStyleWriteHead[
      A <: AnyRef,
      W <: CodexStyleWriteHead[A, W]
  ] extends WriteHead:
    this: W =>
    def getCodexWriteHead: CodexStyle[A]
    def updateCodexWriteHead(cs: CodexStyle[A]): W
    infix def changingCodexStyle(f: CodexStyle[A] => CodexStyle[A]): W =
      updateCodexWriteHead(f(getCodexWriteHead))
    def previousCodexSetting: Option[Codex[A]]
    def recordCodexSetting(c: Codex[A]): W
    def currentFormatting: RichStringFormatting =
      getCodexWriteHead.paragraphStyling.formatting
    def currentStyling: ParagraphStyling = getCodexWriteHead.paragraphStyling
    infix def withParagraphStyling(f: ParagraphStyling => ParagraphStyling): W =
      updateCodexWriteHead(
        getCodexWriteHead.copy(paragraphStyling =
          f(getCodexWriteHead.paragraphStyling)
        )
      )

  case class CodexStyle[A](
      pageTemplate: PageTemplate[A] = PageTemplate[A](
        List(ContentTemplate((10, 10), (585, 842)))
      ),
      defaultFont: Font = eb_garamond_regular,
      paragraphStyling: ParagraphStyling = ParagraphStyling(),
      emphasis: Font => Font = _ printed FontWeightCommands.Italic,
      sectionStyleMap: Map[Int, SectionStyling] = Map(
        (1, ChapterDefaultStyle),
        (2, SectionDefaultStyle),
        (3, SubSectionDefaultStyle)
      ),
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
      imageStyle: ImageStyling = DefaultImageStyling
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

  case class ManuscriptToCodexWriteHead[A >: FormattedString <: AnyRef](
      codexStyle: CodexStyle[A],
      entireContents: List[A],
      prevAttempt: Option[Codex[A]] = None,
      setContents: Queue[VBoxElem[A]] = Queue(),
      unfinishedParagraph: List[HBoxElem[A]] = Nil,
      manuscriptPress: ManuscriptPress[A, ManuscriptToCodexWriteHead[A]] =
        DefaultManuscriptPress[A, ManuscriptToCodexWriteHead[A]]
  ) extends CodexStyleWriteHead[A, ManuscriptToCodexWriteHead[A]]
      with ManuscriptContentsWriteHead[A]
      with InlinableTextElementResolverWriteHead[A]
      with ElementSetterWriteHead[A, ManuscriptToCodexWriteHead[A]]
      with PressWriteHead[A, ManuscriptToCodexWriteHead[A]]:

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
    def getManuscriptContents: List[A] = entireContents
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
      copy(setContents = q, unfinishedParagraph = p)

    override def withManuscriptPress(
        m: ManuscriptPress[A, ManuscriptToCodexWriteHead[A]]
    ): ManuscriptToCodexWriteHead[A] =
      copy(manuscriptPress = m)

  case class Codex[A <: AnyRef](
      pages: List[Page[A]]
  )(factory: CodexStyle[A] = CodexStyle())
      extends Paginated[A]
      with Paragraphed[A]
      with TextualContent:
    override def getSourcePlainText: String =
      getSourceContentSegments.map(_.mkString(" ")).mkString("\n")

    def getPages = pages

    override def getSourceContentSegments: List[List[A]] =
      val unpagedContents = pages.map(_.getOrderedAndPositionedContent).flatten
      val unpositionedContents =
        unpagedContents.map(hb => hb.contents.contents).flatten
      def getBoxContents(hb: HBoxElem[A]): List[A] = hb match
        case PrimitiveHBox(height, width, depth, contents) => List(contents)
        case Glue(ideal, shrink, stretch)                  => Nil
        case Penalty(value, consequentTag, insertionHBox)  => Nil
        case c: ContainerHBox[?] =>
          (c.asInstanceOf[ContainerHBox[A]])
            .flattenedContents
            .flatMap(getBoxContents)

      val unboxedContents = unpositionedContents.flatMap(getBoxContents)

      def isBreakElem(x: Any) = x match
        case BreakElement(_) => true
        case _               => false
      splitByDelimiter(unboxedContents, Nil, isBreakElem)

  case class CodexPage[A](
      writeHead: (Float, Float),
      currentContent: Queue[PositionedHBox[A]],
      remainingAreas: List[ContentTemplate],
      sizeInPoints: (Float, Float),
      pageContentFunc: CompletePageInspection[A],
      successorTemplate: PageTemplate[A]
  ) extends Page[A]:

    override def isBrokenPostPageOf(p: Page[A]): Boolean = p match
      case p @ CodexPage(_, _, _, _, _, _) =>
        p.remainingAreas.exists(
          !this.remainingAreas.contains(_)
        ) // Section Breaks
        || p.currentContent.exists(
          !this.currentContent.contains(_)
        )
      case _ => false

    override def getCurrentSpacing: Float = remainingAreas match
      case Nil => 0
      case ContentTemplate((_, ty), (_, height)) :: ts =>
        val (_, y) = writeHead
        val mostRecentElemY =
          currentContent.lastOption.map(p => p.pos._2).getOrElse(ty)
        return Math.max(
          0,
          y - mostRecentElemY
        ) // If mostRecentElemY > y, we can assume that a new section has been started, and so the space already set aside is 0

    def getOrderedAndPositionedContent: List[PositionedHBox[A]] =
      currentContent.toList
    def getStyledContent(allPages: List[Page[A]]): List[PositionedHBox[A]] =
      pageContentFunc(allPages)(this)

    def canFit(neededHeight: Float): Boolean = canFit(neededHeight, false)

    def canFit(
        neededHeight: Float,
        constrainToSingleArea: Boolean = false
    ): Boolean =
      remainingAreas match
        case Nil => false
        case ContentTemplate((_, ty), (_, height)) :: ts =>
          val verticalSpaceNeeded = neededHeight
          val (_, y) = writeHead
          val spaceAvailable = (ty + height) - y
          spaceAvailable >= verticalSpaceNeeded || (!constrainToSingleArea && !ts.isEmpty)

    // TODO: Can definitely patternise this repeated 3-branch code somehow
    def addLine(
        l: ContainerHBox[A],
        neededHeight: Float,
        leftMargin: Float,
        rightMargin: Float
    ): Either[CodexPage[A], Error] =
      remainingAreas match
        case Nil =>
          Right(Error("No space remaining to add line on Page"))
        case (t @ ContentTemplate((_, ty), (width, height))) :: ts =>
          val verticalSpaceNeeded = neededHeight
          val (x, y) = writeHead
          val spaceAvailable = (ty + height) - y
          if spaceAvailable >= verticalSpaceNeeded then
            val newHead = (x, y + neededHeight)
            val contentHead = (x + leftMargin, y + neededHeight)
            Left(
              CodexPage(
                newHead,
                currentContent enqueue PositionedHBox(
                  contentHead,
                  width - leftMargin - rightMargin,
                  l
                ),
                t :: ts,
                sizeInPoints,
                pageContentFunc,
                successorTemplate
              )
            )
          else
            ts match
              case Nil =>
                Right(Error("No space remaining to add line on Page"))
              case ContentTemplate(pos, _) :: ts2 =>
                val newPos = CodexPage(
                  pos,
                  currentContent,
                  ts,
                  sizeInPoints,
                  pageContentFunc,
                  successorTemplate
                )
                newPos.addLine(l, neededHeight, leftMargin, rightMargin)

    def addVerticalSpace(space: Float): Either[Page[A], Error] =
      remainingAreas match
        case Nil =>
          Right(Error("No space remaining to add vertical space on Page"))
        case (t @ ContentTemplate((_, ty), (width, height))) :: ts =>
          val verticalSpaceNeeded = space
          val (x, y) = writeHead
          val spaceAvailable = (ty + height) - y
          if spaceAvailable >= verticalSpaceNeeded then
            val newHead = (x, y + space)
            Left(
              CodexPage(
                newHead,
                currentContent,
                t :: ts,
                sizeInPoints,
                pageContentFunc,
                successorTemplate
              )
            )
          else
            ts match
              case Nil => Right(Error("No space remaining to add line on Page"))
              case ContentTemplate(pos, size) :: ts2 =>
                Left(
                  CodexPage(
                    pos,
                    currentContent,
                    ts,
                    sizeInPoints,
                    pageContentFunc,
                    successorTemplate
                  )
                )

    // override def toString(): String = currentContent.mkString("\n")

    def generateSuccessor: Page[A] = CodexPage.apply(successorTemplate)

    def predictTextWidth(
        candidateHeights: List[Float],
        requiredSpace: Float
    ): Float =
      val heightToFit = candidateHeights.headOption.getOrElse(requiredSpace)
      remainingAreas match
        case Nil =>
          generateSuccessor.predictTextWidth(candidateHeights, requiredSpace)
        case t :: ts if canFit(heightToFit, true) =>
          candidateHeights match
            case Nil =>
              val (width, _) = t.size
              width
            case h :: hs =>
              val (x, y) = writeHead
              CodexPage(
                (x, y + h),
                currentContent,
                remainingAreas,
                sizeInPoints,
                pageContentFunc,
                successorTemplate
              )
                .predictTextWidth(hs, requiredSpace)

        // Implicitly cannot fit, must generate new template area
        case t :: ts =>
          ts match
            case Nil =>
              generateSuccessor.predictTextWidth(
                candidateHeights,
                requiredSpace
              )
            case ContentTemplate(pos, size) :: _ =>
              CodexPage(
                pos,
                currentContent,
                ts,
                size,
                pageContentFunc,
                successorTemplate
              )
                .predictTextWidth(
                  candidateHeights,
                  requiredSpace
                )

  object CodexPage:
    def apply[A](template: PageTemplate[A]) =
      val PageTemplate(areas, size, pageContentFunc) = template
      areas match
        case Nil => ???
        case a :: as =>
          val ContentTemplate(pos, _) = a
          new CodexPage[A](
            pos,
            Queue(),
            a :: as,
            size,
            pageContentFunc,
            template
          )

  def leftCol =
    ContentTemplate((30, 10), (250, 700)) // Actual width is 595
  def rightCol = ContentTemplate((315, 10), (250, 700))

  def withFolio(
      folioCentredPos: (Float, Float),
      formatting: RichStringFormatting
  )[A >: FormattedString]: CompletePageInspection[A] =
    (pages: List[Page[A]]) =>
      (
        thisPage: Page[A]
      ) =>
        val (x, y) = folioCentredPos
        val regularContent = thisPage.getOrderedAndPositionedContent
        val pageNum = pages.indexWhere(p => p eq thisPage) + 1
        val folioHBox = ContainerHBox(
          normalizeHboxes(
            List(
              wordToHBox[A](FormattedString(pageNum.toString(), formatting))
            )
          )
        )
        val positionedFolioBox =
          PositionedHBox(
            (x - (folioHBox.width / 2), y),
            folioHBox.width,
            folioHBox
          )
        positionedFolioBox +: regularContent

  def TwoColumnPageWithNumbers[A >: FormattedString] =
    PageTemplate(
      List(leftCol, rightCol),
      A4Portrait,
      withFolio(
        (297.5f, 800),
        RichStringFormatting(font = Font(eb_garamond_regular_face, 10))
      )[A]
    )

  def SingleColumnPageWithNumbers[A >: FormattedString] =
    PageTemplate(
      List(ContentTemplate((30, 30), (535, 730))),
      A4Portrait,
      withFolio(
        (297.5f, 800),
        RichStringFormatting(font = Font(eb_garamond_regular_face, 10))
      )[A]
    )
