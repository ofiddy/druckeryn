package druckeryn.test.documentStructure

import org.scalatest._
import flatspec._
import matchers._
import druckeryn.documentStructure.DocumentStructure.Manuscript
import druckeryn.documentStructure.DocumentStructure.recombineSpaceSeperated
import druckeryn.documentStructure.RichText.FormattedString
import druckeryn.documentStructure.RichText.RichStringFormatting
import druckeryn.typesettingConstructs.BoxAndGlue.PrimitiveHBox
import druckeryn.typesettingConstructs.BoxAndGlue.Glue
import druckeryn.typesettingConstructs.BoxAndGlue.HBoxElem
import druckeryn.typesettingConstructs.Page.PageTemplate
import druckeryn.typesettingConstructs.Page.ContentTemplate
import druckeryn.typesettingConstructs.BoxAndGlue.breakIntoLines
import druckeryn.typesettingConstructs.BoxAndGlue.ContainerHBox
import druckeryn.typesettingConstructs.BoxAndGlue.finishingGlue
import druckeryn.typesettingConstructs.Codex.CodexPage
import druckeryn.documentStructure.DocumentStructure.manuscriptToCodex
import druckeryn.documentStructure.DocumentStructure.ElementToHBoxSetter
import druckeryn.documentStructure.DocumentStructure.BreakElement
import druckeryn.typesettingConstructs.InspectionElements.StringInspector
import druckeryn.typesettingConstructs.InspectionElements.Track
import druckeryn.documentStructure.RichText.formattedStringToHBoxes
import druckeryn.typesettingConstructs.BoxAndGlue.finishingPenalty
import druckeryn.typesettingConstructs.BoxAndGlue.Paragraph
import druckeryn.typesettingConstructs.ParagraphStyling
import druckeryn.documentStructure.DocumentStructure.ManuscriptContentsWriteHead
import druckeryn.typesettingConstructs.Codex.CodexStyleWriteHead
import druckeryn.typesettingConstructs.Codex.CodexStyle
import druckeryn.typesettingConstructs.Codex.Codex
import druckeryn.typesettingConstructs.InspectionElements.PageNumberOf
import druckeryn.documentStructure.DocumentStructure.ElementSetterWriteHead
import druckeryn.documentStructure.RichText.<#
import druckeryn.typesettingConstructs.DslAdditions.addingParagraph
import druckeryn.typesettingConstructs.BoxAndGlue.VBoxElem
import scala.collection.immutable.Queue
import druckeryn.typesettingConstructs.ManuscriptPress
import druckeryn.typesettingConstructs.DefaultManuscriptPress
import druckeryn.typesettingConstructs.defaultFillPagesFromLines
import druckeryn.documentStructure.DocumentStructure.PressWriteHead
import druckeryn.typesettingConstructs.BoxAndGlue.VerticalSpaceStyle

