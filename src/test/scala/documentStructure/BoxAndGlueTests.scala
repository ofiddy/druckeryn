package druckeryn.test.documentStructure

import org.scalatest._
import flatspec._
import matchers._
import druckeryn.BoxAndGlue.Glue
import druckeryn.BoxAndGlue.ContainerHBox
import druckeryn.BoxAndGlue.PrimitiveHBox
import druckeryn.BoxAndGlue.Penalty
import druckeryn.BoxAndGlue.HBoxElem
import druckeryn.BoxAndGlue.totalWidth
import druckeryn.BoxAndGlue.totalStretch
import druckeryn.BoxAndGlue.totalShrink
import druckeryn.RichText.RichStringFormatting
import druckeryn.presetFonts.EB_Garamond_Font.eb_garamond_regular
import druckeryn.BoxAndGlue.wordFragmentToHBox
import druckeryn.RichText.FormattedString
import druckeryn.RichText.<#
import druckeryn.presetFonts.Computer_Modern_Typewriter.interlineDistance
import druckeryn.presetFonts.EB_Garamond_Font.eb_garamond_regular_face
import druckeryn.Fonts.Font
import druckeryn.BoxAndGlue.intersperseHBoxesWithPenalties
import druckeryn.BoxAndGlue.wordToHBox
import druckeryn.BoxAndGlue.lineAdjustmentRatio
import druckeryn.BoxAndGlue.lineBadness

class GlueAdditionSpec extends AnyFlatSpec with should.Matchers:
  "Glue addition" should "combine all attributes of two glues" in {
    Glue(4, 3, 2) + Glue(5, 2, 1) shouldBe Glue(9, 5, 3)
  }
  it should "treat empty Glue as a nop operation" in {
    Glue(1, 2, 3) + Glue(0, 0, 0) shouldBe Glue(1, 2, 3)
    Glue(0, 0, 0) + Glue(1, 2, 3) shouldBe Glue(1, 2, 3)
    Glue(0, 0, 0) + Glue(0, 0, 0) shouldBe Glue(0, 0, 0)
  }

