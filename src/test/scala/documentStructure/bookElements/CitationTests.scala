package druckeryn.test.documentStructure.bookElements

import org.scalatest._
import flatspec._
import matchers._
import druckeryn.citation.Book
import druckeryn.documentStructure.RichText.RichStringFormatting
import druckeryn.citation.citationNumber
import druckeryn.documentStructure.RichText.FormattedString

class CitationSpec extends AnyFlatSpec with should.Matchers:
  val cite = Book("Fake book", "fake author", "fake publisher", 1907)
  val notCite = Book("Fake book2", "fake author2", "fake publisher2", 1907)
  val rsf = RichStringFormatting()

  "citationNumber" should "produce 1 if it is the only citation" in {
    citationNumber(
      cite,
      List(cite),
      rsf
    ) should matchPattern { case List(_, FormattedString("1", _), _) => }
  }
  it should "produce 1 even if there are multiple appearances" in {
    citationNumber(
      cite,
      List(cite, cite, cite),
      rsf
    ) should matchPattern { case List(_, FormattedString("1", _), _) => }
  }
  it should "identify the first index when there are multiple citations" in {
    citationNumber(
      cite,
      List(notCite, cite, notCite),
      rsf
    ) should matchPattern { case List(_, FormattedString("2", _), _) => }
  }
  it should "append an annotation where specified" in {
    citationNumber(
      cite,
      List(notCite, cite, notCite),
      rsf,
      Some("annote")
    ) should matchPattern {
      case List(_, FormattedString("2", _), FormattedString("annote", _), _) =>
    }
  }
