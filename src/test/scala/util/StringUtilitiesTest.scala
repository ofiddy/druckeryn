package druckeryn.test.util

import org.scalatest._
import flatspec._
import matchers._
import druckeryn.util.StringUtilities.getSubStrings

class StringUtilitiesTest extends AnyFlatSpec with should.Matchers:
  "string getSubStrings" should "perform no operations on empty input" in {
    "".getSubStrings(Nil) shouldBe List("")
  }
  it should "return original Seq if no indices provided" in {
    "12345".getSubStrings(Nil) shouldBe List(
      "12345"
    )
  }
  it should "bisect Seq and not include start if single index provided" in {
    "12345".getSubStrings(List(2)) shouldBe List(
      "345"
    )
  }
  it should "split a list along the provided indices" in {
    "123456789".getSubStrings(
      List(0, 2, 6, 9)
    ) shouldBe List(
      "12",
      "3456",
      "789"
    )
  }
