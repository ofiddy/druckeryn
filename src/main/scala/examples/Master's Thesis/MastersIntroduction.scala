package druckeryn.examples.mastersThesis

import druckeryn.examples.mastersThesis.mastersExample.ManuscriptType
import druckeryn.examples.mastersCitations.*
import druckeryn.examples.mastersThesis.mastersExample.CodeBlock

object MastersIntroduction:
  def Introduction(using
      m: ManuscriptType
  ): ManuscriptType =
    import m.*
    import m.>

    def code(is: MixedInline*) = Monospace(is*)

    > {
      Chapter("Introduction")
      P {
        NoIndent
        -"Authors of all kinds use digital programs to create and typeset their works. Many writers are accustomed to WYSIWYG programs such as Microsoft Word and Adobe InDesign, allowing them to specify page layout and typesetting details, such as font sizes or weights ";
        -Cite(wordBible); -". "
        -"However, among scientific and academic authors, plain text tools such as ";
        -LaTeX; -" have come to dominate "; -Cite(overleafLatexUsers); -". "
        -"They allow easy composition of complex layouts of text and mathematics, and automatically handle problems such as word arrangement, font selection, and section and page numbering, allowing the author to ostensibly focus solely on the content of their writing. "
        -"These "; -em("typesetting systems");
        -" require a user to annotate source text with "; -em("markup");
        -" instructions, telling the system how to render certain areas ";
        -Cite(texbook); -".";
      }
      P {
        -"Initially, these systems required inputting typesetting instructions. "
        -"The field moved towards annotating segments of text with a semantic meaning which a later step could translate into typesetting, referred to as the seperation of content and presentation. "
        -LaTeX; -" achieves this with "; -TeX;
        -" macros; HTML (and its companion CSS) is another modern approach to this, albeit one that does not strictly qualify as a typesetting system ";
        -Cite(cssThesis); -"."
      }
      P {
        -"All extant systems necessarily make various tradeoffs in their design. "
        -"All systems provide either a programming or a macro language, but these are frequently dynamically typed (leading to errors at runtime and inconsistencies in output) and are variously limited in their features and scope. "
        -"The syntax of the markup is frequently obtuse and difficult to understand at a glance, especially when using user-defined commands: a problem intensified when mathematical formulae must be written in a linear logical input syntax. "
        -"All of the provided languages are best used for specifying the layout of a source text who's content is largely known and generated: no system is yet apt at programatically generating and then setting content of any considerable complexity. "
        -"Packages may operate by overriding conflicting elements of the typesetting system, producing errors and erroneous output that is difficult to diagnose."
      }
      P {
        set"To use venerable plain-$TeX as an example, while it is equipped with a macro language that is powerful with correct use, in practice it is very difficult to achieve complex programming tasks, due to the complexity of even simple constructs. "
        set"What in Python is simply “${code("a = 3 * 4 + 2")}” is in $TeX:"
      }
      CodeBlock {
        P { -"\\newcount\\a" }
        P { -"\\a=3" }
        P { -"\\multiply\\a by 4" }
        P { -"\\advance\\a by 2" }
      }
      P {
        set"Writing “${code("four")}” instead of ${code("4")} causes the error “${code("Missing number, treated as zero")}”, but a $pdf is still produced, with the output text for ${code("\\the\\a")} as “four 2”. "
        set"Typically, if such an error is enountered, a programmer would want no corrupted output to be produced at all. "
        set"At least in that case the error is actionable: if the programmer created the wrong type of register, with ${code("\\dimen\\a")}, then the error is exactly the same as before, now pointing the user in the wrong direction (and the final output is the delightfully esoteric “=3 ˙y¯4 ˙y¯2 0”). "
      }
      P {
        set"Branching and iteration are also similarly difficult to work with. "
        set"To produce a String of ${code("n")} asterisks in $TeX, the suggested ${code(
            "\\asts"
          )} macro definition ${Cite(texbook, Some(", p.370"))} is:"
      }
      CodeBlock {
        P { -"\\begingroup\\aftergroup\\def\\aftergroup\\asts\\aftergroup{" }
        P { -"\\loop \\ifnum\\n>0 \\aftergroup*\\advance\\n-1 \\repeat" }
        P { -"\\aftergroup}\\endgroup" }
      }
      P {
        set"Such a syntax is hardly understandable at a first glance. "
        set"Even for the typesetting tasks for which it is designed, $TeX can often produce mysterious results. "
        set"To a new user, it is unclear why “${code("\\TeX rocks")}” produces “${TeX}rocks” — almost certainly “${code("\\TeX\\ rocks")}” is wanted instead. "
        set"If the user leaves a ${code("\\section")} without a specified title, then it will silently produce an erroneous section title using the first letter of the next sentence."
      }
      P {
        -"Every typesetting system is aimed at a single medium of output (frequently ";
        -SmallCaps("pdf");
        -" files with known dimensions), and cannot easily turn the same source text into multiple outputs. ";

        -"However, books are very frequently printed and re-printed in different sizes, made available in digital formats such as ";
        -SmallCaps("epub"); -" or occasionally HTML"
        -" alongside physical releases, and turned into scripts for voice actors to use when recording audiobooks ";
        -Cite(craftingInterpreters);
        -". Scientific writers often write papers or books in "; -LaTeX;
        -", and then rewrite those papers for public release on a personal website or blog. A trend in tabletop game rulebook publishing is to have the rules printed physically and made available through a digital service, both in full prose and in a broken-down searchable format: any inconsistencies between these releases incur costly reprints and errata."
      }
      P {
        -"A similarity between many typesetting systems is that they provide an engine for deciding glyph layout on a page, but this engine is not typically interacted with directly via an API, but an external ";
        -em("Domain Specific Language"); -" (DSL) ";
        -Cite(domainSpecificLanguages);
        -". DSLs in general provide a controlled and convenient interface to features, improving usability within their bounds but frequently at the expense of limiting the user's capability outside of the provide interface due to their feature-limited nature. "
      }
      P {
        -"An internal DSL, embedded within a capable pre-existing programming language, would avoid many of the limitations of previous typesetting systems. "
        -"A strong type system would prevent the setting of unintentional results by forcing the author to abide by certain rules. "
        -"Already existing capabilities of a language would aid in generating source text and set documents from external information sources. "
        -"While the line between a DSL and a classical API is blurry, certain languages allow for creating an internal DSL that in its use and syntax reads very naturally. "
        -"Scala is one such language, providing many syntactical features that allow for writing code with minimal extraneous characters and syntax, while also providing powerful control flow constructs and existing libraries "
        -Cite(dslsWithScala); -"."
      }

      P {
        set"Typesetting languages and procedures, markup languages, and DSLs as a whole are all explored in more depth in Chapter 2."
      }

      P {
        -"This project presents a DSL embedded in Scala, called ";
        -Druckeryn
        set", that allows a user to describe and compose a source text, and that can set that source text for print output. "
        set"By being hosted in Scala, the user can take advantage of its features, interacting with external data or JVM libraries, and writing functions and methods in a powerful programming language to solve any challenges that rear their head. "
        set"$Druckeryn operates in multiple areas, from source composition to text layout, and provides a DSL and series of tools to make each stage an author could interact with as simple as possible. "
        set"By making every typographical and typesetting decision an overridable function, an author can use its tools to specify any styling or output to any medium, while keeping both the source text and the typesetting function easy to read and understand by taking advantage of Scala’s syntax. "
      }

      P {
        set"Chapter 3 shows how $Druckeryn is used to compose a source text, showing the structure and capability of its main ‘user interface’. "
        set"Chapter 4 describes how its DSL is used to describe in general the process of typesetting any work with any contents to any possible medium (or internal representation thereof), and how to override typesetting functions for custom styling within documents. "
        set"Chapter 5 applies this to print typesetting in particular, and explores details of the algorithms and constructs used for page layout. "
      }
      P {
        -"This project is not about advancing the technical possibilities of digital typesetting. "
        -"With sufficient care and time, almost anything can be manually specified in any system. "
        -"In terms of automation, many acknowledge Donald Knuth's family of algorithms as providing the best possible solutions for mechanical problems such as line breaking and hyphenation. "
        -"Other typesetting tasks such as replacing character sequences with appropriate ligatures or alternative combinations are unlikely to be solved or helped by any novel solution that is not focused on them, as they are problems that have been attempted for decades."
      }
      P {
        set"Instead, the key contributions of this project are:"
      }

      def pdf = SmallCaps("pdf")
      def html = SmallCaps("html")

      StartList {
        lb {
          set"A simple DSL and set of patterns for defining data structures to represent source texts and to modify these source texts in a legible syntax (Chapter 3)."
        }
        lb {
          set"Pre-existing structures for writing long-form essays and content with minimal difficulty (Chapter 3)."
        }
        lb {
          set"An DSL for defining mathematical expressions which can then be typeset in $pdf output, capable of being extended through its use of type classes (Chapter 3)."
        }
        lb {
          set"A simple general syntax and patterns for transforming source texts into intermediate and final output, generic to many possible outputs (Chapters 4 and 6). "
          set"This includes a simple structure to override such typesetting functions to allow a user to define such custom formatting. "
        }
        lb {
          set"An example of using these patterns to produce both complex $pdf output (Chapter 5) and $html output (Chapter 6) in extensible ways."
        }
        lb {
          set"Multiple shallow DSLs unique to Scala’s syntax to aid in the legibility of many common typesetting tasks, such as changing fonts or defining page sizes (Chapters 3 - 7). "
        }
      }
      // P {
      //   set"Instead, the chief advancement of $Druckeryn is using a host language to provide a simple document-composition syntax, while also providing a DSL and series of tools to make it easy for an author to define custom styling or an entire new medium of output. "
      //   set"The two key words are ${b("legibility")} and ${b("extensibility")}: how easy is it for a user to understance and modify content and setting, and how much can an author use $Druckeryn to achieve unintended tasks (such as new mediums of output, or new types of content) without needing to modify the library. "
      //   set"Chapter 6 proves $Druckeryn’s extensibility by exploring the procedure for how to easily develop an entirely new medium of output: the ${SmallCaps("html")} output that is also included in $Druckeryn. "
      //   set"Both criteria are evaluated as a whole in Chapter 7, alongisde examples of $Druckeryn’s use in situations where layout capability or extensibility is greatly helpful: one of those examples is this very essay, written in $Druckeryn. "
      // }
      P {
        set"$Druckeryn comprises of multiple different parts to produce a full typesetting engine, but throughout the two key aims of ${b("extensibility")} and ${b("legibility")} are analysed and evaluated. "
        set"In addition, several artefacts created with $Druckeryn are explored and interrogated: their physical appearance evaluates the pure capability of $Druckeryn, while the processes used to produce them indicate where $Druckeryn met its aims of extensibility and legibility, and where it fell short of these ideals (Chapter 7) — one such artefact is this very essay (Pages 1 – 76). "
        set"Chapter 8 concludes the essay by weighing $Druckeryn’s successes and failures, as well as giving an overview of some of the areas in which $Druckeryn would benefit from further work and development."
      }
    }
