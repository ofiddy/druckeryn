package documentStructure.BookElements

import druckeryn.BookElements.SectionStyling
import druckeryn.BookElements.ChapterDefaultStyle
import druckeryn.paragraphStyling.ParagraphStyling
import druckeryn.paragraphStyling.ParagraphDefaultStyling
import druckeryn.RichText.RichStringFormatting
import druckeryn.presetFonts.Computer_Modern_Typewriter.cmu_typewriter_regular
import druckeryn.BookElements.SectionDefaultStyle
import druckeryn.BookElements.TwoLineChapterDisplay
import druckeryn.Fonts.Font
import druckeryn.presetFonts.EB_Garamond_Font.eb_garamond_bold_face
import druckeryn.BookElements.BulletListStyling
import druckeryn.BookElements.BulletListDefaultStyling
import druckeryn.RichText.FormattedString
import druckeryn.citation.citationNumber
import druckeryn.citation.Citation
import druckeryn.RichText.<#
import java.awt.Color
import druckeryn.citation.unsrtnat_citationToFormattedStrings

final case class BookStyling(
    chapterStyle: SectionStyling = ChapterDefaultStyle,
    paragraphStyle: ParagraphStyling = ParagraphDefaultStyling,
    sectionStyle: SectionStyling = SectionDefaultStyle,
    listBulletStyle: BulletListStyling = BulletListDefaultStyling,
    listTextIndent: Float = 48,
    citationInlineLabel: (
        Citation,
        List[Citation],
        RichStringFormatting,
        Option[String]
    ) => List[FormattedString] = citationNumber,
    bibliographyLabelStyle: BulletListStyling = BulletListStyling(
      bulletFunc = (depths, f) =>
        List(
          "[" <# f,
          (depths.last).toString() <# f -> (_ withColour Color(0, 0, 255)),
          "]" <# f
        ),
      bulletTextSpacing = 36,
      inlined = false
    ),
    citationCtyle: (Citation, RichStringFormatting) => List[FormattedString] =
      unsrtnat_citationToFormattedStrings
)
