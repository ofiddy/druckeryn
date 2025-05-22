package druckeryn.examples.mastersThesis

import druckeryn.examples.mastersThesis.mastersExample.ManuscriptType
import druckeryn.examples.mastersThesis.mastersExample.TotalElements
import druckeryn.documentStructure.BookElements.WithFormatting
import druckeryn.font.Fonts.FontWeightCommands
import scala.compiletime.ops.string
import druckeryn.examples.mastersThesis.mastersExample.CodeBlock
import druckeryn.documentStructure.BookElements.ParagraphStyleSetter
import druckeryn.typesettingConstructs.CommonIndents.allIndent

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
    def pts = code("PlainTextSource")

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

      SubSection("Thinking with your Writehead")
      P {
        d"Each writehead trait asks for a small number of methods to be implemented. "
        d"Generally, each trait shepherds a single value, providing methods to access it and change it. "
        d"Greater functionality, and eventually an easy-to-use DSL, is then composed from those operational atoms. "
        d"Whenever a setting function requires a new writehead, it means a new class must be created implementing all required writeheads. "
        d"By keeping the required operations light, and then combining them into complex operations within the trait, the pain of this is minimised. "
        d"Internally, every writehead implementation is simply a Scala case class, with the get method having the same name as a variable, and the set method simply using the autogenerated ${code("copy")} method. "
        d"Writehead traits are usually self-typed as ${Manuscript}s are, which will be omitted from their type signatures for clarity."
      }
      P {
        d"${code("ManuscriptContentsWriteHead")} is the simplest such trait, with implementation requiring only a ${code("getContents")} list of the total semantic contents of the work being set. "
        d"It is used by ${code("SectionTitle")}s to determine their numbering, or ${code("TableOfContent")}s to determine what the content they are tabulating actually is. "
        d"It could be extended to provide more methods on the list of contents, but in practice there is only one that is common, given the unknown nature of a $Manuscript’s contents. "
        d"${code("getExpandedContents")} recursively searches the shallow trees in a source text to get a flattened list of contents. "
        d"Elements in a $Manuscript implementing the trait ${code("HoldsOtherElements")} can be expanded in this way. "
        d"This allows, for instance, searching Plates or emphasised text for occurences of citations when generating a ${code("Bibliography")}."
      }
      P {
        d"Usually, a Writehead will be created for a certain specific output medium, and extended again as required. "
        d"The ${code("CodexStyleWriteHead")} is designed explicitly for setting to a ${code("Codex")}, a class that is $Druckeryn's in-built paginated representation. "
        d"It requests implementation of two traits’ getters and setters: a ${code("CodexStyle")} representing the current styling parameters; "
        d"and an ${code("Option[Codex]")} representing the results of the previous setting attempt. "
        d"The former is used for almost every element, providing parameters such as the current font, helper function lambdas for ${code("Book")} elements, and the conversion function from citation objects to ${fString}s. "
        d"The setter can be used to modify the setting of future elements: when beginning to set a ${code("BookList")}, it increases the margins so that every subsequent element appears indented. "
        d"The latter is used for location resolution for ${code("StringInpector")}s, for example used in determining page numbers of tracked objects. "
        d"Writeheads themselves can be extended for more specific purposes: the ${code("BookElementsWriteHead")} trait also defines a function to apply to the inlinable text inside an ${code("Emphasis")} function."
        d"Such a feature is not required when setting a non-${code("Book")} $Manuscript, nor when setting to $html (which has its own, semantically significant ${code("<em>")} tag to achieve parity). "
        d"${code("CodexStyleWriteHead")} is itself an extension of the ${code("ParagraphStyleWriteHead")} trait, providing a more limited selection of styling."
      }
      SubSection("Setting Function DSL")
      P {
        d"In a document composed of multiple paragraphs (or other such groupings of content, called ${em("Blocks")}), setting functions usually wish to either add to the current ‘working’ paragraph, or mark the working paragraph as finished, and add it to the list of other finished paragraphs. "
        d"Some considerations in this process are specific to putting a paragraph on a page (such as determining how much space to leave after it), while other possible operations are more generic (such as extracting the finished and unfinished paragraphs from another writehead but not affecting the original styling)."
      }
      P {
        d"The ${code("QueueAndWorkingWriteHead[Q, L]")} trait is one of the most powerful in $Druckeryn. "
        d"It contains a ${code("finishedBlocks: Queue[Q]")} and a ${code("workingBlock: List[L]")}, and specifies a getter for both and a single setter ${code("withNewContents")} that updates both states together. "
        d"From these elemental operations, it is able to provide a larger suite of functionality that greatly simplifies the creation of setting functions. "
        d"It itself can be extended again for more specific use cases."
      }

      def qaw = code("QueueAndWorkingWriteHead")
      def string = code("String")
      P {
        d"As if it were a list itself, $qaw provides a ${code(":+")} and ${code(":++")} method, updating the ${code("workingBlock")} list of current elements. "
        d"The process of adding a single inlinable element is very similar to a Scala programmer to adding any other kind of element to a list. "
        d"The setting rule for ${fString}s in the provided ${code("PlainTextSource[A] => Codex[A]")} function is simply “${code("case f: FormattedString => writehead :++ f.setAmong[A]")}”. "
        d"Similar methods also exist to add finished blocks to a writehead: ${code(
            ":#"
          )} and ${code(":##")} for ${code("Q")} and ${code("Iterable[Q]")} respectively. "
        d"The symbols were chosen as they appear similar to the more familiar ${code(":+")} methods present across Scala, but with a heavier shape for a usually-larger amount of content: or, a ${code("#")} looks like a ‘block’ of four ${code("+")}s. "
        d"${code(":#")} is predominantly used when a single element can generate an entire block: ${code("Image")} objects are one common case across both $pdf and $html setting, whereas setting to ${code(
            "Codex"
          )} liberally uses ${code(":#")} to add spacing (properly ${code("Glue")}, explored more in TODO)."
      }
      P {
        d"Inlinable elements and Plates, which impose a style on their contents that should not be reflected outside of them, appear commonly enough to warrant their own helper methods. Fortunately, both problems are very similar to each other. "
        d"${code("takingElementsFrom")} is another frequently used method: “${code(
            "wh1 takingElementsFrom wh2"
          )}” sets the block contents of ${code("wh1")} to be those of ${code("wh2")}, while leaving the styling unchanged. "
        d"It is used extensively when setting Plates, as styling transformations within Plates should not affect content outside. "
      }
      P {
        d"To determine the content inside of the Plate or element, the ${code("integrate")} method can be used. "
        d"Recall that setting functions tend to be of the form ${code("(W, A) => W")}. "
        d"To set all of the sub-elements, you simply need to ${code("fold")} over them using a writehead (which is exactly the same approach the overarching $Manuscript takes to set all of the top-level elements, too). "
        d"${code("integrate(e: Iterable[A])(f: A => W => W)")} allows an easy construction of such ${code("fold")}s. "
        d"The signature of ${code("f")} differs slightly from the setter’s construction, but it allows for more convenient function writing. "
        d"A proposed function for setting an ${code("Emphasis")} could look like:"
      }
      CodeBlock {
        P {
          d"val setter: (W, A) => A = ..."
        }
        P {
          d"val emphasisFunc: RichStringFormatting => RichStringFormatting = ..."
        }
        P {
          d"case Emphasis(text) =>"
        }
        Plate {
          -ParagraphStyleSetter(_.copy(indentationScheme = allIndent(12)))
          P {
            d"writeHead.changeFormatting(emphasisFunc)"
          }
          P {
            d".integrate(text)(e => setter(_, e))"
          }
        }
      }
      P {
        d"This proposed function changes the current formatting on the writehead to the stylistic function chosen for semantic emphasis, and then sets the remain context with this new styling. "
        d"${code("setter")} is a top-level setting function, responsible for orchestrating the typesetting of a single element. "
        d"The result of ${code("integrate")} will be a writehead with an updated working block: by being returned, it advances the progression in the list of $Manuscript elements."
      }
      P {
        d"The canny reader will have noticed that not only will the blocks be updated in the resultant writehead, but the style will as well. "
        d"All subsequent elements will be styled as if they were emphasised. "
        d"It is here that ${code("takingElementsFrom")} proves its use:"
      }
      CodeBlock {
        P {
          d"case Emphasis(text) =>"
        }
        Plate {
          -ParagraphStyleSetter(_.copy(indentationScheme = allIndent(12)))
          P {
            d"writeHead takingElementsFrom writeHead"
          }
          P {
            d".changeFormatting(emphasisFunc)"
          }
          P {
            d".integrate(text)(e => setter(_, e))"
          }
        }
      }
      P {
        d"This pattern appears throughout $Druckeryn setting cases frequently. "
        d"There are two points it is useful to notice that can lead to further simplification and generalisation. "
        d"The first is that, when transforming semantic elements to other elements, the developer almost always want to use the same single top-level setting function. "
        d"This means ${code("e => setter(_, e)")} is the same function in all cases. "
        d"${code("QueueAndWorkingWriteHead")} provides a method ${code("thenSet : Iterable[A] => (A => W => W) ?=> W")}. "
        d"This is similar to ${code("integrate")}, but the setting function is contextual. "
        d"${code("thenSet")} reduces the repetition, and is also unary, allowing Scala’s infix notation to be used:"
      }
      CodeBlock {
        P {
          d"case Emphasis(text) =>"
        }
        Plate {
          -ParagraphStyleSetter(_.copy(indentationScheme = allIndent(12)))
          P {
            d"writeHead takingElementsFrom writeHead changeFormatting emphasisFunc thenSet text"
          }
        }
      }
      P {
        d"The second break in the armour is the repetition of ${code("writeHead")}, meaning the entire construction is actually a function on only one writehead, not two. "
        d"$Druckeryn provides the symbolic ‘drill’ operator ${code("=<=")}, which accepts a function ${code("W => W")}, and returns “${code("wh takingElementsFrom f(wh)")}”. "
        d"Using Scala’s underscore syntax for quickly creating lambda functions, the above rule can be rewriten as:"
      }
      CodeBlock {
        P {
          d"case Emphasis(text) =>"
        }
        Plate {
          -ParagraphStyleSetter(_.copy(indentationScheme = allIndent(12)))
          P {
            d"writeHead =<= (_ changeFormatting emphasisFunc thenSet text)"
          }
        }
      }
      P {
        d"Most $Druckeryn rules use ${code("=<=")}, and can be simplified with ${code("thenSet")}. "
        d"Understanding both of these operators can greatly reinforce the legibility of setting rules."
      }

      def typeable = code("Typeable")
      def tE = code("E")

      Section("Typeable Scala Objects")
      P {
        d"One omission in the type signatures presented thus far is that there is a context bound on the types of elements that a $Manuscript can contain: "
        d"they must be ${code("Typeable")}. "
        d"Omitting the self type, $Manuscript’s definition is actually ${code("trait [A: Typeable] Manuscript[A]")}. "
        d"$typeable has been explored earlier in TODO, and its relevance to $Druckeryn will now be explained."
      }
      P {
        d"To allow an element ${code("E[A] >: A")} of a ${code("Manuscript[A]")} to contain other elements of type $tA, some Scala sleight-of-hand must be pulled. "
        d"Scala forbids ${code("type Combined = SomeElements | E[Combined]")} to be declared recursively. "
        d"Instead, throughout $Druckeryn, the following legerdemain is used:"
      }
      CodeBlock {
        P { d"sealed trait NewElements" }
        P {

          d"case class ConcreteElement[A](contents: List[A]) extends NewElements"
        }
        P { d"type CombinedElements = OldElements | NewElements" }
      }
      P {
        d"While provided DSL functions are careful to only add ${code("ConcreteElement[A]")} of the correct type, a $Manuscript will accept any ${code("ConcreteElement[?]")}. "
        d"This gap can easily be turned into error using ${code("unary_-")} addition. "
        d"A recursive setting function will be unable to deal with any potential non-$tA contents. "
        d"A setting function could conceivably be defined on explicit unions on all of ${code("NewElement")}’s subtypes, but in reality this bloats type signatures and is highly undesirable. "
      }
      P {
        d"Even if this were doable, Scala’s type erasure would lead to unsafe code being necessary when attempting to interact with these subelements. "
        d"Matching on ${code("ConcreteElement[A]")} is impossible under normal conditions. "
        d"A ${code("case ConcreteElement[?] =>")} would type its ${code("contents")} with an unknown type (usually rendered ${code("A$1")}), as a result. "
        d"Scala does provide an explicit ${code("asInstanceOf")} method to manually undo this erasure, but its use presents the familiar risks of casting."
      }
      P { d"$typeable is the solution — or at least most of it." }

      SubSection("Custome Typeability")
      P {
        d"$Druckeryn makes heavy use of union types through union extension, and intersection types infrequently in addition to this. "
        d"Scala’s $typeable system relies on synthesising $typeable instances from concrete types. "
        d"However, it is unable to synthesise these instances for a union type when one or more of these types is generic. "
        d"Despite a context bound ${code("[A: Typeable]")}, Scala will not synthesise a ${code("Typeable[A | String]")}, or a ${code("Typeable[A & String]")}. "
      }
      P {}
    }
