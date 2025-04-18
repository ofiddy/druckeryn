package druckeryn.examples

import druckeryn.BookManuscript.BookConcrete
import documentStructure.BookElements.BookStyling
import druckeryn.PdfCompiler.paginatedToPdf
import druckeryn.Codex.CodexStyle
import druckeryn.Codex.defaultCodexStyle
import druckeryn.typesettingConstructs.Page.PageTemplate
import druckeryn.typesettingConstructs.Page.ContentTemplate
import druckeryn.Codex.SingleColumnPageWithNumbers
import druckeryn.BookManuscript.CombinedElements
import druckeryn.examples.mastersCitations.wordBible
import scala.collection.mutable
import druckeryn.citation.Citation
import druckeryn.examples.mastersCitations.overleafLatexUsers
import druckeryn.examples.mastersCitations.texbook
import druckeryn.examples.mastersCitations.cssThesis
import druckeryn.examples.mastersCitations.craftingInterpreters
import druckeryn.examples.mastersCitations.domainSpecificLanguages
import druckeryn.examples.mastersCitations.dslsWithScala
import druckeryn.examples.mastersCitations.oxfordDictionaryOfPublishing
import druckeryn.examples.mastersCitations.bringhurst
import druckeryn.InspectionElements.Track
import druckeryn.RichText.given_Conversion_String_StringAwaitingFormatting
import druckeryn.BookElements.Bibliography
import druckeryn.BookElements.Emphasis
import druckeryn.examples.mastersCitations.practicalTypography
import druckeryn.BookElements.WithFormatting
import druckeryn.Fonts.FontWeightCommands

