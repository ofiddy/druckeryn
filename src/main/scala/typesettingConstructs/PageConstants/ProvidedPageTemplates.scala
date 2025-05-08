package druckeryn.typesettingConstructs.PageConstants

import druckeryn.RichText.FormattedString
import druckeryn.typesettingConstructs.Page.PageTemplate
import druckeryn.typesettingConstructs.Page.ContentTemplate
import druckeryn.PageSizes.A4Portrait
import druckeryn.Codex.withFolio
import druckeryn.RichText.RichStringFormatting
import druckeryn.Fonts.Font
import druckeryn.presetFonts.EB_Garamond_Font.eb_garamond_regular_face
import druckeryn.PageSizes.PageSize
import druckeryn.typesettingConstructs.PageConstants.PageSetup.given_Conversion_PageSize_PageSetup
import druckeryn.PageSizes.A5Portrait
import druckeryn.PageSizes.royalOctavoPortrait
import druckeryn.PageSizes.crownQuartoPortrait

object ProvidedPageTemplates:
  def A4SingleColumnPageWithNumbers[A >: FormattedString] =
    (A4Portrait withMargins (30, 50, 82, 50) withPageNumberPositionAndFormatting (
      (
        297.5f,
        800
      ),
      RichStringFormatting(font = Font(eb_garamond_regular_face, 10))
    )).asTemplateHolding[A]

  def A4DoubleColumnPageWithNumbers[A >: FormattedString] =
    (A4Portrait withMargins (30, 50, 82, 50) withTwoColumnsAndGutter 25 withPageNumberPositionAndFormatting (
      (
        297.5f,
        800
      ),
      RichStringFormatting(font = Font(eb_garamond_regular_face, 10))
    )).asTemplateHolding[A]

  def A5PageWithNumbers[A >: FormattedString] =
    (A5Portrait withMargins (15, 25, 41, 25) withPageNumberPositionAndFormatting (
      (
        210,
        575
      ),
      RichStringFormatting(font = Font(eb_garamond_regular_face, 10))
    )).asTemplateHolding[A]

  def RoyalOctavoWithNumbers[A >: FormattedString] = (
    royalOctavoPortrait withMargins (15, 25, 41, 25) withPageNumberPositionAndFormatting (
      (
        183,
        551
      ),
      RichStringFormatting(font = Font(eb_garamond_regular_face, 10))
    )
  ).asTemplateHolding[A]

  def CrownQuartoWithNumbers[A >: FormattedString] = (
    crownQuartoPortrait withMargins (30, 50, 82, 50)
      withPageNumberPositionAndFormatting (
        (268, 677),
        RichStringFormatting(font = Font(eb_garamond_regular_face, 10))
      )
  ).asTemplateHolding[A]
