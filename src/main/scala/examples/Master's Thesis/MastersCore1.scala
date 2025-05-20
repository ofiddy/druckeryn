package druckeryn.examples.mastersThesis

import druckeryn.examples.mastersThesis.mastersExample.ManuscriptType
import druckeryn.examples.mastersThesis.mastersExample.CodeBlock
import druckeryn.documentStructure.BookElements.ParagraphStyleSetter
import druckeryn.typesettingConstructs.CommonIndents.allIndent

object MastersCore1:
  def Core1(using
      m: ManuscriptType
  ): ManuscriptType =
    import m.*
    import m.>

    def code(is: MixedInline*) = Monospace(is*)

    def P = druckeryn.examples.mastersThesis.mastersExample.P

    > {
      Chapter("Writing Content")
      P {
        set"""In $Druckeryn, the key central construct is the ${em(
            "Manuscript"
          )}. """
        set"A Manuscript is the container for the objects representing the semantic content of the text that has been written. "
        set"Functions transform Manuscripts to a variety of objects, each of which implements one or more Scala traits referred to as ${em("Semantic Channels")}. "
        set"Semantic Channel traits provide information and assurances about their contents, which can be taken advantage of by future transformations. "
        set"For instance, an object implementing ${code("Paginated")} has already typeset its contents in fixed positions on one or more pages, "
        set"while the ${code("Paragraphed")} trait implies only that the content is grouped according to various paragraphs, and that no prior layout beyond this has been performed. "
        set"Various output methods are supplied in $Druckeryn, each of which operates on different Semantic Channels. "
        set"${SmallCaps("PDF")} output requires a ${code("Paginated")} input text, while ${SmallCaps("HTML")} output uses a bespoke Semantic Channel ${code("Blocked")} to allow the previous stage to interact with future HTML elements."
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

      Section(mix"The Core ${code("Manuscript")}")
      P {
        set"Manuscripts are implemented as extensions of the trait ${code("Manuscript[A, M <: Manuscript[A, M]]")}. "
        set"It is generic over two types: the content type ${code("A")} that signifies the possible types of objects that the manuscript can hold, "
        set"and ${code("M")}, the ${em("self type")}, a Scala feature that allows methods of the trait to return objects with the same type as a subclass of $Manuscript, instead of the more general super-trait. "
      }
      P {
        set"At its most basic, a ${code("Manuscript[A, M]")} is a wrapper around a mutable list of ${tA}s. "
        set"The basic operations on a mutable list (in-place adding, removing, etc.) are available in the class. "
        set"It also provides a small number of methods and types that the $Druckeryn DSL is composed from:"
        StartList {
          lb {
            set"${code("def write: (M ?=> Unit) => M")} : "
            set"a method that executes a context function (explained in TODO) with the $Manuscript as a given parameter. "
            set"It is through executing this function that the $Manuscript is populated with objects, and the source text is written in this function. "
            set"A $Druckeryn source text typically begins with ${code("manuscriptObject write { . . . }")}."
          }
          lb {
            set"${code("def > : (M ?=> Unit) => (M ?=> M)")} : the arrow method is used to define a context function that can be executed within the ${code("write")} function. "
            set"Scala’s type system dislikes the creation of context functions without explicit parameters. "
            set"‘>’ is provided to simplify such functions, and make them more readable. "
            set"${code("> { . . . }")} is broadly equivalent to ${code("(m: M) ?=> m write { . . . }")}, while being shorter and more readable and generic on $tM."
          }
          lb {
            set"${code("type Macro = M ?=> M")} : the type returned by the arrow method. "
            set"This allows for simpler definitions of context functions, through a construction like ${code("val EOP: Macro = > { . . . }")}. "
            set"As with the arrow method itself, it is used to assure Scala's type system that you are defining a context function, and not missing a context parameter. "
          }
          lb {
            set"${code("def unary_- : M ?=> A")} : an extension method defined on $tA. "
            set"${code("unary_-")} is a specialised function within Scala that defines a prefix function ${code("-")}. "
            set"For an object ${code("a :A")}, ${code("-a")} is an alias for ${code("(m: M) ?=> m.add(a)")}. "
            set"${code("unary_-")} is provided as the usual method to add an element to a $Manuscript."
          }
        }
      }
      SubSection("Union Extension")
      P {
        set"The $Manuscript trait is minimal: it is only useful when extended through a pattern here called ${em("Union Extension")}."
      }
      P {
        set"As $Manuscript is generic over ${code("[A, M <: Manuscript[A, M]]")}, it can be extended with the pattern ${code("class ExtendedManuscript extends Manuscript[SomeElements, ExtendManu]")}. "
        set"This concrete class represents a source text where the possible elements are of type ${code("SomeElements")}. "
      }
      P {
        set"Another possible extension pattern, and the pattern predominantly used in $Druckeryn is be ${code("class ExtendedManuscript2[A, EM2 <: ExtendedManuscript2[A, EM2]] extends Manuscript[A | SomeElements, EM2]")}. "
        set"Instances of ${code("ExtendedManuscript2")} can contain elements of type ${code("SomeElements")} and elements of unknown type $tA. "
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
        set"The ${code("unary_-")} adds simple content, while macros produced by the arrow function are executed directly. "
        set"Content and code can be mixed, as seen with the ${code("def chapter")} method among with the body of the text. "
        set"The $Druckeryn-provided functionality can be cleanly composed with regular Scala syntax to produce functions."
      }

      SubSection("Strengths and Weaknesses of the Contextual Approach")
      P {
        set"When designing the initial basis of how $Manuscript was to operate, the prioritisation of clean syntax led to a choice between two approaches. "
        set"What I term the ${em("contextual")} approach, using and composing Scala's context functions, was the candidate eventually chosen. "
        set"The other possibility could be termed the ${em("composed application")} approach. "
        set"It takes advantage of Scala's ${code("infix")} methods and its ability to define function application on any object to enable a plain syntax. "
      }
      P {
        set"A theoretical DSL in the composed application could have a syntax similar to: ${code("text write chapter \"title\" + \"A sentence finished \" + \"across two spaces\" ")}. "
        set"""This is similar to Scalatest's syntax for composing tests: ${code(
            "result should have size 10"
          )}, for instance. """ // TODO Cite
        set"Alternatively, it could have a syntax similar to ScalaTag's syntax for building HTML elements: ${code("div(p(\"paragraph 1\"))(p(\"paragraph 2\"))")}. " // TODO Cite
      }
      P {
        set"There are two core reasons I did not choose composed application, a design decision which necessarily had to be made early. "
        set"The first is that Scala supports period- and bracket-less function application for unary infix functions only. "
        set"Postfix functions are available with an ${code("import")}, but are not always successfully detected by the compiler without bracketing. "
        set"Prefix functions are available only as four characters: ${code(
            "!"
          )}, ${code("-")}, ${code("+")}, ${code("~")}."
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
        set"Scala's ‘given conversion’ system could convert a ${code("String")} into a ${code("Manuscript => String")} function: "
        set"however, the compiler forbids converting any $tA that a Manuscript could contain into a ${code("Manuscript ?=> A")}, required to add an $tA. "
        set"${code("unary_-")} is provided as a minimal addition syntax as a workaround. "
        set"The consequence of this is that, to mix elements on the same line of source code, four characters are required (excluding whitespace): "
        set"${code("""end of 1";-"start of 2"""")}. "
        set"However, this heavyweight syntax can be overcome in the $book class (see TODO). "
        set"The Scala compiler can usually detect simple elements missing their ${code("-")}, but not always."
      }
      P {
        set"While this addition method is a requirement, the tradeoff is the relative lack of restrictions. "
        set"Within context functions, arbitrary syntax is allowed, providing few restrictions on what functions can be defined by a user or by $Druckeryn. "
        set"The main obstacle to this is Scala's context resolution system requiring explicit types, but the helper types provided by the $Manuscript object mitigate this issue. "
      }
    }
