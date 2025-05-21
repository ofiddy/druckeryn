package druckeryn.examples.mastersThesis

import druckeryn.examples.mastersThesis.mastersExample.ManuscriptType
import druckeryn.examples.mastersThesis.mastersExample.TotalElements
import druckeryn.documentStructure.BookElements.WithFormatting
import druckeryn.font.Fonts.FontWeightCommands

object MastersCore2:
  def Core2(using m: ManuscriptType): ManuscriptType =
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
      Chapter("Typesetting as Functions")
      P {
        d"The process of setting a work, semantically annotated with markup or $Druckeryn objects, is simply transformation: but as in war, the simplest thing is very difficult. "
        d"Purely functional languages encourage a style of program where functions that are defined as plainly as possible are composed to a multiplicatively great effect. "
        d"However, setting works to traditional media (such as pages in a book) defies plain controls or results. "
        d"It involves a large number of parameters, some obvious (such as typeface or font size), some less obvious (the total permissible white space on a justified line), and a menagerie that lie somewhere on that scale. "
        d"Rather than a purely functional typesetting approach, $Druckeryn leverages Scala’s features to provide a ‘mostly’ functional approach. "
        d"It allows for the composition of typesetting functions while enabling easy definitions. "
        d"Many of the features and concepts are designed for setting as a generic problem, and the next two chapters will apply the principles and constructions in this chapter to the specific cases $pdf or $html."
      }
      P {
        d"In the previous chapter, we constructed a $Manuscript. "
        d"The process of turning that into one or more Semantic Channels will now be explored."
      }

      def tA = code("A")
      def tW = code("W")
      def fString = code("FormattedString")

      Section("Functional Formulation")
      P {
        d"A $Druckeryn setting function can feasibly take any form, being a map from a list of $Manuscript elements to a Semantic Channel. "
        d"However, there is a specific approach that was used in $Druckeryn’s provided functions, for which a DSL was provided to facilitate. "
        d"Various functions, each handling a subset of a $Manuscript’s elements, are ${code("fold")}ed over the list of contents. "
        d"Union extensions make use of their predecessor’s setting functions, as well as user- or library-provided functions for setting the elements a specific instances has been instantiated with, combining each partial function into a full-domain function."
      }
      P {
        d"The prototypical $Druckeryn setting function operating on a ${code("Manuscript[A]")} is a function of type ${code("(W, A) => W")}. "
        d"${code("A")} is the type of possible elements inside of a $Manuscript. "
        d"$tW is the ${em("Writehead")} type. "
        d"Almost every setting function is a grand pattern match in Scala. "
        d"As the majority of the contents an author would want to set is text, these functions are frequently recursive. "
        d"A semantic element will get converted to a textual and formatting representation, and then the function is called again on those."
      }
      P {
        d"A writehead is an object that implements multiple traits, each one providing another small piece of functionality. "
        d"The functionality required is dependent on both the output target and the nature of the input. "
        d"A writehead aimed at outputting to $pdf will implement the ${code("CodexStyleWriteHead")}, storing information on styling and providing methods to alter it when styling certain elements. "
        d"If a chapter should be styled with automatically generated numbers, it will require a ${code("ManuscriptContentsWriteHead")} to allow a function to query all other elements, allowing a determination of how many chapters have preceded it — "
        d"the requirement is independent of target medium, and unnecessary if that stylistic feature isn’t in demand in any case."
      }
      P {
        d"Writeheads can be created to fulfill the specific purposes of specific setting challenges. "
        d"Due to the structure of $Druckeryn’s provided setting functions, additional writehead constraints and requirements can be introduced to the typesetting process when defining functions. "
        d"The traits provided in $Druckeryn are those that were required for its own typesetting challenges. "
        d"We will meet them each in turn while discussing their design philosophies."
      }

      SubSection("Using your Writehead")
      P {
        d"Each writehead trait asks for a small number of methods to be implemented. "
        d"Generally, each trait shepherds a single value, providing methods to access it and change it. "
        d"Greater functionality, and eventually an easy-to-use DSL, is then composed from those operational atoms. "
        d"Whenever a setting function requires a new writehead, it means a new class must be created implementing all required writeheads. "
        d"By keeping the required operations light, and then combining them into complex operations within the trait, the pain of this is minimised."
      }
      P {
        d"The "
      }
    }
