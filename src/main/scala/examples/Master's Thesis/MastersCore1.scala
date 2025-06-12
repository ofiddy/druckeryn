package druckeryn.examples.mastersThesis

import druckeryn.examples.mastersThesis.mastersExample.ManuscriptType
import druckeryn.examples.mastersThesis.mastersExample.CodeBlock
import druckeryn.documentStructure.BookElements.ParagraphStyleSetter
import druckeryn.typesettingConstructs.CommonIndents.allIndent
import druckeryn.documentStructure.BookElements.WithFormatting
import druckeryn.font.Fonts.FontWeightCommands
import druckeryn.examples.mastersThesis.mastersExample.TotalElements
import druckeryn.typesettingConstructs.InspectionElements.Track
import java.awt.print.Book
import druckeryn.maths.SettableEquations.Equation
import druckeryn.maths.TexPredefinedExpressions.-->
import druckeryn.maths.TexPredefinedExpressions.over
import druckeryn.maths.TexPredefinedSymbols.sum
import druckeryn.maths.TexPredefinedSymbols.x
import druckeryn.maths.TexPredefinedSymbols.Delta
import druckeryn.maths.TexPredefinedExpressions.+
import druckeryn.maths.TexPredefinedSymbols.unary_!
import druckeryn.maths.given
import druckeryn.maths.TexPredefinedExpressions.-
import druckeryn.maths.TexPredefinedSymbols.y
import druckeryn.maths.TexPredefinedExpressions.^
import druckeryn.maths.TexPredefinedSymbols.k
import druckeryn.maths.TexPredefinedExpressions.__
import druckeryn.maths.TexPredefinedSymbols.alpha
import druckeryn.maths.TexPredefinedExpressions.:=:
import druckeryn.maths.TexPredefinedSymbols.n
import druckeryn.maths.TexPredefinedSymbols.Z
import druckeryn.maths.TexPredefinedExpressions.__^
import druckeryn.maths.TexPredefinedExpressions./
import druckeryn.maths.TexPredefinedSymbols.parentheses
import druckeryn.maths.TexPredefinedSymbols.doubleLineAround
import druckeryn.font.presetFonts.Galdeano.galdeano_regular_face
import druckeryn.documentStructure.BookElements.SectionTitle
import druckeryn.examples.mastersThesis.mastersExample.LookupByTitle
import druckeryn.examples.mastersThesis.mastersExample.contextSection
import druckeryn.examples.mastersCitations.scalaTestCitation
import druckeryn.examples.mastersCitations.keentypeCitation
import druckeryn.examples.mastersCitations.bjornRegnellExpressionProblem
import druckeryn.examples.mastersThesis.MastersCore3.FormattingStringsAndStylingParagraphs
import druckeryn.typesettingConstructs.paragraphOps
import druckeryn.examples.mastersThesis.mastersExample.codeIndent
import druckeryn.examples.mastersThesis.MastersCore2.TypeableScalaObjects

