package druckeryn.test.util

import collection.mutable.Stack
import org.scalatest._
import flatspec._
import matchers._
import druckeryn.util.ListUtilities.splitByDelimiter
import scala.compiletime.ops.boolean
import druckeryn.util.ListUtilities.insertBetweenElements
import druckeryn.util.ListUtilities.mixFlatten

class ListUtilitiesSpec extends AnyFlatSpec with should.Matchers:
  "splitByDelimiter" should "return empty on empty input" in {
    splitByDelimiter(List[Boolean](), Nil, identity) shouldBe (Nil)
  }
  it should "return unaltered if nothing matches predicate" in {
    val list = List(false, false, false)
    splitByDelimiter(list, Nil, identity) shouldBe List(list)
  }
  it should "return two sublists when a single predicate is present" in {
    val list = List(false, true, false)
    splitByDelimiter(list, Nil, identity) shouldBe (List(
      List(false),
      List(true, false)
    ))
  }
  it should "not preserve the predicate when the only matching predicate is at the end" in {
    val list = List(false, false, true)
    splitByDelimiter(list, Nil, identity) shouldBe (List(
      List(false, false)
    ))
  }
  it should "preserve the list when the only predicate is at the front" in {
    val list = List(true, false, false)
    splitByDelimiter(list, Nil, identity) shouldBe (List(
      List(true, false, false)
    ))
  }

  "insertBetweenElements" should "return empty list on empty input" in {
    insertBetweenElements[Boolean](Nil, true) shouldBe Nil
  }
  it should "preserve unary list" in {
    insertBetweenElements(List(true), false) shouldBe List(true)
  }
  it should "add element between every existing element" in {
    insertBetweenElements(List(true, true, true, true), false) shouldBe List(
      true, false, true, false, true, false, true)
    insertBetweenElements(List(true, true, true), false) shouldBe List(true,
      false, true, false, true)
  }

  "mixFlatten" should "handle appropriately empty lists" in {
    import druckeryn.util.TypeTestHelpers.given_Typeable_Nothing
    mixFlatten(Nil) shouldBe Nil
  }
  it should "expand single non-Seq element" in {
    mixFlatten(Seq(true)) shouldBe List(true)
  }
  it should "preserve Seq element" in {
    mixFlatten[Boolean](Seq(List(true, false))) shouldBe List(true, false)
  }
  it should "combine non-Seq and Seq elements" in {
    mixFlatten(Seq('a', "BCD".toList, 'e')) shouldBe "aBCDe".toList
  }
