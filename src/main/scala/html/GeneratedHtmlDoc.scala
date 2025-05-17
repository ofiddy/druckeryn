package druckeryn.html

import scalatags.Text.TypedTag
import druckeryn.typesettingConstructs.SemanticChannels.SemanticChannel
import druckeryn.typesettingConstructs.SemanticChannels.TextualContent
import druckeryn.typesettingConstructs.SemanticChannels.Paragraphed

final case class FormattedBlock[A](elements: List[A]):
  override def toString(): String =
    "\n\n\n" + elements.mkString("\n") + "\n\n\n"

final case class GeneratedHTMLDoc[A](contents: List[FormattedBlock[A]])
    extends SemanticChannel
    with TextualContent
    with Paragraphed[A]:

  def getSourceContentSegments: List[List[A]] = ???
  def getSourcePlainText: String = ???
