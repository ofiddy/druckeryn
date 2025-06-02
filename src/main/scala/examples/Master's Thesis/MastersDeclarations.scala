package druckeryn.examples.mastersThesis

import druckeryn.examples.mastersThesis.mastersExample.ManuscriptType
import druckeryn.examples.mastersThesis.mastersExample.NonChapterHeading
import druckeryn.documentStructure.RichText.given_Conversion_String_StringAwaitingFormatting

object MastersDeclarations:
  def Declaration(using m: ManuscriptType): ManuscriptType =
    import m.*
    import m.>

    def P = druckeryn.examples.mastersThesis.mastersExample.P

    extension (sc: StringContext)
      // def d(args: MixedInline*): List[Inlinable] = sc.mix(args*)
      def d(args: MixedInline*): ManuscriptType ?=> ManuscriptType =
        sc.set(args*)

    > {
      -NonChapterHeading(List("Declarations"))

      P {
        d"No Generative AI was knowingly used in the writing of this document at any stage."
      }
      P {
        d"No ethical issues relate to or were considered in this project. "
        d"All fonts and libraries included in this essay and $Druckeryn as a whole are released under appropriate licenses."
      }
      P {
        d"The environmental implications of $Druckeryn are few. "
        d"As mentioned, no generative AI is used in $Druckeryn or was part of the process of composing this essay. "
        d"$Druckeryn is not needlessly wasteful in execution, and has been optimised for performance (and therefore environmental impact minimisation) several times in its development."
      }
      P {
        d"$Druckeryn’s source code (as well as the source code for this very essay) is located at ${Monospace("https://gitlab.doc.ic.ac.uk/of121/druckeryn")}."
      }
    }