class HBoxElemsAndContainersSpec extends AnyFlatSpec with should.Matchers:
  "ContainerHBox Height" should "be 0 when contents are empty" in {
    ContainerHBox(List()).height shouldBe 0
  }
  it should "be the single content's height when there is 1 content" in {
    ContainerHBox(List(PrimitiveHBox(5, 1, 2, "Test"))).height shouldBe 5
  }
  it should "be the maximum height of its contents" in {
    ContainerHBox(
      List(PrimitiveHBox(3, 0, 0, "test"), PrimitiveHBox(5, 0, 0, "test2"))
    ).height shouldBe 5
  }
  it should "explore subcontainers for maximum heights" in {
    ContainerHBox(
      List(
        ContainerHBox(
          List(PrimitiveHBox(4, 0, 0, "test1"), PrimitiveHBox(7, 0, 0, "test2"))
        ),
        PrimitiveHBox(2, 0, 0, "test0"),
        ContainerHBox(List(PrimitiveHBox(3, 0, 0, "test3")))
      )
    ).height shouldBe 7
  }

  "ContainerHBox depth" should "be 0 when contents are empty" in {
    ContainerHBox(List()).depth shouldBe 0
  }
  it should "be the single content's depth when there is 1 content" in {
    ContainerHBox(List(PrimitiveHBox(5, 1, 2, "Test"))).depth shouldBe 2
  }
  it should "be the maximum depth of its contents" in {
    ContainerHBox(
      List(PrimitiveHBox(0, 0, 5, "test"), PrimitiveHBox(0, 0, 2, "test2"))
    ).depth shouldBe 5
  }
  it should "explore subcontainers for maximum depths" in {
    ContainerHBox(
      List(
        ContainerHBox(
          List(PrimitiveHBox(0, 0, 4, "test1"), PrimitiveHBox(0, 0, 7, "test2"))
        ),
        PrimitiveHBox(0, 0, 2, "test0"),
        ContainerHBox(List(PrimitiveHBox(0, 0, 3, "test3")))
      )
    ).depth shouldBe 7
  }

  "ContainerHBox width" should "be 0 when contents are empty" in {
    ContainerHBox(List()).width shouldBe 0
  }
  it should "be the single content's width when there is 1 content" in {
    ContainerHBox(List(PrimitiveHBox(5, 1, 2, "Test"))).width shouldBe 1
  }
  it should "be the combined width of its contents" in {
    ContainerHBox(
      List(PrimitiveHBox(0, 3, 0, "test"), Glue(5, 0, 0))
    ).width shouldBe 8
  }
  it should "explore subcontainers for widths" in {
    ContainerHBox(
      List(
        ContainerHBox(
          List(PrimitiveHBox(0, 4, 0, "test1"), PrimitiveHBox(0, 7, 0, "test2"))
        ),
        PrimitiveHBox(0, 2, 0, "test0"),
        ContainerHBox(List(PrimitiveHBox(0, 3, 0, "test3")))
      )
    ).width shouldBe 16
  }

  "ContainerHBox overallHeightNeeded" should "factor in element height" in {
    ContainerHBox(
      List(
        ContainerHBox(
          List(PrimitiveHBox(4, 0, 0, "test1"), PrimitiveHBox(7, 0, 0, "test2"))
        ),
        PrimitiveHBox(2, 0, 0, "test0"),
        ContainerHBox(List(PrimitiveHBox(3, 0, 0, "test3")))
      )
    ).overallHeightNeeded shouldBe 7
  }
  it should "factor in element depth" in {
    ContainerHBox(
      List(
        ContainerHBox(
          List(PrimitiveHBox(0, 0, 4, "test1"), PrimitiveHBox(0, 0, 7, "test2"))
        ),
        PrimitiveHBox(0, 0, 2, "test0"),
        ContainerHBox(List(PrimitiveHBox(0, 0, 3, "test3")))
      )
    ).overallHeightNeeded shouldBe 7
  }
  it should "factor in both height and depth" in {
    ContainerHBox(
      List(
        ContainerHBox(
          List(PrimitiveHBox(4, 0, 4, "test1"), PrimitiveHBox(2, 0, 7, "test2"))
        ),
        PrimitiveHBox(7, 0, 2, "test0"),
        ContainerHBox(List(PrimitiveHBox(3, 0, 3, "test3")))
      )
    ).overallHeightNeeded shouldBe 14
  }

  "ContainerHBox flattenContents" should "return an empty list if the container is empty" in {
    ContainerHBox(List()).flattenedContents shouldBe Nil
  }
  it should "return itself when all contents are non-divisible" in {
    val list: List[HBoxElem[String]] =
      List(PrimitiveHBox(15, 6, 9, "Hi!"), Penalty(8, false), Glue(1, 2, 3))
    ContainerHBox(list).flattenedContents shouldBe list
  }
  it should "recursively explore containers and sub-containers" in {
    ContainerHBox(
      List(
        ContainerHBox(List(PrimitiveHBox(1, 1, 1, "Hey"))),
        ContainerHBox(
          List(
            ContainerHBox(List(Glue(1, 1, 1), PrimitiveHBox(1, 1, 1, "There")))
          )
        )
      )
    ).flattenedContents shouldBe List(
      PrimitiveHBox(1, 1, 1, "Hey"),
      Glue(1, 1, 1),
      PrimitiveHBox(1, 1, 1, "There")
    )
  }

