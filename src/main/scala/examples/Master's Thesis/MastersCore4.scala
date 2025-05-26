package druckeryn.examples.mastersThesis

import druckeryn.examples.mastersThesis.mastersExample.ManuscriptType
import druckeryn.examples.mastersThesis.mastersExample.TotalElements
import druckeryn.documentStructure.BookElements.WithFormatting
import druckeryn.font.Fonts.FontWeightCommands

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
        d"One notable exceptional divergence is the lack of styling objects for $Manuscript elements, as in the ${code("CodexStyleWriteHead")}. "
        d"Such a construct could very easily be added to any setting that mirrors ${code("Codex")} output, and so it is not very interesting to implement it: "
        d"the compromises that the developer is forced to make are more interesting to review than the effortless similarities. "
      }
      P {
        d"Elements in $pdf output are more-or-less ${code("unordered")}: they are glyphs on a page, given semantic meaning and order by reading rules and cultural convention. "
        d"Each individual glyph and graphical element could be rendered out of order, and as long as the positions were the same, the output document would be the same. "
        d"By contrast, $html is order- and structure-dependent. "
        d"Which $div contains what subchildren, and in what order they appear, is vitally important to the output document. "
        d"While $Manuscript’s contain a similar structure through Plates, the ${code("Codex")} output does not: this is an important divergence in the two target mediums. "
      }
      P {
        d"As a technical matter, I wanted a single $html file to correlate with a single ${code("Codex")} $pdf file. "
        d"This meant inlining all styles, rather than using a ${SmallCaps("CSS")} file, and embedding images instead of using external sources. "
        d"While there are practical reasons against this, it does emphasis the output as a single document, which can be portably shared as easily as a $pdf."
      }

      Section("ScalaTags")
      Section("Block Compilation Target")
      Section("Limitations")
      Section("Conclusion")
      P {
        d"Some real insight"
      }
    }
