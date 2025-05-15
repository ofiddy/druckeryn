package druckeryn.typesettingConstructs.pageConstants

import druckeryn.documentStructure.RichText.FormattedString
import druckeryn.typesettingConstructs.Page.PageTemplate
import druckeryn.typesettingConstructs.Page.ContentTemplate
import druckeryn.typesettingConstructs.pageConstants.PageSizes.A4Portrait
import druckeryn.typesettingConstructs.Codex.withFolio
import druckeryn.documentStructure.RichText.RichStringFormatting
import druckeryn.font.Fonts.Font
import druckeryn.font.presetFonts.EB_Garamond_Font.eb_garamond_regular_face
import druckeryn.typesettingConstructs.pageConstants.PageSizes.PageSize
import druckeryn.typesettingConstructs.pageConstants.PageSetup.given_Conversion_PageSize_PageSetup
import druckeryn.typesettingConstructs.pageConstants.PageSizes.A5Portrait
import druckeryn.typesettingConstructs.pageConstants.PageSizes.royalOctavoPortrait
import druckeryn.typesettingConstructs.pageConstants.PageSizes.crownQuartoPortrait
import scala.reflect.Typeable

object ProvidedPageTemplates:
  def A4SingleColumnPageWithNumbers[A >: FormattedString: Typeable] =
    (A4Portrait withMargins (30, 50, 82, 50) withPageNumberPositionAndFormatting (
      (
        297.5f,
        800
      ),
      RichStringFormatting(font = Font(eb_garamond_regular_face, 10))
    )).asTemplateHolding[A]

  def A4DoubleColumnPageWithNumbers[A >: FormattedString: Typeable] =
    (A4Portrait withMargins (30, 50, 82, 50) withTwoColumnsAndGutter 25 withPageNumberPositionAndFormatting (
      (
        297.5f,
        800
      ),
      RichStringFormatting(font = Font(eb_garamond_regular_face, 10))
    )).asTemplateHolding[A]

  def A5PageWithNumbers[A >: FormattedString: Typeable] =
    (A5Portrait withMargins (15, 25, 41, 25) withPageNumberPositionAndFormatting (
      (
        210,
        575
      ),
      RichStringFormatting(font = Font(eb_garamond_regular_face, 10))
    )).asTemplateHolding[A]

  def RoyalOctavoWithNumbers[A >: FormattedString: Typeable] = (
    royalOctavoPortrait withMargins (15, 25, 41, 25) withPageNumberPositionAndFormatting (
      (
        183,
        551
      ),
      RichStringFormatting(font = Font(eb_garamond_regular_face, 10))
    )
  ).asTemplateHolding[A]

  def CrownQuartoWithNumbers[A >: FormattedString: Typeable] = (
    crownQuartoPortrait withMargins (30, 50, 82, 50)
      withPageNumberPositionAndFormatting (
        (268, 677),
        RichStringFormatting(font = Font(eb_garamond_regular_face, 10))
      )
  ).asTemplateHolding[A]
