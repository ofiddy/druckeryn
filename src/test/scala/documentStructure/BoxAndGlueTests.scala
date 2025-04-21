package druckeryn.test.documentStructure

import org.scalatest._
import flatspec._
import matchers._
import druckeryn.BoxAndGlue.Glue

class BoxAndGlueSpec extends AnyFlatSpec with should.Matchers:
  "Glue addition" should "combine all attributes of two glues" in {
    Glue(4, 3, 2) + Glue(5, 2, 1) shouldBe Glue(9, 5, 3)
  }
