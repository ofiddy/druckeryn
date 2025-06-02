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
        d"Typesetting is the process of laying out a source text on a page. "
        d"Human typesetters and their automated equivalents decide what fonts to use, where in sentences to break lines, and how to arrange paragaphs, among a multitude of other visual tasks. "
        d"Typesetting engines are software that take a description of a source text annotated with style-defining markup, and automatically choose a visually pleasing and semantically functional layout. "
        d"Such engines usually aim to produce printable-on-paper output, frequently targeting the ${SmallCaps("pdf")} format. "
        d"However, the authors of source texts may also wish to have their work represented in other media, such as ${SmallCaps("html")} which is publishable online."
      }
      P {
        d"At least within the academic world, the standard typesetting engine targetting print is $LaTeX, derived from $TeX. "
        d"$TeX contains pioneering typesetting algorithms, and is especially potent for mathematics typesetting, while $LaTeX is more usually used as it abstracts this power behind useful semantic markup. "
        d"Other typesetting engines developed since, such as SIL and Typst, frequently present themselves as iterations upon $LaTeX. "
        d"These languages are external DSLs designed for typsetting, and each has various tradeoffs in their design and simplicity, ranging from their syntax design to the quality of error messages. "
        d"Most of these languages provide a macro sub-language to program them, but macro languages can be difficult to write and unpredictable in execution for complex tasks. "
        d"SIL allows editing the core Lua routines of its operation or creating new ones, while Typst provides a functional programming language allowing the author to affect the final output in more complex ways. "
      }
      P {
        d"As external DSLs, these languages are limited by the features their creators have decided to provide, binding the author to the limitations imposed by the language’s design. "
        d"An alternative approach would be an embedded (or internal) DSL within a more general host language. "
        d"This would provide the author with additional freedom and control over the final output and the intermediary transformations. "
        d"In a statically-typed language, there would also be additional safety that prevents certain classes of errors. "
        d"The obvious drawback is that these languages are not designed for typesetting, and the source text of a document described in such a host language may be unwieldy. "
        d"This disadvantage will be felt to different degrees in different host languages: with an appropriate choice, the disadvantages could be minimal."
      }
      P {
        d"$Druckeryn is a typesetting DSL embedded in Scala, designed to be highly extensible in terms of the content it can represent and the mediums it can output to. "
        d"Scala features, chiefly infix methods and context functions, contribute to making the syntax extremely legible, with small and shallow DSLs introduced at many points to simplify specific tasks such as formatting adjustment or mathematics typesetting. "
        d"Typesetting control is offered to the user through functional transformations; a library of patterns and transformations are supplied to make overwriting these processes or extending them to other media simple; and Scala’s own power and unique capabilities allow every aspect of $Druckeryn to be extended as a particular author or work demands. "
        d"The process for defining such an extension is explored, while $Druckeryn as standard also includes ${SmallCaps("pdf")} output. "
        d"The union extension pattern is explored to allow easily defining new semantic markup, a pattern that is woven throughtout $Druckeryn to enable type-safe and fast development of extensions and additional semantic content. "
        d"Pre-supplied objects containing some common semantic constructs, such as chapters or citations, are also contained."
      }
      P {
        d"The final syntax is simple and powerful enough to produce varied outputs where the power of a host language would be felt (such as external data input, or consistency across media), including this very essay. "
        d"While the power of Scala was fully taken advantage of, aspects of the language (such as typeability synthesis) imposed their own restrictions on the final output. "
        d"There remains work to be done in terms of simplifying the syntax, especially where only light modifications are required: some of these are constraints of external JVM libraries used by $Druckeryn, or imposed by reaching the edges of Scala’s powerful constructs. "
        d"However, $Druckeryn is a very potent typesetting language capable of being easily extended to support a variety of tasks and the creation of a variety of documents."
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
        d"While there are too many to thank, my strongest thanks goes to: Tina Wang, Max Stupple, Naashiya Ali, Kristina Zimina, Ben Cackett, Mila Sager, Hazel Wright, Dylan, and Sophia Rekkers. "
        d"Students of other departments particularly deserving of thanks are Atlas Venardos, Laura Hollister, Simran Patel, Jamie Carr and Simran Patel."
      }
      P {
        d"And last but not least, any thanks from my time at Imperial would be grossly incomplete without mention of the Imperial College Sea Shanty Society. "
        d"No particular members will be named here, as this section should be kept to a single page, and they know who they are. "
        d"Before this essay is submitted, I will have given four separate toasts to the group: I hope in this case a simple ‘thank you’ will suffice."
      }
    }
