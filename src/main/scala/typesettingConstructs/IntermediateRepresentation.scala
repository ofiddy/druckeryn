package druckeryn.typesettingConstructs

object IntermediateRepresentation {
  trait IntermediateRepresentation[A]:
    def getPureContents: List[A]
}
