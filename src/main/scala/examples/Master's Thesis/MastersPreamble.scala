package druckeryn.examples.mastersThesis

import druckeryn.examples.mastersThesis.mastersExample.ManuscriptType
import druckeryn.examples.mastersThesis.mastersExample.NonChapterHeading
import druckeryn.documentStructure.RichText.given_Conversion_String_StringAwaitingFormatting

object MastersPreamble:
  def Preamble(using m: ManuscriptType): ManuscriptType =
    import m.*
    import m.>

    def P = druckeryn.examples.mastersThesis.mastersExample.P

    extension (sc: StringContext)
      // def d(args: MixedInline*): List[Inlinable] = sc.mix(args*)
      def d(args: MixedInline*): ManuscriptType ?=> ManuscriptType =
        sc.set(args*)

    > {
      -NonChapterHeading(List("Abstract"))
      P {
        d"Incredible!"
      }

      -NonChapterHeading(List("Acknowledgements"))
      P {
        d"Magnificent!"
      }
    }
