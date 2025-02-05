package druckeryn

object SemanticChannels:
  trait SemanticChannel

  trait TextualContent extends SemanticChannel
  trait Paginated extends SemanticChannel
