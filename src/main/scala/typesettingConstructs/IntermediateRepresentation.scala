package druckeryn

object IntermediateRepresentation {
  trait IntermediateRepresentation[A]:
    def getPureContents: List[A]
}
