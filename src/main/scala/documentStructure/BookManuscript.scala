package druckeryn

import druckeryn.Fonts.Font
import druckeryn.PlainTextSource.PlainTextSource
import druckeryn.DocumentStructure.manuscriptToCodex
import druckeryn.PlainTextSource.Elements
import druckeryn.PlainTextSource.elementToHBox
import druckeryn.DocumentStructure.ElementToHBoxSetter
import druckeryn.RichText.formattedStringToHBoxes
import druckeryn.RichText.FormattedString
import druckeryn.RichText.RichStringFormatting
import druckeryn.BoxAndGlue.ContainerHBox
import druckeryn.BoxAndGlue.finishingGlue
import druckeryn.BoxAndGlue.finishingPenalty
import druckeryn.DocumentStructure.Manuscript
import druckeryn.BoxAndGlue.Glue
import druckeryn.Codex.CodexStyle
import druckeryn.presetFonts.EB_Garamond_Font.eb_garamond_regular_face
import druckeryn.Fonts.FontWeightCommands._
import druckeryn.BookElements._
import druckeryn.BoxAndGlue.Paragraph
import documentStructure.BookElements.BookStyling

object BookManuscript:

  val defaultChapterFont = Font(eb_garamond_regular_face, 24)

  type CombinedElements = BookElements | Elements

  class Book[A, B <: Book[A, B]]
      extends PlainTextSource[A | CombinedElements, Book[A, B]]:
    this: B =>
    def Chapter(text: String)(using b: BookStyling): Macro = > {
      -Section(1)(b.chapterStyle)(text)
    }

  class BookConcrete[A] extends Book[A, BookConcrete[A]]
  type BookResult[A] = Book[A, BookConcrete[A]]

  def defaultCodexSet(using CodexStyle) =
    manuscriptToCodex[CombinedElements, BookResult[Nothing]](elementToHBox)

  def elementToHBox[A >: CombinedElements](using
      CodexStyle
  ): ElementToHBoxSetter[CombinedElements, A] =
    (x, overall, currentParagraph) =>
      x match

        case s: Section =>
          val font = s.style.font
          val chapterParagraph = Paragraph(
            ContainerHBox(
              formattedStringToHBoxes[A](
                Nil,
                s.text,
                RichStringFormatting(font = font)
              ) :+ finishingGlue :+ finishingPenalty
            ),
            s.style.alignment
          )
          if currentParagraph.isEmpty then
            (
              overall
                enqueue Glue(s.style.spaceAbove, 0, 0)
                enqueue chapterParagraph
                enqueue Glue(s.style.spaceBelow, 0, 0),
              Nil
            )
          else
            (
              overall enqueue Paragraph(
                ContainerHBox(
                  (
                    currentParagraph :+ finishingGlue :+ finishingPenalty
                  )
                ),
                s.style.alignment
              )
                enqueue Glue(s.style.spaceAbove, 0, 0)
                enqueue chapterParagraph
                enqueue Glue(s.style.spaceBelow, 0, 0),
              Nil
            )

        case Bolded(txt) =>
          val font =
            summon[CodexStyle].defaultFont printed Bold
          (
            overall,
            formattedStringToHBoxes(
              currentParagraph,
              txt,
              RichStringFormatting(font = font)
            )
          )
        case Emphasised(txt) =>
          val font = summon[CodexStyle].defaultFont printed Italic
          (
            overall,
            formattedStringToHBoxes(
              currentParagraph,
              txt,
              RichStringFormatting(font = font)
            )
          )

        case e: Elements =>
          druckeryn.PlainTextSource
            .elementToHBox[A](e, overall, currentParagraph)
