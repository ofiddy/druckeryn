package druckeryn.examples

import druckeryn.documentStructure.BookManuscript.BookConcrete
import druckeryn.mediumCompilers.PdfCompiler.paginatedToPdf
import druckeryn.typesettingConstructs.Codex.CodexStyle
import druckeryn.typesettingConstructs.Codex.defaultCodexStyle
import druckeryn.typesettingConstructs.Page.PageTemplate
import druckeryn.typesettingConstructs.Page.ContentTemplate
import druckeryn.documentStructure.BookManuscript.CombinedElements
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
import druckeryn.typesettingConstructs.InspectionElements.Track
import druckeryn.documentStructure.RichText.given_Conversion_String_StringAwaitingFormatting
import druckeryn.documentStructure.BookElements.Bibliography
import druckeryn.documentStructure.BookElements.Emphasis
import druckeryn.examples.mastersCitations.practicalTypography
import druckeryn.documentStructure.BookElements.WithFormatting
import druckeryn.font.Fonts.FontWeightCommands
import druckeryn.typesettingConstructs.ParagraphStyling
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
import druckeryn.documentStructure.BookElements.BulletListStyling
import druckeryn.documentStructure.RichText.FormattedString
import druckeryn.examples.mastersCitations.latexLegacy
import druckeryn.util.NonLatinSymbols.pi
import druckeryn.util.NonLatinSymbols.Pilcrow
import druckeryn.examples.mastersCitations.pdfTex
import druckeryn.examples.mastersCitations.latexGuide
import druckeryn.examples.mastersCitations.memoirLatex
import druckeryn.examples.mastersCitations.typesettingMathematics
import druckeryn.examples.mastersCitations.sileSnakes
import druckeryn.examples.mastersCitations.texLookingBack
import druckeryn.examples.mastersCitations.htmlOriginal
import druckeryn.examples.mastersCitations.sgml
import druckeryn.examples.mastersCitations.htmlStandard
import druckeryn.examples.mastersCitations.typstThesis
import druckeryn.examples.mastersCitations.multipurposeWebPublishing
import druckeryn.examples.mastersCitations.typstGithub
import druckeryn.examples.mastersCitations.typstLatex
import druckeryn.util.NonLatinSymbols.delta
import druckeryn.examples.mastersCitations.typstCodeMode
import druckeryn.examples.mastersCitations.oxfordDictionaryofInternet
import druckeryn.examples.mastersCitations.pathfinderplayercore
import druckeryn.examples.mastersCitations.northernCaves
import druckeryn.examples.mastersCitations.gameprogrammingpatternsbook
import druckeryn.examples.mastersCitations.playersHandbookDnd
import druckeryn.examples.mastersCitations.dndBeyond
import druckeryn.examples.mastersCitations.cardelliTypeSystems
import druckeryn.examples.mastersCitations.logFire
import druckeryn.examples.mastersCitations.openPdf
import druckeryn.documentStructure.BookElements.TableOfContents
import druckeryn.typesettingConstructs.InspectionElements.PageNumberOf
import druckeryn.documentStructure.RichText.RichStringFormatting
import druckeryn.documentStructure.BookElements.ParagraphStyleSetter
import druckeryn.documentStructure.BookElements.SectionTitle
import druckeryn.typesettingConstructs.CommonIndents.noIndent
import druckeryn.util.SettableOnce
import druckeryn.documentStructure.DocumentStructure.BreakElement
import druckeryn.documentStructure.BookElements.Image
import druckeryn.documentStructure.BookManuscript.BookToCodexWriteHead
import druckeryn.typesettingConstructs.Codex.ManuscriptToCodexWriteHead
import druckeryn.typesettingConstructs.Codex.CodexStyleWriteHead
import druckeryn.documentStructure.DocumentStructure.ManuscriptContentsWriteHead
import druckeryn.documentStructure.DocumentStructure.ElementToHBoxSetter
import druckeryn.documentStructure.BookElements.EnforceWidth
import druckeryn.documentStructure.BookElements.RatioOfInitialPage
import druckeryn.documentStructure.BookElements.EnforceHeight
import druckeryn.documentStructure.BookElements.AbsoluteSize
import com.whitemagicsoftware.keentype.lib.KeenType
import druckeryn.documentStructure.BookElements.SvgImageHelpers.ImageFromSVGString
import druckeryn.maths.ManualTexExpression
import druckeryn.maths.BinaryOpExpression
import druckeryn.maths.toTex
import druckeryn.maths.TexPredefinedExpressions
import druckeryn.maths.given_RegnellExp_ManualTexExpression
import druckeryn.maths.TexPredefinedSymbols._
import druckeryn.maths.given_RegnellExp_SymbolExpression
import druckeryn.maths.NumberExpression
import druckeryn.maths.given_RegnellExp_NumberExpression
import druckeryn.maths.given_RegnellExp_BinaryOpExpression
import druckeryn.maths.TexPredefinedExpressions.squareSuperEq
import druckeryn.maths.TexPredefinedExpressions.:=:
import druckeryn.maths.SymbolExpression
import druckeryn.maths.given_RegnellExp_UnaryOpExpression
import druckeryn.maths.RegnellExp
import druckeryn.maths.TexPredefinedExpressions.over
import druckeryn.maths.numEx
import druckeryn.maths.given_RegnellExp_BigPreceedingOperator
import druckeryn.maths.TexPredefinedExpressions.__
import druckeryn.maths.given_RegnellExp_SuperAndSubscriptedExpression
import druckeryn.maths.given_RegnellExp_EmptyExpression
import druckeryn.documentStructure.DocumentStructure.ElementSetterWriteHead
import druckeryn.maths.SettableEquations.Equation
import druckeryn.maths.SettableEquations.equationSet
import druckeryn.typesettingConstructs.pageConstants.ProvidedPageTemplates.A4SingleColumnPageWithNumbers
import druckeryn.typesettingConstructs.pageConstants.ProvidedPageTemplates.A4DoubleColumnPageWithNumbers
import druckeryn.typesettingConstructs.pageConstants.ProvidedPageTemplates.A5PageWithNumbers
import druckeryn.typesettingConstructs.pageConstants.ProvidedPageTemplates.RoyalOctavoWithNumbers
import druckeryn.typesettingConstructs.pageConstants.ProvidedPageTemplates.CrownQuartoWithNumbers
import scala.reflect.Typeable
import druckeryn.documentStructure.BookElements.BorderArgs
import druckeryn.documentStructure.BookToCodex
import druckeryn.html.BookToHTML
import druckeryn.documentStructure.PlainTextSource.Elements
import druckeryn.html.HtmlGeneratorWriteHead
import druckeryn.html.HtmlCompiler.toHtml
import druckeryn.typesettingConstructs.BoxAndGlue.SectionBreak
import druckeryn.documentStructure.BookManuscript.BookPlate
import druckeryn.documentStructure.HoldsOtherElements
import druckeryn.util.TypeTestHelpers.IterableTypeable
import druckeryn.documentStructure.BookElements.WithBackground

