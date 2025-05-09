package druckeryn.mediumCompilers

import druckeryn.typesettingConstructs.SemanticChannels.TextualContent

object TxtCompiler:
  def printToTxt(document: TextualContent) = document.getSourcePlainText
