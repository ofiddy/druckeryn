package druckeryn.examples

import druckeryn.documentStructure.BookManuscript.BookConcrete
import druckeryn.documentStructure.BookManuscript.defaultCodexSet
import druckeryn.typesettingConstructs.Codex.CodexStyle
import druckeryn.documentStructure.BookManuscript.CombinedElements
import druckeryn.mediumCompilers.PdfCompiler.paginatedToPdf
import druckeryn.typesettingConstructs.pageConstants.ProvidedPageTemplates.A4DoubleColumnPageWithNumbers
import druckeryn.typesettingConstructs.ParagraphDefaultStyling
import druckeryn.typesettingConstructs.CommonIndents.noIndent
import druckeryn.typesettingConstructs.TextAlignment
import druckeryn.documentStructure.BookElements.SectionStyling
import druckeryn.documentStructure.BookElements.SectionDisplayFuncType
import druckeryn.documentStructure.BookManuscript.BookToCodexWriteHead
import druckeryn.documentStructure.BookElements.SectionTitle
import druckeryn.typesettingConstructs.Codex.CodexStyleWriteHead
import druckeryn.documentStructure.DocumentStructure.ManuscriptContentsWriteHead
import druckeryn.documentStructure.DocumentStructure.ElementSetterWriteHead
import druckeryn.documentStructure.InlinableTextElementResolverWriteHead
import druckeryn.documentStructure.RichText.FormattedString
import druckeryn.maths.TexPredefinedSymbols.sec
import druckeryn.typesettingConstructs.DslAdditions.addingParagraph
import druckeryn.typesettingConstructs.ParagraphStyling
import druckeryn.documentStructure.BookManuscript.elementToHBox
import druckeryn.documentStructure.BookElements.SvgImageHelpers.ImageFromSVG
import druckeryn.documentStructure.DocumentStructure.ElementToHBoxSetter
import druckeryn.documentStructure.BookElements.DefaultSectionDisplay
import druckeryn.documentStructure.BookElements.SubSubSectionDefaultStyle
import druckeryn.documentStructure.BookElements.EnforceWidth
import druckeryn.documentStructure.BookElements.RatioOfInitialPage
import druckeryn.documentStructure.BookElements.singleLineDisplay
import druckeryn.documentStructure.BookElements.PureTextSectionDisplay
import druckeryn.documentStructure.DocumentStructure.manuscriptToCodex
import druckeryn.typesettingConstructs.Codex.ManuscriptToCodexWriteHead
import druckeryn.documentStructure.BookElements.EnforceBothDimensions
import druckeryn.documentStructure.BookElements.AbsoluteSize
import druckeryn.typesettingConstructs.BoxAndGlue.KeepWith
import druckeryn.documentStructure.BookElements.Image
import druckeryn.typesettingConstructs.Page.Page
import druckeryn.typesettingConstructs.SemanticChannels.PositionedHBox
import druckeryn.typesettingConstructs.pageConstants.PageSizes.A4Portrait
import druckeryn.typesettingConstructs.BoxAndGlue.ContainerHBox
import druckeryn.typesettingConstructs.BoxAndGlue.PrimitiveHBox
import druckeryn.documentStructure.BookElements.ParagraphStyleSetter
import druckeryn.documentStructure.BookElements.WithFormatting
import druckeryn.font.Fonts.FontWeightCommands
import druckeryn.documentStructure.DocumentStructure.BreakElement
import druckeryn.documentStructure.BookElements.BookElements
import druckeryn.documentStructure.RichText.StringAwaitingFormatting
import druckeryn.documentStructure.RichText.<#

