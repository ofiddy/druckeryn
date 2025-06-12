package druckeryn.examples.mastersThesis

import druckeryn.examples.mastersThesis.mastersExample.ManuscriptType
import druckeryn.examples.mastersThesis.mastersExample.TotalElements
import druckeryn.documentStructure.BookElements.WithFormatting
import druckeryn.font.Fonts.FontWeightCommands
import druckeryn.examples.mastersThesis.mastersExample.CodeBlock
import druckeryn.documentStructure.BookElements.ParagraphStyleSetter
import druckeryn.typesettingConstructs.CommonIndents.allIndent
import druckeryn.documentStructure.BookElements.Table
import druckeryn.documentStructure.BookElements.Row
import druckeryn.examples.mastersThesis.mastersExample.LookupByTitle
import druckeryn.examples.mastersThesis.mastersExample.evaluation_flaws
import druckeryn.examples.mastersCitations.googleFonts
import druckeryn.typesettingConstructs.paragraphOps

object MastersCore4:
  def Core4(using m: ManuscriptType): ManuscriptType =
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
      Chapter(mix"Extensible Manuscript Setting - $html")
      P {
        d"$Druckeryn aims to blend simplicity and extensibility. "
        d"Throughout the previous three chapters, idioms, concepts and constructs have been introduced to show how to simplify common and uncommon tasks at all levels of the typesetting process. "
        d"Extensibility is difficult to comprehensively demonstrate in such a piecemeal method. "
        d"The surest way to show it off is to develop an entirely new typesetting process making use of the pre-existing $Druckeryn concepts. "
        d"The chosen target for this extended typesetting is $html. "
        d"This chapter documents how this process was developed, and how it is currently structured in $Druckeryn."
      }

      def div = code("div")

      Section(mix"$html Constraints")
      P {
        d"There are meaningful differences between $html and $pdf typesetting beyond just their eventual purpose or viewing medium. "
        d"In addition, several self-imposed restrictions were in place to ensure the extended typesetting developed served as an accurate reflection of $Druckeryn’s approach and tools. "
        d"In a fully hosted DSL, a sufficiently determined user could create a mapping from any data structure to any other: "
        d"if they are unable to do so within the DSL’s bounds and framework, then they may as well not be interacting with the DSL at all."
      }
      P {
        d"Therefore, the process for setting from $Manuscript to $html (or more properly the ${code("GeneratedHtmlDoc")} that is then outputted as an $html file) should mirror the process for typesetting to a ${code("Codex")}. "
        d"The typesetting-as-functions approach should be recognisable, with methods and functions hosted within setting classes, and writeheads modified through existing idioms with new capabilities developed as appropriate. "
        d"A $Druckeryn user used to overriding and developing custom setting functions for $pdf should be able to take that knowledge and apply it to $html setting without learning an entirely new approach or paradigm. "
        d"One notable divergence is the lack of styling objects for $Manuscript elements, as in the ${code("CodexStyleWriteHead")}. "
        d"Such a construct could very easily be added to any setting that mirrors ${code("Codex")} output, and so it is not very interesting to implement it: "
        d"the compromises that the developer is forced to make are more interesting to review than the effortless similarities. "
      }
      P {
        d"Elements in $pdf output are more-or-less unordered: they are glyphs on a page, given semantic meaning and order by reading rules and cultural convention. "
        d"Each individual glyph and graphical element could be rendered out of order, and as long as the positions were the same, the output document would be the same. "
        d"By contrast, $html is order- and structure-dependent. "
        d"Which $div contains what subchildren, and in what order they appear, is vitally important to the output document. "
        d"While ${Manuscript}s contain a similar structure through plates, the ${code("Codex")} output does not: this is an important distinction between the two target media. "
      }
      P {
        d"As a technical matter, I wanted a single $html file to correlate with a single ${code("Codex")} $pdf file. "
        d"This meant inlining all styles, rather than using a ${SmallCaps("CSS")} file, and embedding images instead of using external sources. "
        d"While there are practical reasons against this, it does emphasise the output as a single document, which can be portably shared as easily as a $pdf."
      }

      Section("ScalaTags")
      P {
        d"The library used for internal $html representation is ScalaTags: to understand the incoming code snippets, it is useful to briefly understand its structure and syntax. "
      }
      P {
        d"In ScalaTags, every $html tag is represented by an object with an ${code("apply")} method defined, allowing the object to be used like a function. "
        d"Using the various helper functions and implementations of many $html features, a typical ScalaTags object definition can look like:"
      }
      CodeBlock {
        P { d"""div(marginRight := 5, textAlign := "justify")(""" }
        Plate {
          -ParagraphStyleSetter(_ withIndent allIndent(12))
          P { d"""h1("Big header!"),""" }
          P { d"""p(span("And some subtext."))""" }
        }
        P { d")" }
      }
      P {
        d"While this appears as a function with two sets of arguments, the first for styling and the second for content (and indeed many ScalaTags code fragments follow that precise structure), "
        d"it is in fact a $div being applied once, producing a $div with new styling, and then applying that $div again to produce one with new contents. "
        d"The above snippet could be rewritten with one application function or four. "
        d"Usefully, this means the styling of a $div can be modified after it has been styled or given contents by other functions. "
        d"This principle holds true for all elements within ScalaTags, as they are all the same type ${code("TypedTag[String]")}."
      }

      Section("Block Compilation Target")
      P {
        d"Before developing a setting function, the first step is to consider what is being set to: the intermediate semantic channel representation. "
        d"Because of the importance of $html’s nested structure, a new representation and semantic channel was specified: ${code("Blocked[A]")}. "
        d"The specific class that is targeted is the ${code("GeneratedHtmlDoc")} class, designed to mix $Druckeryn’s objects with ScalaTag’s $html representation. "
      }
      P {
        d"${code("GeneratedHtmlDoc[A]")} stores a list of ${code("FormattedBlock[A]")}s, which themselves store a list of elements or other ${code("FormattedBlock")}s, as well as a single ScalaTags element which all of the elements will be children of, and a ${code("ParagraphStyling")}. "
        d"Styling, such as font, background colour or padding, can be determined before the ${code("FormattedBlock")} is created or after, thanks to ScalaTags’s permissive syntax and operation."
      }
      P {
        d"A ${code("FormattedBlock[A]")}’s non-block elements are either ${code("A")} or a ${code(
            "TaggedElement[A]"
          )}: the latter stores a list of either ${code("A")}, or more ${code("TaggedElement[A]")}. "
        d"It is to be used when setting inlinable elements in sequence. "
      }
      P {
        d"The procedure for final output to a full ScalaTags tree can be easily determined from this structure, as it looks alike to an $html document already, albeit with a stronger distinction between block-level and inlinable elements. "
        d"In essence, it is: "
      }
      CodeBlock {
        P {
          d"blockToHtml(topLevel: TaggedType[String], block: FormattedBlock[A]) = "
        }
        Plate {
          -ParagraphStyleSetter(_ withIndent allIndent(12))
          P { d"val tag = block.htmlTag" }
          P {
            d"val tag2 = block.elements.foldLeft(tag)((tag, e) => elementToHtml(tag, e))"
          }
          P { d"topLevel(tag2)" }
        }
      }
      P {
        d"The ${code("elementToHtml")} function is very similar, and they are mutually recursive (as ${code("FormattedBlock")}s can contain their own type). "
      }
      P {
        d"As with $pdf output, the key elements that can be output directly are ${code("FormattedString")}s (represented using the ${code("span")} tag), and images (with their contents rendered in Base64). "
        d"The conversion from ${code("RichStringFormatting")} and ${code("ParagraphStyleSetter")} is largely manual matching from $Druckeryn’s notion of style to $html’s. "
        d"Of note is that a map is provided to map $Druckeryn’s fonts to their $html equivalents or near-neighbours, using Google Fonts as an online source ${Cite(googleFonts)}. "
        d"This mapping must be provided manually, but defaults are provided. "
        d"Fonts that fail to map are displayed as the default font, EB Garamond."
      }

      Section(mix"Setting Functions for $html")
      P {
        d"With our target established, the first step for $Druckeryn-like compilation is to determine what the types of our finished blocks and working block will be. "
        d"The target’s structure makes the options relatively clear: ${code("HtmlGeneratorWriteHead")} extends ${code(
            "QueueAndWorkingWriteHead"
          )} where ${code("Q")} is ${code("FormattedBlock")} and ${code("L")} is ${code("A | TaggedElement[A]")}, a subset of the type of a ${code("FormattedBlock[A]")}’s contents. "
        d"The transformation from working list to finished block is also clear: creating a ${code("FormattedBlock")} just requires an additional ${code("ParagraphStyling")}. "
        d"Thefore the ${code(".safe(using ParagraphStyling)")} method is provided, to represent ending the current working block and adding a new one. "
        d"When setting is complete, the ${code("Queue")} of finished blocks is simply taken and wrapped in the ${code("GeneratedHtmlDoc")}. "
      }
      P {
        d"With this setup complete, the setting approach now looks extremely similar between ${code("Codex")} and ${code("GeneratedHtmlDoc")}. "
        d"A setting class is created for $Manuscript, then extended for ${code("PlainTextSource")} and ${code("Book")} in turn. "
        d"Consider the setting function for a ${code(
            "wf: WithFormatting"
          )} in a ${code("Book")}-to-${code("Codex")} setting function: "
        d"“${code("writehead =<= (_ changeFormatting f thenSet wf.subElems)")}”. "
      }
      P {
        d"The $html setting code is exactly the same, character for character."
      }
      P {
        d"Some setting rules necessarily differ further. "
        d"${code("Image")} setting simply ${code(":#")}s an empty ${code("FormattedBlock")} with its $html tag set to be the completed image tag. "
        d"A desire to wrap ${code("SectionTitles")} in the appropriate $html heading tag led to the use of the pre-existing ${code("mapWorking")} function, similar to ${code("integrate")} but returning the produced working list directly: a simple lookup to obtain the correct tag from the level of the ${code("SectionTitle")} is enough to then wrap the construction in a ${code("FormattedBlock")}. "
      }
      P {
        d"Other rules change more dramatically. "
        d"${code("Emphasis")} objects, in ${code("Codex")} setting, have their contents extracted with the drill operator as has been seen frequently through $Druckeryn: "
        d"“${code("writehead =<= (_ changeFormatting (writehead.getEmphasisFunc) thenSet emphasis.subElems)")}”. "
        d"For $html setting, it is preferable to use the semantic ${code("<em>")} tag already present, necessitating another ${code("mapWorking")} call, then wrapped in a ${code("taggedElement")} along with the ${code("em")} from ScalaTags:"
      }
      CodeBlock {
        P { d"wh :+ TaggedElement(" }
        Plate {
          -ParagraphStyleSetter(_ withIndent allIndent(12))
          P { d"wh.mapWorking(emphasis.subElems)(e => htmlGenerator(_, e))," }
          P { d"em" }
        }
        P { d")" }
      }
      P {
        d"${code("ListBulletPoint")} also follows a similar pattern at the block level. "
      }
      P {
        d"Despite the different considerations and limitations on $html output when weighed against $pdf output, the syntax for setting them both is extremely familiar in $Druckeryn. "
        d"By defining an appropriate target data structure, and then the sufficient elementary operations in a writehead, the same syntax can be reused for what are, on their face, two very different typesetting tasks. "
        d"The differences between approaches are limited to only what is necessary, such as when the structure of an $html document must be interacted with. "
        d"However, for structure-agnostic elements, it is frequently possible to write setting functions for $html without even considering the output medium once the appropriate setup has been considered. "
        d"If $Druckeryn’s pre-provided DSL for setting, such as the ${code("=<=")} or ${code("mapWorking")} functions seen here, are insufficient, Scala’s features allow implementing such shortcuts as they are desired anyway through extension methods."
      }

      Section("Limitations")
      P {
        d"For testing extensibility, $html is a perfect example: it is very different in structure to ${code("Codex")} setting, without being algorithmically complex. "
        d"While admittedly lacking some features (repeating the style object pattern being the most notable), the entire setting algorithm as it stands was developed in a single day. "
        d"The structures and capacities built into $Druckeryn for the purpose of unstructured ${code("Codex")} setting proved more than capable for tackling almost all of the challenges of this different medium. "
      }
      P {
        d"However, there are some problems that were discovered, some of which have implications for the appropriate future design of $Druckeryn, and some of which are more intrinsic to the challenges posed by the differences between both media. "
      }
      P {
        d"Consider ${code("WithBackground")} and ${code("BorderAround")}. "
        d"The former sets the background of all future elements to the specified colour: the latter wraps a given plate in its formatting. "
        d"The former’s pattern is also present in ${code("ParagraphStyleSetter")}, while the latter’s appears in ${code("BookList")} and inlinable elements such as ${code("WithFormatting")}. "
        d"The former is an imperative instruction, while the latter is an encapsulated styling modification. "
      }
      P {
        d"This distinction is unimportant for $pdf setting, and so both objects are implemented in much the same way, by affecting the ${code("contentGraphicsFunc")} of the current ${code("ParagraphStyling")}. "
        d"However, because using ${code("contentGraphicsFunc")} is impossible with $html output of a necessarily unknown size, the difference in implementation became very important for $html. "
        d"${code("BorderAround")} was the simplest: its internal contents were set ignorant of their context, and then bundled in $div that has its styling set to match the parameters of the border. "
        d"This was possible because of the internal Plate, allowing the setting function to ‘look ahead’ and recursively set the intended elements. "
      }
      P {
        d"${code("WithBackground")} does not have this luxury: its setting function is unaware of the elements whose formatting it should be affecting. "
        d"It must operate by changing an element of a writehead, which can then be propagated to future elements. "
        d"Without the ability to use ${code("contentGraphicsFunc")}, the remaining option was to create a new member on a new writehead (integrated into the ${code("HtmlGeneratorWriteHead")}), which could be set. "
        d"While this styling member can then be propagated without much issue (an initial attempt required ${code("FormattedBlock")} to carry a background colour with it as well, but this was since removed), it is an extra burden that ${code("BorderAround")} does not require. "
      }
      P {
        d"It is possible that, in other media, the imperative element approach may yield benefits that an encapsulated element does not benefit from: alternatively, the encapsulated elements approach may always be at least as easy, if not more, than the other. "
        d"The implication from $html setting only is that $Druckeryn should favour ${code("BorderAround")}’s method and stay away from imperative styling. "
        d"There are practical reasons in the DSL, however, to avoid this. "
        d"Each plate (or similar) necessitates another set of curly braces and indentation in the source code (assuming good Scala style), cluttering the source. "
        d"This clutter is acceptable when Plates are used sparingly, but becomes more troublesome if every styling instruction now requires them. "
      }
      P {
        d"The structured reality of $html also poses issues for padding and margins. "
        d"In ${code("Codex")} setting, and all of $Druckeryn thus far, indentation and margins are relative to the page’s absolute border. "
        d"In $html, they are relative to the parent element. "
        d"A series of nested Plates in $Druckeryn, all with “${code("marginLeft = 8")}” will appear horizontally inline with each other in a $pdf. "
        d"That same structure, translated to $html, will see the elements instead get pushed progressively further and further right. "
        d"Calculation of the differences to maintain parity are possible, but once again require new modifications to the writehead: writing code to track margin levels is more complicated work than a library extender should have to undertake. "
        d"In that particular way, $Druckeryn is not as extensible as hoped."
      }
      // P {
      //   d"Indentation is also wholly incompatible with the $html approach. "
      //   d"Recall that $Druckeryn’s indentation is supplied by functions on a line number. "
      //   d"This is plainly unworkable in ${SmallCaps("css")}, as the number and breaking of lines is dependent on the viewing windows current size. "
      //   d"JavaScript methods to implement these functions dynamically could be synthesised by using Scala.js, but then that raises questions of compatibility with the JVM-restriced $pdf output. " // CITE SCALA.JS
      //   d"Alternatively, indentation could be reworked to function as text justification does: storing not a function, but instead a set enum of various common schemes. "
      //   d"However, this approach limits the possibilities and extensibility of $Druckeryn in further dimensions. "
      //   d"As it stands, indentation in $html is unimplemented."
      // }

      Section("Conclusion")
      P {
        d"$Druckeryn’s mechanisms and approaches allow a source $Manuscript to be translated to an entirely new, and structurally very different, medium by creating new setting functions, without modifying the original work at all. "
        d"These new functions are capable of looking very similar to previous setting functions, deviating only where necessary. "
        d"This is enabled by $Druckeryn’s powerful DSL and constructs. "
        d"However, it is not possible or simple to implement every single feature: the ‘universal notion of style’ defined earlier is difficult to apply to this instrinsically-structured medium. "
      }
      P {
        d"The ${code("Blocked")} semantic channel, created for this purpose, is instrinsically linked to $html output, and would be unsuitable for any other medium. "
        d"It was when developing the $html setting that the decision was made to abandon the already-struggling original idea of intermediary typesetting targets being able to then be set to other mediums: this is elaborated on more in ${LookupByTitle(evaluation_flaws)}. "
        d"However, having the intermediary stage still enables the adventurous author or library programmer to perform transformations on the ‘finished’ work to achieve desired effects. "
      }
      P {
        d"$html output is worth exploring, not only as an exploration of extensibility, but also because it is now part of $Druckeryn, just as $pdf setting is. "
        d"With an understanding of how every part of $Druckeryn works in concert, and an idea of how to extend its setting, the library’s extensibility, legibility and raw capability can now be properly evaluated in full."
      }
    }