object MastersCore1:
  def Core1(using
      m: ManuscriptType
  ): ManuscriptType =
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

    val bookSection = SectionTitle(2)(List(code("Book")))(using
      druckeryn.documentStructure.given_Typeable_HoldsOtherElements
    )

    > {

      def html = SmallCaps("html")
      def pdf = SmallCaps("pdf")

      Chapter("Writing Content")
      P {
        set"""In $Druckeryn, the key central construct is the ${em(
            "Manuscript"
          )}. """
        set"A Manuscript is the container for objects that represent the semantic content of the written text. "
        set"Functions transform Manuscripts to a variety of objects, each of which implements one or more Scala traits referred to as ${em("Semantic Channels")}. "
        set"Semantic Channel traits provide information and assurances about their contents, which can be taken advantage of by future transformations. "
        set"For instance, an object implementing ${code("Paginated")} has already typeset its contents in fixed positions on one or more pages, "
        set"while the ${code("Paragraphed")} trait implies only that the content is grouped according to various paragraphs, and that no prior layout beyond this has been performed. "
        set"Various output methods are supplied in $Druckeryn, each of which operates on different Semantic Channels. "
        set"${SmallCaps("pdf")} output requires a ${code("Paginated")} input text, while ${SmallCaps("html")} output uses a bespoke Semantic Channel ${code("Blocked")} to allow the previous stage to interact with future $html elements."
      }
      P {
        set"The author of a document will primarily interact with the provided Manuscript objects. "
        set"As both the primary user-facing segments of $Druckeryn and the first stage in the creation pipeline, they will be explored first."
      }

      def Manuscript = code("Manuscript")
      def pts = code("PlainTextSource")
      def book = code("Book")
      def tA = code("A")
      def tM = code("M")

      Section(mix"The Core ${b(code("Manuscript"))}")
      P {
        set"Manuscripts are implemented as extensions of the trait ${code("Manuscript[A, M <: Manuscript[A, M]]")}. "
        set"It is generic over two types: the content type ${code("A")} that signifies the possible types of objects that the manuscript can hold, "
        set"and ${code("M")}, the ${em("self type")}. "
        d"As $Manuscript is self-typed, methods of its subclasses will refer to the subclass’s type $tM, not the parent $Manuscript type."
      }
      P {
        set"At its most basic, a ${code("Manuscript[A, M]")} is a wrapper around a mutable list of ${tA}s. "
        set"The basic operations on a mutable list (in-place adding, removing, etc.) are available in the class. "
        set"It also provides a small number of methods and types that the $Druckeryn DSL is composed from:"
        StartList {
          lb {
            set"${code("def write: (M ?=> Unit) => M")} : "
            set"a method that executes a context function (explained in ${LookupByTitle(contextSection)}) with the $Manuscript as a given parameter. "
            set"It is through executing this function that the $Manuscript is populated with objects, and the source text is written in this function. "
            set"A $Druckeryn source text typically begins with ${code("manuscriptObject write { . . . }")}."
          }
          lb {
            set"${code("def > : (M ?=> Unit) => (M ?=> M)")} : the arrow method is used to define a context function that can be executed within the ${code("write")} function. "
            set"Without this method, Scala assumes the creation of context functions without explicit parameters is an error. "
            set"‘>’ is provided to simplify such functions, and make them more readable. "
            set"${code("> { . . . }")} is broadly equivalent to ${code("(m: M) ?=> m write { . . . }")}, while being shorter and more readable."
          }
          lb {
            set"${code("type Macro = M ?=> M")} : the type returned by the arrow method. "
            set"This allows for simpler definitions of context functions, such as in “${code("val EOP: Macro = > { . . . }")}”. "
            set"As with the arrow method itself, it is used to assure Scala's type system that you are defining a context function, and not missing a context parameter. "
            set"It is called ${code("Macro")} as such wrapped context functions are similar in concept to the macros found in other typesetting DSLs, and not because it is actually a Scala macro itself. "
          }
          lb {
            set"${code("def unary_- : M ?=> A")} : an extension method defined on $tA. "
            set"${code("unary_-")} is a specialised method within Scala that defines a prefix method ${code("-")}. "
            set"For an object ${code("a")}, ${code("-a")} is an alias for “${code("(m: M) ?=> m.add(a)")}”. "
            set"${code("unary_-")} is provided as the usual method to add an element to a $Manuscript."
          }
        }
      }
      SubSection("Union Extension")
      P {
        set"The $Manuscript trait is minimal: it is only useful when extended through a pattern here called ${em("Union Extension")}."
      }
      P {
        set"As $Manuscript is generic over ${code("[A, M <: Manuscript[A, M]]")}, it can be extended with the pattern ${code("class ExtendedManuscript extends Manuscript[SomeElements, ExtendedManuscript]")}. "
        set"This concrete class represents a source text where the possible elements are of type ${code("SomeElements")}. "
      }
      P {
        set"Another possible extension pattern, and the pattern predominantly used in $Druckeryn, is:. "
      }
      CodeBlock {
        P {
          d"class ExtendedManuscript2[A, EM2 <: ExtendedManuscript2[A, EM2]]"
        }
        Plate {
          -codeIndent(1)
          P { d"extends Manuscript[A | SomeElements, EM2]" }
        }
      }
      P {
        set"Instances of ${code("ExtendedManuscript2")} can contain elements of known concrete type ${code("SomeElements")} and elements of unknown generic type $tA. "
        set"${code("ExtendedManuscript2")} can itself be extended further, allowing the creation of chains of $Manuscript types, each one guaranteeing a greater range of possible contents. "
      }
      P {
        set"For instance, $Druckeryn provides the class $pts${code("[A, P <: PlainTextSource[A, P]]")}, which extends ${code("Manuscript[A | Elements, P]")}. "
        set"The class ${code("Book[A, B <: Book[A, B]]")} expands this further, adding more element types by extending ${code("PlainTextSource[A | BookElements, B]")}. "
        set"An additional ${code("class BookConcrete[A] extends Book[A , BookConcrete[A]]")} is provided to allow easy instantiation of $book objects. "
        set"Whatever types the author requires can be used in ${code("BookConcrete")}. "
        set"If they require no more types than those already guaranteed by the chain of union types, then they instantiate a ${code("BookConcrete[Nothing]")}, as no Scala classes can exist that are types of ${code("Nothing")}."
      }
      SubSection("Typical Content")
      P {
        set"This overall approach is best considered in the context of a simple example. "
        set"Consider the following example (with some types and imports removed for clarity): "
      }
      CodeBlock {
        P { set"val example = BookConcrete[Nothing]()" }
        P { set"""def libraryName: Macro = > { -"druckeryn" } """ }
        P { set"example write {" }
        Plate {
          -ParagraphStyleSetter(_ withIndent allIndent(12))
          P { set"""-"Welcome to the tutorial for """" }
          P { set"libraryName" }
          P {
            set"""-", a typesetting Domain-Specific Language package for Scala!""""
          }
          P { set"-BreakElement(0)" }
          P {
            set"""def chapter(s: String): Macro = > { -"==="; -s; -"===" } """
          }
          P { set"""chapter("Intro to Druckeryn") """ }
          P { set". . ." }
        }
        P { set"}" }
      }
      P {
        set"This example would modify ${code("example")}’s contents to contain the brief introductory diatribe. "
        set"The ${code("unary_-")} adds simple content, while functions produced by the arrow method are executed directly. "
        set"Content and code can be mixed, as seen with the ${code("def chapter")} method among the body of the text. "
        set"The $Druckeryn-provided functionality can be cleanly composed with regular Scala syntax to produce functions."
      }

      SubSection("Strengths and Weaknesses of the Contextual Approach")
      P {
        set"When designing the initial basis of how $Manuscript was to operate, the prioritisation of clean syntax led to a choice between two approaches. "
        set"What I term the ${em("contextual")} approach, using and composing Scala’s context functions, was the candidate eventually chosen. "
        set"The other possibility could be termed the ${em("composed application")} approach. "
        set"It takes advantage of Scala’s ${code("infix")} methods and its ability to define function application on any object to enable a plain syntax. "
      }
      P {
        set"A theoretical DSL using composed application could have a syntax similar to: ${code("text write chapter \"title\" + \"A sentence finished \" + \"across two spaces\" ")}. "
        set"""This is similar to ScalaTest’s syntax for composing tests: “${code(
            "result should have size 10"
          )}”, for instance ${Cite(scalaTestCitation)}. """
        set"Alternatively, it could have a syntax similar to ScalaTag’s syntax for building HTML elements: “${code("div(p(\"paragraph 1\"))(p(\"paragraph 2\"))")}” ${Cite(scalaTestCitation)}. "
      }
      P {
        set"There are two core reasons I did not choose composed application, a design decision which necessarily had to be made early. "
        set"The first is that Scala supports period- and bracket-less function application for unary infix functions only. "
        set"Postfix functions are available with an ${code("import")}, but are not always successfully detected by the compiler without bracketing. "
        set"Prefix functions are available only as four characters: ${code(
            "!"
          )}, ${code("-")}, ${code("+")}, ${code("~")}. "
        set"In addition, for all its freedom in method definition, Scala has an immutable operator precedence for infix methods. "
        set"Both of these factors impose rigidity on the possible syntax that can be predefined by $Druckeryn. "
        set"A user attempting to define their own syntax and functionality would also need to be aware of these rules. "
        set"Both issues can be overcome with appropriate bracketing, but this would lead to an amount of visual clutter that would harm legibility "
        set"(a factor that weighed against the ScalaTag approach, despite its greater freedom), as well as becoming untenable for long-form writing. "
        set"Composed application works very well for use cases in a constrained space, but presents unacceptable restrictions on an authoring syntax."
      }
      P {
        set"The contextual approach imposes its own different constraints, but these were easier to overcome. "
        set"The biggest syntactic necessity is some form of explicit operator to add content to the $Manuscript. "
        set"Ideally, quoted text in the statement position could be automatically added, but as the body of the text is a function, it is just “executed” with no side effect. "
        set"Scala's ‘given conversion’ system could convert any $tA into a ${code("Manuscript => A")} function: "
        set"however, the compiler forbids conversions to a context function ${code("Manuscript ?=> A")}, required to add an $tA in this approach. "
        set"${code("unary_-")} is provided as a minimal addition syntax as a workaround. "
        set"The consequence of this is that, to mix elements on the same line of source code, four characters are required (excluding whitespace): "
        set"“${code(mix""""end of 1${underlined("""";-"""")}start of 2"""")}”. "
        set"However, this heavyweight syntax can be overcome in the $book class (see ${LookupByTitle(bookSection)}). "
        set"The Scala compiler can usually detect simple elements missing their ${code("-")}, but not always."
      }
      P {
        set"While this addition method is a requirement, the tradeoff is the relative lack of restrictions. "
        set"Within context functions, arbitrary syntax is allowed, providing few restrictions on what functions can be defined by a user or by $Druckeryn. "
        set"For instance, the custom ${code("P")} context function used in this document can inspect the parent $Manuscript’s contents to determine whether it should indent itself or not, through entirely standard Scala code. "
        set"The main obstacle to this is Scala's context resolution system requiring explicit types, but the helper types provided by the $Manuscript object mitigate this issue. "
      }

      Section(
        mix"Extending ${boldCode("Manuscript")} with ${boldCode("PlainTextSource")}"
      )
      P {
        set"Through union extension, $pts permits a greater number of elements than $Manuscript, and $book more than $pts in turn, although both remain union extensible themselves. "
        set"$pts includes a ‘minimal set’ of utility objects required for styled output. "
        set"$book extends this with a greater number of semantically meaningful objects. "
        set"Both classes include functions and other classes to aid in setting source texts of that type to ${SmallCaps("pdf")}. "
        set"These classes exist as standard implementations to offer a more comprehensive initial toolkit to an author."
      }
      P {
        set"All three classes have a similar self-typing type signature. "
        set"For brevity, a construction like “${code("Book[A, B <: Book[A, B]] extending PlainTextSource[A, B]")}” will be shortened in this description to simply $book or ${code("Book[A]")}. "
      }
      def rsf = code("RichStringFormatting")
      def string = code("String")
      def fString = code("FormattedString")

      // BreakElement | String | StringInspector | Track |
      // FormattedString | StringAwaitingFormatting
      SubSection(pts)
      P {
        set"$pts extends $Manuscript, union extending it with Scala's regular ${code("String")} and the following types:"
      }
      StartList {
        lb {
          set"${code("BreakElement")} : "
          set"used to mark the end of one paragraph or semantically contiguous group of objects."
        }
        lb {
          set"${code("FormattedString")} : "
          set"a wrapper around a $string and a $rsf, used for layout. "
          set"$rsf contains information on fonts most importantly, as well as other typographic features (detailed in section ${LookupByTitle(FormattingStringsAndStylingParagraphs)}). "
          set"Within $Druckeryn, almost every object that can be evaluated to text does so by being first evaluated to a $fString."
        }
        lb {
          set"${code("StringAwaitingFormatting")} : "
          set"a similar wrapper around a $string and a function $rsf ${code("=>")} $rsf. "
          set"This allows setting a $string within its context: for instance, using the weight and size of the surrounding text but applying an italic style to its font. "
          set"Using $Druckeryn’s compressed syntax, this has the form “${code("""StringAwaitingFormatting("some text", _ printed Italic)""")}”."
        }
        lb {
          set"${code("StringInspector")} : "
          set"this object contains a function that processes a finished document (one extending a semantic channel), and returns a string. "
          set"This is required for document inspection more complex than simply inspecting the list of semantic elements (which any element can do at any time when being processed). "
          set"For instance, these are used to inspect paginated documents to find the page number of a specific element, or no page number if the document is not paginated. "
          set"That specific case is easily constructed with the ${code("PageNumberOf")} function, which provides a ${code("StringInspector")} tied to a particular object or a…"
        }
        lb {
          set"${code("Track")} : "
          set"a ‘blank’ object that never evaluates to any content on a page. "
          set"${code("Track")}s have two purposes: they can be ‘tracked’ by a ${code("StringInspector")} without interfering with the output, "
          set"or they can be placed between two elements to unpair their spacing, otherwise known as their ‘tracking’. "
          set"The code to produce an unkerned ‘A"; -Track(); set"V’ pair is "
          set"“${code("""-"A"; -Track(); -"V"""")}”."
        }
      }
      P {
        set"$pts provides no helper functions. It is intended as a more practical basis for a library extender to build off of when creating their own $Manuscript types: such as the more powerful and interesting $book class. "
      }

      -bookSection
      P {
        set"$pts is union extended again by $book, with a greater number of elements all extending the trait ${code("BookElements")}. "
        set"$book also includes many methods expanding on and working with the $Druckeryn DSL. "
      }
      P {
        set"These following types make use of the distinction between content that is ${em("inlinable")} (content that does not require itself to be on its own paragraph), and content that is not. "
        set"In $Druckeryn, inlinable elements are those that extend the ${code("InlinableElements")} trait. "
        set"$fString and ${code("StringAwaitingFormatting")}, already met, are inlinable, and the latter can be used with the identity function to wrap a $string. "
        set"Images and section headings are not inlinable, and cannot be rendered alongside other text. "
        d"Any element that can hold other elements, inlinable or otherwise, extends the ${code("HoldsOtherElements")} trait."
      }
      StartList {
        lb {
          set"${code("SectionTitle")} : "
          set"used to represent chapter, section, subsection, and any other partitioning titles or headings. "
          set"It contains an ${code("Int")} level, and inlinable content. "
          set"Level ascends as priority descends: chapters have a level of 1, sections have a level of 2, subsections have 3, and so on."
        }
        lb {
          set"${code("ParagraphStyleSetter")} : "
          set"changes the ${code("ParagraphStyling")} for all subsequent elements in the source text. "
          set"This is used to enforce styling within the semantics of the text, instead of leaving it to future formatting."
        }
        lb {
          set"${code("WithFormatting")} : "
          set"similar to ${code("StringAwaitingFormatting")}, it defines a $rsf transformation. "
          set"However it holds multiple inlinable elements, and is itself inlinable."
        }
        lb {
          set"${code("Emphasis")} : "
          set"as previously mentioned, different formatting is appropriate for semantically emphasising certain text, depending on the context. "
          set"This element signifies semantically that its inlinable content is emphasised, so that a later formatting stage which is aware of the context can select an appropriate method of signifying this. "
          set"It is emblematic of the appropriate pattern to follow when semantically signifying content that could change its appearance across different media."
        }
        lb {
          set"${code("CitationElement")} : "
          set"a wrapper around a seperately defined ${code("Citation")} type, used to cite sources inline. "
          set"It also contains an optional annotation that is added to the text of the citation, used in this document to specify page numbers in citations."
        }
        lb {
          set"${code("TableOfContents")} and ${code("Bibliography")} : "
          set"rather than requiring a function to generate these features as a combination of other semantic elements, they are provided directly. "
          set"As they are objects, no guarantee is provided or restriction enforced as to how they are laid out, and what chapters or citations are contained, until the setting stage."
        }
        lb {
          set"${code("Image")} : "
          set"a wrapper around a bitmap or ${SmallCaps("svg")} image, and a flag as to whether it should be rendered over or underneath other objects."
        }
        lb {
          set"${code("WithBackground")} : "
          set"similar to ${code("ParagraphStyleSetter")}, this specifies a coloured background for all subsequent elements."
        }
      }
      P {
        set"The previous elements either contain only inlinable content, or are standalone, containing a fixed amount of required data (e.g. ${code("Image")}). "
        set"The following elements all make use of ${em("Plates")}: segments of contents of a $Manuscript that are isolated within a certain object and therefore context. "
        set"For example, a ${code("ParagraphStyleSetter")} within a plate will only effect subsequent content within that plate. "
      }
      StartList {
        lb {
          set"${code("BookPlate")} : "
          set"the minimal implementation of the plate concept, containing just a ${code("List[A]")}. "
          set"It is used internally by the other objects in this list."
        }
        lb {
          set"${code("BookList")} and ${code("ListBulletpoint")} : "
          set"a wrapper around list items, and the list items themselves. "
          set"As with most things in $Druckeryn, it easily allows a future setting stage to ensure that the required formatting is consistently carried out (typically an alteration of the margins) while proscribing few of these changes within the semantic source."
        }
        P {
          set"Not all contents in a list need be in a ${code("ListBulletpoint")}. "
          set"This can be used to create the impression of a single bulleted item containing multiple paragraphs."
        }
        lb {
          set"${code("BorderAround")} : "
          set"used to specify an outline around content in the child plate."
        }
      }
      P {
        set"Plates are not a tool available only to the child classes of ${code("BookElement")}. "
        set"The ${code("Code")} class in this document used for code block examples makes use of them, despite being defined externally."
      }
      P {
        set"All ${code("BookElement")}s that contain other $Manuscript elements have a generic type $tA. "
        set"It is impossible in Scala to enfoce that a ${code("Book[A]")} contains only subelements with generic type ${code("[A | PlainTextElements | BookElements]")}, as this definition would be recursive. "
        set"The types of contents are generated correctly when using the DSL methods provided by $book, and Scala's type system forces the developer to ensure that typechecking is carried out (as seen in ${LookupByTitle(TypeableScalaObjects)})."
      }

      val simplyAddingComplexContents =
        SubSection("Simply Adding Complex Contents")
      P {
        set"The $book class contains a large number of helper methods, providing a shallow part of the DSL to aid in composition. "
        set"Some of these are simply aliases that add preset elements: "
        set"${code("NoIndent")} adds a specific ${code("ParagraphStyleSetter")}, for instance, as does ${code("JustifiedText")}. "
        set"${code("VectorImageFromString")} parses and then adds an ${code("Image")} object, and equivalents for filepaths also exist."
      }
      P {
        set"Inlinable elements have their own helpers, such as ${code("em(. . .)")} to quickly create an ${code("Emphasis")} object. "
        set"To facilitate nesting, most of these are not context functions, so should be added directly (${code("-em(…)")}). "
        set"The unique formatting of $TeX and $Druckeryn is achieved in a similar way."
      }
      P {
        set"Of more interest are the plating functions, which create ${code("BookPlate")} objects or its wrappers. "
        set"They take in a self-typed ${code("Book ?=> Book")} context function: the same type as the entire text. "
        set"The root ${code("Plate")} function saves the $Manuscript’s current contents, executes the context function, then saves the newly-set elements into a ${code("List")} from which a ${code("BookPlate")} is generated. "
        set"It can be thought of as including and isolating the contents of an entire other $Manuscript. "
        set"Other plating functions perform the same action, taking the generated ${code("BookPlate")} and then modifying and / or adding it to their own object. "
        set"As ${code("BookPlate")}s are generic over the same $tA that ${code("Book[A]")} is, they are not limited to the known elements of $book. "
      }
      P {
        set"Plating functions are very useful for guaranteeing properties of long-form writing. For instance: "
      }
      CodeBlock {
        P { set"interiorDeathStar write {" }
        Plate {
          -ParagraphStyleSetter(_ withIndent allIndent(12))
          P { set"""P {""" }
          Plate {
            -ParagraphStyleSetter(_ withIndent allIndent(24))
            P { set"""-"Fear will keep the local systems in line. """" }
            P { set"""-"Fear of this battle station!"""" }
          }
          P { set"}" }
          P { set"""P {""" }
          Plate {
            -ParagraphStyleSetter(_ withIndent allIndent(24))
            P { set"-ParagraphStyleSetter(_ printed Bold)" }
            P { set"""-"And what of the rebellion?"""" }
          }
          P { set"}" }
          P { set"""-em("Director's Notes:")""" }
          P { set"""StartList {""" }
          Plate {
            -ParagraphStyleSetter(_ withIndent allIndent(24))
            P { set"""lb {""" }
            Plate {
              -ParagraphStyleSetter(_ withIndent allIndent(36))
              P {
                set"""-"Ensure that ~8 actors remain: the extras should have filed out for this private meeting." """
              }
            }
            P { set"""}""" }
            P { set"""lb {""" }
            Plate {
              -ParagraphStyleSetter(_ withIndent allIndent(36))
              P {
                set"""-"‘Fear of this battle station’ should be said with a level of ignorance and unearned confidence." """
              }
            }
            P { set"""}""" }
          }
          P { set"}" }
        }
        P { set"}" }
      }
      P {
        set"The ${code("P")} plating function ensures that its content is properly ${code("P")}aragraphed, inserting a ${code("BreakElement")} if one is not specified. "
        set"This allows the author to model their work as a series of paragraphs, rather than a linear stream of text interrupted with line-break markers. "
        set"It also isolates style changes, such as the bolding in the second paragraph. "
        set"In this essay, all paragraphs are wrapped in ${code("P {…}")} blocks. "
        set"This is especially convenient as, in $Druckeryn, it is frequently convenient to split the code for a single output line across multiple source lines."
      }
      P {
        set"The ${code("lb")} plate produces an isolated ${code(
            "ListBulletpoint"
          )}, while ${code("StartList")} is its own plate producing a ${code("BookList")}. "
        set"${code("lb")} is a context function that requires a type provided by ${code("StartList")}, ensuring that is is not mistakenly used outside of the proper context. "
      }

      SubSubSection("Mixing Inline Elements")
      P {
        set"One problem in $Druckeryn’s development was that attempting to mix functions and inlinable variables with strings gives rise to awkward syntax. "
        set"For instance, to set “${it("italic fonts")}, ${b("bolded fonts")}, ${underlined(
            "underlining the text"
          )}, or doing ${it(b(underlined("any combination thereof")))}”, "
        set"the following $Druckeryn source was needed: "
      }
      CodeBlock {
        P { set"""-it("italic fonts, "); -b("bolded fonts, ")""" }
        P { set"""-underlined("underlining the text"); -", or doing """" }
        P { set"""-it(b(underlined("any combination thereof")))""" }
      }
      P {
        set"The ‘swap’ from unstyled text to the shortest function shorthand ${code(
            "b"
          )} requires seven characters: ${underlined(code("…\"; -b(\"…"))} (and a ${code(");")} at the end) "
        set"This was long and difficult to quickly read, with the syntax characters being an uncomfortanly large proportion of the source code needed to produce the text. "
        set"This combination also doesn’t play nicely with many IDEs, with them inserting linebreaks to prevent source lines becoming too long. "
        set"This degraded the experience especially when attempting to insert small inline variables. "
        set"Each addition of $Druckeryn required the source “${code("""…"; -Druckeryn; -"…""")}”, an unwieldy metaphor that additionally obscures from a quick glance "
        set"how much whitespace has been left on either side of the idiom within the regularly-set text. "
        set"This had dire implications for $Druckeryn’s legibility. "
      }
      P {
        set"The solution was realised by considering a similar problem within Scala itself: combining strings. "
        set"A naïve string combination looks like “${code(""""text1 " + obj1.toString + " " + (1 + 2).toString + " text2"""")}”. "
        set"However, Scala provides ${em("string interpolation")}, a special syntax for strings allowing the following, more compact rewriting: "
        set"“${code("""s"text1 $obj1 ${1 + 2}" text2""")}”. "
        set"Variables can be directly inlined and have their ${code("toString")} method called directly, while expressions are surrounded in braces."
      }
      P {
        set"While the syntax is particular to the $string object, the functionality is not. "
        set"The above construction is converted to a ${code("StringContext")} object, on which the method ${code("s")} is called. " // TODO: DEFINITION IN SCALA N---?
        set"By default, these methods take $string as both input and output, but the developer can define their own string interpolation methods taking any type as input and any other as output."
      }
      P {
        set"$book defines the ${code("set")} and ${code("mix")} extensions to ${code("StringContext")}. "
        set"These methods greatly simplify and increase the legibility of source code where multiple inlinable elements are concerned. "
        set"The above construction in $Druckeryn is rewritten as:"
      }
      CodeBlock {
        P {
          -"""set"${it("italic fonts")}, ${b("bolded fonts")},"""
        }
        P { -"""${underlined("underlining the text")},""" }
        P { -"""or doing ${it(b(underlined("any combination thereof")))}"""" }
      }
      P {
        set"This keeps elements that are inline in output inline in input, and makes the relationship between them easier to see at a glance. "
        set"The legibility benefits are very apparent when it comes to inlining simple shortcuts and variables: "
        set"“${code("""…"; -Druckeryn; -"…""")}” simply becomes ${code("…$Druckeryn…")}. "
      }
      P {
        set"The ${code("mix")} extension takes in strings, inlinable elements, or lists of inlinable elements, and flattens them into a single list of inlinable elements (converting the $string to ${code("StringAwaitingFormatting")}). "
        set"${code("set")} calls ${code("mix")} internally, and then immediately adds the results to the $book — it is an upgrade to ${code("unary_-")} when it comes to inserting text. "
      }
      P {
        set"${code("mix")} is used to insert elements into other elements, such as in “${code("""Section(mix"b("Bold") and it("italic") styling")""")}”. "
        set"For a ${code("Book[A]")}, its ${code("mix")} method produces a ${code("List[Inlinable]")}, where ${code("type Inlinable = (A | BookElements) & InlinableElement")}. "
        set"Its signature, ${code("mix(args: (Inlinable | List[Inlinable])*)")} shows that inlinable elements (such as citations) or collections of inlinable elements (such as the results of other ${code("mix")}) functions) can be used. "
        set"Strings, both in the interpolated string and its arguments, are converted to ${code("StringAwaitingFormatting")}s. "
      }
      P {
        set"The somewhat-wordy names ${code("mix")} and ${code("set")} were used to avoid polluting the extensions of ${code("StringContext")}, as any library can theoretically extend them. "
        set"They can be easily redefined to single-character shortcuts if the user desires. "
        d"This document maps ${code("set")} to ${code("d")} (for $Druckeryn!):"
      }
      CodeBlock {
        P {
          d"extension (sc: StringContext) def d(args: MixedInline*): Macro = sc.set(args*)"
        }
      }

      Section("Mathematics")
      P {
        d"$Druckeryn supports Mathematics typesetting using a DSL similar to ${SmallCaps("eqn")}. "
        d"It is highly legible and can set a broad range of possible equations, implementing most of $TeX’s functionality. "
        d"However, it is limited only to non-inlinable setting, as if the equations were independent paragraphs."
      }
      P {
        d"$book does not include the provided ${code("Equation")} type as standard, due to it requiring a somewhat heavy external JVM library, KeenType, with a static interpreter instance that should be carefully threaded through code ${Cite(keentypeCitation)}. "
        d"Union extension permits easily adding it to a $book by instantiating a ${code("BookConcrete[Equation[?]]")}. "
      }
      P {
        d"KeenType can render an arbitrary $TeX equation in a $string to an ${SmallCaps("svg")} image. "
        d"This image can then be rendered natively by $Druckeryn, which will attempt to resize it to keep the character sizes consistent with surrounding text. "
        d"A default ${SmallCaps("pdf")} setter is provided to achieve this."
      }
      P {
        d"$TeX equations can be provided directly, but $Druckeryn also includes an expression language and a library of symbols and operations that can be used to easily compose equations. "
        d"These equations are added to a $Manuscript with ${code("-Equation.toEq(…)")}. "
        d"An illustrative example is: "
      }
      -Equation.toEq(
        parentheses(x + ((y ^ 2) over ((k __ alpha) + 1)))
          /
            doubleLineAround(
              (sum to 3 from (n :=: 1))(
                Z __^ (2, n)
              )
            )
      )
      P {
        d"The equation for the left-hand side is rendered in $Druckeryn as “${code("parentheses(x + ((y ^ 2) over ((k __ alpha) + 1)))")}”. "
        d"${code("x")}, ${code("y")}, ${code("alpha")} and other symbols are variables defined as ${code("SymbolExpressions")}, a subclass of the overall trait ${code("RegnellExpression")}. "
        d"The operators in the equation (such as ${code("+")}, ${code("__")}, and ${code("over")}) are binary operators on those ${code("RegnellExpression")}s. "

      }
      P {
        d"A type class is defined on all ${code("RegnellExpression")}s, providing a ${code("toTex")} method, translating the DSL tree composed of these expressions into a single string, which KeenType can then interpret to an ${SmallCaps("svg")}. "
        d"It defines a ${code("toTex")} method, recursively translating the equation into its $TeX equivalent. "
        d"This type class approach was chosen to easily open the door to future extensions to the system, such as in-built typesetting instead of outsourcing it to the $TeX implementation. "
        d"It also allows new items to easily be incorporated into the system: for instance, the same type class is defined on ${code("Int")}, allowing numbers to be expressed directly. "
        d"It was inspired by Professor Björn Regnell's solution in Scala to the Expression Problem, of which this problem is an instance ${Cite(bjornRegnellExpressionProblem)}."
      }
      P {
        d"The right-hand side’s source code is ${code("doubleLineAround((sum to 3 from (n :=: 1))(Z __^ (2, n)))")}. "
        d"As Scala's syntax reserves parentheses, square brackets, and curly braces as significant syntax outside of strings, methods to use them are necessarily somewhat verbose "
        d"(although a shorter idiom could easily be developed by an author for specific purposes). "
        d"More succinct is the syntax for ‘big operators’, such as summation, which easily allows defining the limits and positioning therof. "
        d"In a pinch, the user can insert $TeX directly using the ${code("ManualTexExpression")} class. "
        d"$Druckeryn’s equation language, while not quite as powerful as $TeX, is broad, and more of its capability is presented in Appendix A."
      }
      P {
        d"Mathematics typesetting is extremely comprehensive and necessarily complicated: its provisions in $TeX occupy a large portion of the ${TeX}Book. "
        d"Using an external library taking advantage of this work was necessary for timely delivery. "
        d"However, it does mean that $Druckeryn faces various limitations from the library used. "
        d"KeenType does not offer some affordances of Plain $TeX, such as blackboard letters. "
        d"In addition, the mathematics font used cannot be changed: as a result, the mathematics font for EB Garamond, the default font for $Druckeryn, cannot be used, resulting in a less visually cohesive document overall. "
        d"However, it is able to represent a large variety of simple and complicated mathematical and logical expressions in a very legible syntax."
      }

      Section("Flat Structure")
      P {
        d"The structure of a $Manuscript is largely flat. "
        d"Paragraphs, break indicators, text, and section titles are all elements in the internal list of the $Manuscript. "
        d"While Plates are used to provide a tree-like shape to this data where needed, in many places their use is simply one implementation approach as opposed to the only possible method. "
        d"This shape is mirrored in the $book DSL: ${code("Section(\"Flat Structure\")")} exists as a statement in the same function as this paragraph."
      }
      CodeBlock {
        P { d"""Section("Flat Structure")""" }
        P { d"""SubSection("Just Here For Example")""" }
        P { d"""P { d"The stucture of a $$Manuscript …" . . . }""" }
      }
      P {
        d"The other possible approach is one with a more tree-like structure. "
        d"In this approach, the semantic relation between objects would be represented by $Druckeryn’s type system, like so: "
      }
      CodeBlock {
        P { d"""Section("Flat Structure") {""" }
        Plate {
          -codeIndent(1)
          P { d"""SubSection("Just Here For Example") {""" }
          Plate {
            -codeIndent(2)
            P { d"""P { d"The stucture of a $$Manuscript …" . . . }""" }
          }
          P { d"}" }
        }
        P { d"}" }
      }
      P {
        d"In such a paradigm, errors or warnings could be raised if a ${code("SubSection")} was used without a parent ${code("Section")}. "
      }
      P {
        d"This raises the question of if such an approach is preferable or desirable. "
        d"Disqualifying certain behaviours as errors prevents them being used intentionally without significant workarounds. "
        d"The use of section sublevels without parent levels may be used to introduce asides or signifiy the importance of an area of text as opposed to its structure. "
        d"An author may not take kindly to this use being locked off from them. "
        d"Under good Scala and programming style, with indentation for nested functions and maximum line lengths, writing in a nested ${code("SubSubSection")} would also result in more difficult-to-read code, harming $Druckeryn’s goal of legibility. "
      }
      P {
        d"The advantage to be gained from the structured approach is that ‘improperly formed’ documents would be prevented from being generated. "
        d"In the cases where such deviations are intentional, this advantage is in fact disqualifying. "
        d"When it is preventing unintentional issues, the total effect is to prevent typing ${code("SubSubSection")} instead of ${code("SubSection")}, and other equivalent cases. "
        d"In effect, enforcing this structure within $book would serve as little more than a typo checker."
      }
      P {
        d"Instead, $Druckeryn’s provided ${Manuscript}s use a flat structure. "
        d"The only structure it enforces is whether elements can have any type as their children, or only ${code("InlinableElements")}. "
        d"This is sufficient to prevent elements such as section titles containing content it is illogical for them to attempt to set internally. "
      }
      P {
        d"However, while $Druckeryn chooses not to take this avenue to structure documents in their entirety, no part of its design disqualifies this approach either. "
        d"One area where it is in fact used is in lists: the ${code("lb")} method requires context provided by the ${code("StartList")} method, as explained in ${LookupByTitle(simplyAddingComplexContents)}. "
        d"This is to enforce consistent styling on bulleted- and non-bulleted elements within the list. "
        d"If this context was not used to group bulleted list items, then it would be ambiguous as to whether a list-paragraph-list chain is a single list, two lists separated by a paragraph, or two lists (one with two elements, and one with just the final bulletpoint). "
      }
      P {
        d"In $Druckeryn, the error when using ${code("lb")} without the proper context is “${code("'lb' must be used within a list context: a 'StartList { ... }' may be missing")}”. "
        d"The Scala annotation ${code("@implicitNotFound")} can be used to customise such error messages. "
        d"The equivalent $LaTeX error, using a ${code("\\item")} by itself, produces the error “${code("Lonely \\item--perhaps a missing list environment")}”. "
        d"This indicates the error, but gives no clue as to the fact that ${code("\\begin{itemize}")} is the construct needed to resolve it."
      }

      Section("Conclusion: Semantics and Presentation")
      P {
        d"This Chapter explored and demonstrated $Druckeryn’s core $Manuscript construct, and showed how union extension can be used to increase the amount of content it is capable of storing, while class extension is used to extend the DSL with even more convenience functions. "
        d"It showed how the focus on typesetting informs the structure of a $Manuscript, such as the existence of delineated inlinable content, and Plates with isolated formatting but committed textual content."
      }
      P {
        d"${Manuscript}s do not store any information about non-semantic styling. "
        d"Contents do not store any information about how to present themselves in an ${SmallCaps("html")}, ${SmallCaps("pdf")}, or any other file-extension format. "
        d"That claim may seem unlikely, given that the $pts class contains ${fString}s, and the $book class includes ${code("ParagraphStyleSetter")}s explicitly to manipulate future style. "
      }
      P {
        d"It is entirely possible for a particular text in $Druckeryn to be completely independent of its future setting. "
        d"$Druckeryn is not unique in this regard: a simple ${SmallCaps("txt")} file does the same, unaware of the font or styling used to represent it in the text editor. "
        d"However, to represent more semantically complicated documents, a $Manuscript must have some awareness of the future styling. "
        d"There is a difference between if an author wishes to emphasise a certain word, or specifically wants to print it italic. "
        d"In this document, emphasis is used for initial appearances of terminology, as this is a semantic consideration. "
        d"However, when talking about ${it("self-demonstrating text that is in italics")}, a specific italicisation function is used, rather than simple emphasis. "
        d"A future typesetter could redefine emphasis to produce bolded text, for example if they were intending to produce a web page with a sans-serif font, for which bold is more appropriate for emphasis. "
        d"It would be wholly unsuitable to set that self-demonstrating text in anything other than italics, on the other hand."
      }
      P {
        d"$Druckeryn takes the position that presentation and semantics, specifically as typesetting is concerned, are not seperable domains: "
        d"in other words, ${WithFormatting(_ -> (_ withFace galdeano_regular_face))(mix"presentation is semantics")}. "
        d"By being able to represent various presentation concerns within a $Manuscript, this theory is adequately represented. "
        d"The user can emphasise text, mark it as a chapter title, or set it in the font ${WithFormatting(
            _ -> (_ withFace galdeano_regular_face)
          )(mix"Galdeano")}. "
        d"All of these are semantic actions, even if the latter is also a presentation action. "
        d"The author may not need to take advantage of such actions, but $Druckeryn must present the option. "
      }
      P {
        d"These presentation-semantic actions are not linked to any particular output medium. "
        d"They use internal $rsf and ${code("ParagraphStyleSetter")} objects, which are used by output methods (explored further in the next chapter), as a somewhat-universal notion of styling. "
      }
      P {
        d"$Manuscript and its extensions provide a simple syntax for permissive document creation. "
        d"The contextual approach allows for the creation of arbitrary functions, while type and method definitions are provided for common use cases. "
        d"${Manuscript}s are able to contain any Scala object, as long as typesetting for that object is provided for intended output media. "
        d"The $book extension provides a variety of in-built semantic constructs to aid in easy creation of simple documents. "
        d"A $Druckeryn-provided mathematics object even allows expressing mathematical equations as vector images. "
      }
      P {
        d"A $Manuscript, once constructed, provides a list of semantically-significant objects. "
        d"To produce a document of any kind, the $Manuscript must next be set."
      }
    }
