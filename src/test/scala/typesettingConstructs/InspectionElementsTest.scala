package druckeryn.test.typesettingConstructs

import org.scalatest._
import flatspec._
import matchers._
import druckeryn.typesettingConstructs.SemanticChannels.Paginated
import druckeryn.typesettingConstructs.InspectionElements.Track
import druckeryn.typesettingConstructs.Page.Page
import druckeryn.typesettingConstructs.Codex.CodexPage
import druckeryn.typesettingConstructs.Page.PageTemplate
import druckeryn.typesettingConstructs.Page.ContentTemplate
import java.awt.Container
import druckeryn.typesettingConstructs.BoxAndGlue.ContainerHBox
import druckeryn.typesettingConstructs.BoxAndGlue.PrimitiveHBox
import druckeryn.typesettingConstructs.InspectionElements.PageNumberOf
import druckeryn.documentStructure.RichText.RichStringFormatting
import druckeryn.documentStructure.RichText.FormattedString
import druckeryn.typesettingConstructs.SemanticChannels.SemanticChannel

class InspectionElementsSpec extends AnyFlatSpec with should.Matchers:
  val pageTemplate =
    PageTemplate[String | Track](List(ContentTemplate((0, 0), (100, 100))))
  val formatting = RichStringFormatting()

  "PageNumberOf" should "evaluate to the correct first page reference" in {
    val track = Track()

    class CodexPageContainer extends Paginated[String | Track] {

      override def getPages: List[Page[String | Track]] =
        List(
          CodexPage(pageTemplate)
            .addLine(ContainerHBox(List(PrimitiveHBox(0, 0, 0, track))), 0)
            .left
            .get
        )
    }

    PageNumberOf(track).generateEstimate(
      CodexPageContainer()
    ) shouldBe Some("0")
  }
  it should "evaluate to the correct second page reference" in {
    val track = Track()

    class CodexPageContainer extends Paginated[String | Track] {

      override def getPages: List[Page[String | Track]] =
        List(
          CodexPage(pageTemplate),
          CodexPage(pageTemplate)
            .addLine(ContainerHBox(List(PrimitiveHBox(0, 0, 0, track))), 0)
            .left
            .get,
          CodexPage(pageTemplate)
        )
    }

    PageNumberOf(track).generateEstimate(
      CodexPageContainer()
    ) shouldBe Some("1")
  }
  it should "evaluate to nothing if it is not located" in {
    class CodexPageContainer extends Paginated[String | Track] {
      override def getPages: List[Page[String | Track]] =
        List(
          CodexPage(pageTemplate),
          CodexPage(pageTemplate),
          CodexPage(pageTemplate)
        )
    }
    val track = Track()
    PageNumberOf(track).generateEstimate(
      CodexPageContainer()
    ) shouldBe None
  }
  it should "evaluate to nothing if it the structure is not paginated" in {
    val track = Track()

    class CodexPageContainer extends SemanticChannel {
      def get: List[String | Track] =
        List(
          "Hey",
          track,
          "Buddy!"
        )
    }

    PageNumberOf(track).generateEstimate(
      CodexPageContainer()
    ) shouldBe None
  }
