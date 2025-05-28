package druckeryn.examples.mastersThesis

import druckeryn.examples.mastersThesis.mastersExample.ManuscriptType
import druckeryn.examples.mastersThesis.mastersExample.TotalElements
import druckeryn.documentStructure.BookElements.WithFormatting
import druckeryn.font.Fonts.FontWeightCommands
import druckeryn.examples.mastersThesis.mastersExample.CodeBlock
import druckeryn.documentStructure.BookElements.ParagraphStyleSetter
import druckeryn.typesettingConstructs.CommonIndents.allIndent
import druckeryn.documentStructure.BookElements.Table
import druckeryn.documentStructure.BookElements.Row
import druckeryn.documentStructure.RichText.StringAwaitingFormatting
import java.awt.Color
import scala.util.Random

object EvaluationSection:
  def Evaluation(using m: ManuscriptType): ManuscriptType =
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

    > {
      Chapter("Evaluation")
      P {
        d"The original metrics for judging $Druckeryn’s success were ${b(
            "capability"
          )}, ${b("simplicity")}, and ${b("extensibility")}. "
        d"The first can be proven with artefacts produced with $Druckeryn, regardless of the complexity required. "
        d"The second and third are best proven through analysis and examples, both through artefacts and of the code itself. "
      }

      Section("Artefacts")
      P {
        d"For $Druckeryn to be successful as a document creation language, it must be able to support a non-trivial set of features. "
        d"To prove this, various documents were created with unique styling for display to prove $Druckeryn’s features. "
        d"For each, unique aspects of the created documents will be noted, as well as unique typesetting or construction features that were utilised in their creation. "
        d"As well as assessing them for the capabilities they prove, it will also be mentioned where they prove extensibility and simplicity."
      }

      SubSection(mix"$Druckeryn: A Typesetting DSL for Scala")
      P {
        d"This essay was written entirely in $Druckeryn, from title to bibliography. "
        d"Many of the features in the ${code("Book")} class were developed with essays similar to this in mind, resulting in it having features more useful in the academic world (e.g. citations) than the fictional literature one. "
        d"In its own typesetting, it is relatively unadventurous, so it is more useful to dwell on the ‘how’ of various aspects of its creation."
      }
      P {
        d"This document is spread across multiple source files: one for each chapter. "
        d"Each defines a function ${code(
            "ManuscriptType ?=> ManuscriptType"
          )}, where ${code("ManuscriptType")} is the ${code("BookConcrete")} type defined by the main file. "
        d"The ${code(">")} function is imported from it, and then the body of each file writes its chapter within a macro block. "
        d"Spreading the source across multiple files in this way improves organisation (and the experience of writing within an IDE). "
        d"In addition, as each section’s helper definitions can be made common to all or kept just within the scope of the individual section, it freed me up to define functions and values for temporary purposes without worrying about polluting the namespace. "
      }
      P {
        d"Many of those custom definitions are shortcuts to commonly used abbreviations. "
        d"Almost every abbreviation in small caps, and many repeated code definitions, was so defined, due to their re-use:"
      }
      CodeBlock {
        P { d"""def pdf = SmallCaps("pdf")""" }
        P { d"""> { P { set"And now we can type $$pdf easily!" } }""" }
      }
      P {
        d"Creating such shortcuts is no simpler or harder than creating a $LaTeX macro, or the equivalents in the other typesetting languages seen. "
        d"What is more programmatically interesting is the custom ${code("P")} method. "
        d"Recall that the ${code("Book")}-provided method puts the given content into a Plate and ensures ${code("BreakElement")}s are inserted such that the content in that Plate is a single paragraph. "
        d"This essay, because of stylistic preference, uses a modified method to verbosely but legibly ensure that paragraphs after section titles are not indented:"
        CodeBlock {
          P {
            d"""def P(init: ManuscriptType ?=> ?): ManuscriptType ?=> Unit = """
          }
          Plate {
            -ParagraphStyleSetter(_ withIndent allIndent(12))
            P { d"""val b = summon[ManuscriptType]""" }
            P { d"""val mostRecent = b.contents.lastOption""" }
            P { d"""b.P {""" }
            Plate {
              -ParagraphStyleSetter(_ withIndent allIndent(24))
              P {
                d"""(if mostRecent.isDefined && mostRecent.get.isInstanceOf[SectionTitle[?]]"""
              }
              P { d"""then NoIndent)""" }
              P { d"""init""" }
            }
            P { d"""}""" }
          }
        }
      }
      P {
        d"This is undoubtedly not the best code to achieve this functionality: it doesn’t have to be. "
        d"The ability to define such typesetting shortcuts is available just with knowledge of Scala, without having to understand any $Druckeryn-particular syntax. "
        d"Nor does a specific ${code("firstLineIndent")} functionality need to be provided. "
        d"This criteria will be common when judging $Druckeryn’s extensibility: it is not particularly impressive if the author can achieve feature X by using $Druckeryn’s feature X toggle. "
        d"It is better proof of extensibility if a task can be achieved simply by virtue of $Druckeryn’s architecture, as opposed to its features. "
      }
      P {
        d"The other significant component of this essay is the ${code("Code")} object. "
        d"It is a Plated object mostly indistinct from the others in construction and in the method that creates it: "
        d"it is largely notable for not being a part of the ${code("Book")} class, but instead added through union extension. "
        d"The code for setting it was already explored in TODO, and so is not repeated here."
      }
      P {
        d"The source code for this entire essay can be found alongside $Druckeryn’s source code, although it is largely lacking in tricks beyond those already mentioned. "
        d"What it proves is that long form writing is not only possible in $Druckeryn, but is in fact somewhat simple."
      }

      def houseFmt(word: String) =
        StringAwaitingFormatting(
          word,
          rsf =>
            rsf.copy(
              xPointOffset =
                rsf.font.pointSize * Random().between(-0.1, 0.1).toFloat,
              yPointOffset =
                rsf.font.pointSize * Random().between(-0.1, 0.1).toFloat
            ) -> (_ withColour Color(
              0,
              0,
              255
            ))
        )
      def house = houseFmt("house")
      def House = houseFmt("House")

      SubSection(mix"$House of Leaves")
      P {
        d"In terms of sheer layout options, it is hard to find a better demonstration than the frequently bizarre layout of novel ‘$House of Leaves’. "
        d"A copy of one of its pages is included in Appendix TODO, alongside a rough scan of the original. "
      }
      P {
        d"The novel is intended for physical print only, which was somewhat freeing: less concern had to be given in terms of how to semantically represent particular elements. "
        d"If style is sometimes semantics in regular text, in $House of Leaves, styling is always semantics. "
        d"While ironically not appearing within the page recreated, the book frequently uses one such semantic device visible here: the random offsetting and colouration of every instance of the word $house, including across multiple languages (such as the German ${houseFmt("haus")}). "
        d"This is vital to preserve if possible: from the title page onwards, it is used to introduce the book’s unsettling atmosphere. "
        d"Programatically representing this in $Druckeryn is simple: the ${code("xPointOffset")} and ${code("yPointOffset")} are adjusted by a random amount with each appearance of the “${code("$house")}” method. "
        d"Itself, it is just a call to a ${code("houseFmt")} function, which is how the multiple capitalisations and languages would have consistent styling."
      }
      P {
        d"Now to consider the physical page itself. "
        d"The leftmost section of text is rotated in the $Druckeryn-produced image, and has a coloured background: "
        d"this is solely to show that arbitrary rotation is possible, and that graphical elements will change to match. "
        d"Other discrepancies arise as a result of font choices and spacing, resulting in slightly different word placement: these are not important to consider. "
      }
      P {
        d"The page layout for this artefact is comprised of ten separate sections. "
        d"Six were used for the text surrounding the blue box; three were used in pedestrian matter for the horizontal text; a final invisible area was used so that text on the final line surrounding the blue box would be justified as if it was to be broken across a page. "
        d"Such a trick is highly undesirable in a general case, but in an environment where a single output target is known, it is a valuable time saver."
      }
      P {
        d"The lines and box themselves do not exist in the $Manuscript object: they are added after the fact in the page definition. "
        d"By modifying the template’s ${code("pageContentFunc")} (recall this is typically used for page numbers), arbitrary content can be ‘injected’ into a specific page. "
        d"In this case, it appends a ${code("PrimitiveHBox")} containing a ${code("GraphicsFunc")} to the list of output produced by the page number function. "
        d"This ${code("GraphicsFunc")} is used for drawing the geometry: the visual output itself is as a result of manual tuning."
      }
      P {
        d"The superscripts and footnotes are not $Druckeryn-provided constructs: even in the simple case, $Druckeryn does not provide these features, while $House of Leaves requires figuring out how to set triples of mutually recursive footnotes. "
        d"Similar to the $TeX methods, they simply modify the offset and font size of their contents."
      }
      P {
        d"The creation of a book such as $House of Leaves, with its extremely deliberate and manual element setting, is not at all suited to $Druckeryn’s use case, as it is debately whether any system could automatically generate setting of such complexity. "
        d"However, the fact that its unconventional requirements can be met proves that $Druckeryn is capable of setting a wide variety of desired outputs."
      }

      SubSection("Player’s Handbook")
      P {
        d"Appendix TODO contains images of the ${em("Player’s Handbook: 5th Edition (2014)")}, next to their $Druckeryn-produced counterparts. "
        d"In addition, $html equivalents taken from ${it("D&D Beyond")} are included, as well as the equivalent results of $Druckeryn’s $html output. "
        d"This was identified earlier as a strong use case, especially for the “Spellcasting” and “Ranger Archetype” pages, as there are financial incentives to ensure that both $html and $pdf versions match with each other. "
        d"For the “Spells” page, the incentive here was the ability to generate a $pdf page from an already-existing external data source: $html output is less important, as ${it("D&D Beyond")}’s choice of how to display these is decidedly un-document-like in any case."
      }
      P {
        d"One feature that can be seen in the $Druckeryn-generated pages is alternating recto-verso page number positions. "
        d"This was simple to define with the template defintion DSL seen earlier: a different left- and right-hand page template was created, with the ${code("successor")} of the left page being the right page, and ${it("vice versa")}. "
        d"Both also had their ${code("pageContentFunc")} modified to produce not just the page number, but also the background paper graphic. "
        d"This was implemented as a function “${code("withBg : PageTemplate => PageTemplate")}”, allowing it to be theoretically used on any future page definition as well. "
        d"For $html output, a similar effect was achieved by simply wrapping the output in a ${code("div(backgroundColor := . . .)")}. "
      }
      P {
        d"The horizontal lines separating section titles from contents are simply ${SmallCaps(
            "svg"
          )} images in $pdf format, and ${code("<hr>")} elements in $html format. "
        d"There were aliasing issues with using a gradiented line in JSvg, so an ellipses was instead substituted to simulate the effect. "
        d"These elements are not part of the semantics of the $Manuscript: they are inserted into the document using the setting function. "
        d"Indeed, they were the only change to the setting function necessary. "
      }
      P {
        d"Notably, the major stylistic deviation between $pdf and $html is the use of serifed fonts in print and sans-serif fonts on the web. "
        d"This was simple to achieve by changing the formatting of the default style used in each setting function. "
        d"Various other stylistic flourishes are particular to the $pdf version, such as small caps titles. "
        d"As the two setting functions are disconnected, this was easy to achieve: only the $pdf setting function had to be modified. "
      }
      P {
        d"In the “spells” example, none of the content was written inline. "
        d"All of them are ${code("case class Spell")} objects. "
        d"Such objects could be imported from an external database. "
        d"The ${code("Book")} object was union-extended, while a setting function was developed for the entire object by chaining multiple ${code("=<=")} operators together. "
        d"No part of the setting required extending $Druckeryn beyond what has already been shown."
      }

      SubSubSection("Limitations")
      P {
        d"The previously mentioned limitations with regards to small caps became relevant here. "
        d"IBM Plex Sans does not support the unicode characters used to emulate small caps, and so it could not be used for the title in the sidebar for the “Spellcasting” example. "
        d"Instead the default font had to be used."
      }
      P {
        d"That sidebar box exposed another deficiency in $Druckeryn’s typesetting controls. "
        d"Semantically, it is after the “Casting a Spell at a Higher Level” section, and it is represented as such in ${it("D&D Beyond")}’s version of the text, despite being presented in print in between two paragraphs. "
        d"At the moment, $Druckeryn is incapable of representing that accurately. "
        d"That box is semantically placed in the source between both paragraphs. "
        d"An inability to present such floating content easily also presents an issue for setting images. "
        d"It is possible to do this exceedingly manually, again by manipulating ${code("pageContentFunc")}, but it is far from ideal. "
        d"General problems with representing floating content are explored more later in this chapter." // TODO
      }

      Section("Simplicity")
      P {
        d"Simplicity (and its close cousin, legibility) are subjective measures. "
        d"They are qualities that I believe $Druckeryn has achieved, but neither can be objectively proved. "
        d"Certainly, it is simple in some aspects and less simple in others: its strengths and weaknesses here will be reviewed. "
      }
      P {
        d"While it occupies little technical difficulty, $Druckeryn’s core manuscript composition is still very elegant. "
        d"The syntax to achieve functional tasks, such as adding elements to the manuscript or composing sentences out of multiple inlinable elements, has been made simple and minimal. "
        d"The use of an external DSL and the contextual approach leaves no ambiguity as to whether content is semantically significant — however, the Scala compiler can only detect this in certain cases. "
        d"The ${code("Book")} class also defines a wide array of helper methods to aid in easy document creation. "
        d"A user can define their own helper methods with similar ease: Scala’s type system minimises the problems or errors caused by a user attempting this. "
      }
      P {
        d"A variety of classes are provided for setting to $pdf without having to interact with the union-extension type system or override any functions. "
        d"A user who wishes to manually create their own set functions has a variety of levels of complexity available to them. "
        d"Certain tasks, such as changing font or adding spacing, are easier than others. "
        d"More complex setting functions, such as those required to typeset complex elements, can still be undertaken without needing to engage with the underlying box and glue model or typesetting algorithms, abstracting much of the complexity away from the author. "
        d"However, that abstraction is optional, and an author can add or subtract individual boxes or glues or penalties as they see fit, so no power is sacrificed. "
        d"Many of these operations have symbolic or textual operators that can be recognised across mediums and easily understood at a glance with minimal experience. "
        d"The transformation functions on many objects are written to allow typesetting rules to be understood simply by reading them as an English-language sentence. "
        d"In addition, $Druckeryn employs various methods to guard against common errors at compile time, such as ignoring styling when adding vertical spacing. "
        d"Frequently, at least for $pdf output, the author will not need to write complex typesetting functions at all, instead using and modifying the presupplied styling objects as needed. "
        d"The entire setting function approach is wrapped in easily-extensible classes, sacrificing some functional purity in exchange for significant useability benefits."
      }
      P {
        d"The aspects of $Druckeryn which are less simple are somewhat necessaily so. "
        d"The development of intermediary semantic channel formats can be simple (such as the ${code("Blocked")} used for $html) or very complex (${code("Codex")}), depending on the requirements. "
        d"Final output is also extremely dependent on the target medium and the libraries used to interface with it: the most $Druckeryn is able to help with in this aspect is providing good starting data structures to make future transformation simple. "
        d"However, these problems can still be mitigated using Scala’s features. "
        d"Extension methods and the plethora of shallow DSLs described on many kinds of objects allow the author to interface with complexity on a legible level. "
        d"For example, ${code("CodexPage")}s are very complex objects, and extending them or replacing them is likely to be a technically difficult task. "
        d"An author is still able to interact with and modify them using the page template DSL, or simple extensions to the ${code("pageContentFunc")} library. "
        d"While some of these aspects are regrettably complicated, these are also the portions of $Druckeryn the user is expected to interact with the least. "
      }

      Section("Extensibility")
      P {
        d"While also subjective, this criteria is somewhat less so. "
        d"Extensibility has been baked into $Druckeryn’s design from the start, and it is worth collecting here the many ways in which this has manifested. "
      }
      P {
        d"Union extension is the pattern at the heart of "
      }
    }
