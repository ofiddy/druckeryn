package druckeryn.test.util

import org.scalatest._
import flatspec._
import matchers._
import druckeryn.util.SettableOnce

class SettableOnceSpec extends AnyFlatSpec with should.Matchers:
  "settableOnce" should "return empty on a get before a set" in {
    SettableOnce().get shouldBe None
  }
  it should "return some on a get after a set" in {
    val x = SettableOnce[Int]()
    x.set(2)
    x.get shouldBe Some(2)
  }
  it should "getOrElse a default value when not set" in {
    val x = SettableOnce[Int]()
    x.getOrElse(17) shouldBe 17
  }
  it should "getOrElse a set value when set" in {
    val x = SettableOnce[Int]()
    x.set(2)
    x.getOrElse(17) shouldBe 2
  }
  it should "return original value after multiple sets" in {
    val x = SettableOnce[Int]()
    x.set(1)
    x.set(2)
    x.get shouldBe Some(1)
  }