class ManuscriptSpec extends AnyFlatSpec with should.Matchers:
  class StringManuscript extends Manuscript[String, StringManuscript]
  given (String => Unit) = (s: String) => ()

  "Manuscript Write and unary_-" should "add specified elements" in {
    val manu = StringManuscript()
    import manu._
    import manu.unary_-
    manu write {
      -"1"; -"2"; -"3"
    }
    manu.contents.toList shouldBe List("1", "2", "3")
  }
  "Manuscript >" should "define a macro" in {
    val manu = StringManuscript()
    import manu._
    import manu.unary_-
    val > : MacroFactory = manu.>
    val intWrite: Macro = > {
      -"1"; -"2"; -"3"
    }
    manu write { intWrite }
    manu.contents.toList shouldBe List("1", "2", "3")
  }
  it should "produce macros that execute in the correct order" in {
    val manu = StringManuscript()
    import manu._
    import manu.unary_-
    val > : MacroFactory = manu.>
    val definedFirst: Macro = > {
      -"1"; -"2"; -"3"
    }
    val definedSecond: Macro = > {
      -"6"; -"7"; -"8"
    }
    manu write { definedSecond; definedFirst }
    manu.contents.toList shouldBe List("6", "7", "8", "1", "2", "3")
  }

  "manuscript recombineSpaceSeperated" should "combine two formattedstrings with same formatting" in {
    val fmt = RichStringFormatting()
    val list = List(
      PrimitiveHBox(2, 2, 2, FormattedString("1", fmt)),
      PrimitiveHBox(1, 1, 1, FormattedString("2", fmt))
    )
    recombineSpaceSeperated(list) should matchPattern {
      case List(PrimitiveHBox(_, _, _, FormattedString("12", f))) if f == fmt =>
    }
  }
  it should "not combine two formattedStrings with different formatting" in {
    val fmt1 = RichStringFormatting()
    val fmt2 = RichStringFormatting() -> (_ withSize 512)
    val list = List(
      PrimitiveHBox(2, 2, 2, FormattedString("1", fmt2)),
      PrimitiveHBox(1, 1, 1, FormattedString("2", fmt1))
    )
    recombineSpaceSeperated(list) shouldBe list
  }
  it should "combine multiple formattedStrings in a chain" in {
    val fmt = RichStringFormatting()
    val list = List(
      PrimitiveHBox(2, 2, 2, FormattedString("1", fmt)),
      PrimitiveHBox(1, 1, 1, FormattedString("2", fmt)),
      PrimitiveHBox(1, 1, 1, FormattedString("3", fmt)),
      PrimitiveHBox(1, 1, 1, FormattedString("4", fmt))
    )
    recombineSpaceSeperated(list) should matchPattern {
      case List(PrimitiveHBox(_, _, _, FormattedString("1234", f)))
          if f == fmt =>
    }
  }

  it should "not combine formattedStrings separated by Glue" in {
    val fmt = RichStringFormatting()
    val list = List[HBoxElem[FormattedString]](
      PrimitiveHBox(2, 2, 2, FormattedString("1", fmt)),
      Glue(1, 1, 1),
      PrimitiveHBox(1, 1, 1, FormattedString("2", fmt))
    )
    recombineSpaceSeperated(list) shouldBe list
  }

  val singleLine = ContainerHBox[TestManContents](
    List(
      PrimitiveHBox(10, 3, 0, FormattedString("heyhey", RichStringFormatting()))
    ) :+ finishingGlue
  )

  "fillPagesFromLines" should "return nothing from empty input" in {
    val pageTemplate =
      PageTemplate[TestManContents](List(ContentTemplate((0, 0), (50, 50))))
    defaultFillPagesFromLines(
      TestWriteHead(template = pageTemplate),
      Nil,
      Nil
    ) shouldBe Nil
  }
  it should "generate a page if no initial page is supplied" in {
    val pageTemplate =
      PageTemplate[TestManContents](List(ContentTemplate((0, 0), (50, 50))))

    defaultFillPagesFromLines(
      TestWriteHead(template = pageTemplate),
      List(singleLine),
      Nil
    ) should matchPattern { case List(c: CodexPage[?]) => }

  }
  it should "add a line to a page if there is room" in {
    val pageTemplate =
      PageTemplate[TestManContents](List(ContentTemplate((0, 0), (50, 50))))
    val page = CodexPage[TestManContents](pageTemplate)

    defaultFillPagesFromLines(
      TestWriteHead(template = pageTemplate),
      List(singleLine),
      List(page)
    ) should matchPattern {
      case List(c: CodexPage[?]) if !c.currentContent.head.contents.isEmpty =>
    }
  }
  it should "add text to a new section if there remains a section to add to" in {
    val pageTemplate =
      PageTemplate[TestManContents](
        List(
          ContentTemplate((0, 0), (50, 10)),
          ContentTemplate((100, 0), (50, 100))
        )
      )
    val page = CodexPage[TestManContents](pageTemplate)

    defaultFillPagesFromLines(
      TestWriteHead(template = pageTemplate),
      List(singleLine, singleLine),
      List(page)
    ) should matchPattern {
      case List(c: CodexPage[?])
          if c.currentContent.length == 2 && c.currentContent.head.contents.length == 1 =>
    }
  }
  it should "add text to a new page if there are no free sections left" in {
    val pageTemplate =
      PageTemplate[TestManContents](
        List(
          ContentTemplate((0, 0), (50, 20))
        )
      )
    val page = CodexPage(pageTemplate)

    defaultFillPagesFromLines(
      TestWriteHead(template = pageTemplate),
      List(singleLine, singleLine, singleLine),
      List(page)
    ) should matchPattern { case List(_: CodexPage[?], _: CodexPage[?]) =>
    }
  }
  it should "add space to the current section if there is room" in {
    val pageTemplate =
      PageTemplate[TestManContents](
        List(
          ContentTemplate((0, 0), (50, 20))
        )
      )
    val page = CodexPage(pageTemplate)

    defaultFillPagesFromLines(
      TestWriteHead(template = pageTemplate),
      List(Glue(5, 0, 0)),
      List(page)
    ) should matchPattern {
      case List(c: CodexPage[?])
          if c.currentContent.head.contents.head
            .asInstanceOf[Glue] == Glue(5, 0, 0) =>
    }
  }
  it should "skip to the top of the next section if there is no room" in {
    val pageTemplate =
      PageTemplate[TestManContents](
        List(
          ContentTemplate((0, 0), (50, 10)),
          ContentTemplate((100, 100), (50, 100))
        )
      )
    val page = CodexPage(pageTemplate)

    defaultFillPagesFromLines(
      TestWriteHead(template = pageTemplate),
      List(Glue(0, 0, 100000)),
      List(page)
    ) should matchPattern {
      case List(c: CodexPage[?])
          if c.currentContent.length == 2 && c.currentContent.head.startY == 100 =>
    }
  }
  it should "insert glue with stretchability to its full length if there is space" in {
    val pageTemplate =
      PageTemplate[TestManContents](
        List(
          ContentTemplate((0, 0), (50, 20))
        )
      )
    val page = CodexPage(pageTemplate)

    defaultFillPagesFromLines(
      TestWriteHead(template = pageTemplate),
      List(Glue(5, 0, 5)),
      List(page)
    ) should matchPattern {
      case List(c: CodexPage[?])
          if c.currentContent.length == 1 && c.currentContent.head.contents.head
            .asInstanceOf[Glue] == Glue(10, 0, 0) =>
    }
  }
  it should "break to the next segment if there is no space for the stretchability in" in {
    val pageTemplate =
      PageTemplate[TestManContents](
        List(
          ContentTemplate((0, 0), (50, 10)),
          ContentTemplate((100, 70), (50, 100))
        )
      )
    val page = CodexPage(pageTemplate)

    defaultFillPagesFromLines(
      TestWriteHead(template = pageTemplate),
      List(Glue(0, 0, 10000000)),
      List(page)
    ) should matchPattern {
      case List(c: CodexPage[?])
          if c.currentContent.length == 2 && c.currentContent.head.contents.length == 0 =>
    }
  }
  it should "insert shrinkable glue as-is if there is no prior space" in {
    val pageTemplate =
      PageTemplate[TestManContents](
        List(
          ContentTemplate((0, 0), (50, 20))
        )
      )
    val page = CodexPage(pageTemplate)

    defaultFillPagesFromLines(
      TestWriteHead(template = pageTemplate),
      List(Glue(5, 10, 0)),
      List(page)
    ) should matchPattern {
      case List(c: CodexPage[?])
          if c.currentContent.head.contents.head
            .asInstanceOf[Glue] == Glue(5, 0, 0) =>
    }
  }
  it should "have no effect if the prior space encompasses the shrinkable area" in {
    val pageTemplate =
      PageTemplate[TestManContents](
        List(
          ContentTemplate((0, 0), (50, 20))
        )
      )
    val page =
      CodexPage(pageTemplate).addVerticalSpace(7).left.get

    defaultFillPagesFromLines(
      TestWriteHead(template = pageTemplate),
      List(Glue(5, 5, 0)),
      List(page)
    ) should matchPattern {
      case List(c: CodexPage[?])
          if c.currentContent.head.contents.head
            .asInstanceOf[Glue] == Glue(7, 0, 0) =>
    }
  }
  it should "insert some glue if the prior space encompasses some of the shrinkable area" in {
    val pageTemplate =
      PageTemplate[TestManContents](
        List(
          ContentTemplate((0, 0), (50, 20))
        )
      )
    val page = CodexPage(pageTemplate).addVerticalSpace(7).left.get

    defaultFillPagesFromLines(
      TestWriteHead(template = pageTemplate),
      List(Glue(5, 2, 0)),
      List(page)
    ) should matchPattern {
      case List(c: CodexPage[?])
          if c.currentContent.head.contentHeightUsed == 10 =>
    }
  }
  it should "begin the next section with an offset if the remaining space is smaller than the shrinkable area" in {
    val pageTemplate =
      PageTemplate[TestManContents](
        List(
          ContentTemplate((0, 0), (50, 10)),
          ContentTemplate((100, 0), (50, 100))
        )
      )
    val page = CodexPage(pageTemplate)

    defaultFillPagesFromLines(
      TestWriteHead(template = pageTemplate),
      List(Glue(12, 12, 0)),
      List(page)
    ) should matchPattern {
      case List(c: CodexPage[?])
          if c.currentContent.length == 2 && c.currentContent.head.contents.length == 1 && c.currentContent.head.contentHeightUsed == 12 =>
    }
  }

  // TODO Many more tests
  "manuscriptToCodex" should "use an external setter to produce contents" in {
    val head = TestWriteHead(man = TestComplexManuscript())
    manuscriptToCodex[TestManContents, TestWriteHead](externalSetter)(
      head
    ) should matchPattern { case c: Codex[?] => }
  }

