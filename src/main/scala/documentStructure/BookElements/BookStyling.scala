package documentStructure.BookElements

import druckeryn.BookElements.SectionStyling
import druckeryn.BookElements.ChapterDefaultStyle
import druckeryn.paragraphStyling.ParagraphStyling
import druckeryn.paragraphStyling.ParagraphDefaultStyling

final case class BookStyling(
    chapterStyle: SectionStyling = ChapterDefaultStyle,
    paragraphStyle: ParagraphStyling = ParagraphDefaultStyling
)
