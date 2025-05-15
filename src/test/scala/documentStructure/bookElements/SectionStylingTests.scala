package druckeryn.test.documentStructure.bookElements

import org.scalatest._
import flatspec._
import matchers._
import druckeryn.documentStructure.BookElements.getSectionOccurencesString
import druckeryn.documentStructure.BookElements.SectionTitle
import izumi.reflect.Tag

class SectionStylingSpec extends AnyFlatSpec with should.Matchers:
  "getSectionOccurencesString" should "produce 1 when only this element is present" in {
    getSectionOccurencesString(
      Nil,
      SectionTitle[Any](1)(Nil)
    ) shouldBe List(1)
  }
  it should "produce non-1 when previous titles at the same level are present" in {
    import druckeryn.util.TypeTestHelpers.given_Typeable_Nothing
    getSectionOccurencesString(
      List(SectionTitle(1)(Nil), SectionTitle(1)(Nil), SectionTitle(1)(Nil)),
      SectionTitle(1)(Nil)
    ) shouldBe List(4)
  }
  it should "prepend count of higher levels" in {
    import druckeryn.util.TypeTestHelpers.given_Typeable_Nothing
    getSectionOccurencesString(
      List(SectionTitle(0)(Nil), SectionTitle(0)(Nil), SectionTitle(1)(Nil)),
      SectionTitle(1)(Nil)
    ) shouldBe List(2, 2)
  }
  it should "ignore count of lower levels" in {
    import druckeryn.util.TypeTestHelpers.given_Typeable_Nothing
    getSectionOccurencesString(
      List(SectionTitle(2)(Nil), SectionTitle(2)(Nil), SectionTitle(1)(Nil)),
      SectionTitle(1)(Nil)
    ) shouldBe List(2)
  }
  it should "count multiple higher levels" in {
    import druckeryn.util.TypeTestHelpers.given_Typeable_Nothing
    getSectionOccurencesString(
      List(
        SectionTitle(-1)(Nil),
        SectionTitle(0)(Nil),
        SectionTitle(-1)(Nil),
        SectionTitle(0)(Nil),
        SectionTitle(1)(Nil)
      ),
      SectionTitle(1)(Nil)
    ) shouldBe List(2, 1, 2)
  }
  it should "interpolate missing levels" in {
    import druckeryn.util.TypeTestHelpers.given_Typeable_Nothing
    getSectionOccurencesString(
      List(
        SectionTitle(-1)(Nil)
      ),
      SectionTitle(1)(Nil)
    ) shouldBe List(1, 0, 1)
  }
