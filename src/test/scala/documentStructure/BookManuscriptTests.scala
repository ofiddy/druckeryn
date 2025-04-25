package druckeryn.test.documentStructure

import org.scalatest._
import flatspec._
import matchers._
import druckeryn.BookManuscript.BookConcrete
import druckeryn.RichText.StringAwaitingFormatting
import druckeryn.RichText.RichStringFormatting
import druckeryn.Fonts.FontWeightCommands
import druckeryn.BookElements.Emphasis
import druckeryn.BookElements.WithFormatting
import druckeryn.BookElements.SectionTitle
import druckeryn.RichText.given_Conversion_String_StringAwaitingFormatting
import druckeryn.BookManuscript.CombinedElements
import druckeryn.BookManuscript.BookToCodexWriteHead
import druckeryn.DocumentStructure.manuscriptToCodex
import druckeryn.Codex.ManuscriptToCodexWriteHead
import druckeryn.Codex.CodexStyle
import druckeryn.BookManuscript.elementToHBox
import druckeryn.BookElements.ParagraphStyleSetter
import scala.collection.immutable.Queue
import druckeryn.BoxAndGlue.VBoxElem
import druckeryn.DocumentStructure.BreakElement
import druckeryn.BoxAndGlue.PrimitiveHBox
import druckeryn.BoxAndGlue.Glue
import druckeryn.paragraphStyling.ParagraphDefaultStyling
import druckeryn.RichText.FormattedString
import druckeryn.BookElements.SectionStyling
import druckeryn.BookElements.ChapterDefaultStyle
import druckeryn.BookElements.SubSectionDefaultStyle
import druckeryn.citation.Book
import druckeryn.BookElements.CitationElement
import druckeryn.BookElements.Bibliography
import druckeryn.BoxAndGlue.Paragraph

