package druckeryn

import druckeryn.ContentElements.ContentElement

object SemanticChannels:
  trait SemanticChannel

  trait TextualContent extends SemanticChannel:
    def getSourcePlainText: String

  trait Paginated extends SemanticChannel
  trait Paragraphed extends SemanticChannel:
    def getSourceContentSegments: List[List[ContentElement]]

  trait ImageContent extends SemanticChannel
  trait Hyperlinks extends SemanticChannel