def generateTabletopGameBook(path: String) =
  val manuscript = BookConcrete[Nothing]
  import manuscript._

  type BookElems = CombinedElements

  def itP(
      init: (BookConcrete[Nothing] ?=> ?)
  ): BookConcrete[Nothing] ?=> ParagraphStyleSetter =
    (b: BookConcrete[Nothing]) ?=>
      manuscript.P {
        ChangeFont(_ printed FontWeightCommands.Italic)
        init
      }

  val text = manuscript write {
    Chapter("Adventuring Rules")
    itP {
      set"“There's a chance, you know,” Balan began, pressing the blade close to the grindstone. "
      set"“The far off catacombs, the kingdoms of eld.” "
      set"Rorston, a gentleman of fancy and studies, shifted uncomfortably in the heat of the smithery. "
      set"“A few chances— weapons— perhaps opportunities is best— to make something of this whole expedition. To ensure it doesn’t fail. To avoid all of us having our reputations ruined forever.”"
    }
    itP {
      set"“The Key.” The gentleman took his glasses off, and rubbed the rapidly-condensating steam off them. "
      set"“I know of it. I’ve known of it for years. There’s no need to be cryptic: this quest has had enough riddles already.”"
    }
    itP {
      set"“Ah, oh, well, a Key is certainly one way of looking at it,” Balan replies with a smirk on his face. "
      set"“But that’s a shadow of the full picture.” "
      set"The glow of the forge had died, and of the cooling weapons, and so only his grin could be seen, flickering as sparks flew from the metal and stone. "
      set"“I’ve heard people call it a weapon, perhaps like a sword; others have called it a sceptre, fit for a ruler of realms; and one traveller, wayward long ago, said to me that it was like a banner, a war standard, to lead others onwards.”"
    }
    itP {
      set"There was no choice but to play along, no matter how much the smith would say that Rorstroy already knew. In his long journey, he was well accustomed to the metaphorical, almost religious, overtones with which people had described the object of his desire. "
      set"“And,” he started impatiently, brushing stray metal shavings from his cloak, “if it is all of those and none of those, everything and nothing, what is it, in the end?”"
    }
    itP {
      set"For a second, Balan considered, looking Rorstroy in the eye, before returning to the stone. He had a far-away look on his face, as if he had forgotten Rorstroy was there: as if he was answering the question for someone else."
    }
    itP {
      set"“Magic,” he softly replied."
    }
    -BreakElement(Integer.MAX_VALUE)
    P {
      set"${em("Eightfold Quest")} is a high fantasy roleplaying game for one Games Master and two to six other players."
    }
  }

  val chapterLineDifferencePoints = 10
  val afterLinePoints = 25

  def ChapterDisplayFunc: SectionDisplayFuncType = [
      A >: BookElements | FormattedString | StringAwaitingFormatting <: AnyRef,
      M <: CodexStyleWriteHead[A, M] & ManuscriptContentsWriteHead[A] &
        ElementSetterWriteHead[A, M] & InlinableTextElementResolverWriteHead[A]
  ] =>
    (styling: SectionStyling) =>
      (writeHead, sectionTitle) =>
        // val n = (writeHead.getManuscriptContents
        //   .collect {
        //     case x: SectionTitle[?] if x.level == 1 => x
        //   })
        //   .indexOf(sectionTitle)
        val n = 10
        given ParagraphStyling = styling.contentStyling
        val wh =
          ((writeHead commitWithStyle writeHead.currentStyling) :# styling.spaceAbove) updatingSetting (
            _ addingParagraph ((s"Chapter $n: " <# styling.contentStyling.formatting)
              .setAmong[A] ++ sectionTitle.titleBody.flatMap(i =>
              writeHead
                .withParagraphStyling(_ => styling.contentStyling)
                .resolve(i)
            )) withSpaceAfter styling.spaceBelow
          );
        wh

  def gameBookStylingFunc =
    (ss: SectionStyling) =>
      (wh: BookToCodexWriteHead[BookElems], s: SectionTitle[BookElems]) =>
        val sectionWh = wh
          .withParagraphStyling(_ => ss.contentStyling)
        given ParagraphStyling = ss.contentStyling
        val preLine = ((wh commitWithStyle wh.currentStyling)
          :# ss.spaceAbove
          updatingSetting (_ addingParagraph s.titleBody
            .flatMap(i =>
              sectionWh.resolve(i)
            ) withSpaceAfter chapterLineDifferencePoints))
        preLine takingElementsFrom (elementToHBox[
          BookElems,
          BookToCodexWriteHead[BookElems]
        ](
          preLine,
          ImageFromSVG("images/straight_line.svg")
        ))

  val pageTemp = A4DoubleColumnPageWithNumbers.copy(pageContentFunc =
    (ps: List[Page[BookElems]]) =>
      (p: Page[BookElems]) =>
        PositionedHBox(
          (0, A4Portrait._2),
          A4Portrait._1,
          ContainerHBox(
            List(
              PrimitiveHBox(
                A4Portrait._2,
                A4Portrait._1,
                0,
                Image(
                  com.lowagie.text.Image.getInstance("images/pageBG.jpg"),
                  Nil
                )
              )
            )
          ),
          None
        ) +: A4DoubleColumnPageWithNumbers.pageContentFunc(ps)(p)
  )

  val style = CodexStyle[BookElems](
    pageTemplate = pageTemp,
    paragraphStyling = ParagraphDefaultStyling.copy(
      interParagraphSkip = 8,
      justification = TextAlignment.RightRagged,
      indentationScheme = noIndent
    )
  ) changingSectionStyling (1, _.copy(displayFunc =
    PureTextSectionDisplay
  )) changingImageStyling (
    _ withSize EnforceWidth(
      RatioOfInitialPage(0.37)
    )
  ) changingSectionStyling (1, (_ withDisplayFunc ChapterDisplayFunc))

  def setFunc[
      A >: BookElems <: AnyRef,
      B <: CodexStyleWriteHead[A, B] & ManuscriptContentsWriteHead[A] &
        InlinableTextElementResolverWriteHead[A] & ElementSetterWriteHead[A, B]
  ]: ElementToHBoxSetter[BookElems, A, B] = (wh, e) =>
    e match
      case s2: SectionTitle[?] =>
        val s = s2.asInstanceOf[SectionTitle[BookElems]]
        val wh2 = wh takingElementsFrom elementToHBox(wh, e)
        val cont = wh2 takingElementsFrom elementToHBox(
          (wh2 changingCodexStyle (_ changingImageStyling (_ withSize EnforceWidth(
            RatioOfInitialPage(0.37)
          )))),
          ImageFromSVG("images/straight_line.svg")
        ) :# KeepWith()
        cont

      case e: CombinedElements =>
        elementToHBox(wh, e)

  val codex = manuscriptToCodex[BookElems, BookToCodexWriteHead[
    BookElems
  ]](
    setFunc[BookElems, BookToCodexWriteHead[
      BookElems
    ]]
  )(
    BookToCodexWriteHead(
      ManuscriptToCodexWriteHead(style, text.contents.toList)
    )
  )

  paginatedToPdf(codex, path)
