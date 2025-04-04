package druckeryn

import druckeryn.SemanticChannels.TextualContent
import druckeryn.SemanticChannels.Paragraphed
import druckeryn.ContentElements.ContentElement
import druckeryn.ContentElements.TextElement
import druckeryn.ContentElements.BreakElement
import druckeryn.IntermediateRepresentation.IntermediateRepresentation
import scala.annotation.tailrec
import druckeryn.ContentElements.PageInspectionElement

object CharacterStream:
  // As basic an internal representation as possible: a wrapper around some ASCII characters
  // With the barest amount of semantic annotation (paragraph breaks)
  type Contents = TextElement | BreakElement

  sealed case class CharacterStream[A](contents: List[Contents])
      extends IntermediateRepresentation[Contents | A]
      with TextualContent
      with Paragraphed:

    override def getPureContents: List[Contents] = contents
    override def getSourceContentSegments: List[List[ContentElement]] =
      val isNotBreakElem = (x: Contents) =>
        x match
          case _: BreakElement => false
          case _               => true

      @tailrec
      def splitByDelimiter(
          list: List[Contents],
          acc: List[List[ContentElement]]
      ): List[List[ContentElement]] = list match
        case Nil => acc.reverse
        case (x: BreakElement) :: Nil =>
          acc.reverse
        case (x: BreakElement) :: xs =>
          val (pref, suff) = xs.span(isNotBreakElem)
          splitByDelimiter(suff, (x :: pref) :: acc)
        case (x: TextElement) :: xs =>
          val (pref, suff) = list.span(isNotBreakElem)
          splitByDelimiter(suff, pref :: acc)
      splitByDelimiter(contents, Nil)

    override def getSourcePlainText: String = contents
      .flatMap(e =>
        e match
          case TextElement(txt) => txt
          case _: BreakElement  => "\n\n"
      )
      .mkString
