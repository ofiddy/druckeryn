package druckeryn

import druckeryn.SemanticChannels.TextualContent

object TxtCompiler:
  def printToTxt(document: TextualContent) = document.getOrderedPlainText
