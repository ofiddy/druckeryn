package druckeryn.test.documentStructure

import org.scalatest._
import flatspec._
import matchers._
import druckeryn.typesettingConstructs.BoxAndGlue.Paragraph
import druckeryn.documentStructure.RichText.FormattedString
import druckeryn.typesettingConstructs.BoxAndGlue.ContainerHBox
import druckeryn.typesettingConstructs.BoxAndGlue.PrimitiveHBox
import druckeryn.documentStructure.RichText.RichStringFormatting
import druckeryn.documentStructure.RichText.<#
import druckeryn.typesettingConstructs.ParagraphDefaultStyling
import druckeryn.typesettingConstructs.ParagraphStyling
import druckeryn.typesettingConstructs.BoxAndGlue.finishingGlue
import druckeryn.typesettingConstructs.BoxAndGlue.finishingPenalty
import druckeryn.typesettingConstructs.Page.PageTemplate
import druckeryn.typesettingConstructs.Page.ContentTemplate
import druckeryn.typesettingConstructs.Codex.CodexStyle
import druckeryn.documentStructure.DocumentStructure.paragraphsToCodex
import druckeryn.typesettingConstructs.BoxAndGlue.Glue
import druckeryn.test.documentStructure.TestWriteHead

class WidowsAndOrphansSpec extends AnyFlatSpec with should.Matchers:
  val rsf = RichStringFormatting()
  val HEIGHT_BEFORE_BREAK = 100
  val LINE_HEIGHT = 10
  val BROKEN_AREA_START = 200
  val lines = (numLines: Int, style: ParagraphStyling) =>
    Paragraph[TestManContents](
      ContainerHBox(
        Range(0, numLines)
          .flatMap(i =>
            List(
              PrimitiveHBox[TestManContents](
                LINE_HEIGHT,
                8,
                0,
                i.toString() <# rsf
              ),
              finishingGlue,
              finishingPenalty[TestManContents]
            )
          )
          .toList
      ),
      style
    )
  val logger = (_: String) => ()
  val pageTemplate =
    PageTemplate[TestManContents](
      List(
        ContentTemplate((0, 0), (100, HEIGHT_BEFORE_BREAK)),
        ContentTemplate((BROKEN_AREA_START, BROKEN_AREA_START), (100, 100))
      )
    )
  val baseStyle =
    ParagraphDefaultStyling.copy(preventOrphans = false, preventWidows = false)
  val preventOnlyOrphans = baseStyle.copy(preventOrphans = true)
  val preventOnlyWidows = baseStyle.copy(preventWidows = true)
  val preventBoth = baseStyle.copy(preventOrphans = true, preventWidows = true)
  val fillingParagraph = (linesToSpare: Float) =>
    Paragraph(
      ContainerHBox(
        List(
          PrimitiveHBox[TestManContents](
            HEIGHT_BEFORE_BREAK - linesToSpare * LINE_HEIGHT,
            1,
            0,
            "BIGWORDS" <# rsf
          ),
          finishingGlue,
          finishingPenalty
        )
      ),
      baseStyle
    )
  val wh = TestWriteHead(template = pageTemplate)

  "Two-line paragraphs" should "break across sections without any prevention" in {
    val ps = lines(2, baseStyle)
    given CodexStyle[TestManContents] =
      CodexStyle().copy(
        paragraphStyling = baseStyle,
        pageTemplate = pageTemplate
      )
    given (String => Unit) = logger
    val page = paragraphsToCodex(
      wh,
      List(
        fillingParagraph(1),
        ps
      )
    ).getPages.head
    page.getOrderedAndPositionedContent(1).pos._1 shouldBe 0
    page.getOrderedAndPositionedContent(2).pos._1 shouldBe BROKEN_AREA_START
    page.getOrderedAndPositionedContent.length shouldBe 3
  }
  it should "break together when widow prevention is enabled" in {
    val ps = lines(2, preventOnlyWidows)
    given CodexStyle[TestManContents] =
      CodexStyle().copy(
        paragraphStyling = preventOnlyWidows,
        pageTemplate = pageTemplate
      )
    given (String => Unit) = logger
    val page =
      paragraphsToCodex(wh, List(fillingParagraph(1), ps)).getPages.head
    page.getOrderedAndPositionedContent(1).pos._1 shouldBe BROKEN_AREA_START
    page.getOrderedAndPositionedContent(2).pos._1 shouldBe BROKEN_AREA_START
    page.getOrderedAndPositionedContent.length shouldBe 3
  }
  it should "break together when orphan prevention is enabled" in {
    val ps = lines(2, preventOnlyOrphans)
    given CodexStyle[TestManContents] =
      CodexStyle().copy(
        paragraphStyling = preventOnlyOrphans,
        pageTemplate = pageTemplate
      )
    given (String => Unit) = logger
    val page =
      paragraphsToCodex(wh, List(fillingParagraph(1), ps)).getPages.head
    page.getOrderedAndPositionedContent(1).pos._1 shouldBe BROKEN_AREA_START
    page.getOrderedAndPositionedContent(2).pos._1 shouldBe BROKEN_AREA_START
    page.getOrderedAndPositionedContent.length shouldBe 3
  }

  "Three-line paragraphs" should "break across sections without any prevention" in {
    val ps = lines(3, baseStyle)
    given CodexStyle[TestManContents] =
      CodexStyle().copy(
        paragraphStyling = baseStyle,
        pageTemplate = pageTemplate
      )
    given (String => Unit) = logger
    val page =
      paragraphsToCodex(wh, List(fillingParagraph(1), ps)).getPages.head
    page.getOrderedAndPositionedContent(1).pos._1 shouldBe 0
    page.getOrderedAndPositionedContent(2).pos._1 shouldBe BROKEN_AREA_START
    page.getOrderedAndPositionedContent(3).pos._1 shouldBe BROKEN_AREA_START
    page.getOrderedAndPositionedContent.length shouldBe 4
  }
  it should "break before whole paragraph if all prevention is enabled and the second line would break" in {
    val ps = lines(3, preventBoth)
    given CodexStyle[TestManContents] =
      CodexStyle().copy(
        paragraphStyling = preventBoth,
        pageTemplate = pageTemplate
      )
    given (String => Unit) = logger
    val page =
      paragraphsToCodex(wh, List(fillingParagraph(1), ps)).getPages.head
    page.getOrderedAndPositionedContent(1).pos._1 shouldBe BROKEN_AREA_START
    page.getOrderedAndPositionedContent(2).pos._1 shouldBe BROKEN_AREA_START
    page.getOrderedAndPositionedContent(3).pos._1 shouldBe BROKEN_AREA_START
    page.getOrderedAndPositionedContent.length shouldBe 4
  }
  it should "break before whole paragraph if all prevention is enabled and the third line would break" in {
    val ps = lines(3, preventBoth)
    given CodexStyle[TestManContents] =
      CodexStyle().copy(
        paragraphStyling = preventBoth,
        pageTemplate = pageTemplate
      )
    given (String => Unit) = logger
    val page =
      paragraphsToCodex(wh, List(fillingParagraph(2), ps)).getPages.head
    page.getOrderedAndPositionedContent(1).pos._1 shouldBe BROKEN_AREA_START
    page.getOrderedAndPositionedContent(2).pos._1 shouldBe BROKEN_AREA_START
    page.getOrderedAndPositionedContent(3).pos._1 shouldBe BROKEN_AREA_START
    page.getOrderedAndPositionedContent.length shouldBe 4
  }
  it should "prevent orphans if orphan prevention is enabled" in {
    val ps = lines(3, preventOnlyOrphans)
    given CodexStyle[TestManContents] =
      CodexStyle().copy(
        paragraphStyling = preventOnlyOrphans,
        pageTemplate = pageTemplate
      )
    given (String => Unit) = logger
    val page =
      paragraphsToCodex(wh, List(fillingParagraph(1), ps)).getPages.head
    page.getOrderedAndPositionedContent(1).pos._1 shouldBe BROKEN_AREA_START
    page.getOrderedAndPositionedContent(2).pos._1 shouldBe BROKEN_AREA_START
    page.getOrderedAndPositionedContent(3).pos._1 shouldBe BROKEN_AREA_START
    page.getOrderedAndPositionedContent.length shouldBe 4
  }
  it should "allow widows if orphan prevention is enabled" in {
    val ps = lines(3, preventOnlyOrphans)
    given CodexStyle[TestManContents] =
      CodexStyle().copy(
        paragraphStyling = preventOnlyOrphans,
        pageTemplate = pageTemplate
      )
    given (String => Unit) = logger
    val page =
      paragraphsToCodex(wh, List(fillingParagraph(2), ps)).getPages.head
    page.getOrderedAndPositionedContent(1).pos._1 shouldBe 0
    page.getOrderedAndPositionedContent(2).pos._1 shouldBe 0
    page.getOrderedAndPositionedContent(3).pos._1 shouldBe BROKEN_AREA_START
    page.getOrderedAndPositionedContent.length shouldBe 4
  }
  it should "prevent widows if widow prevention is enabled" in {
    val ps = lines(3, preventOnlyWidows)
    given CodexStyle[TestManContents] =
      CodexStyle().copy(
        paragraphStyling = preventOnlyWidows,
        pageTemplate = pageTemplate
      )
    given (String => Unit) = logger
    val page =
      paragraphsToCodex(wh, List(fillingParagraph(2), ps)).getPages.head
    page.getOrderedAndPositionedContent(1).pos._1 shouldBe 0
    page.getOrderedAndPositionedContent(2).pos._1 shouldBe BROKEN_AREA_START
    page.getOrderedAndPositionedContent(3).pos._1 shouldBe BROKEN_AREA_START
    page.getOrderedAndPositionedContent.length shouldBe 4
  }
  it should "allow orphans if widow prevention is enabled" in {
    val ps = lines(3, preventOnlyWidows)
    given CodexStyle[TestManContents] =
      CodexStyle().copy(
        paragraphStyling = preventOnlyWidows,
        pageTemplate = pageTemplate
      )
    given (String => Unit) = logger
    val page =
      paragraphsToCodex(wh, List(fillingParagraph(1), ps)).getPages.head
    page.getOrderedAndPositionedContent(1).pos._1 shouldBe 0
    page.getOrderedAndPositionedContent(2).pos._1 shouldBe BROKEN_AREA_START
    page.getOrderedAndPositionedContent(3).pos._1 shouldBe BROKEN_AREA_START
    page.getOrderedAndPositionedContent.length shouldBe 4
  }

  "Four-line paragraphs" should "allow orphans without orphan prevention" in {
    val ps = lines(4, preventOnlyWidows)
    given CodexStyle[TestManContents] =
      CodexStyle().copy(
        paragraphStyling = preventOnlyWidows,
        pageTemplate = pageTemplate
      )
    given (String => Unit) = logger
    val page =
      paragraphsToCodex(wh, List(fillingParagraph(1), ps)).getPages.head
    page.getOrderedAndPositionedContent(1).pos._1 shouldBe 0
    page.getOrderedAndPositionedContent(2).pos._1 shouldBe BROKEN_AREA_START
    page.getOrderedAndPositionedContent(3).pos._1 shouldBe BROKEN_AREA_START
    page.getOrderedAndPositionedContent(4).pos._1 shouldBe BROKEN_AREA_START
    page.getOrderedAndPositionedContent.length shouldBe 5
  }
  it should "allow widows without widow prevention" in {
    val ps = lines(4, preventOnlyOrphans)
    given CodexStyle[TestManContents] =
      CodexStyle().copy(
        paragraphStyling = preventOnlyOrphans,
        pageTemplate = pageTemplate
      )
    given (String => Unit) = logger
    val page =
      paragraphsToCodex(wh, List(fillingParagraph(3), ps)).getPages.head
    page.getOrderedAndPositionedContent(1).pos._1 shouldBe 0
    page.getOrderedAndPositionedContent(2).pos._1 shouldBe 0
    page.getOrderedAndPositionedContent(3).pos._1 shouldBe 0
    page.getOrderedAndPositionedContent(4).pos._1 shouldBe BROKEN_AREA_START
    page.getOrderedAndPositionedContent.length shouldBe 5
  }
  it should "prevent orphans with orphan prevention" in {
    val ps = lines(4, preventOnlyOrphans)
    given CodexStyle[TestManContents] =
      CodexStyle().copy(
        paragraphStyling = preventOnlyOrphans,
        pageTemplate = pageTemplate
      )
    given (String => Unit) = logger
    val page =
      paragraphsToCodex(wh, List(fillingParagraph(1), ps)).getPages.head
    page.getOrderedAndPositionedContent(1).pos._1 shouldBe BROKEN_AREA_START
    page.getOrderedAndPositionedContent(2).pos._1 shouldBe BROKEN_AREA_START
    page.getOrderedAndPositionedContent(3).pos._1 shouldBe BROKEN_AREA_START
    page.getOrderedAndPositionedContent(4).pos._1 shouldBe BROKEN_AREA_START
    page.getOrderedAndPositionedContent.length shouldBe 5
  }
  it should "prevent widows with widow prevention" in {
    val ps = lines(4, preventOnlyWidows)
    given CodexStyle[TestManContents] =
      CodexStyle().copy(
        paragraphStyling = preventOnlyWidows,
        pageTemplate = pageTemplate
      )
    given (String => Unit) = logger
    val page =
      paragraphsToCodex(wh, List(fillingParagraph(3), ps)).getPages.head

    page.getOrderedAndPositionedContent(1).pos._1 shouldBe 0
    page.getOrderedAndPositionedContent(2).pos._1 shouldBe 0
    page.getOrderedAndPositionedContent(3).pos._1 shouldBe BROKEN_AREA_START
    page.getOrderedAndPositionedContent(4).pos._1 shouldBe BROKEN_AREA_START
    page.getOrderedAndPositionedContent.length shouldBe 5
  }
