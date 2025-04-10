package documentStructure.BookElements

import druckeryn.BookElements.SectionStyling
import druckeryn.BookElements.ChapterDefaultStyle

final case class BookStyling(
    chapterStyle: SectionStyling = ChapterDefaultStyle
)
