package druckeryn.test.documentStructure

import org.scalatest._
import flatspec._
import matchers._
import druckeryn.typesettingConstructs.BoxAndGlue.Glue
import druckeryn.typesettingConstructs.BoxAndGlue.ContainerHBox
import druckeryn.typesettingConstructs.BoxAndGlue.PrimitiveHBox
import druckeryn.typesettingConstructs.BoxAndGlue.Penalty
import druckeryn.typesettingConstructs.BoxAndGlue.HBoxElem
import druckeryn.typesettingConstructs.BoxAndGlue.totalWidth
import druckeryn.typesettingConstructs.BoxAndGlue.totalStretch
import druckeryn.typesettingConstructs.BoxAndGlue.totalShrink
import druckeryn.documentStructure.RichText.RichStringFormatting
import druckeryn.font.presetFonts.EB_Garamond_Font.eb_garamond_regular
import druckeryn.typesettingConstructs.BoxAndGlue.wordFragmentToHBox
import druckeryn.documentStructure.RichText.FormattedString
import druckeryn.documentStructure.RichText.<#
import druckeryn.font.presetFonts.Computer_Modern_Typewriter.interlineDistance
import druckeryn.font.presetFonts.EB_Garamond_Font.eb_garamond_regular_face
import druckeryn.font.Fonts.Font
import druckeryn.typesettingConstructs.BoxAndGlue.intersperseHBoxesWithPenalties
import druckeryn.typesettingConstructs.BoxAndGlue.wordToHBox
import druckeryn.typesettingConstructs.BoxAndGlue.lineAdjustmentRatio
import druckeryn.typesettingConstructs.BoxAndGlue.lineBadness
import druckeryn.typesettingConstructs.BoxAndGlue.normalizeHboxes
import druckeryn.documentStructure.RichText.formattedStringToHBoxes
import druckeryn.typesettingConstructs.BoxAndGlue.breakIntoLines
import druckeryn.typesettingConstructs.ParagraphDefaultStyling
import druckeryn.typesettingConstructs.CommonIndents.noIndent
import druckeryn.typesettingConstructs.BoxAndGlue.finishingGlue
import druckeryn.typesettingConstructs.BoxAndGlue.finishingPenalty
import druckeryn.typesettingConstructs.CommonIndents.firstLineLeftIndent
import druckeryn.typesettingConstructs.TextAlignment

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
    import druckeryn.util.TypeTestHelpers.given_Typeable_Nothing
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
    import druckeryn.util.TypeTestHelpers.given_Typeable_Nothing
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
    import druckeryn.util.TypeTestHelpers.given_Typeable_Nothing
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
    import druckeryn.util.TypeTestHelpers.given_Typeable_Nothing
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
      17.242859,
      0.0,
      FormattedString("app", formatting)
    )
  }
  it should "render a phrase in small caps with different dimensions while retaining original characters" in {
    val sc = formatting.copy(smallCaps = true)
    wordFragmentToHBox(
      "app" <# sc
    ) shouldBe PrimitiveHBox(13.0, 16.534973, 0.0, FormattedString("app", sc))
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
    intersperseHBoxesWithPenalties[FormattedString](
      list,
      formatting.font
    ) shouldBe list
  }
  it should "insert single penalty into two-element list" in {
    intersperseHBoxesWithPenalties[FormattedString](
      List(
        PrimitiveHBox(1, 1, 1, "1" <# formatting),
        PrimitiveHBox(2, 2, 2, "2" <# formatting)
      ),
      formatting.font
    ) should matchPattern {
      case List(
            PrimitiveHBox(1, 1, 1, _),
            Penalty(_, true, _),
            PrimitiveHBox(2, 2, 2, _)
          ) =>
    }
  }
  it should "not effect empty inputs" in {
    intersperseHBoxesWithPenalties[FormattedString](
      Nil,
      formatting.font
    ) shouldBe Nil
  }
  it should "insert penalities into complex lists correctly" in {
    intersperseHBoxesWithPenalties[FormattedString](
      List(
        PrimitiveHBox(1, 1, 1, "1" <# formatting),
        PrimitiveHBox(2, 2, 2, "2" <# formatting),
        PrimitiveHBox(2, 2, 2, "3" <# formatting),
        PrimitiveHBox(2, 2, 2, "4" <# formatting)
      ),
      formatting.font
    ) should matchPattern {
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
    import druckeryn.util.TypeTestHelpers.given_Typeable_Nothing
    wordToHBox("" <# formatting) shouldBe ContainerHBox(Nil)
  }

class LineBreakingHelpersSpec extends AnyFlatSpec with should.Matchers:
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

  "normalizeHBoxes" should "combine two adjacent glues" in {
    normalizeHboxes(
      List(
        PrimitiveHBox(1, 1, 1, 1),
        Glue(2, 2, 2),
        Glue(3, 3, 3),
        PrimitiveHBox(4, 4, 4, 4)
      )
    ) shouldBe List(
      PrimitiveHBox(1, 1, 1, 1),
      Glue(5, 5, 5),
      PrimitiveHBox(4, 4, 4, 4)
    )
  }
  it should "remove inter-box penalties" in {
    normalizeHboxes(
      List(
        PrimitiveHBox(1, 1, 1, 1),
        Penalty(2, false),
        PrimitiveHBox(3, 3, 3, 3)
      )
    ) shouldBe List(
      PrimitiveHBox(1, 1, 1, 1),
      PrimitiveHBox(3, 3, 3, 3)
    )
  }
  it should "collapse final hyphen-penalties into primitive boxes" in {
    normalizeHboxes(
      List(
        PrimitiveHBox(1, 1, 1, 1),
        Penalty(2, true, Some(PrimitiveHBox(2, 2, 2, 2)))
      )
    ) shouldBe List(PrimitiveHBox(1, 1, 1, 1), PrimitiveHBox(2, 2, 2, 2))
  }
  it should "return empty output for empty input" in {
    normalizeHboxes(Nil) shouldBe Nil
  }
  it should "not affect adjacent primitives" in {
    val list = List[PrimitiveHBox[Int | FormattedString]](
      PrimitiveHBox(1, 1, 1, 2),
      PrimitiveHBox(2, 2, 2, 2),
      PrimitiveHBox(3, 3, 3, 3)
    )
    normalizeHboxes(list) shouldBe list
  }

class LineBreakingSpec extends AnyFlatSpec with should.Matchers:
  val defaultParagraphStyle =
    ParagraphDefaultStyling.copy(indentationScheme = noIndent)
  val formatting = RichStringFormatting()

  val luckysMonologue =
    "Given the existence as uttered forth in the public works of Puncher and Wattmann of a personal God with white beard outside time without extension who from the heights of divine apathia divine athambia divine aphasia loves us dearly with some exceptions for reasons unknown but time will tell and"
  val hboxes = ContainerHBox(
    formattedStringToHBoxes(
      Nil,
      luckysMonologue,
      formatting
    ) :+ finishingGlue :+ finishingPenalty
  )

  "breakIntoLines" should "reject a line without finishing glue" in {
    breakIntoLines(
      ContainerHBox(List(PrimitiveHBox(8, 7, 6, "test1" <# formatting))),
      lineLengths = (_, _) => 1000,
      paragraphStyle = defaultParagraphStyle
    ) shouldBe List(List())
  }
  it should "return a single easily fitting line without finishing penalty" in {
    breakIntoLines(
      ContainerHBox(
        List(
          PrimitiveHBox(8, 7, 6, "test1" <# formatting),
          finishingGlue,
          finishingPenalty
        )
      ),
      lineLengths = (_, _) => 1000,
      paragraphStyle = defaultParagraphStyle
    ) shouldBe List(
      List(PrimitiveHBox(8, 7, 6, "test1" <# formatting), finishingGlue)
    )
  }
  it should "return empty output on empty input" in {
    import druckeryn.util.TypeTestHelpers.given_Typeable_Nothing
    breakIntoLines(
      ContainerHBox(Nil),
      lineLengths = (_, _) => 1000,
      paragraphStyle = defaultParagraphStyle
    ) shouldBe List(Nil)
  }
  it should "break longer input across multiple lines" in {
    val broken = breakIntoLines(
      hboxes,
      lineLengths = (_, _) => 300,
      paragraphStyle = defaultParagraphStyle
    )
    broken.length should be > 1
    broken
      .dropRight(1)
      .foreach(line =>
        line.last should matchPattern { case PrimitiveHBox(_, _, _, _) => }
      )
    broken.last.last shouldBe finishingGlue
  }
  it should "produce different breaks for different line lengths" in {
    val broken1 = breakIntoLines(
      hboxes,
      lineLengths = (_, _) => 200,
      paragraphStyle = defaultParagraphStyle
    )
    val broken2 = breakIntoLines(
      hboxes,
      lineLengths = (_, _) => 100,
      paragraphStyle = defaultParagraphStyle
    )
    broken2.length should be > broken1.length
  }
  it should "apply indents where appropriate" in {
    val indentAmount = 12
    val style =
      defaultParagraphStyle.copy(indentationScheme =
        firstLineLeftIndent(indentAmount)
      )
    val broken = breakIntoLines(
      hboxes,
      lineLengths = (_, _) => 200,
      paragraphStyle = style
    )
    broken.head.head should matchPattern { case Glue(indentAmount, _, _) => }
    broken.drop(1).head.head should matchPattern {
      case PrimitiveHBox(_, _, _, _) =>
    }
  }
  it should "produce lines with an LAR below threshold and above -1" in {
    val threshold = 1.26
    val constantLineLength = 200
    breakIntoLines(
      hboxes,
      threshold = 1.26,
      lineLengths = (_, _) => constantLineLength,
      paragraphStyle = defaultParagraphStyle
    ).foreach(l =>
      val lar = lineAdjustmentRatio(l, constantLineLength)
      lar should be > -1f
      lar should be < threshold.toFloat
    )
  }
  it should "append glue to the start of left-ragged lines" in {
    val style =
      defaultParagraphStyle.copy(justification = TextAlignment.LeftRagged)
    breakIntoLines(
      hboxes,
      lineLengths = (_, _) => 200,
      paragraphStyle = style
    ).foreach(_.head should matchPattern { case Glue(_, _, _) => })
  }
  it should "append glue to the end of right-ragged lines" in {
    val style =
      defaultParagraphStyle.copy(justification = TextAlignment.RightRagged)
    breakIntoLines(
      hboxes,
      lineLengths = (_, _) => 200,
      paragraphStyle = style
    ).foreach(_.last should matchPattern { case Glue(_, _, _) => })
  }
  it should "append glue to the start and end of centre-justified lines" in {
    val style =
      defaultParagraphStyle.copy(justification = TextAlignment.CentreAligned)
    breakIntoLines(
      hboxes,
      lineLengths = (_, _) => 200,
      paragraphStyle = style
    ).foreach(l =>
      l.last should matchPattern { case Glue(_, _, _) => }
      l.head should matchPattern { case Glue(_, _, _) => }
    )
  }
