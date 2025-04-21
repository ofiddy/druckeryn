package druckeryn.test.util

import org.scalatest._
import flatspec._
import matchers._
import _root_.druckeryn.IndexedSeqUtilities.getSubSlices

class IndexedSeqUtilitiesSpec extends AnyFlatSpec with should.Matchers:
  "getSubSlices" should "perform no operations on empty input" in {
    IndexedSeq().getSubSlices(Nil) shouldBe List(Nil)
  }
  it should "return original Seq if no indices provided" in {
    IndexedSeq(1, 2, 3, 4, 5).getSubSlices(Nil) shouldBe List(
      List(1, 2, 3, 4, 5)
    )
  }
  it should "bisect Seq and not include start if single index provided" in {
    IndexedSeq(1, 2, 3, 4, 5).getSubSlices(List(2)) shouldBe List(
      List(3, 4, 5)
    )
  }
  it should "split a list along the provided indices" in {
    IndexedSeq(1, 2, 3, 4, 5, 6, 7, 8, 9).getSubSlices(
      List(0, 2, 6, 9)
    ) shouldBe List(
      List(1, 2),
      List(3, 4, 5, 6),
      List(7, 8, 9)
    )
  }
  it should "exclude the elements just prior to indices if exclude is enabled" in {
    IndexedSeq(1, 2, 3, 4, 5, 6, 7, 8, 9).getSubSlices(
      List(0, 2, 6, 9),
      true
    ) shouldBe List(
      List(1),
      List(3, 4, 5),
      List(7, 8)
    )
  }