class BookManuscriptSpec extends AnyFlatSpec with should.Matchers:
  "BookManuscript string formatting set" should "convert a pure String to a StringAwaitingFormatting" in {
    val book = BookConcrete[Nothing]()
    import book._
    val text = book write {
      set"Small String"
      set"""Big String"""
    }
    val rsf = RichStringFormatting()
    text.contents.toList should matchPattern {
      case List(
            StringAwaitingFormatting("Small String", f1),
            StringAwaitingFormatting("Big String", f2)
          ) if f1(rsf) == rsf && f2(rsf) == rsf =>
    }
  }
  it should "embed inlinable elements" in {
    val book = BookConcrete[Nothing]()
    import book._
    val text = book write {
      set"${em("Word")}"
      set"""${Font(_ printed FontWeightCommands.Bold)("Word2")}"""
    }
    val rsf = RichStringFormatting()
    text.contents.toList should matchPattern {
      case List(
            StringAwaitingFormatting(_, _),
            Emphasis(List(StringAwaitingFormatting("Word", f1))),
            StringAwaitingFormatting(_, _),
            StringAwaitingFormatting(_, _),
            WithFormatting(f2),
            StringAwaitingFormatting(_, _)
          )
          if f1(rsf) == rsf && f2(
            rsf
          ) == rsf -> (_ printed FontWeightCommands.Bold) =>
    }
  }

  "Chapter" should "allow plain text" in {
    val book = BookConcrete[Nothing]()
    import book._
    val testText = "test"
    val text = book write {
      Chapter(testText)
    }

    text.contents.toList should matchPattern {
      case List(
            s: SectionTitle[?]
          )
          if s.titleBody.head
            .asInstanceOf[StringAwaitingFormatting]
            .text == testText && s.level == 1 =>
    }
  }
  it should "allow inlinable elements" in {
    val book = BookConcrete[Nothing]()
    import book._
    val testText = "test"
    val text = book write {
      Chapter(em(testText))
    }

    text.contents.toList should matchPattern {
      case List(
            s: SectionTitle[?]
          ) if s.titleBody.head.isInstanceOf[Emphasis[?]] =>
    }
  }
  "Section" should "allow plain text" in {
    val book = BookConcrete[Nothing]()
    import book._
    val testText = "test"
    val text = book write {
      Section(testText)
    }

    text.contents.toList should matchPattern {
      case List(
            s: SectionTitle[?]
          )
          if s.titleBody.head
            .asInstanceOf[StringAwaitingFormatting]
            .text == testText && s.level == 2 =>
    }
  }
  it should "allow inlinable elements" in {
    val book = BookConcrete[Nothing]()
    import book._
    val testText = "test"
    val text = book write {
      Section(em(testText))
    }

    text.contents.toList should matchPattern {
      case List(
            s: SectionTitle[?]
          ) if s.titleBody.head.isInstanceOf[Emphasis[?]] && s.level == 2 =>
    }
  }
  "SubSection" should "allow plain text" in {
    val book = BookConcrete[Nothing]()
    import book._
    val testText = "test"
    val text = book write {
      SubSection(testText)
    }

    text.contents.toList should matchPattern {
      case List(
            s: SectionTitle[?]
          )
          if s.titleBody.head
            .asInstanceOf[StringAwaitingFormatting]
            .text == testText && s.level == 3 =>
    }
  }
  it should "allow inlinable elements" in {
    val book = BookConcrete[Nothing]()
    import book._
    val testText = "test"
    val text = book write {
      SubSection(em(testText))
    }

    text.contents.toList should matchPattern {
      case List(
            s: SectionTitle[?]
          ) if s.titleBody.head.isInstanceOf[Emphasis[?]] && s.level == 3 =>
    }
  }
  "SubSubSection" should "allow plain text" in {
    val book = BookConcrete[Nothing]()
    import book._
    val testText = "test"
    val text = book write {
      SubSubSection(testText)
    }

    text.contents.toList should matchPattern {
      case List(
            s: SectionTitle[?]
          )
          if s.titleBody.head
            .asInstanceOf[StringAwaitingFormatting]
            .text == testText && s.level == 4 =>
    }
  }
  it should "allow inlinable elements" in {
    val book = BookConcrete[Nothing]()
    import book._
    val testText = "test"
    val text = book write {
      SubSubSection(em(testText))
    }

    text.contents.toList should matchPattern {
      case List(
            s: SectionTitle[?]
          ) if s.titleBody.head.isInstanceOf[Emphasis[?]] && s.level == 4 =>
    }
  }

