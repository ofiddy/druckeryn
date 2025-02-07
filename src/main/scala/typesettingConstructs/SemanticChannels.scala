package druckeryn

object SemanticChannels:
  trait SemanticChannel

  trait TextualContent extends SemanticChannel:
    def getOrderedPlainText: String

  trait Paginated extends SemanticChannel
  trait ImageContent extends SemanticChannel
  trait Hyperlinks extends SemanticChannel
