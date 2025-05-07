package druckeryn.typesettingConstructs.PageConstants

import druckeryn.RichText.FormattedString
import druckeryn.typesettingConstructs.Page.PageTemplate
import druckeryn.typesettingConstructs.Page.ContentTemplate
import druckeryn.PageSizes.A4Portrait
import druckeryn.Codex.withFolio
import druckeryn.RichText.RichStringFormatting
import druckeryn.Fonts.Font
import druckeryn.presetFonts.EB_Garamond_Font.eb_garamond_regular_face

object ProvidedPageTemplates:
  def A4SingleColumnPageWithNumbers[A >: FormattedString] =
    PageTemplate(
      List(ContentTemplate((50, 30), (495, 730))),
      A4Portrait,
      withFolio(
        (297.5f, 800),
        RichStringFormatting(font = Font(eb_garamond_regular_face, 10))
      )[A]
    )

  def A4DoubleColumnPageWithNumbers[A >: FormattedString] =
    PageTemplate(
      List(
        ContentTemplate((50, 30), (235, 730)),
        ContentTemplate((310, 30), (235, 730))
      ),
      A4Portrait,
      withFolio(
        (297.5f, 800),
        RichStringFormatting(font = Font(eb_garamond_regular_face, 10))
      )[A]
    )
