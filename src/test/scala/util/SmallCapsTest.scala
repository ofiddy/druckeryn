package druckeryn.test.util

import org.scalatest._
import flatspec._
import matchers._
import druckeryn.util.SmallCaps.toSmallCaps

class SmallCapsSpec extends AnyFlatSpec with should.Matchers:
  "SmallCaps" should "not affect empty string" in {
    toSmallCaps("") shouldBe ""
  }
  it should "affect lowercase characters" in {
    toSmallCaps("abc") shouldBe "ᴀʙᴄ"
  }
  it should "not affect symbols and capital letters" in {
    toSmallCaps("#!£$%^&*()abcdefGHIJ") shouldBe "#!£$%^&*()ᴀʙᴄᴅᴇꜰGHIJ"
  }