object mastersThesis:
  case class Code[A](innerPlate: BookPlate[A]) extends HoldsOtherElements[A]:
    def subElems: List[A] = innerPlate.subElems

  given [A: Typeable]: Typeable[Code[A]] with
    def unapply(x: Any): Option[x.type & Code[A]] = x match
      case c: Code[?]
          if IterableTypeable[A, List[A]]
            .unapply(c.innerPlate.contents)
            .isDefined =>
        Some(x.asInstanceOf[x.type & Code[A]])
      case _ => None

  def genBook(path: String, typesetter: KeenType) =

    type MastersAddedElements = Equation[?] | Code[?]
    given tt: Typeable[MastersAddedElements] =
      summon

    val manuscript = BookConcrete[MastersAddedElements](using tt)()
    import manuscript._
    import manuscript.stringToInline
    import manuscript.unary_-
    type Macro = manuscript.Macro
    def > : manuscript.MacroFactory = manuscript.>

    val troff: Macro = > { -Monospace("troff") }
    val eqn = SmallCaps("eqn")

    given citations: mutable.IndexedBuffer[Citation] = mutable.IndexedBuffer()
    val track = Track()

    var imgHandle: Option[Image[CombinedElements | MastersAddedElements]] = None

    def P(
        init: (BookConcrete[MastersAddedElements] ?=> ?)
    ): BookConcrete[MastersAddedElements] ?=> Unit =
      (b: BookConcrete[MastersAddedElements]) ?=>
        val mostRecent = b.contents.toList.lastOption
        manuscript.P {
          if mostRecent.isDefined && mostRecent.get
              .isInstanceOf[SectionTitle[?]]
          then NoIndent
          init
        }

    def CodeBlock(init: (BookConcrete[MastersAddedElements] ?=> ?)): Macro =
      b ?=>
        b.add(
          Code[CombinedElements | MastersAddedElements](
            BookPlate(b.runInit(init))
          )
        )

    def code(is: MixedInline*) = Monospace(is*)

    val borderArgs = BorderArgs(Color(0, 0, 0), (2, 2, 2, 2), (0, 5, 0, 2))

    val text = manuscript write {
      -TableOfContents()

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
        -", to enable typesetting, allowing an author to write a source text, annotate it with semantic labels tied to typesetting rules, and then generate a resultant document (or documents) with good typography. "
        -"The intent is for a user to describe a source text once. Markup will imbue the text with semantic meaning. Then, the writer specifies typesetting rules and logic for each semantic object per output medium."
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
        -"Typesetting also concerns the method of making typographical choices on the scale of sentences and paragraphs. "
        -"Traditional pages have a fixed area in which content can be placed (defined by the page's size and the choice of margin size), and sentences longer than this area must be ";
        -em("broken"); -". "
        -"The typesetter must choose where to break sentences, minimising space between words and characters, avoiding sequential lines with the same starting word, and breaking individual words with hyphens in accordance with the conventions of their working language."
      }
      P {
        -"Once sentences have been broken, the typesetter chooses the distance between the sentences, usually determined relative to the font's size. "
        -"Indentation (of a width of the typesetter's choice) is typically added to the start of every paragraph that comes after another, to aid legibility."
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
        -Italicised("italic fonts, "); -b("bolded fonts, ");
        -underlined("underlining the text"); -", or doing ";
        -Italicised(b(underlined("any combination thereof")))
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
          "small caps , and usually eschews speech marks while retaining other punctuation"
        ); -Cite(reaperMan); -". "
        -"Small caps were chosen for this character's dialogue due to the effect the font's shape has on the reader. "
        -"It could not be so easily substituted without affecting the artistic intent of the work, while the choice of italics or bold for emphasis could be considered a more utilitarian concern."
      }

      Section("Digital Typesetting")
      P {
        NoIndent
        -"If typesetting is solely the process of arranging text and glyphs (and therefore also the space around them), a minimal piece of software to “do typesetting” is easy to imagine. "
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
        -Cite(sileManual, ", p.1"); -". "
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
          lb {
            -"The Knuth–Liang Hyphenation Algorithm ";
            -Cite(liangHyphenation)
            -" determines (for the English language) appropriate points at which a hyphen can be inserted into words, and thereby preventing the typesetter from having to make this judgement manually."
          };
          lb {
            -"The box-and-glue model, in which all textual elements occupy a box of fixed size. All characters occupy a box each, are arranged into a single box for a sentence, and multiple sentences are arranged into a single paragraph box. In between these boxes is glue, which has a set size but also a specified allowance for shrinking and expanding ";
            -Cite(texbook, ", p.63")
            -"."
          };
          lb {
            -"The Knuth–Plass Line-breaking Algorithm ";
            -Cite(breakingParagraphs)
            -" uses both prior advances to appropriately break a source text into paragraphs fitting a specified width. The stretching of glue elements required contributes to a badness function in various potential layouts, of which the badness-minimising layout is chosen."
          };
        }
      }
      P {
        NoIndent
        set"The ${TeX} language, used to specify input to the ${TeX} engine, was also originally created by Knuth. "
        set"Thanks to the space and power constraints of the systems it was designed to work on, it was necessarily designed as an imperative language ${Cite(latexLegacy)}. "
        set"Inside a ${Monospace(".tex")} source text file, the text itself is annotated with various markup constructs to control the typography. "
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
          )}). ${TeX}'s macro system is extremely open, granting control over many aspects of its typesetting system, though not always in intuitive ways. While powerful, it can lead to very difficult to diagnose errors. For example, if two different macros attempt to change the same functionality, or use the same registers, one or both will break, with a likely unpleasant and difficult-to-parse error message. This is a problem that ${TeX} passed on to its descendants."""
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
          )} for essays and articles, ${Monospace(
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
      P {
        set"""${LaTeX} innovated not as a typesetting tool, but as a user interface to an existing tool. It considers itself less of a typesetting tool and more of a tool to aid general document preperation. For example, chapters and headings created in ${LaTeX} through the dedicated commands are automatically numbered, furthering ${TeX}'s limited folio abilities. It enables users to skip that largely rote work, and it also prevents the work being repeated should the structure of the source text change on an edit or a rewrite pass."""
      }
      P {
        set"""${LaTeX}'s maturity has the side effect that there is very little that truly cannot be done in ${LaTeX}'s exosystem. Contributors have been independently developing new capabilities and features for decades. While as much a benefit as a liability, the end result is that no developments since have enabled anything entirely new. Instead, advancements in the art have staked out different opinions on what constitutes core features, and with what interface to provide them to users most easily."""
      }

      SubSection("EQN")
      P {
        NoIndent
        set"""Forgoing a generalist approach is ${eqn} ${Cite(
            typesettingMathematics
          )}, “A System for Typesetting Mathematics”. This system of macros for ${Monospace(
            "troff"
          )} was designed solely for mathematical equations and formulae: a preprocessor converts it into ${Monospace(
            "troff"
          )} markup before compilation."""
      }
      P {
        set"""Instead of a single stream of source text with syntactically-distinct commands to produce equations (the approach taken by ${TeX}), ${eqn} provides a natural language syntax for many of its operations. Consider the equation"""
      }
      // imgHandle = Some(VectorImageFromSource("images/sum_example.svg"))
      -Equation.toEq(
        (sum to infinity from (i :=: !0))((x __ i) :=: (+"π" over (!2)))
      )

      P {
        set"To produce this in ${LaTeX} the source text is ${Monospace("\\sum_{i=0}ˆ{\\infty} x_i = \\frac{\\pi}{2}")}. "
        set"""The equivalent ${eqn} code is ${Monospace(
            "sum from i=0 to infinity x sub i = pi over 2"
          )}. The natural language syntax is significantly easier to understand than the $LaTeX source, especially without reference to the completed formula. The reason for this is that ${eqn} was designed to be used by “people (for example, secretaries) who know neither mathematics nor typesetting.” ${Cite(
            typesettingMathematics
          )}. Another feature to enable this simplicity is that, opposed to a language with markup (which assumes that text is source for the document unless it is marked as a command) ${eqn} assumes that every input string is grammatically significant unless it is wrapped in " marks."""
      }
      P {
        set"""The language lives up to this ideal imperfectly. Someone transforming a handwritten copy of the equation above into ${eqn} would need to know the semantic meaning of the Σ construction, whereas someone with truly no knowledge of mathematical convention would see only a capital sigma, an infinity symbol above it, and a small equation beneath it. Input formulas must be converted to their semantics and written in ${eqn} linearly, only for ${eqn} to convert again from semantic to visual form. Neither could ${eqn} allow you to produce a symbol other than Σ to represent summation, constraining you to mathematical convention in all cases, as opposed to merely most of them."""
      }
      P {
        set"""In addition, not every concept was translated perfectly to natural language. ${em(
            "Piles"
          )}, used to set text in a grid, are written by specifying each column in a row, writing each column top to bottom before writing all columns left to right. This is perpendicular to the English convention, which reads text left to right before moving vertically. As a result, ${eqn} piles are not as immediately understandable as the rest of the language."""
      }
      P {
        set"""$eqn includes a macro language through the ${Monospace(
            "\\define"
          )} command. Also similarly to $TeX , it arranges glyphs into blocks when typesetting, before arranging the blocks relative to each other."""
      }
      P {
        set"""Unlike $TeX , there is little control over the specifics of the final output. There is no concept of glue, decreasing control over precise symbol placement. $eqn makes no effort to improve ${Monospace(
            "troff"
          )}’s existing controls over margins and other structural elements, delegating responsibility to its parent."""
      }

      SubSection("SILE")
      P {
        NoIndent
        set"""SILE (usually set without small caps) was created by Simon Clozen as an iteration on $LaTeX ${Cite(
            sileManual,
            ", p.2"
          )}. It was designed to create typography for non-mathematical text. Clozen held that the Hyphenation Algorithm, the Line-breaking Algorithm, and the box-and-glue model were “the parts of $TeX that people actually use.” Going so far as to describe itself as a “modern rewrite of $TeX”, SILE's design differs in a number of ways."""
      }
      P {
        set"""SILE does not interpret an imperative language, but operates on an XML-like object tree, despite including a $TeX-like language, called SIL. SIL is in fact parsed as an object tree before any typesetting begins. This is in contrast to $TeX, which operated on an imperative language due to the memory constraints of the systems of the time ${Cite(
            latexLegacy
          )}. SIL is not the only input that SILE can operate on — it is also possible to have the engine accept XML input directly."""
      }
      P {
        set"""The typesetting logic is implemented in Lua, and can dynamically interpret Lua contained within input files. While SIL provides a macro language, it is recommended to perform tasks of any notable complexity by creating Lua functions, taking the opinion “that programming tasks should be done in a programming language” ${Cite(
            sileManual,
            ", p.77"
          )}. With care, almost any aspect of the typesetting process can be overridden with sufficient Lua knowledge. The example of “Snake Justification” given on the SILE website shows how even fundamental operations such as inserting space between sentences and margins can be harnessed for specific effects ${Cite(
            sileSnakes
          )}. This ability is an important advantage for SILE as the lack of a full programming language has been noted as a weakness of $TeX when attempting to perform any “nontrivial operation” ${Cite(
            texLookingBack
          )}."""
      }
      P {
        set"""Another innovation made by SILE is the ${em(
            "frame"
          )} system, a method of specifying layout. A user can define multiple areas within a page called frames, and an order between them. Text written on a page attempts to fill each frame in sequence. This system can be used to intuitively define where different elements on a page should be set without having to manually specify the location of each bit of text. However, “messing about with them dynamically seems to create more problems than it solves” ${Cite(
            sileManual,
            ", p.66"
          )}, and so it is a feature that provides ease to a user seeking to define page layout, as opposed to a fundamental overhaul in typesetting processes."""
      }
      P {
        set"""SILE incldues a number of packages allowing for $LaTeX-like help with document creation. The ${Monospace(
            "book"
          )} package includes commands for chapter and section typesetting and number generation. Other included packages help with automatic footnote setting, rotating arbitrary elements, and writing chords above lyrics."""
      }
      P {
        set"""Multilingual content is touted as a large focus of SILE. Text with different directional runs is handled natively and without difficulty. Similarly, text that is written top-to-bottom or in an “ox-turning” layout is simply handled. Doing so in $LaTeX requires additional packages and markup around the counter-directional text. This example is perhaps emblematic of SILE's strengths. There is little it can do that truly cannot be done in other typesetting systems. However, it makes it much simpler to use common functionality without needing to use external packages, and simpler to define your own solutions to problems in Lua as opposed to grappling with an unfit-for-purpose macro language."""
      }

      Section("Descriptive Markup")
      P {
        NoIndent
        set"""The typesetting systems covered so far use languages that can be termed ${em(
            "procedural"
          )} markup languages ${Cite(typstThesis)}."""
      }
      P {
        -"""Procedural markup languages insert markup instructions directly alongside their source text. This is either done directly by the user, or indirectly through macro expansion. These instructions are then processed linearly by the typesetting engine."""
      }
      P {
        set"""By contrast, a ${em(
            "descriptive"
          )} markup language annotates the source text solely with semantic meaning. This source text is processed at a separate stage to when it is read to produce the visual output. This separate stage is carried out by a ${em(
            "styling"
          )} system."""
      }
      P {
        set"""The division is not always clear cut, as has been seen. $TeX is certainly procedural, as is ${Monospace(
            "troff"
          )}. $LaTeX appears in most cases to be descriptive, with its commands for structural elements such as chapters and sections: it uses $TeX’s procedural language to create descriptive elements. SILE follows in similar footsteps."""
      }

      SubSection("HTML and CSS")
      P {
        NoIndent
        set"""A descriptive markup language that is ubiquitous is HTML, used to describe web pages. It was developed analagously to the pre-existing language SGML ${Cite(
            htmlOriginal
          )}. While it has since developed a great many features independently, its overall structure has remained the same."""
      }
      P {
        set"""HTML (and other SGML-derived languages) surround elements in angle-bracketed tags to imbue them with semantic meaning, ${Monospace(
            "<p>like so<\\p>"
          )} ${Cite(sgml)}. Tags ${Monospace("h1")} through ${Monospace(
            "h6"
          )} denote decreasing levels of heading, while ${Monospace(
            "p"
          )} tags denote body text. Elements can also be sorted into ${em(
            "classes"
          )} or given unique ${em("IDs")} ${Cite(htmlStandard)}. ${Monospace(
            "div"
          )} elements can be used to group elements as the author sees fit, arranging the whole document into a tree structure."""
      }
      P {
        set"""These classes and IDs are then used by the web’s preferred styling system, CSS. CSS specifies typesetting procedures for each element, class, or ID present within an HTML document. The C, standing for ${em(
            "cascading"
          )}, means that styling information defined on a top-level element propagates to its children. For example, to keep all of the text elements (headers, body text, etc.) within the same ${Monospace(
            "div"
          )} centred, text justification would only need to be defined once, on that top level document. If a child’s styling conflicts with its parent’s, the child’s typesetting (being more ‘specific’) takes precedence ${Cite(
            cssThesis
          )}. For complex styling rules, a sequence of selectors can be defined: ${Monospace(
            "div.document > div.sidebar > .title"
          )} is a selector that defines styling for any element with the ‘title’ class that is within a ${Monospace(
            "div"
          )} with the ‘sidebar’ class that is itself within a ${Monospace(
            "div"
          )} with the ‘document’ class."""
      }
      P {
        set"""A key strength of the HTML–CSS duo is that multiple HTML documents can use the same CSS styling, allowing for visual consistency across a website. Conversely, the same HTML page can be styled with multiple different stylesheets depending on the use case: for instance, using different styling if a user is viewing a page on a constrained mobile phone screen or on a larger desktop monitor ${Cite(
            multipurposeWebPublishing
          )}. This is a very clear benefit only made possible by separating presentation and content."""
      }
      P {
        set"""A downside of HTML is the purposefully small number of elements, limiting the possible document structures. The ability to define custom typesetting on ${Monospace(
            "div"
          )} elements ameliorates this issue somewhat, but this still falls short of full customisability ${Cite(
            multipurposeWebPublishing
          )}. In many cases, HTML's limited element set is sufficient to encode all the desired elements in a source text, but this drawback is fatal for more adventurous uses."""
      }
      P {
        set"""Another is that HTML and CSS cannot insert elements, and therefore there is limited control over a documents structure and opportunity for dynamic content generation. Many creature comforts available to an author in $LaTeX, such as automatic citation generation or a table of contents, are not possible purely with the structure and stylesheet approach."""
      }
      P {
        -"""It is important to note that HTML–CSS is not a full typesetting system. Typesetting tasks such as line breaking are performed by the web browser or other system interpreting the documents. These implementations can (and do) frequently differ."""
      }

      SubSection("XML and XSL")
      P {
        NoIndent
        set"""XML is also a descendant of SGML, different mostly from HTML in its ability to allow authors to define new elements ${Cite(
            multipurposeWebPublishing
          )}. In general structure and approach it is similar, using an angle-bracketed tag system to define a document as a tree of tagged elements."""
      }
      P {
        set"""The favoured style system of XML is a family of technologies called XSL: a format called XSL-FO, and a format called XSLT for describing document transformation. XSLT can be used to produce structures such as tables of contents, or automatically produce chapter numbers. While frequently used for XSL-FO output, it can be used to transform XML documents into any form, including other HTML pages. XSL-FO itself is a particular XML format containing both typesetting and content that targets a specific format, such as ${SmallCaps(
            "pdf"
          )}. A later processing stage produces this desired output document. For instance, XML can define instances of a custom data type. XSL can transform those instances into typeset elements ready for physical printing that have no relation to each other on a logical level but are typographically consistent."""
      }
      P {
        set"""This overcomes HTML's lack of customisability. However, XML is not without fault either. The bargain in XML’s design is that “keeping the encoding simple will make metadata easy to read with decreased expressivity whereas a more complex encoding will allow for more expressive semantics” ${Cite(
            multipurposeWebPublishing
          )}. HTML can already be unwieldy to manually author, especially if ${Monospace(
            "div"
          )} tags are used to build up layouts or adventurous typesetting effects. XML's increased complexity naturally exacerbates this issue. External authoring applications reduce complexity, but impose their own limitations: an author can only interact with an XML document through an external application in the way's that application's creator anticipates and provides. In other words, XML's verbosity removes the user from the typesetting system itself, and encourages them to use an external application: one that could then impose its own limitations."""
      }

      SubSection("Typst")
      P {
        NoIndent
        set"""Perhaps the simplest to use typesetting engine is Typst ${Cite(
            typstGithub
          )}. “Designed to be as powerful as $LaTeX while being simpler to use”, Typst's syntax is inspired by the markup language Markdown ${Cite(
            typstLatex
          )}. To produce a heading equivalent to the one above, a simple ${Monospace(
            "=== Typst"
          )} is required, as opposed to $LaTeX’s ${Monospace(
            "\\subsection(Typst)"
          )}. Source text is both easier to write and also to understand at a glance. While this markup (and others, such as the use of ${Monospace(
            "-"
          )} or ${Monospace(
            "+"
          )} for bulleted or enumerated lists) is only syntactic sugar around core Typst functions, the ease of use these shortcuts present is remarkable. Many functions that $LaTeX outsources to other packages are provided natively in Typst, such as bibliographies or drawing vector images."""
      }
      P {
        set"The textual typesetting abilities of Typst owe much to $TeX, as it implements the Knuth–Plass line breaking algorithm, and the same box-and-glue model that is now familiar."
      }
      P {
        set"""The mathematical typesetting Typst provides is not dissimilar to $eqn. Within the dedicated “maths mode”, declared similarly to $TeX, all natural language is assumed to be syntactically significant unless encapsulated within " characters. As a result, characters such as $delta can be written without the need for a slash, as in $LaTeX. Characters such as ≤ are also substituted for automatically from ${Monospace(
            "<="
          )}. The $LaTeX equivalent is ${Monospace(
            "\\leq"
          )}, which is significantly less obvious to the newcomer and, again, less readable at a glance. The syntax is updated somewhat from $eqn's, however, such as using ${Monospace(
            "\\^"
          )} and ${Monospace(
            "\\_"
          )} for super- and sub-scripts, instead of the more verbose ${Monospace(
            "sup"
          )} and ${Monospace("sub")} instructions."""
      }
      P {
        set"""As well as a Content Mode and a Maths Mode, Typst features a full programming language in ${em(
            "Code Mode"
          )}. This language “parallels” Python ${Cite(
            typstLatex
          )}, especially in its dynamic type system with inference, and features many hints from Functional Programming approaches, such as first-class citizen functions, lambdas, and function composability ${Cite(
            typstCodeMode
          )}. Through a labelling system, Code Mode can interact with information from multiple locations in a source text file, as well as a limited amount of interaction with the final typeset product (such as creating page numbers only after the pages have been determined). Through Code Mode, dynamic content generation can be made simple, such as generating a table from an array or mathematical sequence, or repeating data consistently throughout a document in different formats. However, it is short of some conveniences of a modern programming language, with a somewhat limited scope. One notable omission is the lack of user-defined data structures, such as classes, structs or enums."""
      }
      P {
        set"""Code Mode is also used for the “show and set” function combination from which Typst derives much of its automated layout power. Show rules define or override functionality to generate new content from source text. An example of this is adding numbers to chapter titles, or automatically appending a trademark symbol to brand names. Set rules then govern the familiar typesetting that applies to that element, such as setting headings in a larger and bolded font. These rules offer an extremely open interface to a user to style their documents however they wish, using the same Code Mode constructs as anywhere else in the source text (including control flow for very complex rules-based typesetting). The split between Show rule (determining additional content) and Set rule (determining only typesetting), removes any ambiguity about which parts of a program handle typesetting and which handle text creation, an ambiguity that, as seen, is present $TeX and its derivatives. This model of typesetting allows for a separation of concerns that other systems do not match, making it easy to create content in."""
      }
      P {
        set"""The design objective of keeping Typst simple and Markdown-adjacent does lead to limitations in the standard feature set, under the presumption that a user will find it simple to plug any gaps themselves with Code Mode. An example of this repeated enough that it appears to be a principle is the insistence, in the default feature set, of labelling content with semantic meaning as opposed to specific typographic instructions. Typst includes two styles of emphasis by default: ${Monospace(
            "_first_"
          )} and ${Monospace(
            "*second*"
          )}. Respectively, these will default to being typeset as italic and bolded text. However, if a user desires specifically italic text, there is no way to encode this in the markup in the source without creating a new function. This issue is exacerbated by the fact that either italic or bolded text is suited for emphasis in different situations ${Cite(
            practicalTypography
          )}. The provided constructs are sufficient for most use cases, but not all."""
      }
      P {
        set"""The set and show paradigm also does not offer a fully clean break along conceptual lines. The format in which headings display their numbers is determined inside of a set rule, despite the fact the numbering function could produce a significant amount of content (as it is fully determinable by the user). There is no way to recursively call previously defined show or set functions, either. If a user wants to modify a header's show function, they must take care to include numbering information the same way the original show function does, or to ensure they are only altering the show function of the body of the header and not the header itself. In addition, there is no way to define set functions for user-defined functions. This limits the extensibility of the language, reducing the data structures that can be mimicked (and thus legibly expressed) by Typst."""
      }
      P {
        set"""These issues can be written off as Typst designing itself for ease of use in the majority case, as opposed to being conceptually “pure” or providing a large suite of functions by default. A more visible limitation in Typst is the lack of layout control. Typst lacks any analogue to SILE's frame system. A user can mark a page as having a certain number of columns, or set content in a rigid grid, but there is no facility for arbitrary layout, or to have content cleanly flow into sections without manually specifying which words go into which frame section."""
      }

      Section("WYSIWYG Editors")
      P {
        NoIndent
        -"The typsetting systems covered so far require the user to manually insert markup alongside source text content to allow the typesetting engine to create intelligent typography."
      }
      P {
        set"""WYSIWYG (“What you see is what you get”) editors necessarily feature a strong graphical component, allowing the user to view the text and its typography as the work is being edited ${Cite(
            oxfordDictionaryofInternet
          )}. In such systems, while the user manually specifies at least some of the typesetting instructions, the specifics of it are hidden from them. Rather than seeing a ${Monospace(
            "\\textbf"
          )} command, as they would in $LaTeX, the user sees just ${Bolded(
            "bold text"
          )}. To produce this result, the user either uses a keyboard shortcut or presses the ‘Bold’ button on a ribbon or toolbar, instead of contending with specific syntax and markup instructions."""
      }

      SubSection("Microsoft Word")
      P {
        NoIndent
        set"""The archetypical WYSIWYG editor is Microsoft Word, which has spawned many sufficiently-similar variants, such as Google Docs or LibreOffice Write. It is used by tens of millions of users around the world, far outstripping the users of $TeX or its descendants ${Cite(
            wordBible
          )}."""
      }
      P {
        set"""The main advantage in such systems is accessibility. Immediate feedback between keyboard and button input means that the inner workings of these systems can be understood easily. The most common operations (such as changing fonts, breaking paragraphs, or breaking pages) are made as simple as possible. Typographical decisions can be easily iterated on thanks to the ease of editing and the speed of feedback. This graphical ease has led to Word and its ilk being adopted en masse in the world of business, and they are even frequently taught in schools, underlining the paradigm's ubiquity."""
      }
      P {
        set"""As well as typesetting abilities, Word allows the user to imbue words with semantic meaning. Its “style” system allows designating chapter headings, regular content, titles, or subheadings. The user can also create their own styles for whatever purpose they want. And, similarly to $LaTeX, Word comes prepackaged with various styles fit for common usages, such as books or internal business memos."""
      }
      P {
        set"""Arguably this accessibility works to Word's detriment. It easy enough to increase the space between a heading and the following content that many users are tempted to insert newlines until the size looks right, instead of adjusting the heading style. Similarly, if a widow has occurred at the end of a page, a user might attempt to insert newlines until the entire paragraph is on the next page. Users may not even know that the style system exists, creating headings by changing the font by size and boldness, and then copy-and-pasting the resultant formatting wherever it is needed to save time. Improperly created Word documents, therefore, are ${em(
            "extremely"
          )} brittle to change. If a user wants to change how headings are set, they must change each heading individually. If the page size changes, or edits to earlier content moves the resultant position of later content, then there can be glaring whitespace resulting from quick fixes that should have instead used more sophisticated typesetting tools. Such issues can cause “an uneven and unprofessional appearance” in output ${Cite(
            wordBible
          )}."""
      }
      P {
        set"""Word also lacks any strong layout capability. It assumes that the text the user wants can fit within a certain number of columns, with room for headers and footers. Any other attempts at layout, such as footnotes to the side of the text they refer to, will be resisted. Since the actual data and logical information Word processes to produce its visual output is obscured from the user, it can be difficult to diagnose and solve layout problems, such as those resulting from image and text wrapping. Changes that seem logical to a user can result in damage to the formatting of their whole document."""
      }

      SubSection("InDesign")
      P {
        NoIndent
        set"""Adobe InDesign, on the other hand, is explictly designed for its layout capability. It allows users to define frames and a relation between them, as well as other visual elements such as images. It is this frame system that inspired SILE's similar approach. ‘Master’ pages can be defined for a style to be repeated multiple times, and then individually overriden for stylistic exceptions. InDesign is frequently used for book publishing and other publications with a strong visual element."""
      }
      P {
        set"""InDesign is not suited for most simple source text creation. Without changing or repeated layouts, much of its toolset would go unusued. It performs very little typography by itself, but provides a user with a tool to visually and precisely specify what they intend, speeding up the creation of works where typography is a heavy element. It ${em(
            "can"
          )} interpret XML input, but the ability to automate any process is limited, and human intervention is almost always required ${Cite(
            craftingInterpreters
          )}."""
      }

      Section("Digital Creation")
      P {
        NoIndent
        set"""We have seen that the uses of digital typesetting systems stretch beyond merely the generation of good typography for a given source text. As a result, it is often efficient to not typeset existing work in these systems, but to ${em(
            "create"
          )} textual works in them in the first place. This section will explore the opportunities that good typesetting systems and software can offer authors, over traditional software for creating documents."""
      }
      SubSection("Editing and Version Control")
      P {
        NoIndent
        set"""One of the greatest advantages of digital content creation, as opposed to creation on physical media, is the ability to edit and revise freely pre-existing content. For a typesetting system specifically, this advantage is plainly stronger if iteration is fast, and the time from making a change, to viewing a result, and then to making another change, is short. This period will depend on processing time, and the intuitiveness of a system's interface. WYSIWYG editors have no time between making a change and seeing the result, and typically a small time to making another change (assuming it is simple). Similarly, if a user can immediately understand how to produce a certain effect, they will iterate faster, whereas if they need to look up unintuitive commands, iteration will be slower."""
      }
      P {
        set"""For typesetting systems specifically, which ingest human-readable source text files, the editing process is aided by interoperability with version control software such as Git. Source text files can easily be compared with previous iterations, and changes can be made without fear of losing any previous progress. Comparatively, Microsoft Word saves its files to a compressed archive, which Git ${em(
            "can"
          )} basically use, but without many of its most useful features, such as the ability to see line-by-line changes. """
      }
      SubSection("Output Transformation")
      P {
        NoIndent
        set"""Most typesetting is done with physical output media in mind: paper, in plain speech. There are a variety of “standard” paper sizes, such as the ISO 216 standard (where A4 paper and derivatives are defined). However, books are published in effectively any paper size that can be held in two hands. Some sizes differ by millimetres, and some by inches."""
      }
      P {
        set"""Good typesetting systems can not only deal with output media of arbitrary size, but will be able to output the same source text and markup to this size. Typesetting systems providing only definition in absolute measurements (whether inches, millimetres, or the 4.22 mm ${em(
            "pica"
          )} ${Cite(
            bringhurst,
            ", p.328"
          )}) will not be able to provide this, leaving large spaces where the page's size expands. Only proportional measurements, too, are insufficient, causing unwanted stretching of font sizes in proportion to each other and objective measurement. A good typesetting system, therefore, must provide a mix of both."""
      }
      P {
        set"""Certain markup instructions may make a document more brittle to change. As seen with Microsoft Word, manually inserted page breaks can cause issues when page sizes change. This issue would be mitigated if these markup instructions were only processed if the relevant page size was known to be the target. However, too many of these conditional instructions in a row could easily bloat the source text, making it more difficult to change, and simply shifting the brittle nature of the changes to a different part of the process."""
      }

      SubSection("Consistency of Repeated Data and Content")
      P {
        NoIndent
        set"""The tabletop role-playing game book ${em(
            "Pathfinder: Player Core"
          )} describes the arithmetic to be performed on a dice roll once one is thrown for various types of situation ${Cite(
            pathfinderplayercore
          )}. Each description is written with a formula: ${Monospace(
            em("Roll type"),
            " = ",
            em("dice"),
            " + ",
            em("source"),
            " + proficiency bonus + other bonuses + penalties"
          )}. This exact description appears eight times from pages 403 to 405 alone, with only the italicised parts changing (and the ${Monospace(
            em("dice")
          )} value only taking the values ‘10’ or ‘d20 roll’). Programmers are well versed in the dangers of repetition. A decision to change the wording of this arithmetic would necessitate eight rewrites in these three pages alone. Inconsistencies in the final published product could lead to costly reissues or confusion in the final product. These repeated phrases could easily be automated in the functions or macros that a typesetting system allows."""
      }
      P {
        set"""It is not just repeated content that can be automated in this way, but also typography. Keeping the appearance of chapter headings consistent is a simple task compared to the challenge of transcribing ${em(
            "eight hundred and fifty three"
          )} (853) ‘feats’ which all share the same structure, format, and typesetting. The title must be bolded, a line must separate the title from the prerequisites section, and another from the description, and any tags applied from a set list must have a coloured background applied to them. Such a task would be prohibitively expensive without automation of styling. In a typesetting system, a single macro or function would be sufficient to handle all of these would need to be required to handle all of these."""
      }
      P {
        set"""An extreme example of this utility is seen in ${em(
            "The Northern Caves"
          )}, a web-published novella ${Cite(
            northernCaves
          )}. From Chapter 3 onwards, the text is frequently set in the style of an early-2000s forum chain. Characters’ writings are annotated not only with their identifier, but also a ‘signature’ at the bottom of their dialogue, and several repeating bits of information. In addition, each message is marked with a timestamp, which increments at uneven rates with each post. Automation would clearly be helpful here: each character's unique formatting could be specified once in a macro or function, which would then be called for each of their dialogue lines."""
      }

      SubSection("Multiple Output Formats")
      P {
        NoIndent
        set"""The above two opportunities converge when the author desires their work to be published into multiple different mediums. Increasingly, books are being published in paper but also in e-book formats (such as the ${SmallCaps(
            "epub"
          )} format). In addition, some books are published online in ${SmallCaps(
            "html"
          )} format, such as ${em(
            "Game Programming Patterns"
          )} ${Cite(gameprogrammingpatternsbook)}. This book's ${SmallCaps(
            "html"
          )} output mimics closely the formatting of the print book, with the exception of any page breaks, and therefore headers or footers. """
      }
      P {
        set"""Different mediums impose different constraints on their content. The process of moving from a medium with more constraints and markup to one with less is called “down-translation” ${Cite(
            multipurposeWebPublishing
          )}. For instance, moving from a $LaTeX document to a book is down-translation: the distinction between breaking and non-breaking spaces is lost in the typesetting process, among other losses. Moving from a book to a single web page with equally-sized columns for text (to ensure consistency in e.g. linebreaking) is also down-translation: the distinction between pages is lost, as are elements such as page numbers. Similarly, moving from a source text to one with more markup is called up-translation. The up-translated document can selectively ignore the additional markup to be down-translated to a wider range of formats as well as the original."""
      }
      P {
        set"""Another example of this from the world of fantasy gaming is the ‘Dungeons & Dragons: Player’s Handbook: 5th Edition’ ${Cite(
            playersHandbookDnd
          )}, a game rulebook which is also published online on the service ${em(
            "D&D Beyond"
          )} ${Cite(
            dndBeyond
          )}. Both published versions of this book feature the same text and images, but the layout differs vastly between the two. The physical book has its text set in two columns in serif and coloured fonts, with the images either occupying a full page, nestled in the corners, or breaking the text columns. Online, the text is in a single column with monochrome, sans-serif fonts and images either wrapping text around them on the sides of the column or breaking the text entirely – all set in a single continuous “page.” These formats are vastly different. The ability to write them both in a single source and then have multiple ‘compilation targets’ would ensure absolute consistency between these two mediums."""
      }
      P {
        set"""Separate from the ${SmallCaps(
            "html"
          )} version of the book, D&D Beyond also provides the ability to search and individually view small parts of the rules. This is done by storing individual rule fragments in a database. The ability to generate a source text in online and paper form from this database would ensure that there was a single source of truth for the information within every published version."""
      }

      SubSection("Audience-tailored Output")
      P {
        NoIndent
        set"""It is useful in many situations to generate different documents intended for different audiences and purposes from a single source text. An example would be generating an exam and its mark scheme from a single file. As with the other instances of reuse in the above points, the advantages are the consistency of information between multiple outputs as they all share the same source. Another example is generating lyrics for a song, optionally with the chords or music staves displayed alongside it. A third is generating a script or screenplay with multiple characters, and being able to create cut down versions with single characters for actors wishing to learn lines — or expanded versions with additional directorial details for lighting and sound designers."""
      }

      SubSection("Structural Consistency")
      P {
        NoIndent
        set""""As seen with $LaTeX, typesetting software can automatically generate chapter and heading numbers and references in different styles. When this task is handled automatically, it makes the source text more flexible to change, allowing chapters and headings to be rearranged without worrying about consistency in numbering, for example."""
      }

      Section("DSLs")
      P {
        NoIndent
        set"""Every typesetting system seen has been used either with a graphical interface, or its own input language. These can safely be described as “Domain-specific Languages”, which are languages designed to aid in one particular domain (markup of source text) as opposed to generalist use. They eschew general expressiveness in exchange for utility in their chosen aspect ${Cite(
            domainSpecificLanguages
          )}."""
      }

      SubSection("Existing Typesetting DSLs")
      P {
        NoIndent
        set"""$TeX / $LaTeX, Typst, $eqn, and SILE all provide DSLs for their use. These are termed ${em(
            "external"
          )} DSLs, as they are “represented in a separate language” to the engines that operate on them ${Cite(
            domainSpecificLanguages
          )}. Put more simply, they are written in languages intended to be operated on by programs written in other languages, as opposed to being, say, libraries of those other languages."""
      }
      P {
        set"""SILE's DSL, SIL has an explicitly similar syntax to $LaTeX ${Cite(
            sileManual,
            ", p.15"
          )}. Typst, while being different in its markup, was similarly created as a response to $LaTeX's popularity ${Cite(
            typstThesis
          )}. However, all of these languages share similar attributes."""
      }
      P {
        set"""$LaTeX, SIL, and ${Monospace(
            "troff"
          )} share a macro language. As noted, this is best suited to simple tasks, but are difficult to work with for more complicated programming procedures ${Cite(
            texLookingBack
          )}. SIL and Typst feature also a more feature-fledged programming language: SIL allows hooking into the core Lua engine, while Typst's DSL contains its own almost-generalist programming language, here called Code Mode. All of these languages share common problems, beyond those already individually described."""
      }
      P {
        set"""None of these macro or programming languages feature a static type system. Static type systems “prevent unsafe and ill behaved programs from ever running”  ${Cite(
            cardelliTypeSystems
          )}. As a result, all of these typesetting engines leave themselves open to undesirable and unpredictable behaviour. This can lead to one of two outcomes for the user."""
      }
      P {
        set"""The first is that produced error messages are unhelpful to diagnosing the problem. Using the $LaTeX ${Monospace(
            "fp"
          )} package to dynamically but mistakenly add an integer to a macro (e.g. ${Monospace(
            " 1 + \\eqn"
          )}) results in over 40 error messages attributed to the correct line, with none suggesting that an incorrect macro that does not produce a number was used."""
      }
      P {
        set"""The second is that the program ${em(
            "does"
          )} execute, producing undesired output. Typst makes no differentiation between a file’s name and its content through its type system. As a result, it is very possible that a user will try to generate source text based off an external file’s content, but succeed only in processing the file’s name. The only way to catch such errors is with manual checking. While it is unlikely any software could be used with no manual oversight of the output, it is desirable to reduce the class of errors that must be caught."""
      }
      P {
        set"""In addition, a type system in the language can easily avoid various semantic errors. To use the ${em(
            "Pathfinder"
          )} example once again, each written ‘feat’ has various required fields (name, level, description) and some that are not (requirements, class). As a result, it would be possible to write an ‘invalid’ feat through author error (such as forgetting to assign a level). While a $LaTeX macro or a Typst function ${em(
            "could"
          )} be made that would forbid such illegal constructions, it is a complex task, made much more complex if helpful error messages were desired. Strongly typed languages, especially those with strictly defined constructors for data types, are well used to dealing with such cases simply, however."""
      }
      P {
        set"""Every language except $eqn assumes syntactic insignificance of the source text unless specified otherwise with a command character. This can lead to errors where a user infringes on a command character in their source text. Wordy workarounds for the DSL’s syntax can reduce the legibility of the source text, and therefore the ability of the user to write and edit content inside it. For instance, every visible instance of a backslash in this document required the command ${Monospace(
            "\\backslash"
          )}. $eqn instead uses " characters to wrap text in which everything is syntactically insignificant, and outside of those sections, everything is assumed to be significant, improving legibility and reducing ambiguity about how commands interact with portions of the source text."""
      }

      SubSection("Internal DSLs")
      P {
        NoIndent
        set"""The other type of DSL is the ${em(
            "internal"
          )} DSL (referred to here as IDSL). An IDSL is “represented within the syntax of a general-purpose language” and “a stylized use of that language for a domain-specific purpose”. They can also be referred to as ${em(
            "embedded"
          )} DSLs ${Cite(
            domainSpecificLanguages
          )}. There are two approaches to IDSL creation: ${em(
            "shallow"
          )} or ${em(
            "deep"
          )} DSLs. Rather than being clearly-cut definitions, IDSL designs can borrow from both schools for different aspects of the problems they seek to solve ${Cite(
            dslsWithScala
          )}."""
      }
      SubSubSection("Shallow DSLs")
      P {
        NoIndent
        set"""A shallow DSL makes use of its host language’s features directly. The distinction between these DSLs and an API can be fuzzy ${Cite(
            domainSpecificLanguages
          )}. The main distinction is that DSLs are designed for language fluency, and “fluent interfaces follow a different set of rules” to regular API design, such as breaking the command-query distinction where it is appropriate for the language. However, they are similar in that a shallow DSL is ${em(
            "directly executable"
          )} by the host language. Host language features that can be borrowed for use in the DSL include control flow and functions. Therefore, languages that feature a minimal syntax for these tasks, such as function application with no brackets, are more suited to producing a more legible DSL syntax."""
      }

      SubSubSection("Deep DSLs")
      P {
        NoIndent
        set"""A deep DSL uses the host language to define an AST’s structure. A program written in the DSL defines a particular tree structure. The host language then operates on that tree. Because programs are assembled into a tree structure, they can be analysed and operated on before they are ‘run’. For instance, code optimisations can be carried out. As with shallow DSLs, a host that allows for creating such structures with minimal syntax is ideal for creating a legible language. For instance, if the AST is declared in an OOP language, then a language which allows the creation of objects without brackets or keywords would greatly increase legibility."""
      }
      SubSubSection("A spectrum of approaches")
      P {
        NoIndent
        set"""Alternatively, libraries and DSLs can be designed with aspects of both. An example is LogFire’s DSL ${Cite(
            logFire
          )}, using Scala as a host language. The majority of its structure is deep, with its user-defined rules for monitoring events interpreted by the compiler as an AST. When run, the AST is traversed to find and match specific conditions to events. However, the actions to be taken in response to those events are functions which are executed directly, a hallmark of a shallow embedding ${Cite(
            dslsWithScala
          )}."""
      }

      SubSection("Scala DSLs")
      P {
        set"The programming language Scala has a variety of features which make it ideal for the creation of IDSLs ${Cite(dslsWithScala)}."
      }
      StartList {
        lb {
          -"Scala allows for function calls without using parentheses, and method calls without periods or other syntax, reducing the amount of visual clutter around natural-language instructions."
        };
        lb {
          set"${em("Case Classes")} allow an AST to be easily and quickly defined and operated on. Building on the above point, their automatically-generated ${Monospace("apply")} functions allow them to be used in a DSL without obvious parentheses or syntax."
        };
        lb {
          -"Most operators in Scala are functions that can be redefined for specific uses, including basic arithmetic operators and most single symbols. This greatly expands the possible language that a DSL can use. There are few ideas that are impossible because they contain symbols reserved by the host language."
        };
        lb {
          -"Implicit type conversions can be easily defined, meaning that the benefits of a static type system can be obtained without also requiring large amounts of boilerplate to ensure correct typing."
        };
        lb {
          -"Scala supports both imperative and functional programming paradigms. Therefore, a DSL that provides some access to its host language's constructs opens up a lot of power for the people writing in that DSL."
        };
        lb {
          set"""${em(
              "Context functions"
            )} and the system of implicit arguments to functions allow for very expressive constructs to be used, reused, and composed with minimal ‘plumbing’. Functions can use information about the context they are being used inside without the user needing to explitly specify that information being passed in as a variable."""
        };
        lb {
          set"""As a JVM language, Scala benefits from a plethora of cross-platform libraries written either for Scala, or in other JVM languages such as Kotlin or Java. The user of a DSL will be able to fall back to one of these libraries if Scala itself cannot provide a certain feature. One example is the powerful ${em(
              "OpenPDF"
            )} library for Java, enabling ${SmallCaps("pdf")} output ${Cite(
              openPdf
            )}."""
        };
      }

      Chapter("Project Plan: ", Druckeryn)
      P {
        NoIndent
        set"""The plan is to create an internal DSL in Scala to aid with typesetting documents with appealing typography. By being hosted within Scala, it will provide powerful programming constructs without requiring them to be created from scratch, providing the greatest benefits of digital content creation. The task of greatest interest is to use Scala's type system to provide protections and a powerful syntax while allowing the typesetting and semantic constructs to be extended."""
      }
      P {
        set"""To be a successful typesetting system, it should automate enough tasks to allow ease of creation, while allowing enough room for manual specification to be truly powerful. The proposed project is currently called $Druckeryn. There are various features which are vital to complete, and others which are desirable but optional, and these are described here."""
      }

      Section("Typesetting Model")
      P {
        NoIndent
        set"""Typst's typesetting model (source file → show rules → set rules) offers advantages over the procedural languages’ approaches, separating concerns and removing ambiguity. I currently plan to follow a similar approach. There were several inconsistencies in Typst’s approach, which $Druckeryn will attempt to avoid."""
      }
      P {
        set"""Document generation will follow three stages:"""
        StartList {
          lb {
            set"""Source ${em(
                "Composition"
              )}: the DSL is interpreted and composed into a single source text represented as an AST. An author composes the majority of their work interfacing here."""
          };
          lb {
            set"""Content ${em(
                "Generation"
              )}: the AST of semantically significant content is expanded to an AST with less semantically significant information and/or more markup information. At this stage, for instance, chapter numbers will be inserted, while emphasis will be replaced with italic or bold fonts depending on the rules applied."""
          };
          lb {
            set"""${em(
                "Setting"
              )}: the AST of some semantic and some markup information is converted to a proposed layout of the content ${em(
                "for a given output medium"
              )}. Authors concerned with layout will do that work here."""
          };
        }
      }
      P {
        set"""This approach will place $Druckeryn’s syntax firmly into the realm of descriptive markup languages. Generation will be fluid between steps 2 and 3, as certain content is dependent on where it is set (for instance, the numbers in a table of contents depend on the chosen layout), and so each step may need to be repeated several times. This fluidity will necessitate an AST that combines content and markup. Scala’s type system can be used to ensure that no elements which require additional markup are present at the final stage."""
      }
      P {
        set"""Different ‘depths’ of DSL, along the spectrum described earlier, will be appropriate for each stage. The working assumption is that Composition will require a deep DSL, and Generation and Setting are more suited to a more shallow, API-like DSL."""
      }
      P {
        set"""Once these stages have been completed, an AST of typesetting instructions can be ‘compiled’ to a target output format, such as a ${Monospace(
            "pdf"
          )} file or a combination of HTML and CSS. The Setting stage will require knowledge of the target medium. Therefore, each target medium will require a function or object for the setting stage, and a function for compilation/output creation. The typesetting system will compose these functions with the other stages, or user-overriden versions of those stages, to grant full control of the text generation pipeline."""
      }
      P {
        set"""${SmallCaps(
            "pdf"
          )}s (of arbitrary size) are the primary target for output, being the primary form of digital document distribution. While this format can be difficult to generate, the OpenPDF JVM library should provide sufficient control over glyphs and their placement that this difficulty should not impede progress. Ideally, HTML and CSS output would also be targeted to prove the extensibility of the approach, but this is not as key."""
      }
      P {
        set"""The controls over page layout range in importance. Being able to define margins and seperation between elements in critical. SILE's frame system is a simple and powerful method of describing page layouts, and a system like it would be good to implement, although not vital. The particular case of multicolumn layout is more important, being a common typographical style. Other layout features such as grids are similarly desirable but not essential."""
      }

      Section("Non-textual Elements")
      P {
        NoIndent
        set"""Images are often included alongside textual elements. Support for inserting these is important to introduce, as well as the ability to refer to automatically-generated figure numbers (a feature of $LaTeX and Typst). Images are, more or less, just another kind of content, and so this should not pose significant difficulty."""
      }
      P {
        set"""Mathematics typesetting is often touted as a key benefit of $TeX and derivatives. Even SILE, which started without mathematics typesetting, decided to add in the feature later. However, it is also likely to be more complex than the above problem of image setting, as each ‘block’ of mathematical equations comprises smaller equations which will need to be set. In addition, a syntax for mathematics typesetting will need to be created, and this may be separate in style to the main syntax, requiring more time. Mathematics typesetting is seen as an important feature, but in the event that time is pressing, it could be reduced in scope or removed altogether, without ridding $Druckeryn of purpose."""
      }
      P {
        set""" The ability to draw arbitrary vector shapes, such as circles and lines, are not as essential. However, in terms of difficulty, it would likely lie between image and mathematics setting."""
      }

      Section("Implementation Plan")
      P {
        NoIndent
        set"""The three-stage content generation pipeline will be the first thing implented, with minimal typography logic. The connection between these stages in terms of Scala constructs must be determined here: determining an appropriately strong and extensible system will be key, and future changes will be time consuming. Next, rudimentary ${SmallCaps(
            "pdf"
          )} output will be attempted, and ignored in favour of another option (such as compiling to a ${SmallCaps(
            "tex"
          )} file) if the difficulty is too great: it is key to establish this at an early stage. Once this is done, a temporary outline of the Composition DSL will be created and implemented: it does not need to be fully modular or theoretically sound, but only complete enough for further work to be possible."""
      }
      P {
        set"""The next step will be typesetting controls for the user. The first stage will be implementing Knuth's three typesetting algorithms and concepts (box-and-glue, hyphenation, linebreaking). This will largely be work on the Generation and Setting steps. Then, a shallow DSL will be created for the Setting stage."""
      }
      P {
        set"""After this, the full DSL for the Content stage will be created. A (minimal) part of it will be native to $Druckeryn, while some features (e.g. chapters, footnotes, citations) will come from a ‘package’, such as one created for writing books or theses like this. All options provided must be made with care as to how the provided options can be extended or overridden. As part of this stage, controls for mathematics typesetting must be made: the investment required will determine if it will be given features equivalent to $TeX, partially implemented, or skipped entirely."""
      }
      P {
        set"""Next, the principles of modularity must be proven. The best way to do so will be to implement another output medium, of which HTML/CSS appears to be the most important. This will affect the Setting stage, as well as require a new compiler stage. This will be the last of the ‘core’ features to be attempted, as it may uncover assumptions that are difficult to work out of the system in the name of modularity. Even if it is uncompleted, useful conclusions can still be drawn from the attempt if the previous work is completed."""
      }
      P {
        set"""Once these are completed and refined, the heart of $Druckeryn is complete, and other desired features can be completed. A SILE-like layout system will be attempted, followed by image setting and vector creation."""
      }

      Chapter(Druckeryn, " Evaluation Plan")
      P {
        NoIndent
        set"""The first and most visible criteria of success is that the final report should be written in $Druckeryn, similar to the concept of a ‘self-hosting’ language."""
      }
      P {
        set"""In the more general case, $Druckeryn will need a package or module to allow for the writing of books and papers, providing similar markup to the titles, chapters, folios, and sections that $LaTeX or SILE provide. If that default can be modularly provided, then the principle of an extensible typesetting language can be proven."""
      }
      P {
        set"""In the previous chapter, various features were sorted into must-haves and nice-to-haves. To iterate a concrete list of must-have features, $Druckeryn must feature a three-step typesetting model; it must produce ${Monospace(
            "pdf"
          )} output either directly or indirectly through a modular compilation; it must feature the three typesetting algorithms of $TeX that SILE and Typst also followed; it must allow manual specification of elements once the output medium is known; and it must include $LaTeX–like semantic consistency and folios. If $Druckeryn can produce all of these, it should be judged a success. The other planned features would only improve its utility."""
      }

      Section("Artefacts")
      P {
        NoIndent
        set"""A typesetting system's capability can be judged on its outputs. The eventual report will be one. Two others that, if reproduced, would demonstrate both features and utility could be:"""
        StartList {
          lb {
            set"""${em(
                "Player’s Handbook"
              )}: As mentioned, the publications for tabletop games such as the ${em(
                "Player’s Handbook"
              )} is an interesting use case of typesetting software, generating two formats with very different typography from the same source of data. Reproducing the same section in both digital and ${Monospace(
                "pdf"
              )} format would show the modularity of $Druckeryn."""
          };
          lb {
            set"""${em(
                "House of Leaves"
              )}: Some examples of typography used for semantic purpose in fiction have been mentioned already. Memorable pages from the book ${em(
                "House of Leaves"
              )} take this principle to an extreme, using text colours, fonts, footnotes, complicated page layout, and paragraph rotation to evoke emotion in its readers. In at least one instance, all of these tricks are used on the same page. Being able to reproduce this book's content would show the raw capability of the engine and syntax."""
          }
        }
      }

      Section("Subjective Criteria")
      P {
        set"""For $Druckeryn to be succcessful, it also needs to provide a simple (or at least simpler) user interface. ${Bolded(
            "Legibility"
          )} is a key aim. Specifically, this refers to the ability for a non-technical user to understand and edit the syntax of a source text. This will be closely linked with the simplicity of the syntax."""
      }
      P {
        set"""${Bolded(
            "Extensibility"
          )} is another priority: the technical ability of the language to be extended. This is in two parts: the first is the ability of an author to define new semantic content constructs (sitting alongside presumably-provided constructs such as sections and chapters). These constructs may interact with all three stages of the output process, and therefore all three will need to be designed extensibly. The second is the ease of defining new compilation targets and formats. The easiest way to prove this second point will be providing more than one, but a single export method will be sufficient to prove this is met if it can be shown to be modularly designed. The type system and structure of the engine will need to be designed to be extensible in both of these axis without presenting unneeded complexity to an author. It is by extensibility without sacrificing legibility that $Druckeryn should be chiefly judged."""
      }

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

      -Bibliography()
    }

    type TotalElements = CombinedElements | MastersAddedElements

    val codexStyle: CodexStyle[TotalElements] =
      CodexStyle().copy(
        pageTemplate = A4SingleColumnPageWithNumbers,
        paragraphStyling = ParagraphStyling().copy(interParagraphSkip = 8),
        listBulletStyling = BulletListStyling(
          bulletTextSpacing = 40,
          bulletFunc =
            (_, _) => List(FormattedString("•", ParagraphStyling().formatting))
        )
      )

    def codeTt = summon[Typeable[Code[MastersAddedElements | CombinedElements]]]
    val codeColour = Color(200, 200, 200)

    class MathsToCodex extends BookToCodex[MastersAddedElements]:
      type TotalType = MastersAddedElements | CombinedElements
      override def hboxGenerator(
          writeHead: BookToCodexWriteHead[TotalElements],
          element: TotalElements
      ): BookToCodexWriteHead[TotalElements] =
        given (
            TotalElements => BookToCodexWriteHead[
              TotalElements
            ] => BookToCodexWriteHead[TotalElements]
        ) = (e) => (wh) => hboxGenerator(wh, e)
        element match
          case codeTt(c) =>
            (writeHead commitWithStyle writeHead.currentStyling) =<=
              (wh =>
                val wh2 = wh withParagraphStyling (
                  _ changeMarginLeftBy 12 changeMarginRightBy 12
                ) changeFont (_ printed FontWeightCommands.UnstyledMono) thenSet (
                  WithBackground(
                    codeColour,
                    (1, 0, 2, 0)
                  ) +: c.subElems
                )
                wh2 commitWithStyle wh2.currentStyling
              )
          case _: Code[?] => writeHead

          case s: SectionTitle[?] if s.level == 1 =>
            val withBreak =
              (writeHead commitWithStyle writeHead.currentStyling) :# SectionBreak
            bookGenerator(withBreak, s)
          case c: CombinedElements => bookGenerator(writeHead, c)
          case e: Equation[?] =>
            equationSet[TotalElements, BookToCodexWriteHead[
              TotalElements
            ]](
              hboxGenerator,
              typesetter
            )(writeHead, e)

    val codex = MathsToCodex().toCodex(text, codexStyle)

    class HtmlOutput extends BookToHTML[MastersAddedElements]:
      type BookTypes = MastersAddedElements | CombinedElements
      def htmlGenerator[
          M <: ManuscriptContentsWriteHead[BookTypes] &
            HtmlGeneratorWriteHead[BookTypes, M]
      ](writeHead: M, element: BookTypes): M =
        given (BookTypes => M => M) = (e) => htmlGenerator(_, e)
        element match
          case codeTt(c) =>
            given ParagraphStyling = writeHead.currentStyling
            given Option[
              (java.awt.Color, druckeryn.typesettingConstructs.PaddingNESW)
            ] = writeHead.getBg
            writeHead.safeFinal =<= (wh =>
              val wh2 =
                (wh thenSet (List(
                  WithBackground(codeColour, (0, 0, 0, 0))
                ) ++ c.subElems))
              wh2.safeFinal(using wh2.currentStyling, wh2.getBg)
            )
          case _: Code[?] => writeHead

          case e: Equation[?] =>
            val str = typesetter.toSvg("$\\displaystyle " + e.toTex + "$")
            val i = ImageFromSVGString[BookTypes](str)
            htmlGenerator(writeHead, i)
          case c: CombinedElements => bookElementsSourceGenerator(writeHead, c)

    // val codex =
    //   druckeryn.BookManuscript.defaultCodexSet(text, codexStyle)
    paginatedToPdf(codex, path + ".pdf")
    toHtml(path + ".html", HtmlOutput().toHtml(text))
