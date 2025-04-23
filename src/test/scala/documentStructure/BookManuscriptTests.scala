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
