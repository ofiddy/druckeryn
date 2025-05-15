package druckeryn.test.typesettingConstructs

import org.scalatest._
import flatspec._
import matchers._
import druckeryn.typesettingConstructs.Codex.Codex
import druckeryn.typesettingConstructs.Codex.CodexPage
import druckeryn.typesettingConstructs.Page.PageTemplate
import druckeryn.typesettingConstructs.Page.ContentTemplate
import scala.collection.immutable.Queue
import druckeryn.typesettingConstructs.SemanticChannels.PositionedHBox
import druckeryn.typesettingConstructs.BoxAndGlue.ContainerHBox
import druckeryn.typesettingConstructs.BoxAndGlue.PrimitiveHBox
import druckeryn.documentStructure.RichText.RichStringFormatting
import druckeryn.documentStructure.RichText.<#
import druckeryn.typesettingConstructs.BoxAndGlue.Glue
import druckeryn.documentStructure.RichText.FormattedString
import druckeryn.typesettingConstructs.Codex.CodexStyle
import druckeryn.documentStructure.DocumentStructure.BreakElement
import druckeryn.typesettingConstructs.Codex.withFolio
import druckeryn.typesettingConstructs.Codex.ContentSegment
import druckeryn.typesettingConstructs.BoxAndGlue.GuaranteedVerticalSpaceAbove
import druckeryn.util.TypeTestHelpers.UnionTypeable
import scala.reflect.Typeable
import druckeryn.typesettingConstructs.BoxAndGlue.VerticalSpace