class ElementToHBoxBookSpec extends AnyFlatSpec with should.Matchers:
  "elementToHBox" should "change writehead style when encountering a style setter" in {
    val wh = BookToCodexWriteHead[CombinedElements](
      ManuscriptToCodexWriteHead(CodexStyle(), List()),
      _ -> (_ printed FontWeightCommands.Italic)
    )
    val target = 30
    val styleSetter = ParagraphStyleSetter(_ fontChange (_ withSize target))

    elementToHBox[CombinedElements, BookToCodexWriteHead[CombinedElements]](
      using wh
    )(
      styleSetter,
      Queue[VBoxElem[CombinedElements]](),
      Nil
    ) should matchPattern {
      case (_, _, wh2: BookToCodexWriteHead[?])
          if wh2.getCodexWriteHead.paragraphStyling.formatting.font.pointSize == target =>
    }
  }
  it should "use interparagraph skip instead of break element size" in {
    val target = 48

    val wh = BookToCodexWriteHead[CombinedElements](
      ManuscriptToCodexWriteHead(
        CodexStyle().copy(paragraphStyling =
          ParagraphDefaultStyling.copy(interParagraphSkip = target)
        ),
        List()
      ),
      _ -> (_ printed FontWeightCommands.Italic)
    )

    elementToHBox[CombinedElements, BookToCodexWriteHead[CombinedElements]](
      using wh
    )(
      BreakElement(0),
      Queue[VBoxElem[CombinedElements]](),
      List(PrimitiveHBox(1, 1, 1, "Hey"))
    )._1.last should matchPattern { case Glue(t, _, _) if t == target => }
  }
  it should "use the provided emphasis function" in {
    val target = 48

    val wh = BookToCodexWriteHead[CombinedElements](
      ManuscriptToCodexWriteHead(
        CodexStyle(),
        List()
      ),
      _ -> (_ withSize target)
    )

    val t1 =
      elementToHBox[CombinedElements, BookToCodexWriteHead[CombinedElements]](
        using wh
      )(
        Emphasis[CombinedElements](List("test"))(
          summon[izumi.reflect.Tag[CombinedElements]]
        ),
        Queue[VBoxElem[CombinedElements]](),
        Nil
      )
    val t2 =
      elementToHBox[CombinedElements, BookToCodexWriteHead[CombinedElements]](
        using wh
      )(
        StringAwaitingFormatting("test", _ -> (_ withSize target)),
        Queue[VBoxElem[CombinedElements]](),
        Nil
      )
    t1 shouldBe t2
  }

  it should "produce a non-empty current paragraph when adding a section with inlined=true" in {
    val ss = SubSectionDefaultStyle.copy(inlined = true)
    val wh = BookToCodexWriteHead[CombinedElements](
      ManuscriptToCodexWriteHead(
        CodexStyle()
          .copy(sectionStyleMap = CodexStyle().sectionStyleMap + ((1, ss))),
        List()
      ),
      _ -> (_ printed FontWeightCommands.Italic)
    )

    elementToHBox[CombinedElements, BookToCodexWriteHead[CombinedElements]](
      using wh
    )(
      SectionTitle(1)(List("Test")),
      Queue[VBoxElem[CombinedElements]](),
      Nil
    ) should matchPattern {
      case (Queue(Glue(_, _, _)), current: List[?], _) if !current.isEmpty =>
    }
  }
  it should "produce an empty current paragraph when inlined" in {
    val ss = SubSectionDefaultStyle.copy(inlined = false)
    val wh = BookToCodexWriteHead[CombinedElements](
      ManuscriptToCodexWriteHead(
        CodexStyle()
          .copy(sectionStyleMap = CodexStyle().sectionStyleMap + ((1, ss))),
        List()
      ),
      _ -> (_ printed FontWeightCommands.Italic)
    )

    elementToHBox[CombinedElements, BookToCodexWriteHead[CombinedElements]](
      using wh
    )(
      SectionTitle(1)(List("Test")),
      Queue[VBoxElem[CombinedElements]](),
      Nil
    ) should matchPattern { case (q: Queue[?], Nil, _) =>
    }
  }

  it should "collect unique citations in the bibliography" in {
    val cite1 = CitationElement(Book("title1", "author1", "pub1", 1907))
    val cite2 = CitationElement(Book("title2", "author2", "pub2", 1907))
    val cite3 = CitationElement(Book("title3", "author3", "pub3", 1907))

    val wh = BookToCodexWriteHead[CombinedElements](
      ManuscriptToCodexWriteHead(
        CodexStyle(),
        List(
          cite1,
          cite2,
          cite1,
          cite3,
          cite1,
          cite2,
          cite3,
          cite1,
          cite1,
          cite3
        )
      ),
      _ -> (_ printed FontWeightCommands.Italic)
    )

    elementToHBox[CombinedElements, BookToCodexWriteHead[CombinedElements]](
      using wh
    )(
      Bibliography(),
      Queue[VBoxElem[CombinedElements]](),
      Nil
    )._1 should matchPattern {
      case Queue(
            _: Glue[?],
            _: Paragraph[?],
            _: Glue[?],
            _: Paragraph[?],
            _: Glue[?],
            _: Paragraph[?],
            _: Glue[?]
          ) =>
    }

  }
