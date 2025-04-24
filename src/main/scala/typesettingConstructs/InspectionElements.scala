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
    def estimatedValue: Option[A]
    def anchorTrack: AnyRef
    def generateEstimate: SemanticChannel => Option[A]

  case class FormattedStringInspector(
      estimatedValue: Option[FormattedString],
      anchorTrack: AnyRef,
      generateEstimate: SemanticChannel => Option[FormattedString]
  ) extends InspectionElement[FormattedString]

  val PageNumberOf: (
      AnyRef,
      RichStringFormatting
  ) => FormattedStringInspector = (t, f) =>
    val getPageNumberOfTracked: SemanticChannel => Option[FormattedString] =
      _ match
        case p: Paginated[? <: AnyRef] =>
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
              Some(FormattedString(p.getPages.indexOf(page).toString(), f))

        case _ => None
    FormattedStringInspector(None, t, getPageNumberOfTracked)

}
