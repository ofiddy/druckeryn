package druckeryn.examples.mastersThesis

import druckeryn.examples.mastersThesis.mastersExample.ManuscriptType
import druckeryn.examples.mastersThesis.mastersExample.TotalElements
import druckeryn.documentStructure.BookElements.WithFormatting
import druckeryn.font.Fonts.FontWeightCommands
import scala.compiletime.ops.string
import druckeryn.examples.mastersThesis.mastersExample.CodeBlock
import druckeryn.documentStructure.BookElements.ParagraphStyleSetter
import druckeryn.typesettingConstructs.CommonIndents.allIndent
import druckeryn.examples.mastersThesis.mastersExample.LookupByTitle
import druckeryn.examples.mastersThesis.mastersExample.modifiedVerticalLayout
import druckeryn.examples.mastersThesis.mastersExample.typeableSection
import druckeryn.examples.mastersCitations.gangOfFour
import druckeryn.typesettingConstructs.paragraphOps
import druckeryn.documentStructure.BookElements.SectionTitle
import druckeryn.documentStructure.RichText.given_Conversion_String_StringAwaitingFormatting
import druckeryn.documentStructure.BookElements.SectionTitle.SECTION_LEVEL
import druckeryn.examples.mastersThesis.mastersExample.codeIndent
import druckeryn.examples.mastersThesis.MastersCore3.DslTransformationsSubSection

