package druckeryn.examples.mastersThesis

import druckeryn.examples.mastersThesis.mastersExample.ManuscriptType
import druckeryn.examples.mastersThesis.mastersExample.CodeBlock

object MastersCore1:
  def Core1(using
      m: ManuscriptType
  ): ManuscriptType =
    import m.*
    import m.>

    def code(is: MixedInline*) = Monospace(is*)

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
        set"Whatever types the author requires can be used in ${code("BookConcrete")}."
        set"If they require no more types than those already guaranteed by the chain of union types, then they instantiate a ${code("BookConcrete[Nothing]")}, as no Scala classes can exist that are types of ${code("Nothing")}."
      }
      SubSection("Typical Content")
      P {
        set"This overall approach is best considered in the context of a simple example. "
        set"Consider the following example (with some types and imports removed for clarity): "
      }
      CodeBlock {
        set"Yabadabadooo!"
      }
    }
