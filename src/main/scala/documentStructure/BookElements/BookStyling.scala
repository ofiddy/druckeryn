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

final case class BookStyling(
    chapterStyle: SectionStyling = ChapterDefaultStyle,
    paragraphStyle: ParagraphStyling = ParagraphDefaultStyling,
    sectionStyle: SectionStyling = SectionDefaultStyle,
    listBulletStyle: BulletListStyling = BulletListDefaultStyling,
    listTextIndent: Float = 12
)
