package druckeryn

import druckeryn.Fonts.Font
import druckeryn.PlainTextSource.PlainTextSource
import druckeryn.DocumentStructure.manuscriptToCodex
import druckeryn.PlainTextSource.Elements
import druckeryn.PlainTextSource.elementToHBox
import druckeryn.DocumentStructure.ElementToHBoxSetter
import druckeryn.Fonts.eb_garamond_regular
import druckeryn.Fonts.eb_garamond_regular_face
import druckeryn.RichText.formattedStringToHBoxes
import druckeryn.RichText.FormattedString
import druckeryn.RichText.RichStringFormatting
import druckeryn.BoxAndGlue.ContainerHBox
import druckeryn.BoxAndGlue.finishingGlue
import druckeryn.BoxAndGlue.finishingPenalty
import druckeryn.DocumentStructure.Manuscript
import druckeryn.BoxAndGlue.Glue
import druckeryn.Codex.CodexStyle

object BookManuscript:
  case class Chapter(title: String)
  val defaultChapterFont = Font(eb_garamond_regular_face, 24)

  type BookElements = Chapter
  type CombinedElements = BookElements | Elements

  class Book[A, B <: Book[A, B]]
      extends PlainTextSource[A | CombinedElements, Book[A, B]]

  class BookConcrete[A] extends Book[A, BookConcrete[A]]
  type BookResult[A] = Book[A, BookConcrete[A]]

  def defaultCodexSet(using CodexStyle) =
    manuscriptToCodex[CombinedElements, BookResult[Nothing]](elementToHBox)

  def elementToHBox[A >: CombinedElements](using
      CodexStyle
  ): ElementToHBoxSetter[CombinedElements, A] =
    (x, overall, currentParagraph) =>
      x match
        case Chapter(title) =>
          val chapterHBox = ContainerHBox(
            formattedStringToHBoxes[A](
              FormattedString(
                title,
                RichStringFormatting(font = defaultChapterFont)
              )
            ) :+ finishingGlue :+ finishingPenalty
          )
          if currentParagraph.isEmpty then (overall enqueue chapterHBox, Nil)
          else
            (
              overall enqueue ContainerHBox(
                (
                  currentParagraph :+ finishingGlue :+ finishingPenalty
                )
              ) enqueue chapterHBox enqueue Glue(12, 0, 0),
              Nil
            )
        case e: Elements =>
          druckeryn.PlainTextSource
            .elementToHBox[A](e, overall, currentParagraph)
