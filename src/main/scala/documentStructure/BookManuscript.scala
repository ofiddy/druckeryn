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

object BookManuscript:
  sealed trait BookElements
  case class Chapter(title: String) extends BookElements
  case class Bolded(txt: String) extends BookElements
  case class Emphasised(txt: String) extends BookElements

  val defaultChapterFont = Font(eb_garamond_regular_face, 24)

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
          val font =
            summon[CodexStyle].defaultFont withSize 18
          val chapterHBox = ContainerHBox(
            formattedStringToHBoxes[A](
              Nil,
              title,
              RichStringFormatting(font = font)
            ) :+ finishingGlue :+ finishingPenalty
          )
          if currentParagraph.isEmpty then (overall enqueue chapterHBox, Nil)
          else
            (
              overall enqueue ContainerHBox(
                (
                  currentParagraph :+ finishingGlue :+ finishingPenalty
                )
              ) enqueue chapterHBox enqueue Glue(font.pointSize / 18, 0, 0),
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
