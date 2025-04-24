package druckeryn

import druckeryn.SemanticChannels.SemanticChannel
import druckeryn.RichText.RichStringFormatting
import druckeryn.RichText.FormattedString
import druckeryn.SemanticChannels.Paginated
import druckeryn.BoxAndGlue.PrimitiveHBox

object InspectionElements {
  // Targets for Inspection Elements and also breaks in text
  case class Track():
    override def toString(): String = ""

  // Element that allows inspection of another location within the document's final structure
  trait InspectionElement[A]:
    def anchorTrack: Track
    def generateEstimate: SemanticChannel => Option[A]

  case class StringInspector(
      anchorTrack: Track,
      generateEstimate: SemanticChannel => Option[String]
  ) extends InspectionElement[String]

  val PageNumberOf: (
      Track
  ) => StringInspector = (t) =>
    val getPageNumberOfTracked: SemanticChannel => Option[String] =
      _ match
        case p: Paginated[?] =>
          val page = p.getPages.find(page =>
            page.getOrderedAndPositionedContent.exists(pb =>
              pb.contents.flattenedContents.exists(_ match
                case PrimitiveHBox(_, _, _, c) if c eq t => true
                case _                                   => false
              )
            )
          )

          page match
            case None => None
            case Some(page) =>
              println(s"Found Page ${p.getPages.indexOf(page)}")
              Some(p.getPages.indexOf(page).toString())

        case _ => None
    StringInspector(t, getPageNumberOfTracked)

}
