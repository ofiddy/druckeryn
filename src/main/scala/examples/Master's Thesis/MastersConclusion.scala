package druckeryn.examples.mastersThesis

import druckeryn.examples.mastersThesis.mastersExample.ManuscriptType
import druckeryn.examples.mastersThesis.mastersExample.TotalElements
import druckeryn.documentStructure.BookElements.WithFormatting
import druckeryn.font.Fonts.FontWeightCommands

object MastersConclusion:
  def Conclusion(using m: ManuscriptType): ManuscriptType =
    import m.*
    import m.>

    def code(is: MixedInline*) = Monospace(is*)
    def boldCode(is: Inlinable & TotalElements*) = WithFormatting[
      TotalElements
    ](
      _ -> (_ printed FontWeightCommands.UnstyledMono printed FontWeightCommands.Bold)
    )(is.toList)

    def P = druckeryn.examples.mastersThesis.mastersExample.P

    extension (sc: StringContext)
      // def d(args: MixedInline*): List[Inlinable] = sc.mix(args*)
      def d(args: MixedInline*): ManuscriptType ?=> ManuscriptType =
        sc.set(args*)

    def pdf = SmallCaps("pdf")
    def html = SmallCaps("html")
    def Manuscript = code("Manuscript")

    > {
      Chapter("Conclusion")
      P {
        d"$Druckeryn set out to create a simple, legible, and highly extensible DSL hosted within Scala. "
        d"While the approach has morphed in unforeseen ways throughout the implementation, it has still achieved these aims soundly. "
        d""
      }
    }
