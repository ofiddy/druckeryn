package druckeryn

import druckeryn.SemanticChannels.SemanticChannel
import druckeryn.RichText.FormattedString
import druckeryn.SemanticChannels.Paginated
import druckeryn.BoxAndGlue.PrimitiveHBox
import druckeryn.RichText.RichStringFormatting

object InspectableElements:
  case class InspectableElement[A](
      estimatedContent: Option[A],
      generateEstimate: (InspectableElement[A], SemanticChannel) => Option[A],
      id: Int
  )

  val pageNumberElement: (
      () => Int,
      RichStringFormatting
  ) => InspectableElement[FormattedString] =
    (id, f) =>
      val getCurrentPageNumber: (
          InspectableElement[FormattedString],
          SemanticChannel
      ) => Option[FormattedString] = (ie, sc) =>
        sc match
          case p: Paginated[? <: InspectableElement[FormattedString]] =>
            val pages = p.getPages
            val pageWithThis =
              pages.find(page =>
                page.getOrderedAndPositionedContent.exists(b =>
                  b.contents.flattenedContents.exists(h =>
                    h match
                      case p: PrimitiveHBox[_] if p.contents.id == ie.id =>
                        true
                      case _ => false
                  )
                )
              )
            pageWithThis match
              case None => None
              case Some(page) =>
                Some(FormattedString((pages.indexOf(page) + 1).toString(), f))

          case _ => None

      InspectableElement(None, getCurrentPageNumber, id())
