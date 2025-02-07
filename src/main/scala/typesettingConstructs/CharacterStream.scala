package druckeryn

import druckeryn.SemanticChannels.TextualContent

object CharacterStream:
  // As basic an internal representation as possible: a wrapper around some ASCII characters
  sealed case class CharacterStream(chars: List[Char]) extends TextualContent:
    override def getOrderedPlainText: String = chars.mkString
