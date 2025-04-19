package druckeryn.examples

import druckeryn.BookManuscript.BookConcrete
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
import druckeryn.paragraphStyling.ParagraphStyling
import java.awt.Color
import druckeryn.examples.mastersCitations.writerImmortality
import druckeryn.examples.mastersCitations.reaperMan
import druckeryn.examples.mastersCitations.isoPdf
import druckeryn.examples.mastersCitations.given_Conversion_String_Option
import druckeryn.examples.mastersCitations.sileManual
import druckeryn.examples.mastersCitations.historyOfDocumentPreparation
import druckeryn.examples.mastersCitations.linuxCommandLine
import druckeryn.examples.mastersCitations.liangHyphenation
import druckeryn.examples.mastersCitations.breakingParagraphs
import druckeryn.BookElements.BulletListStyling
import druckeryn.RichText.FormattedString
import druckeryn.examples.mastersCitations.latexLegacy
import druckeryn.NonLatinSymbols.pi
import druckeryn.NonLatinSymbols.Pilcrow
import druckeryn.examples.mastersCitations.pdfTex
import druckeryn.examples.mastersCitations.latexGuide
import druckeryn.examples.mastersCitations.memoirLatex

object mastersThesis:
  def genBook(path: String) =
    val manuscript = new BookConcrete[Nothing]()
    import manuscript._
    import manuscript.given_Conversion_String_List
    type Macro = manuscript.Macro
    def > : manuscript.MacroFactory = manuscript.>

    val troff: Macro = > { -Monospace("troff") }

    given citations: mutable.IndexedBuffer[Citation] = mutable.IndexedBuffer()

    val text = manuscript write {
      Chapter("Introduction to ", em("Stuff"))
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
        -" macros, while HTML (and its companion CSS) is a more obvious and separate example of this split, albeit one that does not strictly qualify as a typesetting system ";
        -Cite(cssThesis); -"."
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
        -". These DSLs provide a controlled interface to features, at the expense of limiting the author's capability with their design decisions."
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

        -"Creating an unusually modular DSL will be part of this. The system will consist of a single pipeline, where the user can specify content, how that content gets expanded to glyphs, and how those glyphs are positioned (as well as a compilation step, not typically of interest to an author). "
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
        -Cite(oxfordDictionaryOfPublishing); -"."
      }
      P {
        -"Typography can also be used to refer to the art of typesetting a document to aid its readability and legibility, and to enhance its message ";
        -Cite(bringhurst, Some(", p.17")); -". "
        -"There are multiple ways of arranging any given source text, and some will be considered superior to others with respect to typography. "
        -"While the principles guiding good typography can be matters of opinion in some cases, in other cases there are rules and techniques that can be used to increase the visual appeal of a work without controversy. "
        -"Many of these are covered in Robert Bringhurst's seminal ";
        -em("The Elements of Typographic Style ");
        -Cite(bringhurst); -", and just some of them are summarised here."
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
        NoIndent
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
        -i(b(underlined("any combination thereof")))
        -". "
        -"For emphasis in a serifed font, italic text is generally preferred ";
        -Cite(practicalTypography); -". "
        -"Many acronyms and initialisms are set in "; -SmallCaps("small caps");
        -", such as "; -SmallCaps("fortran"); -". "

      }
      P {
        -"Authors and novelists can use typography to communicate artistic intent in various ways. The practice of ";
        -Font(_ withColour Color(255, 0, 0))("rubrication");
        -" (print in red font) has been used for emphasis since 1200 BC ";
        -Cite(writerImmortality); -". "
        -"A slightly more recent example lies in the works of Terry Pratchett: one character's dialogue is set in ";
        -SmallCaps(
          "small caps , and usually eschews speech marks while retaining other punctuation "
        ); Cite(reaperMan); -". "
        -"Small caps were chosen for this character's dialogue due to the effect the font's shape has on the reader. "
        -"It could not be so easily substituted without affecting the artistic intent of the work, while the choice of italics or bold for emphasis could be considered a more utilitarian concern."
      }

      Section("Digital Typesetting")
      P {
        NoIndent
        -"If typesetting is solely the process of arranging text and glyphs (and therefore also the space around them), a minimal piece of software to ``do typesetting'' is easy to imagine. "
        -"The data would likely consist of a list of pages and their corresponding sizes and contents, where the contents are specific glyphs at specific positions from specific fonts. "
        -"The user interface would either be a textual format, entering glyph IDs and font IDs in order, or a simple drag-and-drop WYSIWYG GUI. "
        -"Using this software would be not far removed from the original practice of typesetting, moving blocks of metal type in a physical frame to a configuration suitable for printing, and that also produces appealing typography. "
        -"The "; -SmallCaps("pdf");
        -" format developed originally by Adobe is an example of such a data format ";
        -Cite(isoPdf); -". "
      }
      P {
        -"Of far more interest is software that "; -em("produces");
        -" typesetting, but that performs more tasks than simple glyph selection and placement. "
        -"Such software can be referred to as a “typesetting system” to account for the additional responsibilities ";
        -Cite(texbook, ", p.91")
        -"The purpose of such systems is “to produce beautiful printed documents from raw content” ";
        -Cite(sileManual, ", p.91"); -". "
        -"In other words, a typesetting system applies principles of typography to a source file, consisting of textual content and ";
        -em("markup");
        -" (typographical instructions), to produce a fully typeset document with appealing typography."
      }

      SubSection("Early typesetting systems – ", Monospace("roff, troff"))
      P {
        NoIndent
        -"While the earliest layout engine comprising of markup is up for debate, perhaps the earliest ";
        -em("influential"); -" system was "; -SmallCaps("runoff"); -" ";
        -Cite(historyOfDocumentPreparation); -", ported to Unix as ";
        -Monospace("roff"); -". "
        -"For typesetting, it was quickly superseded by its descendant, ";
        troff; Cite(linuxCommandLine, ", p.322"); -"."
      }
      P {
        -"Each command in "; troff;
        -" is entered on its own line in the source document. "
        -"The most simple command is a line of plain text with no markup, which is reproduced verbatim in the final product. "
        -"For instance, "; -Monospace(".SP 2");
        -" inserts a line space of width two. "
        -Monospace(".B"); -" bolds the text following it on the line. ";
        -Monospace(".PP"); -" starts a new paragraph, while ";
        -Monospace(".PS 14");
        -" sets the current font to one with point size 14."
      }
      P {
        troff;
        -" automatically handles linebreaking, hyphenation, and pagination in a few set formats. "
        -"Difficult to use directly, it was instead shipped to users with several macro packages, each one defining several commands. ";
        -"For example "; -Monospace("mm");
        -" is the package for creating memorandums, defining macros for setting the margin sizes, address, and title, for instance. "
        -"Users can also customise and create their own macros."
      }
      P {
        -"There are several idiosyncracies in "; troff; -". "
        -"For instance, the "; -Monospace(".B ");
        -" command to bold text sets all text afterwards to be in a bold typeface, unless there is text on the same line, but only if that text is just a single word. "
        -"In addition, there is no closure or ‘undoing’ of a formatting command: bold cannot be un-set, but instead the style previously must be manually set. "
        -"This can lead to issues re-using macros if a macro makes an incorrect assumption about the context it is used in. "
      }
      P {
        -"In addition, as every "; troff;
        -" command is very similar in appearance, legibility is a pressing concern. "
        -"It can be very difficult to read a source text and understand it, a problem compounded by the fact that the short length of macros leaves their function opaque, and that text must be broken up into different lines for different typesetting effects."
      }
      P {
        -"The macro packages are capable of automating some content generation tasks. "
        -"For instance, the "; -Monospace(".NH ");
        -" command automatically generates heading numbers. "
        -"However, once again the utility is limited by the interface's poor legibility. "
        -"That command, rather than defining a notion of chapters, headings, sections and subsections, leaves the user to input an arbitrary number for the ‘depth’ of the section."
      }

      SubSection(TeX)
      P {
        -"Donald Knuth's original "
        -TeX
        -" engine, and its later derivatives, are reputed throughout the world of academic pulbishing. "
        -em("Overleaf"); -" a single platform for a single "; -TeX;
        -" derivative, boasts over 11 million users "
        -Cite(overleafLatexUsers); -"."
      }
      P {
        -TeX;
        -" (as it insists on being typeset) is described by its creator as “a system intended for the creation of beautiful books – and especially for books that contain a lot of mathematics” ";
        -Cite(texbook, ", p.v"); -". "
        -"It is composed of two parts: a typesetting engine, and the user-facing language. "
      }

      P {
        -"The engine contains three enduring algorithms and models which are generally applicable ";
        -Cite(sileManual, ", p.2"); -". "
        StartList {
          +;
          P {
            -"The Knuth–Liang Hyphenation Algorithm ";
            Cite(liangHyphenation)
            -" determines (for the English language) appropriate points at which a hyphen can be inserted into words, and thereby preventing the typesetter from having to make this judgement manually."
          }
          +;
          P {
            -"The box-and-glue model, in which all textual elements occupy a box of fixed size. All characters occupy a box each, are arranged into a single box for a sentence, and multiple sentences are arranged into a single paragraph box. In between these boxes is glue, which has a set size but also a specified allowance for shrinking and expanding ";
            -Cite(texbook, ", p.63")
            -"."
          }
          +;
          P {
            -"The Knuth–Plass Line-breaking Algorithmn ";
            -Cite(breakingParagraphs)
            -" uses both prior advances to appropriately break a source text into paragraphs fitting a specified width. The stretching of glue elements required contributes to a badness function in various potential layouts, of which the badness-minimising layout is chosen."
          }
        }
      }
      P {
        NoIndent
        set"The ${TeX} language, used to specify input to the ${TeX} engine, was also originally created by Knuth. "
        set"Thanks to the space and power constraints of the systems it was designed to work on, it was necessarily designed as an imperative language ${Cite(latexLegacy)}. "
        set"Inside a ${Monospace(".tex ")} source text file, the text itself is annotated with various markup constructs to control the typography. "
        -"For instance, the user can specify font size, phrase emphasis, paragraph structure and non-breaking spaces. "
        set"It provides access to symbols not found on a keyboard, whether creating accented Latin characters (such as é with ${Monospace(
            "\\'e"
          )}), characters in other alphabets (such as ${pi} with ${Monospace("$pi$")}), or other obscure symbols (such as the pilcrow ${Pilcrow} using ${Monospace("\\P~")}). "
        -"Such accessibility was especially useful pre-Unicode. "
        set"Any features or idioms not included in ${TeX} can be added through macros, either user-defined or included from external packages. "
      }
      P {
        set"In addition, ${TeX} retains has a very powerful engine for mathematical typesetting. "
        -"Mathematical conventions for operations such as integrals or summation, or even simple fractions, resist being legibly set on a single line. "
        set"${TeX}'s engine allows for the description of such equations on a single line, but for the operations to be rendered on multiple, as they would be by hand. "
        -"The box-and-glue system, which allows glyphs of arbitrary size to exist anywhere, sized and positioned in relation to any other glyph or combination of glyphs, is what enables this."
      }
      P {
        set"The ${TeX} engine, in addition to rearranging the given source text, also performs a limited amount of glyph substitution. "
        -"In applicable typefaces, ligatures such as fi are automatically produced. "
        -"However, not every possible text substitution is performed. "
        -"The quotation mark \" is not replaced with its opening or closing counterpart automatically. "
        set"""Where "quotes" are found in ${TeX} documents, the author usually intended to produce “quotes” by writing ``quotes''. """
        set"This could be considered a strength of ${TeX}: in this case, the lack of automation allows for various typesetting rules outside of the English language, such as the Dutch ${em(
            "’s-Hertogenbosch"
          )} ${Cite(bringhurst, ", p.91")}."
      }
      P {
        set"""Lastly, ${TeX} can provide a limited amount of semantically meaningful content generation through various registers – creating text where none has been written by the user, by allowing macros and code to store values and later refer to them. A visible example of this is the automatic creation of page numbers (properly called ${em(
            "folios"
          )}}). ${TeX}'s macro system is extremely open, granting control over many aspects of its typesetting system, though not always in intuitive ways. While powerful, it can lead to very difficult to diagnose errors. For example, if two different macros attempt to change the same functionality, or use the same registers, one or both will break, with a likely unpleasant and difficult-to-parse error message. This is a problem that ${TeX} passed on to its descendants."""
      }

      SubSection(LaTeX)
      P {
        NoIndent
        set"""${TeX}'s open source nature has lead to numerous variations over time. The engine itself has been recreated for multiple purposes, such as pdf${TeX}, which outputs a ${SmallCaps(
            "pdf"
          )} file, more widely used than ${TeX}'s native ${SmallCaps(
            "dvi"
          )} format ${Cite(pdfTex)}."""
      }
      P {
        set"""${TeX} can also be distributed alongside macro packages, providing no new features but convenient uses for said features. The most well known of these is ${LaTeX}, created by Leslie Lamport ${Cite(
            latexGuide
          )}."""
      }
      P {
        set"""Lamport introduces his software by saying, “${LaTeX} is your typographic designer, and ${TeX} is its typesetter.” In other words, ${TeX} is still used to produce and arrange appropriate glyphs. ${LaTeX}'s innovation is to offer the user a more complete and convenient interface, matched up to the needs of authors, not just typesetters."""
      }
      P {
        set"""A classical example relates to chapters and headers. ${TeX} provides all the facilities to mark certain text as being a chapter title or a heading. It can change to a bold font, increase the font size, increase the line spacing, and then return to default settings. However, a user must make of all these changes themselves. The ${LaTeX} user, on the other hand, simply writes ${Monospace(
            "\\chapter{Chapter Name}"
          )}."""
      }
      P {
        set"""Many of these additional macros are provided to the user through ${em(
            "document classes"
          )}. ${LaTeX} comes equipped with multiple, such as ${Monospace(
            "report"
          )} (seen before you now), ${Monospace(
            "beamer"
          )} to produce presentation slides, and ${Monospace(
            "letter"
          )}, for writing correspondence. The ${Monospace(
            "letter"
          )} class provides macros for semantically specifying openings, closings, and addresses, while ${Monospace(
            "report"
          )} and ${Monospace(
            "book"
          )} provide chapter titles and pages of content, functionality not needed in all but the most loquacious letters. As with other packages, these document classes can also be externally provided. The ${Monospace(
            "memoir"
          )} package is a widely-used iteration of the ${Monospace(
            "book"
          )} class, including many more “bells and whistles” than its ancestors, such as easier customisability ${Cite(
            memoirLatex
          )}."""
      }

      -Bibliography()
    }

    val codexStyle: CodexStyle[CombinedElements] =
      CodexStyle().copy(
        pageTemplate = SingleColumnPageWithNumbers.copy(contentAreas =
          List(ContentTemplate((50, 30), (495, 730)))
        ),
        paragraphStyling = ParagraphStyling().copy(interParagraphSkip = 8),
        listBulletStyling = BulletListStyling(
          bulletTextSpacing = 40,
          bulletFunc =
            (_, _) => List(FormattedString("•", ParagraphStyling().formatting))
        )
      )
    val codex =
      druckeryn.BookManuscript.defaultCodexSet(text, codexStyle)
    paginatedToPdf(codex, path)
