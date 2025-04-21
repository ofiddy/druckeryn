package druckeryn.test.documentStructure

import org.scalatest._
import flatspec._
import matchers._
import druckeryn.BoxAndGlue.Glue
import druckeryn.BoxAndGlue.ContainerHBox
import druckeryn.BoxAndGlue.PrimitiveHBox

class GlueAdditionSpec extends AnyFlatSpec with should.Matchers:
  "Glue addition" should "combine all attributes of two glues" in {
    Glue(4, 3, 2) + Glue(5, 2, 1) shouldBe Glue(9, 5, 3)
  }
  it should "treat empty Glue as a nop operation" in {
    Glue(1, 2, 3) + Glue(0, 0, 0) shouldBe Glue(1, 2, 3)
    Glue(0, 0, 0) + Glue(1, 2, 3) shouldBe Glue(1, 2, 3)
    Glue(0, 0, 0) + Glue(0, 0, 0) shouldBe Glue(0, 0, 0)
  }

class HBoxElemsAndContainersSpec extends AnyFlatSpec with should.Matchers:
  "ContainerHBox Height" should "be 0 when contents are empty" in {
    ContainerHBox(List()).height shouldBe 0
  }
  it should "be the single content's height when there is 1 content" in {
    ContainerHBox(List(PrimitiveHBox(5, 1, 2, "Test"))).height shouldBe 5
  }
  it should "be the maximum height of its contents" in {
    ContainerHBox(
      List(PrimitiveHBox(3, 0, 0, "test"), PrimitiveHBox(5, 0, 0, "test2"))
    ).height shouldBe 5
  }
  it should "explore subcontainers for maximum heights" in {
    ContainerHBox(
      List(
        ContainerHBox(
          List(PrimitiveHBox(4, 0, 0, "test1"), PrimitiveHBox(7, 0, 0, "test2"))
        ),
        PrimitiveHBox(2, 0, 0, "test0"),
        ContainerHBox(List(PrimitiveHBox(3, 0, 0, "test3")))
      )
    ).height shouldBe 7
  }

  "ContainerHBox depth" should "be 0 when contents are empty" in {
    ContainerHBox(List()).depth shouldBe 0
  }
  it should "be the single content's depth when there is 1 content" in {
    ContainerHBox(List(PrimitiveHBox(5, 1, 2, "Test"))).depth shouldBe 2
  }
  it should "be the maximum depth of its contents" in {
    ContainerHBox(
      List(PrimitiveHBox(0, 0, 5, "test"), PrimitiveHBox(0, 0, 2, "test2"))
    ).depth shouldBe 5
  }
  it should "explore subcontainers for maximum depths" in {
    ContainerHBox(
      List(
        ContainerHBox(
          List(PrimitiveHBox(0, 0, 4, "test1"), PrimitiveHBox(0, 0, 7, "test2"))
        ),
        PrimitiveHBox(0, 0, 2, "test0"),
        ContainerHBox(List(PrimitiveHBox(0, 0, 3, "test3")))
      )
    ).depth shouldBe 7
  }

  "ContainerHBox width" should "be 0 when contents are empty" in {
    ContainerHBox(List()).width shouldBe 0
  }
  it should "be the single content's width when there is 1 content" in {
    ContainerHBox(List(PrimitiveHBox(5, 1, 2, "Test"))).width shouldBe 1
  }
  it should "be the combined width of its contents" in {
    ContainerHBox(
      List(PrimitiveHBox(0, 3, 0, "test"), Glue(5, 0, 0))
    ).width shouldBe 8
  }
  it should "explore subcontainers for widths" in {
    ContainerHBox(
      List(
        ContainerHBox(
          List(PrimitiveHBox(0, 4, 0, "test1"), PrimitiveHBox(0, 7, 0, "test2"))
        ),
        PrimitiveHBox(0, 2, 0, "test0"),
        ContainerHBox(List(PrimitiveHBox(0, 3, 0, "test3")))
      )
    ).width shouldBe 16
  }

  "ContainerHBox overallHeightNeeded" should "factor in element height" in {
    ContainerHBox(
      List(
        ContainerHBox(
          List(PrimitiveHBox(4, 0, 0, "test1"), PrimitiveHBox(7, 0, 0, "test2"))
        ),
        PrimitiveHBox(2, 0, 0, "test0"),
        ContainerHBox(List(PrimitiveHBox(3, 0, 0, "test3")))
      )
    ).overallHeightNeeded shouldBe 7
  }
  it should "factor in element depth" in {
    ContainerHBox(
      List(
        ContainerHBox(
          List(PrimitiveHBox(0, 0, 4, "test1"), PrimitiveHBox(0, 0, 7, "test2"))
        ),
        PrimitiveHBox(0, 0, 2, "test0"),
        ContainerHBox(List(PrimitiveHBox(0, 0, 3, "test3")))
      )
    ).overallHeightNeeded shouldBe 7
  }
  it should "factor in both height and depth" in {
    ContainerHBox(
      List(
        ContainerHBox(
          List(PrimitiveHBox(4, 0, 4, "test1"), PrimitiveHBox(2, 0, 7, "test2"))
        ),
        PrimitiveHBox(7, 0, 2, "test0"),
        ContainerHBox(List(PrimitiveHBox(3, 0, 3, "test3")))
      )
    ).overallHeightNeeded shouldBe 14
  }