class BoxAndGlueFunctionsSpec extends AnyFlatSpec with should.Matchers:
  "totalWidth" should "return 0 for an empty list" in {
    totalWidth(Nil) shouldBe 0
  }
  it should "sum widths of indivisible elements" in {
    totalWidth(List(PrimitiveHBox(11, 9, 6, "Hey"), Glue(8, 4, 5))) shouldBe 17
  }
  it should "explore containers and subcontainers" in {
    totalWidth(
      List(
        Glue(4, 3, 2),
        ContainerHBox(
          List(
            PrimitiveHBox(8, 6, 4, "Hey"),
            ContainerHBox(List(PrimitiveHBox(11, 2, 6, "Longg")))
          )
        )
      )
    ) shouldBe 12
  }
  "totalStretch" should "return 0 for an empty list" in {
    totalStretch(Nil) shouldBe 0
  }
  it should "sum stretch of glue elements" in {
    totalStretch(
      List(Glue(2, 2, 2), PrimitiveHBox(11, 9, 6, "Hey"), Glue(8, 4, 5))
    ) shouldBe 7
  }
  it should "explore containers and subcontainers" in {
    totalStretch(
      List(
        Glue(4, 3, 2),
        ContainerHBox(
          List(
            PrimitiveHBox(8, 6, 4, "Hey"),
            ContainerHBox(List(Glue(11, 2, 6)))
          )
        )
      )
    ) shouldBe 8
  }
  "totalShrink" should "be 0 for an empty list" in {
    totalShrink(Nil) shouldBe 0
  }
  it should "sum shrink of glue elements" in {
    totalShrink(
      List(Glue(2, 2, 2), PrimitiveHBox(11, 9, 6, "Hey"), Glue(8, 4, 5))
    ) shouldBe 6
  }
  it should "explore containers and subcontainers" in {
    totalShrink(
      List(
        Glue(4, 3, 2),
        ContainerHBox(
          List(
            PrimitiveHBox(8, 6, 4, "Hey"),
            ContainerHBox(List(Glue(11, 2, 6)))
          )
        )
      )
    ) shouldBe 5
  }

  val formatting = RichStringFormatting(font = eb_garamond_regular)
  "WordFragmentToHBox" should "render a single contiguous fragment with correct bounds" in {
    wordFragmentToHBox("app" <# formatting) shouldBe PrimitiveHBox(
      13.0,
      16.452759,
      0.0,
      FormattedString("app", formatting)
    )
  }
  it should "render a phrase in small caps with different dimensions while retaining original characters" in {
    val sc = formatting.copy(smallCaps = true)
    wordFragmentToHBox(
      "app" <# sc
    ) shouldBe PrimitiveHBox(13.0, 15.957825, 0.0, FormattedString("app", sc))
  }
  it should "return an empty primitive with empty input" in {
    wordFragmentToHBox(
      "" <# formatting
    ) should matchPattern {
      case PrimitiveHBox(
            _,
            0,
            _,
            FormattedString(
              "",
              formatting
            )
          ) =>
    }
  }
  it should "return a larger box than normal when kerning is applied" in {
    val PrimitiveHBox(_, width, _, FormattedString(content, _)) =
      wordFragmentToHBox(
        "app" <# formatting
      )
    val kerningAmount = 3
    val PrimitiveHBox(_, width2, _, FormattedString(content2, _)) =
      wordFragmentToHBox(
        "app" <# formatting.copy(kerning = kerningAmount)
      )
    width2 - width shouldBe kerningAmount
    content shouldBe content2
  }
  it should "use word height for height when interline distance is low" in {
    val interlineDistance = 1f
    val fakeFace = eb_garamond_regular_face.copy(size12InterlineDistance = 1)
    val format2 = formatting -> (_ => Font(fakeFace, 12))
    wordFragmentToHBox("app" <# format2).height should be > interlineDistance
  }

  "intersperseHBoxWithPenalties" should "not affect single inputs" in {
    val list = List(PrimitiveHBox(1, 1, 1, "hey" <# formatting))
    intersperseHBoxesWithPenalties(list)(using formatting.font) shouldBe list
  }
  it should "insert single penalty into two-element list" in {
    intersperseHBoxesWithPenalties(
      List(
        PrimitiveHBox(1, 1, 1, "1" <# formatting),
        PrimitiveHBox(2, 2, 2, "2" <# formatting)
      )
    )(using formatting.font) should matchPattern {
      case List(
            PrimitiveHBox(1, 1, 1, _),
            Penalty(_, true, _),
            PrimitiveHBox(2, 2, 2, _)
          ) =>
    }
  }
  it should "not effect empty inputs" in {
    intersperseHBoxesWithPenalties(Nil)(using formatting.font) shouldBe Nil
  }
  it should "insert penalities into complex lists correctly" in {
    intersperseHBoxesWithPenalties(
      List(
        PrimitiveHBox(1, 1, 1, "1" <# formatting),
        PrimitiveHBox(2, 2, 2, "2" <# formatting),
        PrimitiveHBox(2, 2, 2, "3" <# formatting),
        PrimitiveHBox(2, 2, 2, "4" <# formatting)
      )
    )(using formatting.font) should matchPattern {
      case List(
            PrimitiveHBox(1, 1, 1, _),
            Penalty(_, true, _),
            PrimitiveHBox(2, 2, 2, _),
            Penalty(_, true, _),
            PrimitiveHBox(2, 2, 2, _),
            Penalty(_, true, _),
            PrimitiveHBox(2, 2, 2, _)
          ) =>
    }
  }

  "wordToHBox" should "translate a short word into a single HBox" in {
    wordToHBox("h" <# formatting) should matchPattern {
      case ContainerHBox(
            List(PrimitiveHBox(_, _, _, FormattedString("h", _)))
          ) =>
    }
  }
  it should "break a hyphenable word into multiple boxes separated by penalty" in {
    wordToHBox("Stanhope" <# formatting) should matchPattern {
      case ContainerHBox(
            List(
              PrimitiveHBox(_, _, _, _),
              Penalty(_, _, _),
              PrimitiveHBox(_, _, _, _)
            )
          ) =>
    }
  }
  it should "break a word containing a hyphen into two parts" in {
    wordToHBox("sub-zero" <# formatting) should matchPattern {
      case ContainerHBox(
            List(_: PrimitiveHBox[?], _: Penalty[?], _: PrimitiveHBox[?])
          ) =>
    }
  }
  it should "break a word containing a forward slash into two parts" in {
    wordToHBox("sub/zero" <# formatting) should matchPattern {
      case ContainerHBox(
            List(_: PrimitiveHBox[?], _: Penalty[?], _: PrimitiveHBox[?])
          ) =>
    }
  }
  it should "insert multiple penalties into longer words" in {
    wordToHBox("excellent" <# formatting) should matchPattern {
      case ContainerHBox(
            List(
              _: PrimitiveHBox[?],
              _: Penalty[?],
              _: PrimitiveHBox[?],
              _: Penalty[?],
              _: PrimitiveHBox[?]
            )
          ) =>
    }
  }
  it should "return an empty HBox if input is empty" in {
    wordToHBox("" <# formatting) shouldBe ContainerHBox(Nil)
  }

class LineBreakingSpec extends AnyFlatSpec with should.Matchers:
  "lineAdjustmentRatio" should "return zero when width and desired width align" in {
    lineAdjustmentRatio(
      List(PrimitiveHBox(8, 4, 2, "Hey"), Glue(3, 2, 1)),
      7
    ) shouldBe 0
  }
  it should "return a positive value when line width is greater than desired" in {
    lineAdjustmentRatio(
      List(PrimitiveHBox(8, 4, 2, "Hey"), Glue(3, 2, 1)),
      5
    ) should be < 0f
  }
  it should "return a negative value when line width is lesser than desired" in {
    lineAdjustmentRatio(
      List(PrimitiveHBox(8, 4, 2, "Hey"), Glue(3, 2, 1)),
      9
    ) should be > 0f
  }

  "lineBadness" should "return Infinity if the LAR is < -1" in {
    lineBadness(-1.1) shouldBe Integer.MAX_VALUE
  }
  it should "be >0 if -1 < LAR < 0" in {
    lineBadness(-0.5) should be > 0f
    lineBadness(-0.5) should be < Float.MaxValue
  }
  it should "be 0 if the LAR is 0" in {
    lineBadness(0) shouldBe 0
  }
  it should "be >0 if the LAR is >0" in {
    lineBadness(1) should be > 0f
    lineBadness(1) should be < Float.MaxValue
  }
