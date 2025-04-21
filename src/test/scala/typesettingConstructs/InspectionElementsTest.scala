package druckeryn.test.typesettingConstructs

import org.scalatest._
import flatspec._
import matchers._
import druckeryn.SemanticChannels.Paginated
import druckeryn.InspectionElements.Track
import druckeryn.typesettingConstructs.Page.Page
import druckeryn.Codex.CodexPage
import druckeryn.typesettingConstructs.Page.PageTemplate
import druckeryn.typesettingConstructs.Page.ContentTemplate
import java.awt.Container
import druckeryn.BoxAndGlue.ContainerHBox
import druckeryn.BoxAndGlue.PrimitiveHBox
import druckeryn.InspectionElements.PageNumberOf
import druckeryn.RichText.RichStringFormatting
import druckeryn.RichText.FormattedString
import druckeryn.SemanticChannels.SemanticChannel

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

    PageNumberOf(track, formatting).generateEstimate(
      CodexPageContainer()
    ) shouldBe Some(FormattedString("0", formatting))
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

    PageNumberOf(track, formatting).generateEstimate(
      CodexPageContainer()
    ) shouldBe Some(FormattedString("1", formatting))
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
    PageNumberOf(track, formatting).generateEstimate(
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

    PageNumberOf(track, formatting).generateEstimate(
      CodexPageContainer()
    ) shouldBe None
  }
