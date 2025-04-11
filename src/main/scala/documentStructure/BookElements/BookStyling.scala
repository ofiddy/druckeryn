package documentStructure.BookElements

import druckeryn.BookElements.SectionStyling
import druckeryn.BookElements.ChapterDefaultStyle
import druckeryn.paragraphStyling.ParagraphStyling
import druckeryn.paragraphStyling.ParagraphDefaultStyling
import druckeryn.RichText.RichStringFormatting
import druckeryn.presetFonts.Computer_Modern_Typewriter.cmu_typewriter_regular
import druckeryn.BookElements.SectionDefaultStyle

final case class BookStyling(
    chapterStyle: SectionStyling = ChapterDefaultStyle,
    paragraphStyle: ParagraphStyling = ParagraphDefaultStyling,
    sectionStyle: SectionStyling = SectionDefaultStyle
)
