package druckeryn

final case class CodexStructure(pages: List[Pages])
    extends Paginated
    with TextualContent
