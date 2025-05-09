package druckeryn.test.documentStructure

import org.scalatest._
import flatspec._
import matchers._
import druckeryn.typesettingConstructs.BoxAndGlue.Paragraph
import druckeryn.typesettingConstructs.BoxAndGlue.ContainerHBox
import druckeryn.documentStructure.RichText.FormattedString
import druckeryn.typesettingConstructs.BoxAndGlue.PrimitiveHBox
import druckeryn.typesettingConstructs.ParagraphDefaultStyling
import druckeryn.documentStructure.RichText.RichStringFormatting
import druckeryn.documentStructure.DocumentStructure.paragraphsToCodex
import druckeryn.typesettingConstructs.BoxAndGlue.KeepWith
import druckeryn.typesettingConstructs.Page.PageTemplate
import druckeryn.typesettingConstructs.Page.ContentTemplate
import druckeryn.typesettingConstructs.Codex.CodexStyle
import druckeryn.typesettingConstructs.BoxAndGlue.finishingGlue
import druckeryn.typesettingConstructs.BoxAndGlue.finishingPenalty
import druckeryn.typesettingConstructs.BoxAndGlue.Glue

class ManuscriptKeepWithSpec extends AnyFlatSpec with should.Matchers:
  val defaultParagraphStyle =
    ParagraphDefaultStyling.copy(preventOrphans = false, preventWidows = false)
  val rsf = RichStringFormatting()
  val logger = (_: String) => ()
  val p1 = Paragraph[TestManContents](
    ContainerHBox[TestManContents](
      List(
        PrimitiveHBox(6, 18, 0, FormattedString("Test1", rsf)),
        finishingGlue,
        finishingPenalty
      )
    ),
    defaultParagraphStyle
  )
  val p2 = Paragraph[TestManContents](
    ContainerHBox[TestManContents](
      List(
        PrimitiveHBox(6, 20, 0, FormattedString("Test2", rsf)),
        finishingGlue,
        finishingPenalty
      )
    ),
    defaultParagraphStyle
  )

  "KeepWiths" should "not affect setting of elements that fit on the same page" in {

    val pageTemplate =
      PageTemplate[TestManContents](List(ContentTemplate((0, 0), (100, 30))))
    given CodexStyle[TestManContents] = CodexStyle(
      pageTemplate = pageTemplate,
      paragraphStyling = defaultParagraphStyle
    )
    given (String => Unit) = logger

    paragraphsToCodex(
      TestWriteHead(template = pageTemplate),
      List(p1, KeepWith(), p2)
    ).getPages.length shouldBe paragraphsToCodex(
      TestWriteHead(template = pageTemplate),
      List(p1, p2)
    ).getPages.length
  }
  it should "prevent adjacent elements from being split across different sections" in {
    val pageTemplate =
      PageTemplate[TestManContents](
        List(
          ContentTemplate((0, 0), (100, 10)),
          ContentTemplate((40, 40), (100, 30))
        )
      )
    given CodexStyle[TestManContents] = CodexStyle(
      pageTemplate = pageTemplate,
      paragraphStyling = defaultParagraphStyle
    )
    given (String => Unit) = logger

    paragraphsToCodex(
      TestWriteHead(template = pageTemplate),
      List(p1, KeepWith(), p2)
    ).getPages.head.getOrderedAndPositionedContent.foreach(p =>
      p.pos._1 shouldBe 40
    )
  }
  it should "prevent adjacent elements from being split across different pages" in {
    val pageTemplate =
      PageTemplate[TestManContents](
        List(
          ContentTemplate((0, 0), (100, 30))
        )
      )
    given CodexStyle[TestManContents] = CodexStyle(
      pageTemplate = pageTemplate,
      paragraphStyling = defaultParagraphStyle
    )
    given (String => Unit) = logger

    paragraphsToCodex(
      TestWriteHead(template = pageTemplate),
      List(p1, p1, p1, p1, p1, KeepWith(), p2)
    ).getPages.last.getOrderedAndPositionedContent.length shouldBe 2
  }
  it should "keep multiple adjacent KeptWith paragraphs together" in {
    val pageTemplate =
      PageTemplate[TestManContents](
        List(
          ContentTemplate((0, 0), (100, 15)),
          ContentTemplate((40, 40), (100, 50))
        )
      )
    given CodexStyle[TestManContents] = CodexStyle(
      pageTemplate = pageTemplate,
      paragraphStyling = defaultParagraphStyle
    )
    given (String => Unit) = logger

    paragraphsToCodex(
      TestWriteHead(template = pageTemplate),
      List(p1, KeepWith(), p2, KeepWith(), p1)
    ).getPages.head.getOrderedAndPositionedContent.foreach(p =>
      p.pos._1 shouldBe 40
    )
  }
  it should "ignore glue between concrete elements" in {
    val pageTemplate =
      PageTemplate[TestManContents](
        List(
          ContentTemplate((0, 0), (100, 15)),
          ContentTemplate((40, 40), (100, 30))
        )
      )
    given CodexStyle[TestManContents] = CodexStyle(
      pageTemplate = pageTemplate,
      paragraphStyling = defaultParagraphStyle
    )
    given (String => Unit) = logger

    paragraphsToCodex(
      TestWriteHead(template = pageTemplate),
      List(p1, Glue(5, 0, 0), KeepWith(), p2)
    ).getPages.head.getOrderedAndPositionedContent.foreach(p =>
      p.pos._1 shouldBe 40
    )
  }
