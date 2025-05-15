package druckeryn.typesettingConstructs.pageConstants

import druckeryn.typesettingConstructs.pageConstants.PageSizes.PageSize
import druckeryn.typesettingConstructs.Page.PageTemplate
import druckeryn.typesettingConstructs.Page.ContentTemplate
import druckeryn.documentStructure.RichText.RichStringFormatting
import druckeryn.typesettingConstructs.Codex.withFolio
import druckeryn.font.Fonts.Font
import druckeryn.font.presetFonts.EB_Garamond_Font.eb_garamond_regular_face
import druckeryn.typesettingConstructs.pageConstants.PageSizes.Points
import druckeryn.documentStructure.RichText.FormattedString
import druckeryn.typesettingConstructs.Page.CompletePageInspection
import druckeryn.typesettingConstructs.Page.Page
import scala.reflect.Typeable

case class PageSetup(
    size: PageSize,
    marginsNesw: (Points, Points, Points, Points),
    gutter: Option[Points] = None,
    folio: Option[((Points, Points), RichStringFormatting)] = None
):
  infix def withMargins(ms: (Points, Points, Points, Points)): PageSetup =
    copy(marginsNesw = ms)
  infix def withTwoColumnsAndGutter(gutter: Points) =
    copy(gutter = Some(gutter))
  infix def withPageNumberPositionAndFormatting(
      pos: (Points, Points),
      rsf: RichStringFormatting
  ) = copy(folio = Some((pos, rsf)))

  def asEmptyTemplate[A] =
    val contentWidth = size._1 - marginsNesw._2 - marginsNesw._4
    val contentHeight = size._2 - marginsNesw._1 - marginsNesw._3
    val content = gutter match
      case None =>
        List(
          ContentTemplate(
            (marginsNesw._2, marginsNesw._1),
            (contentWidth, contentHeight)
          )
        )
      case Some(gutter) =>
        val colWidth = (contentWidth - gutter) / 2
        List(
          ContentTemplate(
            (marginsNesw._2, marginsNesw._1),
            (colWidth, contentHeight)
          ),
          ContentTemplate(
            (marginsNesw._2 + colWidth + gutter, marginsNesw._1),
            (colWidth, contentHeight)
          )
        )
    PageTemplate[A](
      contentAreas = content,
      size = size
    )

  def asTemplateHolding[A >: FormattedString: Typeable] =
    val withoutFolios = asEmptyTemplate[A]
    val pageDisplayFunc: CompletePageInspection[A] = folio match
      case None =>
        (ps: List[Page[A]]) => (p: Page[A]) => p.getFinalDisplayContents
      case Some((x, y), rsf) => withFolio((x, y), rsf)

    withoutFolios.copy(
      pageContentFunc = pageDisplayFunc
    )

object PageSetup:
  given Conversion[PageSize, PageSetup] with
    def apply(p: PageSize) = PageSetup(size = p, marginsNesw = (0, 0, 0, 0))
