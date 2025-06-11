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

    def pdf = SmallCaps("pdf")
    def html = SmallCaps("html")

    > {
      -NonChapterHeading(List("Abstract"))
      P {
        d"Typesetting systems such as $LaTeX and Typst use external DSLs to allow an author to describe a source text as well as the markup instructions that dictate its layout. "
        d"External DSLs limit the author only to interacting with certain provided capabilities, can result in output that is brittle with respect to multiple output mediums, and frequently only provide macro languages insufficient for more complex programming tasks. "
        d"By hosting an Internal DSL in a general language, a typesetting system can be designed that has the benefits of its host language, namely type checking, custom data types, and complex functions potentially interacting with other libraries. "
        d"The DSL $Druckeryn is created hosted within Scala, which can be extended to multiple output mediums and represent any kind of semantic content, which is used to describe both source texts and the functional approach to setting them to multiple output media, namely $pdf and $html. "
        d"By using Scala’s unique language constructs, this DSL has a minimal syntax for content creation (including mathematical equations) and provides various features for easily creating essays and other long-form written publications. "
        d"Both the source text and the typesetting functions of $Druckeryn programs are shown to be both simple and legibile, however the functional approach taken leads to cumbersome code when only simple changes are desired: in addition, the internal model of styling is not fully extensible to all output media using only Shallow DSLs. "
        d"Work remains to be done on improving the simplicity of $Druckeryn’s patterns and internal models, improving the range of output it can produce, as well as new features helpful for source composition such as text susbtitution."
      }

      -NonChapterHeading(List("Acknowledgements"))
      P {
        d"The chief acknowledgement to make is to my supervisor on this project, Dr Jamie Willis. "
        d"With difficulty, I’ll avoid hagiography, but suffice it to say that $Druckeryn would have been much harder to create without his enthusiasm, guidance, and depth of Scala knowledge and sorcery which borders on confounding. "
        d"I believe $Druckeryn had no problems for which he was unable to contribute to the solution."
      }
      P {
        d"Professor Björn Regnell of Lund University deserves credit for producing the easiest working implementation of the Expression Problem in Scala that could be found, which enabled the extensive mathematical typesetting syntax in $Druckeryn. "
      }
      P {
        d"None of where I am today would have been possible without the support of my family and my parents. "
        d"Thank you for helping my journey through life and my path through university, and offering to proofread an essay that must look as much like witchcraft to you as a law book does to me."
      }
      P {
        d"I’d like to thank Raphi Samuels for developing the concept of semantic channels with me; and also for everything else."
      }
      P {
        d"Working alongside other students at Imperial College in the Computing course has greatly furthered my own knowledge and ability, and contribute in hundreds of ways seen and unseen to my degree overall and $Druckeryn in particular. "
        d"While there are too many to thank, my strongest thanks goes to: Tina Wang, Max Stupple, Naashiya Ali, Kristina Zimina, Ben Cackett, Mila Sager, Hazel Wright, Dylan Lapeyre, and Sophia Rekkers. "
        d"Students of other departments particularly deserving of thanks are Atlas Venardos, Laura Hollister, Simran Patel and Jamie Carr."
      }
      P {
        d"I’d be remiss to not mention the namesake for $Druckeryn: the fictional typesetter Magdalene Druckeryn from Obsidian Entertainment’s ${it("Pentiment")}, a video game with deeply witty writing and an extensive empathy for the small figures of history, both good and evil. "
      }
      P {
        d"And last but not least, any thanks from my time at Imperial would be grossly incomplete without mention of the Imperial College Sea Shanty Society. "
        d"No particular members will be named here, as this section should be kept to a single page, and they know who they are. "
        d"Before this essay is submitted, I will have given four separate toasts to the group: I hope in this case a simple ‘thank you’ will suffice."
      }
    }
