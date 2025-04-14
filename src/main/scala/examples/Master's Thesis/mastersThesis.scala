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

object mastersThesis:
  def genBook(path: String) =
    val manuscript = new BookConcrete[Nothing]()
    import manuscript._
    type Macro = manuscript.Macro
    def > : manuscript.MacroFactory = manuscript.>

    val defaultParagraphStyle =
      BookStyling().paragraphStyle.copy(interParagraphSkip = 8)
    given style: BookStyling =
      BookStyling().copy(paragraphStyle = defaultParagraphStyle)
    given citations: mutable.IndexedBuffer[Citation] = mutable.IndexedBuffer()

    val text = manuscript write {
      Chapter("Introduction")
      P {
        NoIndent
        -"Authors of all kinds use digital programs to create and typeset their works. Many writers are accustomed to WYSIWYG programs such as Microsoft Word and Adobe InDesign, allowing them to specify page layout and typesetting details, such as font sizes or weights ";
        Cite(wordBible); -"."
        -"However, among scientific and academic authors, plain text tools such as ";
        LaTeX; -" have come to dominate "; Cite(overleafLatexUsers); -". "
        -"They allow easy composition of complex layouts of text and mathematics, and automatically handle problems such as word arrangement, font selection, and section and page numbering, allowing the author to ostensibly focus solely on the content of their writing. "
        -"These "; em("typesetting systems");
        -" require a user to annotate source text with "; em("markup");
        -" instructions, telling the system how to render certain areas ";
        Cite(texbook); -".";
      }

      P {
        -"Initially, these systems required inputting typesetting instructions. "
        -"The field moved towards annotating segments of text with a semantic meaning which a later step could translate into typesetting, referred to as the seperation of content and presentation. "
        LaTeX; -" achieves this with "; TeX;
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
        SmallCaps("abcdefghijklmnopqrstuvwxyz")
      }

      Bibliography
    }

    println(text.contents)

    given CodexStyle[CombinedElements] =
      defaultCodexStyle.copy(pageTemplate =
        SingleColumnPageWithNumbers.copy(contentAreas =
          List(ContentTemplate((50, 30), (495, 730)))
        )
      )
    val codex =
      druckeryn.BookManuscript.defaultCodexSet(text)
    paginatedToPdf(codex, path)