type TestManContents = FormattedString | BreakElement | Track
class TestComplexManuscript
    extends Manuscript[TestManContents, TestComplexManuscript]
case class TestWriteHead(
    template: PageTemplate[TestManContents] = PageTemplate(
      List(ContentTemplate((0, 0), (600, 600)))
    ),
    man: TestComplexManuscript = TestComplexManuscript(),
    setContents: Queue[VBoxElem[TestManContents]] = Queue(),
    unfinishedParagraph: List[HBoxElem[TestManContents]] = Nil
) extends ManuscriptContentsWriteHead[TestManContents]
    with CodexStyleWriteHead[TestManContents, TestWriteHead]
    with ElementSetterWriteHead[TestManContents, TestWriteHead]
    with PressWriteHead[TestManContents, TestWriteHead]:

  override def previousCodexSetting: Option[Codex[TestManContents]] = None

  override def recordCodexSetting(c: Codex[TestManContents]): TestWriteHead =
    this

  override def getCodexWriteHead: CodexStyle[TestManContents] =
    CodexStyle().copy(pageTemplate = template)

  override def updateCodexWriteHead(
      cs: CodexStyle[TestManContents]
  ): TestWriteHead = this

  override def getManuscriptContents: List[TestManContents] =
    man.contents.toList
  override def withNewContents(
      q: Queue[VBoxElem[TestManContents]],
      p: List[HBoxElem[TestManContents]]
  ): TestWriteHead = copy(setContents = q, unfinishedParagraph = p)

  override def withManuscriptPress(
      m: ManuscriptPress[TestManContents, TestWriteHead]
  ): TestWriteHead = this
  override def manuscriptPress
      : ManuscriptPress[TestManContents, TestWriteHead] =
    DefaultManuscriptPress[TestManContents, TestWriteHead]

def externalSetter: ElementToHBoxSetter[
  TestManContents,
  TestManContents,
  TestWriteHead
] = (m, elem) =>
  elem match
    case Track() =>
      m :+ PrimitiveHBox(0, 0, 0, elem)

    case FormattedString(text, formatting) =>
      m :++ (text <# formatting).setAmong[TestManContents]
    case BreakElement(size) =>
      given ParagraphStyling = m.getCodexWriteHead.paragraphStyling
      m updatingSetting (_ addingParagraph (m.unfinishedParagraph :+ PrimitiveHBox(
        0,
        0,
        0,
        BreakElement(size)
      )) withSpaceAfter VerticalSpaceStyle(0)) startingNewParagraphWith Nil