object MastersCore2:
  val TypeableScalaObjects =
    SectionTitle(SECTION_LEVEL)("Typeable Scala Objects")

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
        d"The process of setting a work, semantically annotated with markup or $Druckeryn objects, is simply a transformation: but in typesetting as in war, the simplest things are very difficult. "
        d"Purely functional languages encourage a style of program where functions that are defined as plainly as possible are composed to a multiplicatively great effect. "
        d"However, setting works to traditional media (such as pages in a book) defies plain controls or results. "
        d"It involves a large number of parameters, some obvious (such as typeface, or font size), some less obvious (the total permissible white space on a justified line), and a menagerie that lie somewhere on that scale. "
        d"Rather than a purely functional typesetting approach, $Druckeryn leverages Scala’s features to provide a ‘mostly’ functional approach. "
        d"It allows for the composition of typesetting functions while enabling easy definitions and modifications. "
        d"Many of the features and concepts are designed for setting as a generic problem, and the next two chapters will apply the principles and constructions in this chapter to the specific cases of $pdf or $html output."
      }
      P {
        d"In the previous chapter, we constructed a $Manuscript. "
        d"The process of turning that into one or more semantic channels will now be explored."
      }

      def tA = code("A")
      def tW = code("W")
      def fString = code("FormattedString")

      Section("Functional Formulation")
      P {
        d"A $Druckeryn setting function can feasibly take any form, being a map from a list of $Manuscript elements to a semantic channel. "
        d"However, there is a specific approach that was used in $Druckeryn’s provided functions, for which a DSL was provided to facilitate. "
        d"Various functions, each handling a subset of a $Manuscript’s elements, are ${code("fold")}ed over the list of contents. "
        d"Union extensions make use of their predecessor’s setting functions, as well as user- or library-provided functions for setting the elements a specific instance has been extended with."
      }
      P {
        d"The prototypical $Druckeryn setting function operating on a ${code("Manuscript[A]")} is a function of type “${code("(W, A) => W")}”. "
        d"${code("A")} is the type of possible elements inside of a $Manuscript. "
        d"Almost every setting function is a grand pattern match in Scala. "
        d"As the majority of the contents an author would want to set are usually text, these functions are frequently recursive: "
        d"a semantic element will get converted to a textual and formatting representation, and then the function is called again on those."
      }
      P {
        d"$tW is the ${em("Writehead")} type. "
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
        d"Internally, every writehead implementation is simply a Scala case class, with the ${code("get")} method having the same name as a variable, and the set method simply using the autogenerated ${code("copy")} method. "
        d"Writehead traits are usually self-typed just as ${Manuscript}s are, which will be omitted from their type signatures for clarity."
      }
      P {
        d"${code("ManuscriptContentsWriteHead[A]")} is the simplest such trait, with implementation requiring only a “${code("getContents: List[A]")}” list of the total semantic contents of the work being set. "
        d"It is used by ${code("SectionTitle")}s to determine their numbering, or ${code("TableOfContent")}s to determine what the content they are tabulating actually is. "
        d"It could be extended to provide more methods on the list of contents, but in practice there is only one that is common, given the unknown nature of a $Manuscript’s contents. "
        d"“${code("getExpandedContents: List[A]")}” recursively searches the shallow trees in a source text to get a flattened list of contents. "
        d"Elements in a $Manuscript implementing the trait ${code("HoldsOtherElements")} can be expanded in this way. "
        d"This allows, for instance, searching plates or emphasised text for occurences of citations when generating a ${code("Bibliography")}."
      }
      P {
        d"Usually, a Writehead will be created for a certain specific output medium, and extended again as required. "
        d"The ${code("ParagraphStyleWriteHead")} defines operations on an internal ${code("ParagraphStyling")}, used to track the current styling state when formatting code using a universal style interface. "
        d"An extension, ${code("CodexStyleWriteHead")}, is designed explicitly for setting to a ${code("Codex")}, a class that is $Druckeryn's in-built paginated representation. "
        d"It requests implementation of two members’ getters and setters: a ${code("CodexStyle")} representing the current styling parameters; "
        d"and an ${code("Option[Codex]")} representing the results of the previous setting attempt. "
        d"The former is used for almost every element, providing parameters such as the current font, helper function lambdas for ${code("Book")} elements, and the conversion function from citation objects to ${fString}s, as well as offering an implementation of the abstract style-changing methods its parent requires. "
        d"The setter can be used to modify the setting of future elements: when beginning to set a ${code("BookList")}, it increases the margins so that every subsequent element appears indented. "
        d"The previous setting attempt is used for location resolution for ${code("StringInpector")}s, for example used in determining page numbers of tracked objects. "
      }
      P {
        d"${code("ParagraphStyleWriteHead")} also allows for various styling transformations to be applied directly on a writehead. "
        d"Shallow DSLs exist to modify font details, string formatting, and other setting concerns. "
        d"Such DSLs can be accessed directly through the parent writehead through statements such as ${code("writehead withColour red")}. "
        d"Basic transformations are used throughout code examples in this chapter, and their applications to writeheads are explained in more detail in ${LookupByTitle(DslTransformationsSubSection)}."
      }
      P {
        d"Writeheads can quickly be made for specific purposes: the ${code("BookElementsWriteHead")} trait defines a function to apply to the inlinable text inside an ${code("Emphasis")} function. "
        d"Such a feature is not required when setting a non-${code("Book")} $Manuscript, nor when setting to $html (which has its own, semantically significant ${code("<em>")} tag to achieve parity). "
      }
      SubSection("Setting Function DSL")
      P {
        d"In a document composed of multiple paragraphs (or other such groupings of content, called ${em("Blocks")}), setting functions usually wish to either add to the current ‘working’ paragraph, or mark the working paragraph as finished, and add it to the list of other finished paragraphs. "
        d"Some considerations in this process are specific to putting a paragraph on a page (such as determining how much space to leave after it), while other possible operations are more generic (such as extracting the finished and unfinished paragraphs from another writehead but not affecting the original styling)."
      }
      P {
        d"The ${code("QueueAndWorkingWriteHead[Q, L]")} trait is one of the most powerful in $Druckeryn. "
        d"It contains a ${code("finishedBlocks: Queue[Q]")} and a ${code("workingBlock: List[L]")}, and specifies a getter for both and a single setter ${code("withNewContents(Queue[Q], List[L])")} that updates both states together. "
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
          )} liberally uses ${code(":#")} to add spacing (properly ${code("Glue")}, explored more in ${LookupByTitle(modifiedVerticalLayout)})."
      }
      P {
        d"Inlinable elements and plates, which impose a style on their contents that should not be reflected outside of them, appear commonly enough to warrant their own helper methods. Fortunately, both problems are very similar to each other. "
        d"${code("takingElementsFrom")} is another frequently used method: “${code(
            "wh1 takingElementsFrom wh2"
          )}” sets the block contents of ${code("wh1")} to be those of ${code("wh2")}, while leaving the styling unchanged. "
        d"It is used extensively when setting plates, as styling transformations within plates should not affect content outside. "
      }
      P {
        d"To determine the content inside of the plate or element, the ${code("integrate")} method can be used. "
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
        d"The result of ${code("integrate")} will be a writehead with an updated working block, now containing the set ${code("text")} elements with the desired emphasis styling applied."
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
            d"writeHead.takingElementsFrom(writeHead"
          }
          P {
            d".changeFormatting(emphasisFunc)"
          }
          P {
            d".integrate(text)(e => setter(_, e)))"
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

      -TypeableScalaObjects
      P {
        d"One omission in the type signatures presented thus far is that there is a context bound on the types of elements that a $Manuscript can contain: "
        d"they must be ${code("Typeable")}. "
        d"Omitting the self type, ${Manuscript}’s definition is actually ${code("trait [A: Typeable] Manuscript[A]")}. "
        d"$typeable has been explored earlier in ${LookupByTitle(typeableSection)}, and its relevance to $Druckeryn will now be explained."
      }
      P {
        d"To allow an element ${code("E[A] >: A")} of a ${code("Manuscript[A]")} to contain other elements of type $tA, some Scala sleight-of-hand must be pulled. "
        d"Scala forbids ${code("type Combined = SomeElements | E[Combined]")} to be declared recursively, with the compiler error “${code("illegal cyclic type reference: alias … refers back to the type itself")}”. "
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
        d"This mismatch can easily be turned into error using ${code("unary_-")} addition. "
        d"A recursive setting function will be unable to deal with any potential non-$tA contents. "
        d"A setting function could conceivably be defined on explicit unions on all of ${code("NewElement")}’s subtypes, but in reality this bloats type signatures and is highly undesirable. "
      }
      P {
        d"Even if this were doable, Scala’s type erasure would lead to unsafe code being necessary when attempting to interact with these subelements. "
        d"Matching on ${code("ConcreteElement[A]")} is impossible under normal conditions. "
        d"A “${code("case ConcreteElement[?] =>")}” pattern match would type its ${code("contents")} with an unknown type (usually rendered ${code("A$1")}) as a result. "
        d"Scala does provide an explicit ${code("asInstanceOf")} method to manually undo this erasure, but its use presents the familiar risks of casting."
      }
      P { d"$typeable is the solution — or at least most of it." }

      SubSection("Custom Typeability")
      P {
        d"$Druckeryn makes heavy use of union types through union extension, and intersection types infrequently in addition to this. "
        d"Scala’s $typeable system relies on synthesising $typeable instances from concrete types. "
        d"However, it is unable to synthesise these instances for a union type when one or more of these types is generic. "
        d"Despite a context bound ${code("[A: Typeable]")}, Scala will not synthesise a ${code("Typeable[A | String]")}, or a ${code("Typeable[A & String]")}. "
      }
      P {
        d"This presents a problem when extending $Manuscript. "
        d"“${code("class [A: Typeable] PlainTextSource[A] extends Manuscript[A | Elements]")}” will fail to compile, because even though $tA and ${code("Elements")} are typeable in isolation, $Manuscript expects a single type ${code("[A | Elements]")}. "
      }
      P {
        d"To resolve this, the ${code("druckeryn.util")} package provides some extension classes to aid in constructing a $typeable algebra: "
        d"${code("UnionTypeable[A, B] extends Typeable[A | B]")} and ${code("IntersectTypeable[A, B] extends Typeable[A & B]")}. "
        d"Each implements an ${code("unapply")} method defining their respective notions of typeability. "
      }
      P {
        d"Using these given tools, where ${code("Typeable[A | B]")} cannot be synthesised, the programmer can manually supply ${code("given Typeable[A | B] = UnionTypeable[A, B]")}. "
        d"This instance can be located by context functions or explicitly given to constructors as needed. "
        d"The ${code("UnionTypeable")} extension in particular is very helpful, due to the extreme prevalence of union extension through $Druckeryn. "
        d"If $tA or ${code("B")} is ${code("Nothing")}, the same package also supplies a simple ${code("Typeable[Nothing]")}, which fails to type any objects, which Scala will not automatically provide. "
        d"While it is unideal that this specification must be done manually, $Druckeryn provides tools to make it as light as possible."
      }
      P {
        d"In principle, any element that holds other elements would need its own type class implementation of $typeable. "
        d"In practice, because every such element also implements the ${code("HoldsOtherElements[A]")} trait, it is usually sufficient to supply ${code("Typeable[HoldsOtherElements[A]]")}, and then apply this. "
        d"This is implemented by $Druckeryn."
      }

      SubSection("Applying Typeability")
      P {
        d"Scala’s pattern matching has a curious relationship with developer-supplied $typeable instances. "
        d"When pattern matching, Scala will attempt to summon a $typeable instance: "
        d"if this step fails, it will not attempt to apply any user-supplied instances, and instead will mark the match as a victim of type erasure. "
        d"As $typeable defines an ${code("unapply")} method, meaning it can be used in a pattern match directly, the syntax to use circumvent this is familiar:"
      }
      CodeBlock {
        P { d"given aligned: Typeable[HoldsOtherElements[A]] = . . ." }
        P { d"case aligned(SectionTitle(l)) => (writeHead . . . )" }
        P { d"case _: SectionTitle[?] => writeHead" }
      }
      P {
        d"Alternatively, the user can perform the ${code("aligned")} check within a single match on ${code("SectionTitle[?]")}. "
      }
      P {
        d"Fortunately, while Scala will not summon user-supplied instances itself, it will still consider them when it comes to exhaustivity checking. "
        d"If only the ${code("match aligned(...)")} case above were supplied, the compiler would produce a well-heeded warning. "
        d"$Druckeryn ensures the type safety of the supplied elements as Scala forces the developer to explicitly guard against the possibility of type mismatch. "
        d"In almost all cases, the response to this will be to simply return the input writehead, perhaps also registering an error. "
        d"It is recommended to either perform the manual type check within a greater pattern match, or to supply the wildcard case immediately after the type-checked case, as a matter of future maintainability. "
      }

      Section("Setting Classes")
      P {
        d"One piece of the puzzle remains as to how $Druckeryn provides its default typesetting to a user. "
        d"How is one to access these functions? "
        d"Interfacing with this functionality is necessary, after all, for an author to exercise any significant self-determination over their styling, or to style specific elements or author-introduced types. "
      }
      P {
        d"Two assumptions about typical use are made. "
        d"The first is that extension of setting functions is more likely to be broad than deep. "
        d"A typical user may wish to override the setting of every possible element a ${code("Book")} can provide, but $Druckeryn assumes that this produced override is unlikely to then be used again. "
        d"It is much more unlikely for those possible re-uses to themselves be re-used. "
        d"A single layer of extension is considered likely, while a second or third is very unlikely. "
        d"The second is that most users will wish to override only the top-most orchestration of typesetting. "
        d"An author interacts with this to override pre-supplied setting functions with their own styling and to add entirely fresh settings. "
        d"These assumptions were used to develop an approach that prioritised legibility and extensibility over a purity of programming paradigm."
      }
      P {
        d"$Druckeryn’s typesetting methods are methods of a class, extended by a user to provide their own behaviour, eschewing a purely functional approach. "
        d"These setting classes are union extended in parallel with the $Manuscript classes they are intended to set. "
        d"In the case of ${code("Codex")} setting, the trait ${code("ManuscriptToCodex")} orchestrates setting a writehead to a ${code("Codex")}, and abstractly defines an ${code("hboxGenerator")} top-level function. "
        d"It is extended by the trait ${code("PlainTextSourceToCodex")}, which implements a method ${code("plainTextSourceGenerator")} capable of setting the elements that $Manuscript is union extended with. "
        d"The trait ${code("BookToCodex")} does the same. "
      }
      P {
        d"All of these traits leave the top-level function unimplemented. "
        d"It is here that an author can implement their own styling methods when specifying a concrete instance of these traits. "
        d"The trait structure means that that $Manuscript-specific setters can easily access the top-level orchestrator to set their sub-elements. "
        d"In addition, for ${code("BookConcrete[Nothing]")} instances (and other concrete classes based off of ${Manuscript}s), concrete ${code("BookToCodex")} instances are supplied. "
        d"$Druckeryn’s supplied instances simply specify the top-level orchestrator as the function they introduce for setting their new elements. "
        d"Attempting to set a ${code("BookManuscript[Something]")} will necessitate an author creating their own class to handle the additional elements. "
      }
      P {
        d"The clear alternative to this approach, and in fact the approach used in $Druckeryn during much of its development, is to achieve the same thing with pure function composition. "
        d"There were several reasons for the change in tack that justified a less pure approach. "
        d"The ability to override ‘earlier’ setting functions in the extended chain without needing to thread that change through a composed list of functions manually is nice power to have, but the reasons are not functional. "
        d"Instead, the reasons are primarily around legibility and author ease-of-use in the case where extensions are required. "
      }
      P {
        d"In a function composition approach, the author needs to define a function for top-level orchestration, and then call or define a function to begin the entire setting process. "
        d"This function may require finding the correct constructor for the needed writehead, or if a new function is created by $Druckeryn for each new level of necessity and extension, ensuring the correct function is used. "
        d"The possibility of mismatch is small, but present. "
        d"In addition, these functions frequently have unwieldy type signatures, as the single writehead they use is frequently the intersection of many ${code("WriteHead")} types. "
      }
      P {
        d"In a trait extension approach, the risk of a mismatch is minimised further: if extending ${code("BookToCodex")}, the author can be assured that they can use that trait’s writehead constructor and that trait’s ${code("Codex")} setting function unimpeded. "
        d"The unwieldy signatures are also reduced: they are present once, at the class’s definition, and then can freely be referred to by alias in the body of a class, for example within helper functions. "
        d"While irrelevant to the proper compiled functionality of $Druckeryn, this decision makes it significantly easier to quickly develop the styling of new and existing objects."
      }
      P {
        d"A frequent concern and pressing issue in any inheritance-dependent approach is that deep inheritance can confuse behaviour, or that multiple inheritance can cause ambiguity in operation. "
        d"Our assumptions come into play to assuage fears in this case, however. "
        d"Extensions to traits that only define new methods and functionality and that do not touch old functionality are safe: this classifies the majority of conceivable desired extensions. "
        d"The top-level setting method, the most important element of orchestration is untouched by the traits, not out of principle, but out of necessity, as the traits are generic over content types and cannot account for all possible input types. "
        d"Deep inheritance chains stemming from a concrete class that does implement this would threaten this predicate, but $Druckeryn assumes that such behaviour is unlikely: the author is more likely to extend an abstract trait than a deeply-extended extant concrete class. "
        d"Similarly, multiple inheritance is another extremely unlikely case. "
        d"It is dangerous if two inherited setting traits converge, both of which define a function with the same name or attempt to set the same type of element. "
        d"However, the structure of union inheritance discourages such situations from occurring."
      }
      P {
        d"$Druckeryn’s design and use case mitigate many of the problems that an inheritance-based approach could introduce, presenting a linear implementation of the Template Method pattern ${Cite(gangOfFour)}. "
        d"There is no perfect solution to these problems: the risks they pose are still present. "
        d"However, such possibilities are unlikely under $Druckeryn’s use assumptions. "
        d"The ease-of-use gained from such tradeoffs then make it significantly more palatable to use $Druckeryn to customise styling. "
      }
      P {
        d"Anecdotally, in the creation of this and other example documents, specifiying styling overrides was a dreaded step in the composition process, frequently requiring copying type signatures from pre-existing areas of $Druckeryn’s code. "
        d"The pattern was used first for ${html} setting, and I found the benefits of such an approach to be great enough that it became worth converting the entire  ${code("Codex")} setting process, already implemented, to this new pattern. "
        d"It became much faster and easier to specify small styling tweaks, or add custom elements to projects from scratch. "
        d"For a DSL, sacrificing some potential predictability in unlikely cases is a very worthy tradeoff for such a boon in use. "
      }

      Section("Complete Setting Framework")
      P {
        d"We now have seen enough to explain a theoretical setting framework from start to finish. "
        d"By way of example, lets consider a theoretical medium  ${code("Bulletin")} that is composed of ${fString}s in sequence within paragraph blocks. "
        d"In the event, this approach is not too far from the eventual $html setting functions. "
        d"The best way to see how each part plays is to observe the whole process in concert, as we set a ${code("BookConcrete[Nothing]")} to this new medium. "
      }
      SubSection("A Typesetting Function From Nothing")
      P {
        d"By default a $Manuscript contains no content, so our ${code("ManuscriptToBulletin")} trait is minimal. "
        d"It consists only of the top-level entry point function, and an abstract orchestration function:"
      }
      CodeBlock {
        P {
          d"trait ManuscriptToBulletin[A: Typeable,"
        }
        Plate {
          -ParagraphStyleSetter(_.copy(indentationScheme = allIndent(12)))
          P { d"W <: ManuscriptContentsWriteHead[A]" }
          P {
            d"& QueueAndWorkingWriteHead[List[FormattedString], FormattedString, W]]"
          }
          P {
            d"& ParagraphStyleWriteHead[W]]{"
          }
        }
        Plate {
          -ParagraphStyleSetter(_.copy(indentationScheme = allIndent(24)))
          P { d"def generateFString(wh: W, a: A): FormattedString" }
          P {
            d"def toBulletin(wh: W): Bulletin ="
          }
          Plate {
            -ParagraphStyleSetter(_.copy(indentationScheme = allIndent(36)))
            P { d"given (A => W => W) = e => generateFString(_, e)" }
            P { d"val wh2 = wh thenSet wh.getContents" }
            P {
              d"if wh2.workingBlock.isEmpty then wh2"
            }
            P { d"else wh2 :# wh.workingBlock" }
          }
        }
        P { d"}" }
      }
      P {
        d"We then extend this to the traits ${code("PlainTextToBulletin")} and ${code("BookToBulletin")} in turn. "
        d"Each one adds a function pattern matching on the known elements $tA can comprise of. "
        d"The simplest formatting rules emerge quickly:"
      }
      StartList {
        lb {
          d"The plain $fString is added directly:"
        }
        CodeBlock {
          P { d"case fs: FormattedString => wh :+ fs" }
        }
        lb {
          d"$string and ${code("StringAwaitingFormatting")} must be converted to a $fString. "
          d"$Druckeryn provides a simple extension method for that, assuming a known formatting: "
        }
        CodeBlock {
          P { d"case s: String => wh :+ (s <# wh.currentFormatting)" }
        }
        lb {
          d"${code("BreakElement")} ends the current block and causes the next to begin. "
          d"It is always good to protect against adding empty blocks, as this is usually unintended. "
          d"Let’s extend our ${code("W")} type with "
        }
        CodeBlock {
          P { d"def safe: W = if wh.workingBlock.isEmpty then wh" }
          Plate {
            -codeIndent(1)
            P { d"else wh :# workingBlock withWorkingElements Nil" }
          }
        }
        P {
          d"Then, we simply need "
          d"${code("case b: BreakElement => wh.safe")}."
        }
      }
      P {
        d"${code("Book")} elements are more complex: ${code("given tt: Typeable[HoldsOtherElements[A]]")} is assumed. "
        d"To illustrate other common approaches:"
      }
      StartList {
        lb {
          d"${code("WithFormatting")} makes use of the ${code("=<=")} operator: "
        }
        CodeBlock {
          P { d"case tt(wf @ WithFormatting(format)) =>" }
          Plate {
            -ParagraphStyleSetter(_ withIndent allIndent(12))
            P { d"wh =<= (_ changeFormatting format thenSet wf.subElems)" }
          }
        }
        lb {
          d"${code("BookPlate")} is very similar, despite potentially containing non-inlinable elements. "
          d"In fact, it is easier, proscribing no change in styling: "
        }
        CodeBlock {
          P { d"case tt(bp: BookPlate[A]) =>" }
          Plate {
            -ParagraphStyleSetter(_ withIndent allIndent(12))
            P { d"wh =<= (_ thenSet bp.subElems)" }
          }
        }
        lb {
          d"${code("CitationElement")} setting has multiple accepted outputs in academia, depending on the desired style. "
          d"For now, it will have only a number displayed, corresponding to order of appearance. "
          d"Remember that inlinable elements can contain citations, so we must use the expanded list. "
        }
        CodeBlock {
          P { d"case c: CitationElement =>" }
          Plate {
            -ParagraphStyleSetter(_ withIndent allIndent(12))
            P {
              d"val num = wh.getExpandContents.collect {  "
            }
            Plate {
              -ParagraphStyleSetter(_ withIndent allIndent(24));
              P { d"case c: CitationElement => c" }
            }
            P { d"}.distinct.indexOf(c)" }
            P { d"wh +: num.toString <# wh.getCurrentFormatting" }
          }
        }
        lb {
          d"${code("SectionTitle")}s of all levels will get treated equally for now: they will be printed bold relative to the rest of the text. "
        }
        CodeBlock {
          P { d"case tt(s: SectionTitle[A]) =>" }
          Plate {
            -ParagraphStyleSetter(_ withIndent allIndent(12))
            P {
              d"wh =<= (_ printed Bold thenSet s.subElems)"
            }
          }
        }
      }
      P {
        d"And so forth. "
        d"It is important to be reminded that ${code("thenSet")} is using the still-abstract top level function as a given argument. "
      }
      P {
        d"Once we have a class that will set a union extension from ${code("BookConcrete[A]")}, we must reify it to be capable of setting ${code("BookConcrete[Nothing]")} directly. "
        d"To this end, we can implement a class ${code("ConcreteBookToBulletin extends BookToBulletin[Nothing, BookToCodexWriteHead]")}. "
        d"${code("BookToCodexWriteHead")} is an existing writehead capable of setting significantly more complicated layout: it will suffice for our purposes (and save us implementing a writehead for this example). "
        d"${code("ConcreteBookToBulletin")} has the same possible elements as ${code("BookToBulletin[A, ?]")}, and so we simply make our orchestration function ${code("generateFString(wh, e) = bookElementsSetter(wh, e)")}. "
      }
      P {
        d"Now, given a ${code("Book")} called ${code("text")}, we can call ${code("BookToCodexWriteHead(text)")} to obtain our writehead. "
        d"From there, ${code("ConcreteBookToBulletin().toBulletin(writehead)")} obtains a fully set text."
      }
      SubSection("Custom Styling")
      P {
        d"“All section titles should only be marked by bolding text” may sound good in the moment, but practically ${code("SectionTitle")}s of different levels should be visually differentiated from each other. "
        d"Now, chapters and only chapters should be coloured blue, in addition to the previous styling. "
        d"All that requires modifying is the method ${code("generateFString")}, our top-level function. "
        d"Now it must pattern match on ${code("e")}, with the custom styling applying in certain cases:"
      }
      CodeBlock {
        P { d"override def generateFString(wh, e) = e match" }
        Plate {
          -ParagraphStyleSetter(_.copy(indentationScheme = allIndent(12)))
          P { d"case s @ SectionStyling(CHAPTER_LEVEL) =>" }
          Plate {
            -ParagraphStyleSetter(_.copy(indentationScheme = allIndent(24)))
            P {
              d"wh =<= (_.withColour(Color(0, 0, 205))"
            }
            Plate {
              -ParagraphStyleSetter(_ withIndent allIndent(36))
              P {
                d".integrate(s)(e => bookElementsSetter(_, e)))"
              }
            }
          }
          -ParagraphStyleSetter(_.copy(indentationScheme = allIndent(12)))
          P { d"case _ => bookElementsSetter(wh, e)" }
        }
      }
      P {
        d"Notice how this top level function is changing the styling but then using the already-defined ${code("bookElementsSetter")} to take advantage of the pre-existing setting procedure. "
      }
      SubSubSection("Style Levers")
      P {
        d"Such an approach is sufficient, but not quite the whole picture. "
        d"This will become clearer with the ${code("Codex")} example next chapter. "
      }
      P {
        d"In reality, there are a few common parameters for each semantic object that are far more likely to be changed than others. "
        d"Font, spacing, and indentation are all usually in this category. "
        d"It is ergonomic to provide an easier method of changing these parameters than rewriting a setting rule from base principles. "
        d"It is far more advisable to use a writehead with an object inside it that carries around styling information: "
        d"the original styling rule uses this data in its styling, and is accessed inside a block uisng the ${code("=<=")} operator. "
        d"${code("CodexStyleWriteHead")} does exactly this, extending ${code("ParagraphStyleWriteHead")}: it will become very familiar by the end of the next chapter."
      }
      SubSubSection("Precision Changes")
      P {
        d"It is common to want to style a single element, or a small set of elements, differently from others. "
        d"There are several ways to achieve this in $Druckeryn. "
        d"The most heavyweight, and generally least recommended, is to wrap that object in a new type introduced to the $Manuscript. "
      }
      P {
        d"The best pattern for setting a single element uniquely is to check (referential) equality to a certain variable in the pattern match: "
        d"${code("case e if e eq differentElem => …")} "
        d"$Druckeryn ensures ${code("unary_-")} returns the object added directly to facilitate this. "
        d"Sadly, due to scoping, ${code("val differentElem = -Something()")} does not work within a context function. "
        d"The variable can be declared outside, and then added to the $Manuscript with ${code("-differentElem")} if desired. "
        d"Alternatively, mutable variables or ${code("druckeryn.util")}’s ${code("SettableOnce")} can be used as well."
      }
      P {
        d"To change a set of elements in the same way, the same principle can be used. "
        d"An ${code("Iterable")} is created, and membership of it detected in the pattern match. "
        d"Mutable data structures present the most convenient syntax for doing this: ${code("mySet += -Something()")}. "
      }

      SubSection("New Types")
      P {
        d"Suppose the ${code("Bulletin")} library has updated, allowing us to represent the ${code("Equation[?]")} type directly. "
        d"Recall that, while provided by $Druckeryn, ${code("Equation[?]")} is not directly implemented in any of the provided $Manuscript extensions. "
        d"While styling functions are pre-provided for $pdf and $html, we are on our own for the ${code("Bulletin")} class, imaginary as it is. "
        d"Fortunately, addition is easy, requiring two changes:"
      }
      StartList {
        lb {
          d"${code("ConcreteBookToBulletin")} now extends ${code("BookToBulletin[Equation[?]]")}. "
          d"As we no longer match exactly the elements a ${code("Book")} can natively handle, we are forced to extend our top-level setting function."
        }
        lb {
          d"We add a case to ${code("generateFString")}. "
          d"As ${code("Equation[?]")} can be represented directly, we must only add it with ${code(":#")}, giving us: "
          d"${code("case e: Equation[?] => wh.safe :# e")}"
        }
      }
      P {
        d"And from nothing we have made a setting function for a variety of data types, overridden its behaviour in particular cases, and added entirely new types too."
      }

      Section("Conclusion: Typesetting as Mostly-Functions")
      P {
        d"This chapter introduced the structure that a typesetting-as-functions can take, and explored the DSL created by bundling minimal functionality into a few writehead traits. "
        d"It showed how to create a typesetting class for a new format, and explained why a class-based approach was eventually chosen as a design decision over a purely functional approach. "
        d"With this information, $pdf and $html output can now be explained, as well as $Druckeryn’s general extensibility seen at least in part."
      }
      P {
        d"Because $Druckeryn is hosted within a more powerful language, the user is not limited to the DSL provided. "
        d"Typically, a DSL serves to limit functionality as much as it provides it: a user can only interface with the functions and syntax programmed in. "
        d"In $Druckeryn, if the provided constructs, such as ${code("=<=")} are insufficient, the setter is free to program as arbitrary and complicated a typesetting process as they feel is necessary. "
        d"However, the provided functions make this task easier, and can even be used to make future reuse of exceptional cases simpler. "
      }
      P {
        d"The choice of Scala as a host language in particular is very felt when it comes to this part of the typesetting process. "
        d"The ability to define a largely-functional approach within the context of methods of a class is, as has been seen, core to $Druckeryn’s entire approach, lying at the cross-section of ease and power. "
        d"There are more specific features in play too. "
        d"Extension methods can be defined on writeheads to simplify repeated work that it is impossible to know the shape of in general. "
        d"The ${code(".safe")} method, to add a working block to the list of finished blocks, exists in some variation across both $pdf and $html setting processes. "
        d"Frustratingly, while the philosophy behind those methods is generic, the considerations are specific and vary between these cases. "
        d"Extension methods allow a simple syntax of a shallow DSL to be defined as the purpose arises: if the specifics are not handled elegantly, then they are at least handled. "
      }
      P {
        d"The only thing fit to be discussed in this chapter is the overall shape of a setting function: specific considerations apply only to a specific medium. "
        d"The knowledge and high-level ‘map’ of the processes expected can now be applied to a particularly troublesome case, "
        d"one with centuries of history, myriads of hidden mechanisms, and legions of carve-outs in the English language alone: "
        d"page typesetting."
      }
    }
