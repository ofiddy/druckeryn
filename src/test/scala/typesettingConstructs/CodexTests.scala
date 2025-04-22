package druckeryn.test.typesettingConstructs

import org.scalatest._
import flatspec._
import matchers._
import druckeryn.Codex.Codex
import druckeryn.Codex.CodexPage
import druckeryn.typesettingConstructs.Page.PageTemplate
import druckeryn.typesettingConstructs.Page.ContentTemplate
import scala.collection.immutable.Queue
import druckeryn.SemanticChannels.PositionedHBox
import druckeryn.BoxAndGlue.ContainerHBox
import druckeryn.BoxAndGlue.PrimitiveHBox
import druckeryn.RichText.RichStringFormatting
import druckeryn.RichText.<#
import druckeryn.BoxAndGlue.Glue
import druckeryn.RichText.FormattedString
import druckeryn.Codex.CodexStyle
import druckeryn.DocumentStructure.BreakElement
import druckeryn.Codex.withFolio

class CodexSpec extends AnyFlatSpec with should.Matchers:
  val a4PageTemplate =
    PageTemplate[FormattedString | BreakElement](
      List(ContentTemplate((10, 10), (300, 300)))
    )

  "getSomeContentElements" should "return empty with empty input" in {
    Codex(Nil)().getSourceContentSegments shouldBe Nil
  }
  it should "combine content in a single page" in {
    val line1 = ContainerHBox[FormattedString | BreakElement](
      List(
        PrimitiveHBox(1, 1, 1, "test1" <# RichStringFormatting()),
        Glue(15, 0, 0),
        PrimitiveHBox(1, 1, 1, "test2" <# RichStringFormatting())
      )
    )
    val line2 = ContainerHBox[FormattedString | BreakElement](
      List(
        PrimitiveHBox(1, 2, 1, "test3" <# RichStringFormatting()),
        Glue(15, 0, 0),
        PrimitiveHBox(1, 2, 1, "test4" <# RichStringFormatting()),
        PrimitiveHBox(0, 0, 0, BreakElement(0))
      )
    )
    val line3 = ContainerHBox[FormattedString | BreakElement](
      List(
        PrimitiveHBox(1, 2, 1, "test5" <# RichStringFormatting()),
        Glue(15, 0, 0),
        PrimitiveHBox(1, 2, 1, "test6" <# RichStringFormatting())
      )
    )

    val page1 = CodexPage[FormattedString | BreakElement](a4PageTemplate)
      .copy(currentContent =
        Queue[PositionedHBox[FormattedString | BreakElement]](
          PositionedHBox((10, 10), 290, line1),
          PositionedHBox((10, 30), 290, line2),
          PositionedHBox((10, 50), 290, line3)
        )
      )
    Codex(List(page1))(
      CodexStyle[FormattedString | BreakElement]()
    ).getSourceContentSegments shouldBe List(
      List(
        "test1" <# RichStringFormatting(),
        "test2" <# RichStringFormatting(),
        "test3" <# RichStringFormatting(),
        "test4" <# RichStringFormatting()
      ),
      List(
        BreakElement(0),
        "test5" <# RichStringFormatting(),
        "test6" <# RichStringFormatting()
      )
    )
  }
  it should "combine content across multiple pages" in {
    val line1 = ContainerHBox[FormattedString | BreakElement](
      List(
        PrimitiveHBox(1, 1, 1, "test1" <# RichStringFormatting()),
        Glue(15, 0, 0),
        PrimitiveHBox(1, 1, 1, "test2" <# RichStringFormatting())
      )
    )
    val line2 = ContainerHBox[FormattedString | BreakElement](
      List(
        PrimitiveHBox(1, 2, 1, "test3" <# RichStringFormatting()),
        Glue(15, 0, 0),
        PrimitiveHBox(1, 2, 1, "test4" <# RichStringFormatting()),
        PrimitiveHBox(0, 0, 0, BreakElement(0))
      )
    )
    val line3 = ContainerHBox[FormattedString | BreakElement](
      List(
        PrimitiveHBox(1, 2, 1, "test5" <# RichStringFormatting()),
        Glue(15, 0, 0),
        PrimitiveHBox(1, 2, 1, "test6" <# RichStringFormatting())
      )
    )

    val page1 = CodexPage[FormattedString | BreakElement](a4PageTemplate)
      .copy(currentContent =
        Queue[PositionedHBox[FormattedString | BreakElement]](
          PositionedHBox((10, 10), 290, line1)
        )
      )
    val page2 = CodexPage[FormattedString | BreakElement](a4PageTemplate)
      .copy(currentContent =
        Queue[PositionedHBox[FormattedString | BreakElement]](
          PositionedHBox((10, 30), 290, line2)
        )
      )
    val page3 = CodexPage[FormattedString | BreakElement](a4PageTemplate)
      .copy(currentContent =
        Queue[PositionedHBox[FormattedString | BreakElement]](
          PositionedHBox((10, 50), 290, line3)
        )
      )

    Codex(List(page1, page2, page3))(
      CodexStyle[FormattedString | BreakElement]()
    ).getSourceContentSegments shouldBe List(
      List(
        "test1" <# RichStringFormatting(),
        "test2" <# RichStringFormatting(),
        "test3" <# RichStringFormatting(),
        "test4" <# RichStringFormatting()
      ),
      List(
        BreakElement(0),
        "test5" <# RichStringFormatting(),
        "test6" <# RichStringFormatting()
      )
    )
  }

  "getStyledContent" should "return unchanged when no styling function is given" in {
    Codex(Nil)().getPages.map(_.getStyledContent) shouldBe List()
    val page = CodexPage(a4PageTemplate)
    Codex(List(page))(
      CodexStyle[FormattedString | BreakElement]()
    ).getPages.map(_.getStyledContent(List(page))) shouldBe List(List())
  }
  it should "return a page with folio when the folio function is used" in {
    val template = a4PageTemplate.copy(pageContentFunc =
      withFolio((15, 15), RichStringFormatting())
    )
    val page = CodexPage(template)
    Codex(List(page))(
      CodexStyle[FormattedString]()
    ).getPages.map(_.getStyledContent(List(page))) should matchPattern {
      case List(
            List(
              PositionedHBox(
                (_, _),
                _,
                ContainerHBox(
                  List(
                    ContainerHBox(
                      List(
                        PrimitiveHBox(
                          _,
                          _,
                          _,
                          FormattedString("1", _)
                        )
                      )
                    )
                  )
                )
              )
            )
          ) =>
    }
  }
