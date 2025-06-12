package druckeryn.examples.mastersThesis

import druckeryn.examples.mastersThesis.mastersExample.ManuscriptType
import druckeryn.examples.mastersThesis.mastersExample.TotalElements
import druckeryn.documentStructure.BookElements.WithFormatting
import druckeryn.font.Fonts.FontWeightCommands
import druckeryn.examples.mastersCitations.latexLegacy
import druckeryn.examples.mastersCitations.wincompose
import druckeryn.examples.mastersThesis.mastersExample.LookupByTitle
import druckeryn.examples.mastersThesis.EvaluationSection.ShallowDSLsEvaluation
import druckeryn.examples.mastersThesis.mastersExample.CodeBlock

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
        d"Scala has numerous features that an internal DSL can take advantage of for the purposes of source text creation and typesetting. "
        d"$Druckeryn takes advantage of context functions and string interpolation to build a simple syntax for adding content to a manuscript. "
        d"Different manuscripts can themselves be easily defined and set up using union extension, allowing extensibility through permitting any kind of object to be included. "
        d"As all of Scala’s tools can be used within $Druckeryn, data from external sources can be added, or functions of any complexity defined to create a text: a strict type system allows these to be used simply and safely, without the obscure and unpredictable syntax of the external DSL-based typesetting systems looked at. "
        d"Scala is certainly legible and extensible enough to contribute to the creation of this essay, including many externally-defined objects. "
        d"$Druckeryn’s minimal syntax means it can also take advantage of other DSLs to create complex objects, as seen with the mathematics DSL which is packaged with $Druckeryn but does not have to be natively supported by its ${code("Manuscript")} classes."
      }
      P {
        d"This simplicity and legibility extends to the process of defining styling and typesetting itself. "
        d"Patterns were chosen that allow for setting functions and style transformations to be interpreted as English-language sentences. "
        d"A simple language of repeating symbols and patterns is provided for the most common typesetting tasks, empowering an author to define their own setting functions even without knowledge of the internal box-and-glue model. "
        d"Scala’s features, from basic constructs such as pattern matching to more advanced affordances such as type classes, are invaluable to achieving $Druckeryn’s syntax. "
        d"The internal but overridable implementation of the Knuth-Liang-Plass algorithms are powerful enough to represent a wide variety of possible documents, simplifying the process of unconventional stylings. "
        d"The ${code("Codex")} format can be used and transformed to permit a wide variety of stylistic effects, such as alternating page number locations or background page images, without such features having been explicitly provided in the language and instead relying on the overall extensibility of $Druckeryn’s designs. "
        d"The simple patterns of $Druckeryn’s setting functions can be re-used to easily define transformations from source texts to new mediums with appropriately defined models. "
      }
      P {
        d"However, $Druckeryn is not a perfect typesetting system, and while $Druckeryn’s simplicity would be impossible without Scala’s extremely permissive facilities, Scala is not a perfect language to embed a DSL in either. "
        d"When it comes to writing text without markup, the syntax necessary becomes a distraction, hampering legibility. "
        d"The work required for simple styling modifications is unwantedly high, even if the approach enables simplicity in more extensive customisation. "
        d"The internal notions of style are not complete: while they can be extended with more features with future development, the preferences for shallow over deep DSLs for defining styling changes (such as background graphics or indentation) is a more fundamental choice that hampers the ability to represent these styling choices in other media. "
        d"Scala’s idiosyncracies with summoning ${code("Typeable")} instances or overloading contextual functions also require more verbose and less legible syntax than is desired in many areas: this is an acceptable tradeoff given that the simplicity that is present would be impossible otherwise. "
        d"Such syntactic impositions largely relate to the setting or output stages of the process: the source text composition DSL, which is intended to be the main point of interaction for the user, is able to retain a very minimal syntax which makes the process of writing a text in $Druckeryn with type-safety and easy complexity still very simple, and makes the source text itself very legible."
      }
      // P {
      //   d"$Druckeryn set out to create a simple, legible, and highly extensible DSL hosted within Scala. "
      //   d"While the approach has morphed in unforeseen ways throughout the implementation, it has still achieved these aims soundly. "
      //   d"The interface it presents to the user in manuscript construction takes full advantage of being hosted in Scala, allowing for the safe construction of helper functions to smooth the composition process, and the ability to contain any possible semantically relevant object in a type-safe way. "
      //   d"The shallow DSL for constructing setting functions is precise without sacrificing power, and allows the developer to interface with the typesetting mechanisms at any level of required complexity to achieve certain tasks. "
      //   d"It can be easily extended to other mediums, while providing as standard powerful and convenient $pdf output. "
      //   d"Many of the tasks required for typesetting, from specifying individual objects to transforming entire pages, are achieved. "
      // }
      // P {
      //   d"It builds off of the most powerful aspects and influences of the other typesetting engines discussed here: "
      //   d"it implements $TeX’s algorithms for glyph layout to ensure visually appealing output and final documents; "
      //   d"similar to $LaTeX, the ${code("Book")} class provides a swath of common functionality and objects to aid a typical user in writing, while $Druckeryn can also use Scala code to simply extend itself with more constructs; "
      //   d"like SIL, there is complex page layout, as well as a simple syntax to pull most typesetting levers; "
      //   d"Scala’s strict type system and type classes were used to create ${SmallCaps("eqn")}-like mathematics typesetting. "
      //   d"$Druckeryn’s closest typesetting cousin is Typst: the fact it is hosted within Scala precludes the extremely minimal syntax. "
      //   d"Conversely, however, $Druckeryn allows for significantly more open and extensible typesetting of arbitrary objects to arbitrary targets, using Scala to provide functional typesetting more powerful than Typst’s affordances can provide."
      // }
      // P {
      //   d"However, $Druckeryn remains incomplete in several areas. "
      //   d"The highly-modifiable page layout system also precludes optimisations and greatly increases the difficulty of floating content and footnotes. "
      //   d"While multiple semantic channels are still powerful constructs, they were not able to provide the setting function simplicity that was hoped for. "
      //   d"Scala’s generic erasure and subsequent issues with its ${code("Typeable")} type class can lead to overcomplicated syntax in very common areas: for similar reasons, a less-than-purely-functional approach using setting classes was decided on in favour of a more predictable pure approach. "
      // }
      // P {
      //   d"However, thanks to its extensible approach, several of these issues can be mitigated somewhat. "
      //   d"Deficiencies introduced by external libraries could one day be replaced by future work and extensions without needing to modify $Druckeryn. "
      //   d"Where the syntax of $Druckeryn is insufficient to simplify complex tasks, Scala features such as extension methods allow for the writer of a source text to also act as the developer plugging those gaps. "
      //   d"Across its entire fibre, $Druckeryn has been built to facilitate complex extensions and transformations, allowing the library user to exert any degree of control they require using familiar Scala syntax: "
      //   d"such is the power of typesetting-as-functions."
      // }

      Section("Further Work")
      P {
        d"While this essay has explored the strengths and weaknesses of $Druckeryn with regards to its practical applications and development, there remain various areas of interest which could have more fundamental implications for the structure of the work. "
      }
      P {
        d"$html compilation as included in the library is not entirely complete. "
        d"It currently does not take advantage of many of the format’s most powerful features, such as hyperlinking to sections within the page. "
        d"As well as maturing that particular setting target, there are other formats in need of being included. "
        d"Compiling to $TeX code in particular would be very useful, given it is the ${it("lingua franca")} of the academic publishing world ${Cite(latexLegacy)}. "
        d"This may require the conversion of many operations in ${code("RichStringFormatting")} and ${code("ParagraphStyling")} to a deep DSL expression language, as the needs of different formats arise (as detailed in ${LookupByTitle(ShallowDSLsEvaluation)})."
      }
      P {
        d"One notable, almost glaring, omission from this essay so far is the lack of any form of text rewriting. In $Druckeryn, ’ and ' are distinct characters. "
        d"As mentioned previously, different substitutions are appropriate in different contexts, but at the moment $Druckeryn supports none of them by default. "
        d"There is a library of common Unicode characters (such as Greek symbols outside of maths mode), and Unicode characters can be used directly in strings, but no attempt has been made to make typing such characters easier within the bounds of the library. "
        d"The severity of this omission depends on the author’s workflow: the tool WinCompose ${Cite(wincompose)} was invaluable in the timely creation of this essay, for example, and so the loss of such a facility was not keenly felt. "
        d"Such text rewriting rules would have to be extensible, as with everything in $Druckeryn, to allow their creation in any language or context. "
        d"It is an open question as to when and where this text rewriting should be performed, and how to define functions that make use of it in a way that does not infringe on $Druckeryn’s current simplicity."
      }
      P {
        d"When “committing” text to be fully set, the current layout algorithms put text on a page, while sections within a page are considered an implementation detail. "
        d"It is possible that, while counterintuitive, greater functionality would be gained by approaching the challenge from the other direction: arranging set content into arbitrary sections, which a later method is capable of arranging into printable pages. "
        d"Such an approach may resolve the issues with floating content and footnotes, or it may sacrifice some of $Druckeryn’s present customisability, or be incompatible with certain requirements (e.g. ${code("KeepWith")}s): "
        d"in that case, the ideal approach would allow the author or developer to pick which page-assembly approach they require."
      }
      P {
        d"For $pdf typesetting and ${code("Book")} elements in particular, the provided styling objects are not final nor the best possible classes for the problem. "
        d"Discovery of what needs to be changed or tweaked would be an iterative process only capable through use of the elements. "
        d"One more general extension is full formalisation of a styling object as a specific type or class (or other Scala construct), allowing them to be easily produced for union-extended objects or other formats. "
        d"This would improve the ease of typesetting objects where they are intended to be re-used across multiple source texts, or for developing new target mediums."
      }
      // P {
      //   d"To improve usability, many of $Druckeryn’s DSLs can be expanded to provide more features. "
      //   d"Of particular interest would be the modification functions for writeheads. "
      //   d"Frequently these contain many chains of nested function modifications. "
      //   d"For instance, to change the colour of text, the following code may be used: "
      // }
      // CodeBlock {
      //   P { d"writehead changeFormatting (_ changeFont (_ withColour red))" }
      // }
      // P {
      //   d"While Scala’s function syntax makes this easy to read left-to-right, it is still unduly verbose. "
      //   d"It would be more ideal to provide ${code("withColour")} directly as a method on the writehead. "
      //   d"This can already be done in the trait: ${code("changeFormatting")} can be used to define ${code("changeFont")} and so on, and is itself defined in terms of ${code("withParagraphStyling")}; all without the developer needing to specify these methods in concrete trait implementations. "
      //   d"However, it would be more ideal if these methods could be generated and provided automatically, using Scala’s metaprogramming and annotations system. "
      //   d"Then as the ${code("Font")} type is expanded with new methods, the writeheads would become more powerful also. "
      // }
      P {
        d"There are more optimisations that can be undertaken to reduce the time it takes for $Druckeryn to produce a document. "
        d"Most of them relate to the ${code("breakIntoLines")} method implementing the Knuth-Liang-Plass algorithms: this essay has already covered the complexities in such an approach. "
        d"Other areas for possible optimisation relate to finding page numbers of certain elements. "
        d"No single feature in $Druckeryn is as responsible for execution time as this is: the process of searching a ${code("Codex")} for a specific element is expensive, and it necessitates setting a document a minimum of three times to confirm convergence and correctness (effectively tripling the time it takes to compile). "
        d"A more intelligent system would be able to detect whether insertion of page numbers causes adjacent lines to break or not, speeding up or entirely bypassing certain iterations of the algorithm; alternatively an observer-like pattern could be used to avoid the expensive search. "
        d"Similarly, dynamic programming could conceivably be used to prevent recalculating line breaks for paragraphs in the most common case (where all meaningful page content areas are of the same width). "
      }

      Section("Closing Comments")
      P {
        d"The advantages of a host language in general, and Scala in specific, have been shown to provide unique advantages when composing source texts and defining their typesetting."
        d"Scala itself introdues minimal syntactic troubles while providing the benefits of type safety and expressive DSL creation, resulting in a tool capable of setting long- and short-form content to a variety of mediums. "
        d"$Druckeryn’s approach is far from the only typesetting language that could conceivably be embedded within Scala and taking advantage of its features, but it intelligently uses Scala’s features to achieve the unique aim of being highly extensible while preserving as much simplicity as possible. "
      }
    }
