package druckeryn.typesettingConstructs

import druckeryn.typesettingConstructs.SemanticChannels.TextualContent
import druckeryn.typesettingConstructs.SemanticChannels.Paragraphed
import druckeryn.typesettingConstructs.IntermediateRepresentation.IntermediateRepresentation
import scala.annotation.tailrec
import druckeryn.documentStructure.DocumentStructure.BreakElement
import druckeryn.util.ListUtilities.splitByDelimiter

object CharacterStream:
  // As basic an internal representation as possible: a wrapper around some ASCII characters
  // With the barest amount of semantic annotation (paragraph breaks)

  sealed case class CharacterStream[A](
      contents: List[BreakElement | String | A]
  ) extends IntermediateRepresentation[BreakElement | String | A]
      with TextualContent
      with Paragraphed[BreakElement | String | A]:

    type Contents = BreakElement | String | A

    override def getPureContents: List[Contents] = contents
    override def getSourceContentSegments: List[List[Contents]] =
      val isBreakElem = (x: Contents) =>
        x match
          case _: BreakElement => true
          case _               => false

      // @tailrec
      // def splitByDelimiter(
      //     list: List[Contents],
      //     acc: List[List[Contents]]
      // ): List[List[Contents]] = list match
      //   case Nil => acc.reverse
      //   case (x: BreakElement) :: Nil =>
      //     acc.reverse
      //   case (x: BreakElement) :: xs =>
      //     val (pref, suff) = xs.span(isNotBreakElem)
      //     splitByDelimiter(suff, (x :: pref) :: acc)
      //   case _ :: xs =>
      //     val (pref, suff) = list.span(isNotBreakElem)
      //     splitByDelimiter(suff, pref :: acc)
      // splitByDelimiter(contents, Nil)
      splitByDelimiter(contents, Nil, isBreakElem)

    override def getSourcePlainText: String = contents
      .flatMap(e =>
        e match
          case _: BreakElement => "\n\n"
          case a               => a.toString()
      )
      .mkString
