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
import druckeryn.examples.mastersThesis.mastersExample.evaluation_flaws
import druckeryn.examples.mastersThesis.mastersExample.LookupByTitle
import druckeryn.examples.mastersThesis.mastersExample.paraStyleSection
import druckeryn.examples.mastersThesis.MastersParser.ast.JsonValue
import druckeryn.examples.mastersThesis.mastersExample.Code
import druckeryn.examples.mastersThesis.mastersExample.CodeContext
import druckeryn.examples.mastersThesis.mastersExample.CodeFormat
import druckeryn.examples.mastersThesis.MastersBackground.AutomaticCodeHighlighting
import druckeryn.examples.mastersCitations.jsonProceedings
import druckeryn.examples.mastersCitations.parselyCite
import druckeryn.documentStructure.BookElements.SectionTitle
import druckeryn.documentStructure.RichText.given_Conversion_String_StringAwaitingFormatting
import druckeryn.typesettingConstructs.paragraphOps

object EvaluationSection:
  val ShallowDSLsEvaluation = SectionTitle(2)(List("Shallow DSLs"))

  def Evaluation(using m: ManuscriptType)(randomMove: Boolean): ManuscriptType =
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

    extension (j: JsonValue)
      def unary_-(using m: ManuscriptType)(using c: CodeContext) =
        m.add(j)

    def pdf = SmallCaps("pdf")
    def html = SmallCaps("html")
    def Manuscript = code("Manuscript")

    > {
      Chapter("Evaluation")
      P {
        d"The original metrics for judging $Druckeryn’s success were ${b(
            "legibility"
          )}, and ${b("extensibility")}. "
        d"These are best proven through analysis and examples, both through artefacts and of the code itself. "
        d"Doing so will also help show the capability of $Druckeryn’s typesetting system. "
      }

      Section("Artefacts")
      P {
        d"For $Druckeryn to be successful as a document creation language, it must be able to support a non-trivial set of features. "
        d"To prove this, various documents were created with unique styling for display to prove $Druckeryn’s features. "
        d"For each, unique aspects of the created documents will be noted, as well as unique typesetting or construction features that were utilised in their creation. "
        d"As well as assessing them for the capabilities they prove, it will also be mentioned where they prove extensibility and legibility."
      }

      SubSection(mix"$Druckeryn: A Typesetting DSL for Scala")
      P {
        d"This essay was written entirely in $Druckeryn, from title to appendices. "
        d"Many of the features in the ${code("Book")} class were developed with essays similar to this in mind, resulting in it having features more useful in the academic world (e.g. citations) than the fictional literature one. "
        d"In its own typesetting, it is relatively unadventurous, so it is more useful to dwell on the ‘how’ of various aspects of its creation."
      }
      P {
        d"This document is spread across multiple source files: one for each chapter. "
        d"Each defines a function ${code(
            "ManuscriptType ?=> ManuscriptType"
          )}, where ${code("ManuscriptType")} is the ${code("BookConcrete")} type defined by the main file. "
        d"The ${code(">")} function is imported from it, and then the body of each file writes its chapter within a context function block. "
        d"Spreading the source across multiple files in this way improves organisation (and the experience of writing within an IDE). "
        d"In addition, as each section’s helper definitions can be made common to all or kept just within the scope of the individual section, it freed me up to define functions and values for temporary purposes without worrying about polluting the namespace. "
      }
      P {
        d"Many of those custom definitions are shortcuts to commonly used abbreviations. "
        d"Almost every abbreviation in small caps, and many repeated code definitions, was so defined, due to their re-use:"
      }
      CodeBlock {
        P { d"""val pdf = SmallCaps("pdf")""" }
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
              P { d"mostRecent.match" }
              Plate {
                -ParagraphStyleSetter(_ withIndent allIndent(36))
                P { d"case Some(SectionTitle(_)) => NoIndent" }
              }
              P { d"init" }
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
        d"The code for setting it was already explored in ${LookupByTitle(paraStyleSection)}, and so is not repeated here."
      }
      P {
        d"Various less-significant semantic objects were introduced as needed. "
        d"While in a typical typesetting language such features would be included as part of the core feature set, a conscious decision was made to develop these affordances separately to prove $Druckeryn’s extensibility. Therefore: "
      }
      StartList {
        lb {
          d"${code("LookupByTitle(target: SectionTitle)")} : "
          d"finds the number of a given section. "
          d"Section titles that need to be found are defined as a variable, which can then be given to this object."
        }
        lb {
          d"${code("Appendix[A](text: List[InlinableElements & A])")} : "
          d"produces a heading similar to that of a chapter’s, and automatically assigns it a letter as opposed to a number."
        }
        lb {
          d"${code("NonChapterHeading")} : "
          d"similarly, produces a facisimile of a chapter heading but without affecting the numbering or producing a two-line heading. "
          d"This is used for the Abstract of this essay, for instance. "
        }
        lb {
          d"${code("ImgCaption")} : "
          d"this is used for the captions for the images in the appendices. "
          d"When it is set for print, in addition to the formatting, it adds a ${code("KeepWith")}, ensuring that it remains stuck to the image it is describing."
        }
      }
      P {
        d"Appendices and non-chapter headings required providing a typesetting function for ${code("TableOfContents")} so that they are included."
      }
      P {
        d"The title page is defined and set to a ${code("Codex")} in a separate file. "
        d"It achieves the side-by-side layout using the experimental tables (although modifying the page template would also have sufficed). "
        d"For expediency (as the title page is only produced in print format), fonts and sizing are defined inline directly, while the custom ${code("Crowbar")} object is defined and set to provide control over the spacing. "
        d"Once the title page alone is set to a ${code("Codex")}, the first page is retrieved and then added to the entire essay’s list of pages. "
        d"${code("CodexStyle")}s allow for this to be done seamlessly with the ${code("fixedPrependedPages")} member: as a result, functions that look up page numbers correctly factor in the title page, ensuring the page count in a table of contents is consistent with the numeral on the page (and the index of the page in a $pdf reader)."
      }
      P {
        d"The source code for this entire essay can be found alongside $Druckeryn’s source code, although it is largely lacking in tricks beyond those already mentioned. "
        d"What it proves is that long form writing is not only possible in $Druckeryn, but is in fact somewhat simple."
      }

      SubSubSection("Custom Parsers")
      P {
        d"Consider again $LaTeX’s ${code("minted")} package for syntax highlighting code (as mentioned in ${LookupByTitle(AutomaticCodeHighlighting)}). "
        d"As mentioned, it requires calling an external Python runtime to achieve its output: it would be preferable to be able to support such highlighting natively. "
      }
      P {
        d"$Druckeryn however is only bounded by whatever JVM libraries can be found to tackle a certain task. "
        d"For example, a parser can be created to support the simple syntax of JSON ${Cite(jsonProceedings)}: "
      }

      val jsonExample = scala.io.Source.fromFile("example.json").mkString
      CodeFormat {
        -MastersParser.parser.parser(jsonExample).get
      }

      P {
        d"This brief example uses the simple parser-combinator library Parsely ${Cite(parselyCite)}"
        d" to define a simple AST for JSON (with literal objects such as ${code("JsonBool")} and the container objects ${code(
            "JsonObject(m: Map[String, JsonValue])"
          )} and ${code("JsonArray(vs: List[JsonValue])")}, all extending ${code("sealed trait JsonValue")}). "
        d"$Druckeryn then generates a replica of the original file with syntax highlighting. "
      }
      P {
        d"For the advanced ${Druckeryn}aut, changing text colours or bolding for ${code("JsonString")}s or the keys of ${code("JsonObject")}s is simple, and many of the aspects of this setting are similarly rote. "
        d"Each element of the AST (and therefore element of JSON) has its own setting function. "
        d"It is important to note that this implementation does not define any extension methods on ${code("JsonValue")} or assume that it provides any typesetting functions: it merely traverses the AST. "
        d"There are some aspects of particular interest in this implementation. "
      }
      StartList {
        lb {
          d"Arrays and objects introduce a level of indentation for their contents. "
          d"This is achieved by modifying the current styling’s ${code("indentationScheme")} to compose its existing function with a new ${code("allIndent(distance)")} function. "
          d"Another method of achieving this would have been to modify the writehead to keep track of its current code depth, but this method was deemed heavier and less preferable for this single-use purpose. "
          d"A more expanded system would likely want to add a new writehead type with provisions for more general code editing."
        }
        CodeBlock {
          P { d"writehead withParagraphStyling (p =>" }
          Plate {
            -ParagraphStyleSetter(_ withIndent allIndent(12))
            P { d"p.copy(indentationScheme = f =>" }
            Plate {
              -ParagraphStyleSetter(_ withIndent allIndent(24))
              P { d"allIndent(12)(f) + p.indentationScheme(f)" }
            }
            P { d")" }
          }
          P { d")" }
        }
        lb {
          d"To format properly, the root ${code("JsonObject")} must be set within a ${code("CodeBlock")}. "
          d"As a result, the JSON parser was defined as a context function requiring the context parameter ${code("CodeContext")}. "
          d"If the author tries to add JSON directly to a source text, Scala fails to compile with the custom error ${code("Syntax highlighting requires a CodeContext: use from within a CodeFormat block")}."
        }
        P {
          d"This solution is unideal. "
          d"The preferable solution would be to shadow the existing ${code("unary_-")} extension method on ${code("JsonValue")} to force the use of a new contextual one. "
          d"This is not currently possible in Scala, as the compiler will always select the existing, non-contextual addition function instead. "
        }
      }

      def houseFmt(word: String) = if randomMove then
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
      else StringAwaitingFormatting(word, _ -> (_ withColour Color(0, 0, 255)))
      def house = houseFmt("house")
      def House = houseFmt("House")

      SubSection(mix"$House of Leaves")
      P {
        d"In terms of sheer layout options, it is hard to find a better demonstration than the frequently bizarre layout of novel ‘$House of Leaves’. "
        d"A copy of one of its pages is included in Appendix B, alongside a rough scan of the original. "
      }
      P {
        d"The novel is intended for physical print only, which was somewhat freeing: less concern had to be given in terms of how to semantically represent particular elements. "
        d"If style is sometimes semantics in regular text, in $House of Leaves, styling is always semantics. "
        d"While ironically not appearing within the page recreated, the book frequently uses one such semantic device visible here: the random offsetting and colouration of every instance of the word $house, including across multiple languages (such as the German ${houseFmt("haus")}). "
        d"This is vital to preserve if possible: from the title page onwards, it is used to introduce the book’s unsettling atmosphere. "
        d"Programatically representing this in $Druckeryn is simple: the ${code("xPointOffset")} and ${code("yPointOffset")} are adjusted by a random amount with each appearance of the “${code("house")}” method. "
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
        d"Appendix C contains images of the ${em("Player’s Handbook: 5th Edition (2014)")}, next to their $Druckeryn-produced counterparts. "
        d"In addition, $html equivalents taken from ${it("D&D Beyond")} are included, as well as the equivalent results of $Druckeryn’s $html output. "
        d"This was identified earlier as a strong use case, especially for the “Spellcasting” and “Ranger Archetype” pages, as there are financial incentives to ensure that both $html and $pdf versions match with each other. "
        d"For the “Spells” page, the incentive here was the ability to generate a $pdf page from an already-existing external data source: $html output is less important, as ${it("D&D Beyond")}’s choice of how to display these is decidedly un-document-like in any case."
      }
      P {
        d"One feature that can be seen in the $Druckeryn-generated pages is alternating recto-verso page number positions. "
        d"This was simple to define with the template defintion DSL seen earlier: a different left- and right-hand page template was created, with the ${code("successor")} of the left page being the right page, and ${it("vice versa")}. "
        d"Both also had their ${code("pageContentFunc")} modified to produce not just the page number, but also the background paper graphic. "
        d"This was implemented as a function “${code("withBg : PageTemplate => PageTemplate")}”, allowing it to be theoretically used on any future page definition as well. "
        d"For $html output, a similar effect was achieved by simply wrapping the output in a ${code("div(backgroundColor := …)")}. "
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
      CodeBlock {
        P { d"(wh commitWithStyle ps)" }
        Plate {
          -ParagraphStyleSetter(_ withIndent allIndent(12))
          P { d"// Name" }
          P { d"=<=" }
          Plate {
            -ParagraphStyleSetter(_ withIndent allIndent(24))
            P { d"(_  withSmallCaps true" }
            P { d"withSize 14 withColour nameColour" }
            P { d"thenSet spellName commitWithStyle ps)" }
          }
          P { d"// Level and School" }
          P { d"=<=" }
          Plate {
            -ParagraphStyleSetter(_ withIndent allIndent(24))
            P { d"(_ printed Italic" }
            P { d"thenSet schoolAndLevelToText(spellLevel, spellSchool)" }
            P { d"commitWithStyle ps) :# VerticalSpaceStyle(4)" }
          }
          P { d"// Casting Info" }
          P { d"=<=" }
          Plate {
            -ParagraphStyleSetter(_ withIndent allIndent(24))
            P { d"(_ printed Bold" }
            P { d"""thenSet "Casting Time: ")""" }
          }
          P { d"=<=" }
          Plate {
            -ParagraphStyleSetter(_ withIndent allIndent(24))
            P { d"((_ thenSet spellTime commitWithStyle ps) :# KeepWith())" }
          }
          P { d"// Skipping Similar" }
          P { d" . . . " }
          P { d"// Main Paragraphs" }
          P { d"=<= (paragraphs.foldLeft(_)((wh, para) => " }
          Plate {
            -ParagraphStyleSetter(_ withIndent allIndent(24))
            P { d"wh thenSet para commitWithStyle wh.currentStyling" }
            P { d"withIndent firstLineLeftIndent(8)" }
          }
          P { "))" }
          P { d"// At higher levels" }
          P { d"=<= (wh => atHigherLevels match " }
          Plate {
            -ParagraphStyleSetter(_ withIndent allIndent(24))
            P { d"case Nil => wh" }
            P { d"case paras =>" }
            Plate {
              -ParagraphStyleSetter(_ withIndent allIndent(36))
              P {
                d"val wh2 = "
              }
              Plate {
                -ParagraphStyleSetter(_ withIndent allIndent(48))
                P {
                  d"wh withIndent firstLineLeftIndent(8)"
                }
                P {
                  d"""=<= (_ printed Bold printed Italic thenSet "At Higher Levels. ")"""
                }
              }
              P {
                d"paras.foldLeft(wh2)((wh, e) => "
              }
              Plate {
                -ParagraphStyleSetter(_ withIndent allIndent(48))
                P {
                  d"""wh thenSet e commitWithStyle wh.currentStyling"""
                }
              }
              P { d")" }
            }

          }
          P { d") :# VerticalSpaceStyle(8)" }
        }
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
        d"General problems with representing floating content are explored more soon in ${LookupByTitle(evaluation_flaws)}."
      }

      Section("Simplicity")
      P {
        d"Simplicity (and its close cousin, legibility) are subjective measures. "
        d"They are qualities that I believe $Druckeryn has achieved, but neither can be objectively proved. "
        d"Certainly, it is simple in some aspects and less simple in others: its strengths and weaknesses here will be reviewed. "
      }
      P {
        d"The process of composing a text in $Druckeryn is very simple, with minimal syntax for adding single sentences or objects to a text and for building up complex text formatting. "
        d"Through union extension, new objects can be added as a text requires. "
        d"By adding objects directly, $Druckeryn gains the benefits of any existing DSL to construct those objects: consider how equation construction is not typesetting-specific, but instead produces a general expression object that $Druckeryn can then set in a letter stage. "
        d"Scala’s strict type system reduces errors caused by typos, while ensuring that fewer erroneous documents can be created, and allows simpler and more dependable use of complex functions. "
        d"As context functions can be composed like regular functions, a document can be split across multiple files, and then constructed with chained function calls (which is how this essay is made). "
      }
      P {
        d"Some of the inherent strengths of being embedded within Scala become apparent. "
        d"Consider the $TeX examples in Chapter 1, reliant on a macro language: "
      }
      StartList {
        lb {
          set"The result of an equation can be used directly: “${code("""${3 * 4 + 2}""")}” can be inlined within strings. "
          set"The Scala error for writing ${code("four")} instead of ${code("4")} is the obvious “${code("not found: four")}”. "
          set"In a more typical case, adding variables of two different types, a regular Scala type error is reported."
        }
        lb {
          set"To produce a string of ${code("n")} asterisks, just “${code("""${"*".repeat(n)}""")}” suffices. "
          set"${code(">")} can easily be used to turn this into a function with regular Scala syntax. "
        }
        lb {
          set"The difference between “${TeX}rocks” and “$TeX rocks” is more intuitive in the source code: "
          set"“${code("$TeX rocks")}” produces a space as required, as there is no confusion between a space that ends a control code, and a space that is part of the sentence structure. "
          set"Explicit delineation is also permitted, as in “${code("${TeX}rocks")}”."
        }
        lb {
          set"If the ${code("Section")} command is used without any parameters or content, then rather than silently producing an erroneous heading, Scala fails to compile with the error “${code("missing argument list for method Section in class Book")}”. "
        }
      }
      // P {
      //   d"The strictly-typed nature of ${Manuscript} contents, as well as the objects provided in $Druckeryn, prevent the fragility in source and output texts mentioned with regards to WYSIWYG editors. "
      //   d"Using in-built constructs and classes, the user can only insert semantic content into the text. "
      //   d"If they wish to insert styling, spacing, or custom layout, they must create their own objects and/or typesetting functions. "
      //   d"A user familiar with such aspects will therefore be familiar with the preferred, less fragile way of describing styling — or the risks they now knowingly take on acting counter to theoretical best practices. "
      //   d"For instance, this fragility was knowingly embraced with the ${code("Crowbar")} objects in this essay’s title page, as defining spacing in this way for such a limited example offered a simpler method of styling a page compared to styling functions, which offered an extensibility I knew I did not need here."
      // }
      // P {
      //   d"A variety of classes are provided for setting to $pdf without having to interact with the union-extension type system or override any functions. "
      //   d"A user who wishes to manually create their own set functions has a variety of levels of complexity available to them. "
      //   d"Certain tasks, such as changing font or adding spacing, are easier than others. "
      //   d"More complex setting functions, such as those required to typeset complex elements, can still be undertaken without needing to engage with the underlying box and glue model or typesetting algorithms, abstracting much of the complexity away from the author. "
      //   d"However, that abstraction is optional, and an author can add or subtract individual boxes or glues or penalties as they see fit, so no power is sacrificed. "
      //   d"Many of these operations have symbolic or textual operators that can be recognised across mediums and easily understood at a glance with minimal experience. "
      //   d"The transformation functions on many objects are written to allow typesetting rules to be understood simply by reading them as an English-language sentence. "
      //   d"In addition, $Druckeryn employs various methods to guard against common errors at compile time, such as ignoring styling when adding vertical spacing. "
      //   d"Frequently, at least for $pdf output, the author will not need to write complex typesetting functions at all, instead using and modifying the presupplied styling objects as needed. "
      //   d"The entire setting function approach is wrapped in easily-extensible classes, sacrificing some functional purity in exchange for significant useability benefits."
      // }
      P {
        d"$Druckeryn is very capable of writing long-form content (with this very text serving as an example), however it is difficult to claim it is as clean and legible as $LaTeX or Typst, for example. "
        d"Defining functions and using them inline in text, and adding non-textual content is guarded with type safety and customisable Scala constructors. "
        d"However, when writing large amounts of unmodified text, then the external DSLs provide an unobstructed syntax that $Druckeryn complicates with its necessary ${code("set")} functions and context function definitions. "
        d"$LaTeX can delineate paragraphs with an empty line between them in the source code, whereas $Druckeryn uses a busier context function to achieve the same result."
        d"Simple sentences are written in $LaTeX effectively directly; while the syntax $Druckeryn requires is minimal, it is still present."
      }
      P {
        d"The process of defining custom typesetting is also simple. "
        d"Style-changing functions, which use typeclasses to operate directly on writeheads, allow for styling changes to be written in sentence-like legible structure and without demanding knowledge of the underlying box-and-glue algorithms. "
        d"By moving typesetting concerns to their own functions and out of the body of the source text, the fragility of structure is avoided, allowing the same text to be processed multiple times. "
        d"$Druckeryn’s provided operators, such as the omnipresent ${code(
            "=<="
          )}, ${code("thenSet")} and ${code("integrate")}, allow for easily performing the most common operations, such as setting sub-elements without permanently affecting styling. "
        d"Context functions are used to both minimise syntax and guard against errors, such as adding unstyled spacing. "
        d"By reusing this patterns across different mediums, a $Druckeryn user versed in print typesetting can still apply many of those skills to $html setting despite the many differences between the formats."
      }
      P {
        d"However, the “start-up” cost of taking advantage of these features is higher than is ideal. "
        d"While the class-based solution for overriding styling functions was the simplest format tried, it requires more steps than is ideal for simple styling changes. "
        d"While Scala pattern matching on items or collection members can be used to mimic style selectors, it is not quite as intuitive as the element selectors of Typst or ${SmallCaps("css")}. "
        d"$Druckeryn as a matter of principle doesn’t allow a user to affect styling with respect to a particular medium within its text: whether this is an advantage or disadvantage will depend on the user’s aims. "
        d"If a user wants to make many style changes, or define setting functions for many of their own objects, then this unwelcome complexity becomes jsutified, turning into valuable extensibility and safeguards. "
      }
      // P {
      //   d"The aspects of $Druckeryn which are less simple are somewhat necessarily so. "
      //   d"While work has been done to design the typesetting functions, and patterns of interaction with them, as simply as possible, they are inescapably somewhat unwieldy constructs. "
      //   d"This complexity can be keenly felt when attempting to do very simple tasks: the more complexity in an author’s custom typesetting there is, the more the complexity is justified. "
      //   d"However, if an author simply wants to override the styling of a single element, constructing a class and overriding a function is an overly-complex series of steps to go through. "
      //   d"In addition, while the output of typesetting functions can be very complex, choosing appropriate input is not. "
      //   d"Individual objects or simple ‘classes’ of object can be plainly defined, but there is no syntax for producing selectors equivalent or near to ${SmallCaps("css")}’s powerful suite. "
      //   d"Such matching can be manually defined, but this process is cumbersome and $Druckeryn does not yet offer any opportunity to minimise this effort."
      // }
      // P {
      //   d"The development of intermediary semantic channel formats can be simple (such as the ${code("Blocked")} used for $html) or very complex (${code("Codex")}), depending on the requirements. "
      //   d"Final output is also extremely dependent on the target medium and the libraries used to interface with it: the most $Druckeryn is able to help with in this aspect is providing good starting data structures to make future transformation simple. "
      //   d"However, these problems can still be mitigated using Scala’s features. "
      //   d"Extension methods and the plethora of shallow DSLs described on many kinds of objects allow the author to interface with complexity on a legible level. "
      //   d"For example, ${code("CodexPage")}s are very complex objects, and extending them or replacing them is likely to be a technically difficult task. "
      //   d"An author is still able to interact with and modify them using the page template DSL, or simple extensions to the ${code("pageContentFunc")} library. "
      //   d"While some of these aspects are regrettably complicated, these are also the portions of $Druckeryn the user is expected to interact with the least. "
      // }

      Section("Extensibility")
      P {
        d"While also subjective, this criteria is somewhat less so. "
        d"Extensibility has been baked into $Druckeryn’s design from the start, and it is worth collecting here the many ways in which this has manifested. "
      }
      P {
        d"Union extension is the pattern at the heart of $Druckeryn. "
        d"By providing appropriate setting functions, any user-defined or library object can be included within a source text. "
        d"This allows any semantic meaning to be captured within the text, while still allowing styling to be enforced as required. "
        d"Scala’s typechecking (including the Typeable context) ensures that all of these extensions can be programmed safely. "
        d"As a reuslt, $Druckeryn can be used to typeset documents created manually or generated by other libraries. "
      }
      P {
        d"When it comes to developing new medium compilers and their accompanying setting rules, the writehead constructs in $Druckeryn make writing such rules simple. "
        d"While some setup is required, in terms of target data structure and providing a method to transform a working block to a finished block, the rules themselves can be written using patterns gleaned from other existing setting functions. "
        d"However, the user is not limited to the $Druckeryn-provided constructs. "
        d"They can freely develop their own writehead types, and interact with the set and unfinished elements however they wish when developing their setting functions. "
        d"$Druckeryn can be extended to entirely new mediums while making use of its pre-existing language constructs. "
        d"Specifically for $pdf output, the user can influence output at all stages, from manuscript creation to the ${code("pageContentFunc")}s which are the final step before file output."
      }
      P {
        d"One misfire when it comes to extensibility is the notion of semantic channels. "
        d"They were intended as intermediary objects that could support only the level of complexity required for a certain task: a single semantic channel object would be required for multiple forms of output, only requiring the complexity of the most complex final medium. "
        d"In practice, this concept was very unwieldy. "
        d"While it is still extremely useful to have such intermediary objects (page number location would be impossible without them), it is extremely difficult to use them for unintended purposes. "
        d"It proved very challenging to construct an $html document from a ${code("Codex")} broken across pages intended for $pdf output. "
        d"Instead it is more practical to simply create a single intermediary object for each intended output medium, with different setting functions for each. "
        d"While this lack of extensibility is missed, given that these intermediary data structures are entirely unconstrained by $Druckeryn, it imposes little restriction either."
      }
      P {
        d"Indeed, many of the core mechanisms of $Druckeryn are extensible too. "
        d"The ${code("ManuscriptPress")} object allows modification of any of $Druckeryn’s core typesetting algorithms. "
        d"As the output methods take traits (e.g. ${code("Paginated")}) as input and not data types, there is also room for a sufficiently determined developer to create entirely new intermediary data structures should it be necessary: "
        d"the outputting functions themselves can be extended through partial function application to embolden this."
      }

      -evaluation_flaws
      P {
        d"$Druckeryn is neither perfect nor completely comprehensive. "
        d"Many of the features it currently lacks could be added simply through its extensible design. "
        d"There are other limitations which are more intrinsic to its design and aims, however."
      }
      P {
        d"‘Floating’ content, such as freely positioned images or sidebars, as well as same-page footnotes, are currently not supported in $Druckeryn. "
        d"Manually defining absolute element positions would require automatically-positioned elements to be able to break around such elements. "
        d"Sidebars and footnotes have similar problems: algorithmically they are complex, requiring consideration of how to handle page breaks within them, or footnotes whose existence causes their ‘summoning’ reference to break to a different page. "
        d"While it may be possible to resolve these issues specifically for footnotes or sidebars, it is harder to see how to do so in an appropriately generic way. "
        d"Providing such methods and algorithms but only for footnotes and sidebars in particular could hamper future the extensibility of $Druckeryn. "
        d"Instead it was decided to leave these features unattempted for now. "
        d"In the specific case of manually positioned images, the very nature of the task does not lend itself well to an automatic approach in any event."
      }
      P {
        d"There are various optimisations that are possible in other typesetting languages that are either missing or impossible in $Druckeryn. "
        d"The optimisations to the Knuth-Liang-Plass algorithms themselves have been applied, such as the dynamic programming approach to calculating the total stretch and shrink of a line. "
        d"However, the dynamic nature of $Druckeryn’s pages can lead to costly algorithms to perform tasks such as predicting the width of lines. "
        d"While this can be (and is) optimised in the case of a page where all sections are known to be the same width, it is unavoidable in other cases, or where an advanced algorithm may seek to dynamically change a page’s template as a result of its setting. "
        d"A linked problem is the inability to re-use found line breaks in different vertical locations: if the same line must be set twice, two attempts must be made, in case the line widths are of a different size. "
      }
      P {
        d"While Scala’s features greatly enabled $Druckeryn’s simplicity and design, it does have various idiosyncracies that interfered with the end result. "
        d"By far the largest restriction resulted from generic erasure. "
        d"The inability to pattern match with respect to generic types threatened the type safety without the use of the ${code("Typeable")} context bound. "
        d"However, requiring the context bound caused its own issues where Scala is unable to synthesise the ${code("Typeable")} instance. "
        d"The additional syntax required, while mitigated by $Druckeryn’s constructs (such as ${code("UnionTypeable")}), still introduces additional unwanted clutter that impedes legibility, as well as not being particularly intuitive to a user."
      }
      P {
        d"Similarly, while $Druckeryn is grateful to and dependent on various external libraries to function, it is also limited by them in certain ways. "
        d"Many of these limitations could be worked around with varying degrees of difficulty, but two were more important. "
        d"OpenPDF uses many static and mutable objects which complicates $pdf output, especially when an author creates their own output extensions, hampering $Druckeryn’s extensibility as a whole. "
        d"KeenType, used for mathematics typesetting, lacks the ability to specify new fonts as well as lacking various features such as blackboard letters. "
        d"Where $Druckeryn relies on external libraries, it precludes itself from being able to work around these issues: as a result, they have been left standing. "
      }
      -ShallowDSLsEvaluation // SubSection("Shallow DSLs")
      P {
        d"The last limitation worth discussing in detail relates to $Druckeryn’s preference for shallow DSLs when describing its notions of style. "
        d"Recall the indentation example: indentation is provided by a function that takes in a line number and returns that line’s (left) indentation as a float. "
        d"While sufficient for $pdf output, it is impossible to recreate such a notion in $html output: a similar issue arises with the graphics functions used for borders and backgrounds. "
        d"Theoretically, this problem exists for every aspect of $Druckeryn: it is unknown which currently defined notions are or are not sufficient for any unknown output medium. "
      }
      P {
        d"One way in which this could be navigated is if such notions were described in a deep DSL, as opposed to the shallow DSLs frequent throughout $Druckeryn for object manipulation. "
        d"Recall that deep DSLs define an AST which is built and later interpreted through human-readable methods. "
        d"If indentation was described through a deep DSL expression, creating an AST for mathematical operations that could be evaluated to a single indentation value, that expression could conceivably be translated to JavaScript for $html setting, be executed directly in Scala for $pdf setting, and interpreted however else needed for other output mediums. "
      }
      P {
        d"Converting such simple expressions for every part of typesetting that $Druckeryn accounts for, however, would dramatically swell the complexity of the library, and also possibly of its use, even if such expressions were defined in a reusable way. "
        d"As it stands, $Druckeryn instead relies on developer ingenuity to match these distinct notions of style to each other, and simply accepts that certain feats in certain contexts are impossible without introducing additional constructs or modification. "
        d"Without a deep DSL, a representation of each style consideration must be chosen that balances comprehensiveness and ease of manipulation: it is inevitable that this balance will be improperly struck for certain uses."
      }
    }
