package druckeryn.test.documentStructure.bookElements

import org.scalatest._
import flatspec._
import matchers._
import druckeryn.typesettingConstructs.Page.PageTemplate
import druckeryn.documentStructure.BookElements.AbsoluteSize
import druckeryn.documentStructure.BookElements.RatioOfInitialPage
import druckeryn.documentStructure.BookElements.getWidth
import druckeryn.documentStructure.BookElements.getHeight
import druckeryn.documentStructure.BookElements.EnforceWidth
import druckeryn.documentStructure.BookElements.getImageWidthAndHeight
import druckeryn.documentStructure.BookElements.EnforceHeight
import druckeryn.documentStructure.BookElements.EnforceBothDimensions

class ImageStylingSpec extends AnyFlatSpec with should.Matchers:

  val pageTemplate = PageTemplate[Nothing](Nil, (100, 200))
  val imgDims = (100f, 150f)

  "getWidth" should "return a correct absolute width" in {
    getWidth(AbsoluteSize(70), pageTemplate) shouldBe 70
  }
  it should "return a correct relative width" in {
    getWidth(RatioOfInitialPage(0.8), pageTemplate) shouldBe 80
  }

  "getHeight" should "return a correct absolute height" in {
    getHeight(AbsoluteSize(70), pageTemplate) shouldBe 70
  }
  it should "return a correct relative height" in {
    getHeight(RatioOfInitialPage(0.8), pageTemplate) shouldBe 160
  }

  "EnforceWidth" should "correctly enforce an absolute width" in {
    getImageWidthAndHeight(
      imgDims,
      EnforceWidth(AbsoluteSize(70)),
      pageTemplate
    ) shouldBe (70, 105)
  }
  it should "correctly enforce a relative width" in {}
  getImageWidthAndHeight(
    imgDims,
    EnforceWidth(RatioOfInitialPage(0.8)),
    pageTemplate
  ) shouldBe (80, 120)

  "EnforceHeight" should "correctly enforce an absolute height" in {
    getImageWidthAndHeight(
      imgDims,
      EnforceHeight(AbsoluteSize(60)),
      pageTemplate
    ) shouldBe (40, 60)
  }
  it should "correctly enforce a relative height" in {
    getImageWidthAndHeight(
      imgDims,
      EnforceHeight(RatioOfInitialPage(0.75)),
      pageTemplate
    ) shouldBe (100, 150)
  }

  "EnforceBothDimensions" should "correctly enforce both relative dimensions" in {
    getImageWidthAndHeight(
      imgDims,
      EnforceBothDimensions(RatioOfInitialPage(0.5), RatioOfInitialPage(0.5)),
      pageTemplate
    ) shouldBe (50, 100)
  }
  it should "correctly enforce both absolute dimensions" in {
    getImageWidthAndHeight(
      imgDims,
      EnforceBothDimensions(AbsoluteSize(16), AbsoluteSize(66)),
      pageTemplate
    ) shouldBe (16, 66)
  }
  it should "correctly enforce absolute width and relative height" in {
    getImageWidthAndHeight(
      imgDims,
      EnforceBothDimensions(AbsoluteSize(16), RatioOfInitialPage(0.75)),
      pageTemplate
    ) shouldBe (16, 150)
  }
  it should "correctly enforce relative width and absolute height" in {
    getImageWidthAndHeight(
      imgDims,
      EnforceBothDimensions(RatioOfInitialPage(0.75), AbsoluteSize(66)),
      pageTemplate
    ) shouldBe (75, 66)
  }