class CodexSpec extends AnyFlatSpec with should.Matchers:
  val a4PageTemplate =
    PageTemplate[FormattedString | BreakElement](
      List(ContentTemplate((10, 10), (300, 300)))
    )

  "getSomeContentElements" should "return empty with empty input" in {
    import druckeryn.util.TypeTestHelpers.given_Typeable_Nothing
    Codex[Nothing](Nil)().getSourceContentSegments shouldBe Nil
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
        List(
          ContentSegment(
            (10, 10),
            List[PositionedHBox[FormattedString | BreakElement]](
              PositionedHBox((10, 50), 290, line3, None),
              PositionedHBox((10, 30), 290, line2, None),
              PositionedHBox((10, 10), 290, line1, None)
            ),
            90
          )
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
        List(
          ContentSegment(
            (10, 10),
            List(
              PositionedHBox((10, 10), 290, line1, None)
            ),
            10
          )
        )
      )
    val page2 = CodexPage[FormattedString | BreakElement](a4PageTemplate)
      .copy(currentContent =
        List(
          ContentSegment(
            (10, 10),
            List(
              PositionedHBox((10, 30), 290, line2, None)
            ),
            30
          )
        )
      )
    val page3 = CodexPage[FormattedString | BreakElement](a4PageTemplate)
      .copy(currentContent =
        List(
          ContentSegment(
            (10, 10),
            List(
              PositionedHBox((10, 50), 290, line3, None)
            ),
            50
          )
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
    import druckeryn.util.TypeTestHelpers.given_Typeable_Nothing
    Codex[Nothing](Nil)().getPages.map(_.getStyledContent) shouldBe List()
    val page = CodexPage(a4PageTemplate)
    Codex(List(page))(
      CodexStyle[FormattedString | BreakElement]()
    ).getPages.map(_.getStyledContent(List(page))) shouldBe List(List())
  }
  it should "return a page with folio when the folio function is used" in {
    given Typeable[FormattedString | BreakElement] =
      UnionTypeable[FormattedString, BreakElement]
    val template = a4PageTemplate.copy(pageContentFunc =
      withFolio((15, 15), RichStringFormatting())
    )
    val page = CodexPage(template)
    Codex(List(page))(
      CodexStyle[FormattedString | BreakElement]()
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
                ),
                _
              )
            )
          ) =>
    }
  }
  "CodexPage canFit" should "correctly predict a single line being able to fit" in {
    val template =
      PageTemplate[FormattedString](List(ContentTemplate((10, 10), (30, 30))))
    val page = CodexPage(template)
    page.canFit(15) shouldBe true
  }
  it should "correctly disqualify a line that cannot fit" in {
    val template =
      PageTemplate[FormattedString](List(ContentTemplate((10, 10), (30, 30))))
    val page = CodexPage(template)
    page.canFit(35) shouldBe false
  }
  it should "correctly fit a line that can overflow to the next section" in {
    val template = PageTemplate[FormattedString](
      List(
        ContentTemplate((10, 10), (30, 5)),
        ContentTemplate((40, 40), (30, 30))
      )
    )
    val page = CodexPage(template)
    page.canFit(10) shouldBe true
  }
  it should "disqualify an overflowable line if overflow is not allowed" in {
    val template = PageTemplate[FormattedString](
      List(
        ContentTemplate((10, 10), (30, 5)),
        ContentTemplate((40, 40), (30, 30))
      )
    )
    val page = CodexPage(template)
    page.canFit(10, true) shouldBe false
  }
  "CodexPage addLine" should "add a line when there is space" in {
    val template =
      PageTemplate[FormattedString](List(ContentTemplate((10, 10), (30, 30))))
    val page = CodexPage(template)
    val cs = List(PrimitiveHBox(5, 6, 0, "Hey" <# RichStringFormatting()))
    page.addLine(
      ContainerHBox(
        cs
      ),
      5
    ) should matchPattern {
      case Left(c: CodexPage[?])
          // if c.currentContent.head.contents.contents == cs =>
          if c.currentContent.head.contents.head
            .asInstanceOf[PositionedHBox[FormattedString]]
            .contents
            .contents == cs =>
    }
  }
  it should "chain to add multiple lines where there is space" in {
    val template =
      PageTemplate[FormattedString](List(ContentTemplate((10, 10), (30, 30))))
    val page = CodexPage(template)
    val cs1 = List(PrimitiveHBox(5, 6, 0, "Hey" <# RichStringFormatting()))
    val cs2 = List(PrimitiveHBox(6, 5, 0, "Buddy" <# RichStringFormatting()))
    page
      .addLine(
        ContainerHBox(
          cs1
        ),
        5
      )
      .left
      .get
      .addLine(ContainerHBox(cs2), 6) should matchPattern {
      case Left(c: CodexPage[?])
          if c.getOrderedAndPositionedContent.map(
            _.contents.contents
          ) == List(cs1, cs2) =>
    }
  }
  it should "add a line to a new segment if there us no space in the present segment" in {
    val template =
      PageTemplate[FormattedString](
        List(
          ContentTemplate((10, 10), (30, 4)),
          ContentTemplate((10, 50), (30, 30))
        )
      )
    val page = CodexPage(template)
    val cs = List(PrimitiveHBox(5, 6, 0, "Hey" <# RichStringFormatting()))
    page.addLine(
      ContainerHBox(
        cs
      ),
      5
    ) should matchPattern {
      case Left(c: CodexPage[?])
          if c.currentContent.length == 2 && c.currentContent.head.contents.head
            .asInstanceOf[PositionedHBox[FormattedString]]
            .contents
            .contents == cs =>
    }
  }
  it should "error if it is impossible to fit content on templated page" in {
    val template = PageTemplate[FormattedString](
      List(
        ContentTemplate((10, 10), (30, 30))
      )
    )
    val page = CodexPage(template)
    val cs = List(PrimitiveHBox(40, 6, 0, "Hey" <# RichStringFormatting()))
    page.addLine(
      ContainerHBox(
        cs
      ),
      40
    ) should matchPattern { case Right(_) =>
    }
  }

  "CodexPage addVerticalSpace" should "add space to the current segment if there is space" in {
    val template = PageTemplate[FormattedString](
      List(
        ContentTemplate((10, 10), (30, 30))
      )
    )
    val page = CodexPage(template)
    page.addVerticalSpace(5) should matchPattern {
      case Left(c: CodexPage[?])
          if c.currentContent.head.contents.head == VerticalSpace(5) =>
    }
  }
  it should "start the next segment if space cannot fit on this segment" in {
    val template = PageTemplate[FormattedString](
      List(
        ContentTemplate((10, 10), (30, 20)),
        ContentTemplate((40, 10), (30, 30))
      )
    )
    val page = CodexPage(template)
    page.addVerticalSpace(40) should matchPattern {
      case Left(c: CodexPage[?])
          if c.currentContent.length == 2 && c.currentContent.head.contents.isEmpty =>
    }
  }

  "generateSuccessor" should "create a page with the page's listed successor" in {
    val template = PageTemplate[FormattedString](
      List(
        ContentTemplate((10, 10), (30, 30))
      )
    )
    val succTemplate = PageTemplate[FormattedString](
      List(
        ContentTemplate((20, 20), (30, 30))
      ),
      size = (100, 100)
    )
    val page = CodexPage(template).copy(successorTemplate = succTemplate)
    page.generateSuccessor.sizeInPoints shouldBe (100, 100)
  }

  "predictTextWidth" should "allow a single line with no priors that fits" in {
    val template = PageTemplate[FormattedString](
      List(
        ContentTemplate((10, 10), (30, 30)),
        ContentTemplate((10, 50), (30, 30))
      )
    )
    val page = CodexPage(template)
    page.predictTextWidth(Nil, 10) shouldBe 30
  }
  it should "allow a single line with priors that fit" in {
    val template = PageTemplate[FormattedString](
      List(
        ContentTemplate((10, 10), (30, 30)),
        ContentTemplate((10, 50), (30, 30))
      )
    )
    val page = CodexPage(template)
    page.predictTextWidth(List(5), 10) shouldBe 30
  }
  it should "allow a single line with no priors that fits on the next segment" in {
    val template = PageTemplate[FormattedString](
      List(
        ContentTemplate((10, 10), (30, 30)),
        ContentTemplate((10, 50), (20, 40))
      )
    )
    val page = CodexPage(template)
    page.predictTextWidth(Nil, 35) shouldBe 20
  }
  it should "allow a single line with some priors that fits on the next segment" in {
    val template = PageTemplate[FormattedString](
      List(
        ContentTemplate((10, 10), (30, 30)),
        ContentTemplate((10, 50), (20, 40))
      )
    )
    val page = CodexPage(template)
    page.predictTextWidth(List(25), 10) shouldBe 20
  }
  it should "generate predictions from a successor page" in {
    val template = PageTemplate[FormattedString](
      List(
        ContentTemplate((10, 10), (30, 30)),
        ContentTemplate((10, 50), (20, 40))
      )
    )
    val page = CodexPage(template)
    page.predictTextWidth(List(30, 30), 15) shouldBe 30
  }
