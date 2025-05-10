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
import druckeryn.documentStructure.BookElements.Emphasis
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
import druckeryn.documentStructure.InlinableTextElementResolverWriteHead
import druckeryn.typesettingConstructs.pageConstants.ProvidedPageTemplates.A4SingleColumnPageWithNumbers
import druckeryn.typesettingConstructs.pageConstants.PageSetup.given_Conversion_PageSize_PageSetup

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
      pageTemplate: PageTemplate[A] =
        (A4Portrait withMargins (30, 50, 82, 50)).asEmptyTemplate[A],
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
        rightMargin: Float,
        nonTextStyling: Option[ParagraphStyling] = None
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
                  l,
                  nonTextStyling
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
        consideredHeight: Float
    ): Float = predictTextWidth(candidateHeights, consideredHeight, false)

    def predictTextWidth(
        candidateHeights: List[Float],
        requiredSpace: Float,
        freshPage: Boolean
    ): Float =
      val heightToFit = candidateHeights.headOption.getOrElse(requiredSpace)
      remainingAreas match
        case Nil if !freshPage =>
          generateSuccessor match
            case c: CodexPage[?] =>
              c.predictTextWidth(candidateHeights, requiredSpace, true)
            case c @ _ => c.predictTextWidth(candidateHeights, requiredSpace)
        case Nil => 0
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
                .predictTextWidth(hs, requiredSpace, freshPage)

        // Implicitly cannot fit, must generate new template area
        case t :: ts =>
          ts match
            case Nil if !freshPage =>
              generateSuccessor match
                case c: CodexPage[?] =>
                  c.predictTextWidth(
                    candidateHeights,
                    requiredSpace,
                    true
                  )
                case c @ _ =>
                  c.predictTextWidth(candidateHeights, requiredSpace)
            case Nil => 0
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
                  requiredSpace,
                  freshPage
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
            folioHBox,
            None
          )
        positionedFolioBox +: regularContent
