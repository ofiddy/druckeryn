package druckeryn.examples.mastersThesis

import druckeryn.examples.mastersThesis.mastersExample.ManuscriptType
import druckeryn.examples.mastersCitations.*

object MastersIntroduction:
  def Introduction(using
      m: ManuscriptType
  ): ManuscriptType =
    import m.*
    import m.>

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
        -"While the line between a DSL and a classical API is blurry, certain languages allow for creating an internal DSL that in its use and syntyax reads very naturally. "
        -"Scala is one such language, providing many syntactical features that allow for writing code with minimal extraneous characters and syntax, while also providing powerful control flow constructs and existing libraries "
        -Cite(dslsWithScala); -"."
      }

      P {
        -"This project presents a DSL embedded in Scala, called ";
        -Druckeryn
        -", to enable typesetting, allowing an author to write a source text, annotate it with semantic labels tied to typesetting rules, and then generate a resultant document (or documents) with good typography. "
        -"The intent is for a user to describe a source text once. Markup will imbue the text with semantic meaning. Then, the writer specifies typesetting rules and logic for each semantic object per output medium."
        set"$Druckeryn is focused almost entirely on English language typesetting, as different languages possess their own rules, page layouts, and standard practices that increase the complexity of a system attempting to account for them."
      }
      P {
        -"This project is not about advancing the technical possibilities of digital typesetting. "
        -"With sufficient care and time, almost anything can be manually specified in any system. "
        -"In terms of automation, many acknowledge Donald Knuth's family of algorithms as providing the best possible solutions for mechanical problems such as line breaking and hyphenation. "
        -"Other typesetting tasks such as replacing character sequences with appropriate ligatures have been documented for decades, and are similarly not new."
      }
      P {
        -"Instead, "; -Druckeryn;
        -" seeks to advance the possibilities in a typesetting system's ";
        -em("usability"); -" and "; -em("extensibility"); -". "

        -"Creating an unusually modular DSL will be part of this. The system will consist of a single pipeline, where the user can specify content, how that content gets expanded to glyphs, and how those glyphs are positioned (as well as a compilation step, not typically of interest to an author). "
        -"The content stage will be modular depending on the genre a writer desires: an essay, a fiction book, a theatre script, or any other kind of template. The other stages, on the other hand, must be modular depending on the medium of output: "
        -SmallCaps("pdf"); -" of a given size, HTML, "; -SmallCaps("epub");
        -" or anything else. "
        -"Key to this project will be utilising Scala's extremely powerful type system to create constructs that allow for the benefits and safety of a strict type system, without sacrificing ease of use or legibility."
      }
    }
