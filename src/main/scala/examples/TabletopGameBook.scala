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

def generateTabletopGameBook(path: String) =
  val manuscript = BookConcrete[Nothing]
  import manuscript._

  type BookElems = CombinedElements

  val text = manuscript write {
    Chapter("Adventuring Rules")
    P {
      set"You wanna adventure? Well, you's gotta learn some rules first!"
    }
  }

  val chapterLineDifferencePoints = 10
  val afterLinePoints = 25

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
  )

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