object mastersThesis:
  def genBook(path: String) =
    val manuscript = new BookConcrete[Nothing]()
    import manuscript._
    import manuscript.given_Conversion_String_List
    type Macro = manuscript.Macro
    def > : manuscript.MacroFactory = manuscript.>

    val defaultParagraphStyle =
      BookStyling().paragraphStyle.copy(interParagraphSkip = 8)
    given style: BookStyling =
      BookStyling().copy(paragraphStyle = defaultParagraphStyle)
    given citations: mutable.IndexedBuffer[Citation] = mutable.IndexedBuffer()

    val text = manuscript write {
      Chapter("Introduction to ", em("Stuff"))
      P {
        NoIndent
        -"Authors of all kinds use digital programs to create and typeset their works. Many writers are accustomed to WYSIWYG programs such as Microsoft Word and Adobe InDesign, allowing them to specify page layout and typesetting details, such as font sizes or weights ";
        Cite(wordBible); -". "
        -"However, among scientific and academic authors, plain text tools such as ";
        -LaTeX; -" have come to dominate "; Cite(overleafLatexUsers); -". "
        -"They allow easy composition of complex layouts of text and mathematics, and automatically handle problems such as word arrangement, font selection, and section and page numbering, allowing the author to ostensibly focus solely on the content of their writing. "
        -"These "; -em("typesetting systems");
        -" require a user to annotate source text with "; -em("markup");
        -" instructions, telling the system how to render certain areas ";
        Cite(texbook); -".";
      }
      P {
        -"Initially, these systems required inputting typesetting instructions. "
        -"The field moved towards annotating segments of text with a semantic meaning which a later step could translate into typesetting, referred to as the seperation of content and presentation. "
        -LaTeX; -" achieves this with "; -TeX;
        -" macros, while HTML (and its companion CSS) is a more obvious and separate example of this split, albeit one that does not strictly qualify as a typesetting system ";
        Cite(cssThesis); -"."
      }
      P {
        -"All extant systems share various faults to differing degrees. "
        -"All systems provide either a programming or a macro language, but these are frequently dynamically typed (leading to errors at runtime and inconsistencies in output) and are variously limited in their features and scope. "
        -"The syntax of the markup is frequently obtuse and difficult to understand at a glance, especially when using user-defined commands: a problem intensified when mathematical formulae must be written in a linear logical input syntax. "
        -"All of the provided languages are best used for specifying the layout of a source text who's content is largely known and generated: no system is yet apt at programatically generating and then setting content of any considerable complexity. "
        -"Packages may operate by overriding conflicting elements of the typesetting system, producing errors and erroneous output that is difficult to diagnose."
      }
      P {
        -"Every typesetting system is aimed at a single medium of output (frequently ";
        SmallCaps("pdf");
        -" files with known dimensions), and cannot easily turn the same source text into multiple outputs. ";

        -"However, books are very frequently printed and re-printed in different sizes, made available in digital formats such as ";
        SmallCaps("epub"); -" or occasionally HTML"
        -" alongside physical releases, and turned into scripts for voice actors to use when recording audiobooks ";
        Cite(craftingInterpreters);
        -". Scientific writers often write papers or books in "; -LaTeX;
        -", and then rewrite those papers for public release on a personal website or blog. A trend in tabletop game rulebook publishing is to have the rules printed physically and made available through a digital service, both in full prose and in a broken-down searchable format: any inconsistencies between these releases incur costly reprints and errata."
      }
      P {
        -"A similarity between many typesetting systems is that they provide an engine for deciding glyph layout on a page, but this engine is not typically interacted with directly via an API, but an external ";
        -em("Domain Specific Language"); -" (DSL) ";
        Cite(domainSpecificLanguages);
        -". These DSLs provide a controlled interface to features, at the expense of limiting the author's capability with their design decisions."
      }
      P {
        -"An internal DSL, embedded within a capable pre-existing programming language, would avoid many of the limitations of previous typesetting systems. "
        -"A strong type system would prevent the setting of unintentional results by forcing the author to abide by certain rules. "
        -"Already existing capabilities of a language would aid in generating source text and set documents from external information sources. "
        -"While the line between a DSL and a classical API is blurry, certain languages allow for creating an internal DSL that in its use and syntyax reads very naturally. "
        -"Scala is one such language, providing many syntactical features that allow for writing code with minimal extraneous characters and syntax, while also providing powerful control flow constructs and existing libraries "
        Cite(dslsWithScala); -"."
      }
      P {
        -"The plan is to create a DSL within Scala, tentatively named ";
        -Druckeryn
        -" , to enable typesetting, allowing an author to write a source text, annotate it with semantic labels tied to typesetting rules, and then generate a resultant document (or documents) with good typography."
        -"The intent is for a user to describe a source text once. Markup will imbue the text with semantic meaning. Then, the writer specifies typesetting rules and logic for each semantic object per output medium."
      }
      P {
        -"This project is not about advancing the technical possibilities of digital typesetting. "
        -"With sufficient care and time, almost anything can be manually specified in any system. "
        -"In terms of automation, many acknowledge Donald Knuth's family of algorithms as providing the best possible solutions for mechanical problems such as line breaking and hyphenation. "
        -"Other typesetting tasks such as replacing character sequences with appropriate ligatures have been documented for decades, and are similarly not new."
      }
      P {
        -"Instead, "; Druckeryn;
        -" seeks to advance the possibilities in a typesetting system's ";
        -em("usability"); -" and "; -em("extensibility"); -"."

        -"Creating an unusually modular DSL will be part of this. The system will consist of a single pipeline, where the user can specify content, how that content gets expanded to glyphs, and how those glyphs are positioned (as well as a compilation step, not typically of interest to an author)."
        -"The content stage will be modular depending on the genre a writer desires: an essay, a fiction book, a theatre script, or any other kind of template. The other stages, on the other hand, must be modular depending on the medium of output: "
        -SmallCaps("pdf"); -" of a given size, HTML, "; -SmallCaps("epub");
        -" or anything else. "
        -"Key to this project will be utilising Scala's extremely powerful type system to create constructs that allow for the benefits and safety of a strict type system, without sacrificing ease of use or legibility."
      }

      Chapter("Background")
      Section("Typesetting")
      P {
        NoIndent
        -"Typesetting is the process of arranging individual elements of text into words, and those words into sentences, paragraphs, and eventually full publications. "
        -"The choices made when typesetting contribute to a work’s typography, such as the choices of typeface, line spacing, and location of line and page breaks ";
        Cite(oxfordDictionaryOfPublishing); -"."
      }
      P {
        -"Typography can also be used to refer to the art of typesetting a document to aid its readability and legibility, and to enhance its message ";
        Cite(bringhurst, Some(", p.17")); -". "
        -"There are multiple ways of arranging any given source text, and some will be considered superior to others with respect to typography. "
        -"While the principles guiding good typography can be matters of opinion in some cases, in other cases there are rules and techniques that can be used to increase the visual appeal of a work without controversy. "
        -"Many of these are covered in Robert Bringhurst's seminal ";
        -em("The Elements of Typographic Style ");
        Cite(bringhurst); -", and just some of them are summarised here."
      }

      SubSection("Choices of Structure")
      P {
        NoIndent
        -"One such technique is "; -em("kerning");
        -", the practice of tweaking the distance between certain permutations of characters for visual balance: consider the kerned ‘AV’ against the unkerned ‘A";
        -Track(); -"V’. "
        -"Another is the use of "; -em("ligatures");
        -", specialised glyphs which outright replace certain character permutations. "
        -"In many (primarily serifed) fonts, the sequence ‘f"; -Track();
        -"i’ is frequently replaced with the ligature glyph ‘fi’."
      }
      P {
        -"Typesetting is also method of making typographical choices on the scale of sentences and paragraphs. "
        -"Traditional pages have a fixed area in which content can be placed (defined by the page's size and the choice of margin size), and sentences longer than this area must be ";
        -em("broken"); -". "
        -"The typesetter must choose where to break sentences, minimising space between words and characters, avoiding sequential lines with the same starting word, and breaking individual words with hyphens in accordance with the conventions of their working language."
      }
      P {
        -"Typesetting is also method of making typographical choices on the scale of sentences and paragraphs. "
        -"Traditional pages have a fixed area in which content can be placed (defined by the page's size and the choice of margin size), and sentences longer than this area must be ";
        -em("broken. ")
        -"The typesetter must choose where to break sentences, minimising space between words and characters, avoiding sequential lines with the same starting word, and breaking individual words with hyphens in accordance with the conventions of their working language."
      }
      P {
        -"Once sentences have been broken, the typesetter chooses the distance between the sentences, usually determined relative to the font's size. "
        -"Indentation (of a width of the typesetter's choice) is added to the start of every paragraph that comes after another, to aid legibility."
      }
      P {
        -"Paragraphs too must be carefully arranged, page by page. ";
        -em("Widows"); -" and "; -em("orphans");
        -" are the terms given to paragraphs that have their first line as the final line at the bottom of a page, and their final line as the first line at the top of a page, respectively. "
        -"Paragraphs immediately following section headers and titles generally also should not be split apart from their predecessors. "
        -"Any of these splits hamper the legibility of a work, as well as affecting the overall visual appeal."
      }

      SubSection("Choices of Semantics")
      P {
        -"Not all words in a source text are created equal. "
        -"Some characters, words, or sentences have a particular semantic meaning. "
        -"For instance, some sentences may be chapter titles, serving a different purpose to sentences that make up the content of a chapter. "
        -"Typesetting is a common method of capturing this semantic meaning and communicating it to the reader. "
        -"In the example of chapter titles or other headings, they may be distinguished by selecting a font that is of a larger size, or bolded. "
        -"This can be in addition to increasing the amount of space before or after the heading."
      }
      P {
        -"Inlined text with separate semantic significance can also be easily distinguished with typesetting. "
        -"The author and typesetter may wish to emphasise certain text through various methods, such as ";
        -i("italic fonts, "); -b("bolded fonts, ");
        -underlined("underlining the text"); -", or doing ";
        // -WithFormatting(rsf =>
        //   rsf
        //     .copy(underlined =
        //       true
        //     ) -> (_ printed FontWeightCommands.Bold printed FontWeightCommands.Italic)
        // )("any combination thereof");
        -i(b(underlined("any combination thereof")))
        -". "
        -"For emphasis in a serifed font, italic text is generally preferred ";
        Cite(practicalTypography); -" . "
        -"Many acronyms and initialisms are set in "; -SmallCaps("small caps");
        -", such as "; -SmallCaps("fortran"); -". "

      }

      -Bibliography()
    }

    val codexStyle: CodexStyle[CombinedElements] =
      CodexStyle().copy(
        pageTemplate = SingleColumnPageWithNumbers.copy(contentAreas =
          List(ContentTemplate((50, 30), (495, 730)))
        ),
        paragraphStyling = defaultParagraphStyle.copy(interParagraphSkip = 8)
      )
    val codex =
      druckeryn.BookManuscript.defaultCodexSet(text, codexStyle)
    paginatedToPdf(codex, path)
