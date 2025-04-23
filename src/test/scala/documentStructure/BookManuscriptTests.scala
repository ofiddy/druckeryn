package druckeryn.test.documentStructure

import org.scalatest._
import flatspec._
import matchers._
import druckeryn.BookManuscript.BookConcrete
import druckeryn.RichText.StringAwaitingFormatting
import druckeryn.RichText.RichStringFormatting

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
