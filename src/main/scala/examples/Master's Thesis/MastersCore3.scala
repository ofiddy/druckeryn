package druckeryn.examples.mastersThesis

import druckeryn.examples.mastersThesis.mastersExample.ManuscriptType
import druckeryn.examples.mastersThesis.mastersExample.TotalElements
import druckeryn.documentStructure.BookElements.WithFormatting
import druckeryn.font.Fonts.FontWeightCommands
import druckeryn.examples.mastersThesis.mastersExample.CodeBlock
import druckeryn.documentStructure.BookElements.ParagraphStyleSetter
import druckeryn.typesettingConstructs.CommonIndents.allIndent
import druckeryn.font.presetFonts.IBM_Plex_Sans.ibm_plex_sans_bold_face
import druckeryn.font.presetFonts.EB_Garamond_Font.eb_garamond_regular_face
import druckeryn.font.presetFonts.IBM_Plex_Sans.ibm_plex_sans_regular_face
import druckeryn.font.presetFonts.Computer_Modern_Typewriter.cmu_typewriter_regular
import druckeryn.font.presetFonts.Computer_Modern_Typewriter.cmu_typewriter_regular_face
import druckeryn.font.presetFonts.Galdeano.galdeano_regular_face
import druckeryn.typesettingConstructs.Codex.CodexStyle
import druckeryn.documentStructure.BookElements.SectionTitle
import druckeryn.documentStructure.RichText.given_Conversion_String_StringAwaitingFormatting
import druckeryn.examples.mastersThesis.mastersExample.LookupByTitle
import druckeryn.examples.mastersThesis.mastersExample.modifiedVerticalLayout
import druckeryn.examples.mastersThesis.mastersExample.paraStyleSection
import druckeryn.examples.mastersCitations.oxfordDictionaryOfPublishing
import druckeryn.examples.mastersCitations.breakingParagraphs
import druckeryn.examples.mastersCitations.harfBuzz
import druckeryn.typesettingConstructs.paragraphOps
import druckeryn.documentStructure.BookElements.SectionTitle.*
import druckeryn.documentStructure.BookElements.Table
import druckeryn.documentStructure.BookElements.Row

object MastersCore3:
  val FormattingStringsAndStylingParagraphs = SectionTitle(SECTION_LEVEL)(
    "Formatting Strings and Styling Paragraphs"
  )

  val DslTransformationsSubSection =
    SectionTitle(SUBSECTION_LEVEL)("DSL Transformations")

  def Core3(using m: ManuscriptType): ManuscriptType =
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
    def pts = code("PlainTextSource")

    def fString = code("FormattedString")

    def tA = code("A")

    def phb = code("PrimitiveHBox")
    def hb = code("HBox")
    def chb = code("ContainerHBox")
    def pen = code("Penalty")
    def glu = code("Glue")

    def font = code("Font")
    def codex = code("Codex")

    def para = code("Paragraph")

    val pagesAndSections = SectionTitle(SECTION_LEVEL)("Pages and Sections")
    val preventingUnstylishBehaviours =
      SectionTitle(SECTION_LEVEL)("Preventing Unstylish Behaviours")

    val LibraryFontSection =
      SectionTitle(SUBSUBSECTION_LEVEL)("Library Font Limitations")

    > {
      Chapter(mix"Print Setting")
      P {
        d"$Druckeryn adapts and implements the three Knuth-Liang-Plass typesetting algorithms, both natively and through external libraries. "
        d"Through the DSL, a ${code("Paginated[A]")} set object can be produced as a $pdf file. "
        d"The provided ${code("Paginated")} object is the $codex, and $Druckeryn also provides a complete setting function from ${code("Book")} to $codex. "
        d"This section will explore the algorithms and design choices behind the latter two typesetting stages for this medium: setting a document to be a $codex, and outputting that as a file."
      }

      Section("Arrangeable Elements")
      P {
        d"Every element in a $Manuscript is converted to a series of ${code("HBoxElem")}s, which are either: "
      }
      StartList {
        lb {
          d"${code("PrimitiveHBox[A]")}, representing a visibile object, such as a glyph or image. "
          d"These store a height, width, and depth beneath the text baseline. "
          d"They also store their $tA contents."
        }
        lb {
          d"${code("Glue")}, representing a space. "
          d"It stores an ideal size, as well as its relative shrinkability and stretchability compared to other elements. "
          d"$glu also carries with it an optional ${code("ParagraphStyling")}, although this will not be relevant until ${LookupByTitle(preventingUnstylishBehaviours)}."
        }
        lb {
          d"$pen, a non-space breakpoint. "
          d"It stores a demerit value used in the line-breaking algorithm (where a greatly positive number discourages a break and a greatly negative number guarantees one), "
          d"an adjacency flag, and optionally a $phb. "
          d"If the $phb is set, then if this $pen is chosen as a breakpoint, it is replaced with that $phb. "
          d"${pen}s that represent possible hyphenation points, for example, have their $phb set to be a hyphen in the surrounding font."
        }
        lb {
          d"$chb, a wrapper around a ${code("List")} of ${code("HBoxElem")}s. "
          d"They determine their width and height dependent on their contents."
        }
      }
      P {
        d"The majority of elements are represented as ${fString}s, which are then recursively set as explored in the above chapter. "
        d"A $fString can be converted to a $chb using the ${code("formattedStringToHBoxes")} function, or alternatively using its own method ${code(".setAmong[A]")}."
      }
      P {
        d"The $fString to $hb conversion process is relatively simple. "
        d"Words are split on whitespace, with $glu interspersed between them: the $glu’s parameters are determined by the $font, using both its own size and the previous character of the last word: "
        d"words ending in a period, for example, warrant a different interword space after them than words ending with an alphanumeric character. "
        d"OpenPDF’s own hyphenation library (following the Knuth-Plass algorithm) is then used on each word to determine hyphenation points. "
        d"At each such point, a standard $pen is inserted, with its $phb set to the current $font’s hyphen. "
        d"Each word is also broken on other characters, such as pre-existing hyphens or strokes, by inserting ${pen}s with no set $phb. "
      }
      P {
        d"The word fragments themselves are converted to ${phb}es using the ${code("java.awt.Font")} object. "
        d"Its method ${code("layoutGlyphVector")} is used to get a ${code("Rectangle")} representing the logical bounds of that word fragment, which is then transformed to a $phb. "
        d"${code("layoutGlyphVector")} uses the venerable HarfBuzz library internally, automatically handling kerning and ligatures ${Cite(harfBuzz)}. "
      }
      P {
        d"${code("BookToCodex")} setting uses an extension of ${code("QueueAndWorkingWriteHead")}, called ${code("ElementSetterWriteHead")}, with a working set type of ${code("List[HBoxElems[A]]")}. "
        d"The type (of the visible contents) of the finished block set is ${code("Queue[Paragraph[A]]")}. ${code(
            "Paragraph"
          )} bundles a $chb with a ${code("ParagraphStyle")}. "
        d"Just as the Bulletin example defined a ${code("safe")} method, $Druckeryn provides two methods to safely add the working set to a single ${code("Paragraph")} and add that to the finished block set: "
      }
      StartList {
        lb {
          d"${code("commitWithStyle: ParagraphStyling => ElementSetterWriteHead")} : "
          d"this method is unary and infix, allowing it to be chained with other infix methods. "
          d"The requirement of the extra argument for infix methods makes it more verbose, and therefore it is more suited to necessarily-long setting rules anyway. "
        }
        lb {
          d"${code("commit: ParagraphStyling ?=> ElementSetterWriteHead")} : "
          d"this method is contextual and acts as a nullary method if its context parameter can be found. "
          d"The setting function author can add the current style as the given instance for ${code("ParagraphStyling")} at the top of the setting function, allowing the briefer “${".commit"}” to be used where needed."
        }
      }

      P {
        d"For example, the code to set a single “${code("str: String")}” in a base ${code("Book[A]")} on its own line is:"
      }
      CodeBlock {
        P { d"given ParagraphStyling = style" }
        P {
          d"writeHead.commit"
        }
        Plate {
          -ParagraphStyleSetter(_ withIndent allIndent(12))
          P { d":++ (str <# style.formatting).setAmong[A | BookElements]" }
          P { d"commitWithStyle style" }
        }
      }

      P {
        d"A working list cannot be converted to a $para immediately: it must first have a ${em("finishing glue")} and then a ${em("finishing penalty")} added, to force a line break and add an infinitely growing line at the end of the paragraph."
      }
      val keepingAdjacentElementsTogether =
        SectionTitle(SUBSECTION_LEVEL)("Keeping Adjacent Elements Together")
      P {
        d"In reality, not only ${para}s are stored in the finished block list: it can also contain $glu, representing vertical space requirements, along with ${code("KeepWith")}s, explored in ${LookupByTitle(keepingAdjacentElementsTogether)}. "
        d"These three types extend the trait ${code("VBoxElem")}."
      }
      P {
        d"A single $para stores a stream of unbroken text, containing only potential breakpoints. "
        d"It is broken into lines using a modified Knuth-Liang algorithm in the function ${code("breakIntoLines")}. "
        d"This takes various parameters into account, such as a function to propose line widths (determined from the known page template, discussed in ${LookupByTitle(pagesAndSections)}). "
        d"The lines are normalised, combining adjacent $glu objects, turning line-ending $pen objects into their applicable internal $phb, and joining adjacent textual ${phb}es into a single $phb, restoring kerning and ligatures across hyphenation points. "
        d"Once broken into lines, those lines are added to a page, along with the vertical space."
      }
      P {
        d"Several iterations of this algorithm may be run, to enforce requirements to keep certain objects with each other, or to prevent widows and orphans. "
        d"Once a complete $codex has been generated, the process is run once more so that ${code("StringInspector")}s can fill in their contents, searching the proposed setting for page numbers. "
        d"The algorithm repeats until the setting converges, or an attempt limit has been reached."
      }

      SubSection("Modified Knuth-Liang")
      P {
        d"The template for the line breaking algorithm is that of the Knuth-Liang algorithm as described in the paper ${it("Breaking Paragraphs into Lines")} ${Cite(breakingParagraphs)}. "
        d"In addition to implementation details, there are some design modifications made to it as presented, to improve simplicity. "
      }
      P {
        d"The first is the removal of the four different “classes” of line break. "
        d"As originally described, each candidate line could be sorted into a class deriving from the amount of whitespace between words on the line: "
        d"candidate breaks that position lines of same classes adjacent to each other are demoted compared to others. "
        d"Within the text of the paper, the benefits of this added criteria are not clear. "
        d"In a paragraph with balanced word lengths and an accomodating line size, repeat-class breaks are very unlikely anyway: "
        d"in unideal cases, even with attempts to circumvent them, they will be unavoidable."
      }
      P {
        d"The second is the modification to indentation and justification. "
        d"Originally, the algorithm was developed for justified text layout, with words on all but the last line stretching from margin to margin. "
        d"Other text settings could still be achieved automatically by substituting interword spaces for combinations of glues and penalties, each combination coded to a specific layout. "
        d"$Druckeryn’s approach is simpler but sufficient. "
        d"It sets all text as if it was to be fully justified, and then applies an infinitely-stretching glue to the beginning or ending or both of a line, based on the actual desired justification (respectively left-ragged, right-ragged, or centred). "
        d"This means line breaks will not differ between justifications, only their presentation in later stages. "
        d"In practice, the visual quality of such breaking schemes is largely unaffected. "
        d"Indentation is a function on line number producing a $glu width, and is added after line breaking, instead of being part of the input stream of boxes."
      }

      -modifiedVerticalLayout
      P {
        d"The same approach as for horizontal breaking can also be used for vertical layout. "
        d"For pages however, even in $TeX’s gold standard, it is sufficient to simply add vertical content to the page and begin a new page if a given element cannot fit. "
        d"As a result, $Druckeryn implements no particular vertical layout mechanism within pages. "
        d"The simpler algorithm allows for more complicated, and effectively arbitrary, page layouts to be implemented with much greater simplicity."
      }
      P {
        d"Vertical spacing in $Druckeryn is always absolute. "
        d"In $TeX and $LaTeX, it stretches and shrinks similarly to horizontal glue, attempting to put the bottom of the final element on each similar page at the same height, and changing the spacing between paragraphs. "
        d"It is debatable whether this provides visual benefit or degradation: $Druckeryn by default decides against this. "
        d"Through the general extensibility of $Druckeryn, it is possible to add this behaviour manually. "
      }
      P {
        d"While absolute in the final $codex, when designing or overriding a setting function there are various vertical spacing controls an author can specify. "
        d"$glu with no stretchability or shrinkability is absolutely sized. "
        d"Vertical $glu with ${it("n")} points of shrinkability and an ideal size ${it("k")} considers the spacing already present after the most recent element, adds spacing so that there are ${it("n")} points of space above the element, and then absolutely sets ${it("k - n")} points of spacing again. "
        d"On the other hand, if stretchability is defined, then that space will always be added, even in the event that adding space will cause a section or page break. "
      }
      P {
        d"Two idioms are provided for the two most common types of vertical spacing. "
        d"${code("VerticalSpace(f)")} creates a $glu with absolute space of ${code("f")}. "
        d"${code("GuaranteedVerticalSpaceAbove(f)")} creates a $glu with ideal space and shrinkability of ${code("f")}. "
        d"When set, it adds sufficient spacing to ensure that ${code("f")} points of spacing exist after the most recent non-space element. "
        d"It is usually preferable to use ${code("GuaranteedVerticalSpaceAbove")}, as it allows setting of elements independent of knowledge of the previous spacing."
      }

      def kw = code("KeepWith")

      -keepingAdjacentElementsTogether
      P {
        d"It is highly desirable to keep certain combinations of elements visually together. "
        d"Section titles should be on the same page and area as the text immediately following it. "
        d"In the chapter headings in this document, the ${b("Chapter Some")} part should not be allowed to be on a different area to the ${b("Important Title")} part."
      }
      P {
        d"$Druckeryn’s mechanism for this in its simplified vertical layout system is the $kw object. "
        d"It is a ${code("VBoxElem")} and is in the finished blocks list alongside $para and $glu. "
        d"When a ${para} is set, if the next non-$glu element is a $kw, then the remaining list of elements to be set is truncated to be only the ‘chain’ formed by alternating $para-$kw pairs (to a configurable maximum distance). "
        d"An experimental setting is proposed of that chain of elements: if they all fit in the same section on a page, it is adopted and typesetting proceeds as usual. "
        d"If they are not all on the same section, it means that an illegal break has occurred, which $Druckeryn will attempt to recitify. "
      }
      P {
        d"Due to the complexity of page layout possible, $Druckeryn’s approach assumes that all possible page sections are roughly capable of receiving the same amount of content: there are no sections that are only a fraction of the size of other sections on the page. "
        d"With that assumed, $Druckeryn inserts a section-breaking infinitely large space immediately after the most recently set concrete element, and then resets the entire $kw-chain, but this time ignoring the $kw’s promise. "
        d"The assumption is effectively “if the chain of elements cannot fit on a single section even if we start from the top of the next section, it won’t be able to fit anywhere”: in the latter case, $Druckeryn alerts the user but proceeds and outputs a document regardless."
      }
      P {
        d"If this assumption does not hold (if page sections are frequently very small, or $kw-chains very long) then $Druckeryn will not be able to produce a satisfactory setting. "
        d"Heuristically, this is acceptable: such cases are unlikely edge cases, and in many of those cases no valid setting could possibly be found. "
        d"No typesetting system can keep a section title on the same page as its following content if the page is only as tall as the section title is. "
        d"For typical uses (with page areas much larger than the content, and $kw-chains with a typical length of 2), $Druckeryn’s approach is more than sufficient. "
        d"An author wishing to keep two elements together in a custom styling function can do so simply with “${code("writehead :# KeepWith()")}”."
      }
      P {
        d"${kw}s work best with content that can reasonably fit on a single line. "
        d"A $kw between a section title and a paragraph will attempt to keep the title and the entire paragraph together, not just the first one or two lines. "
        d"While this can present issues, especially with an author that tends towards long paragraphs, in the typical case this issue does not typically manifest: "
        d"the likelihood of a page break causing a $kw to be activated is typically low."
      }

      SubSection("Final Output")
      P {
        d"The product of this process is a $codex object, which implements ${code("Paginated")}. "
        d"As a result, it can provide a page-split list of ${code("PositionedHBox")}es. "
        d"The method intended for final display is ${code("getFinalDisplayContents")}, as it can provide additional features such as background images or page numbers. "
      }
      P {
        d"A ${code("PositionedHBox")} is a wrapper around a $chb that also stores a 2D coordinate and an intended width. "
        d"With this knowledge, an output function (such as $Druckeryn’s ${code("paginatedToPdf")}) can appropriately scale the sizes of $glu elements to fill the proposed line widths."
      }

      SubSection("Press Object")
      P {
        d"One of the lesser-utilised writeheads in $Druckeryn is the ${code("PressWriteHead")}, which gets and sets a ${code("ManuscriptPress")} object. "
        d"This object stores as members functions for performing the $Druckeryn typesetting tasks, such as filling pages from lines, or the overarching function for the entire typesetting process (responsible for performing it multiple times to align self-inspection elements). "
        d"Even the ${code("breakIntoLines")} function itself can be overridden as seen fit: by doing so, parameters such as line tolerance can be tweaked. "
        d"For truly advanced uses of $Druckeryn, the ${code("PressWriteHead")} allows the library user to change every part of the typesetting process."
      }

      def parastyle = code("ParagraphStyling")
      def rsf = code("RichStringFormatting")

      -FormattingStringsAndStylingParagraphs
      P {
        d"Visual appearance of elements is determined by the setting function, the Knuth-Liang-Plass algorithms, and the $rsf and $parastyle objects. "
        d"The latter components are intended as medium-independent notions of style. "
        d"This section will explore both their contents and their application to the box and glue model."
      }

      SubSection(rsf)
      P {
        d"Formatting information on text within a paragraph is provided by a $rsf, either wrapped with a string in a $fString, or applied as a transformation to the current ‘running style’ of the writehead at the point of $hb generation through a ${code("StringAwaitingFormatting")}. "
        d"The most important and frequently used aspect of a $rsf is its $font member, which will determine the shapes and sizes of glyphs, and warrants its own section to explore fully. "
        d"As $font is frequently transformed, $rsf defines a method “${code("->(f: Font => Font): RichStringFormatting")}” to quickly provide this."
      }
      P {
        d"${code("kerning")} adds a modifier to the space between an $hb and its successor. "
        d"The $TeX function included in ${code("Book")} applies a kerning of “${code("font.pointSize * 0.15")}” to the E to produce the correct spacing between it and the X. "
        d"It achieves this simply by modifying the logical width of the produced ${hb}es to be increased by the ${code("kerning")}, moving the logical ‘border’ of the glyph within or without its visual bounds. "
        d"Close cousins to this are the ${code("xOffset")} and ${code("yOffset")} controls, which are not used in the layout stage and solely are used to modify an element’s visual position in the final $pdf output stage. "
        d"These are also used in the $LaTeX method to achieve the floating A and submerged E."
      }
      P {
        d"$rsf also contains two other controls: ${code("smallCaps")} and ${code("underlined")}. "
        d"There are multiple approaches to achieving either of these visual styles. "
        d"$Druckeryn’s approaches are more informed by the external constraints than any intrinsically good design approach. "
        d"Text marked with ${code("underlined")} has a line manually drawn underneath it in the final $pdf output stage, but is set indistinct from non-underlined text. "
        d"This is because the ‘direct content’ mode of OpenPDF, the library used, does not permit directly adding underlined text. "
        d"Text in small caps, on the other hand, must have its lower-case characters converted to one of the following unicode characters: ${SmallCaps("abcdefghijklmnopqrstuvwxyz")}. "
        d"The reasons for this are explained in ${LookupByTitle(LibraryFontSection)}. "
        d"This conversion is done in the $hb creation stage."
      }

      def typeface = code("Typeface")

      SubSection(font)
      P {
        d"$font objects are themselves relatively simple, wrapping a $typeface with a ${code(
            "PointSize"
          )} and a ${code("Color")}, again from the ${code("java.awt")} library. "
        d"They are more interesting in terms of the operations they allow though a small DSL, and the separate DSL for defining typefaces. "
        d"$Druckeryn comes packaged with several SIL-licensed typefaces: ${Font(
            _.copy(face = eb_garamond_regular_face)
          )("EB Garamond")}, ${{
            Font(_.copy(face = ibm_plex_sans_regular_face))("IBM Plex Sans")
          }}, ${Font(_.copy(face = cmu_typewriter_regular_face))("Computer Modern Typewriter")} (the same typewriter font as in $TeX), and ${Font(
            _.copy(face = galdeano_regular_face)
          )("Galdeano")} (largely used for rendering $Druckeryn)."
      }
      P {
        d"In printing, a typeface (often erroneously called a font) is a collection of designs for glyphs ${Cite(oxfordDictionaryOfPublishing)}. "
        d"Examples are ‘EB Garamond’, the default face in $Druckeryn, or ‘${Font(_.copy(face = ibm_plex_sans_bold_face))("IBM Plex Sans Bold")}.’ "
        d"Note how bolded, or italicised or otherwise styled, variations on typefaces are also considered their own typefaces: "
        d"independent designs, engineered to work well alongside others in the same family. "
        d"A font is a collection of specific glyphs: a typeface at a certain size. "
        d"To borrow a programming metaphor, a font is an object instance of a typesetting class. "
        d"$Druckeryn’s model mirrors this real definition: ${typeface}s and ${font}s are defined independently, and constructed in a way that provides a DSL to the author to allow them to use the operations they are used to, such as getting a font’s bolded or italicised equivalent. "
      }
      P {
        d"${typeface}s store the filepath to their source file, as well as some information about that typeface at point size 12: the size of their interword $glu, both in general and as a partial function on specific characters for punctuation-based visual tweaks. "
        d"Methods allow the production of the font types used by the ${code("java.awt")} and OpenPDF libraries. "
        d"They also store ${code("SettableOnce")} references to companion bolded or italicised typefaces. "
      }
      P {
        d"These references are reciprocal: ${code("eb_garamond_bold_face")} and ${code("eb_garamond_regular_face")} store the other in their ${code("toggleBoldedFace")}. "
        d"Methods allow these relationships to be easily defined. "
        d"For example, assuming a helper function to construct different versions of EB Garamond: "
      }
      CodeBlock {
        P { d"""val regularFace = helper("-regular.ttf")""" }
        P { d"""val boldFace = helper("-bold.ttf") styleOf regularFace""" }
        P {
          d"""val italicFace = helper("-italic.ttf") styleOf regularFace"""
        }
        P {
          d"""val boldItalicFace = helper("-bold.ttf") styleOf regularFace"""
        }
        P { d"italicFace italicOf regularFace" }
        P { d"boldFace boldOf regularFace" }
        P { d"boldItalicFace italicOf boldFace" }
        P { d"boldItalicFace boldOf italicFace" }
      }
      P {
        d"In this way, a network or lattice can be defined between typefaces, with the regular face at the centre, and every other face in the same family reachable through one or more steps. "
        d"The base $font object can then utilise this typeface lattice to style itself. "
        d"For instance, “${code("_ printed Bold")}” is a transformation mapping a font to its companion bold style (effectively toggling its weight). "
      }
      P {
        d"${font}s also provide other methods for changing their point size and colour, either absolutely or by relative increments."
      }

      def otf = SmallCaps("otf")
      def ttf = SmallCaps("ttf")

      -LibraryFontSection
      P {
        d"This approach of building up a typeface network for a single typeface family was decided on to make $Druckeryn more independent of any particular output library. "
        d"This became very useful thanks to the limitations of the chosen $pdf output library, OpenPDF. "
        d"OpenPDF’s own ${code("Font")} object can perform operations such as bolding or italicising a given font, but this object is only useful when adding entire sentences or paragraphs at a time. "
        d"$Druckeryn must use its direct content mode to add $hb content to predetermined positions on the page, necessitating instead the use of the ${code("BaseFont")} object, which does not support such font transformations. "
        d"While it creates more work for the author of a font library in $Druckeryn, the manual approach also grants more control."
      }
      P {
        d"Neither OpenPDF nor Java’s more fundamental ${code("java.awt")} library, used within OpenPDF itself, support many $otf font features. "
        d"One of the features unsupported is small capitals, typically provided through the ${code("smcp")} table in an $otf font. "
        d"The workaround is typically to use a source font file with the lowercase letters replaced with their small capitals equivalents. "
        d"While possible for this one case, if a new dimension to the typeface lattice had to be added for each font feature, it would quickly balloon into the realms of unmaintainability: already this is done for the monospace typeface, pairing each face with its monospace equivalent. "
        d"The unicode workaround is an unsatisfying one, given the inconsistent letters heights (see the Q in ${SmallCaps("eqn")}) and the fact that many fonts do not support these characters. "
        d"However, it is the best option within the constraints presented. "
      }

      -paraStyleSection
      P {
        d"For formatting entire paragraphs, the $parastyle object is used. "
        d"Many of the parameters control concepts encountered already. "
        d"${code("justification")} controls text justification, while ${code("formatting")} is used as a fallback $rsf should a $fString not be found to provide one. "
        d"${code("marginLeft")} and ${code("marginRight")} enforce additional margins on a paragraph: they are used in the code-block areas in this document, for instance."
      }
      P {
        d"${code("preventWidows")} and ${code("preventOrphans")} are flags to prevent widows and orphans: recall these are single lines of paragraphs at the end or beginnings of pages. "
        d"The flags are used within the page line insertion algorithms, using a similar mechanism to ${kw}s, and operating under similar assumptions. "
        d"${code("interparagraphSkip")} is the distance between paragraphs: this space is inserted after a paragraph is set."
      }
      P {
        d"${code("indentationScheme")} is a function that decides the indentation for a specific line number. "
        d"Pre-supplied functions, such as ${code("noIndent")}, ${code("firstLineLeftIndent")} and ${code("allIndent")} are provided. "
        d"${code("contentGraphicsFunc")} is a function on ${code("java.awt.Graphics2D")}, taking in an x and y coordinate and a width and height, and then producing graphics on that page: it is used for backgrounds and borders. "
      }
      P {
        d"As is standard for a $Druckeryn object, $parastyle has many mechanism for changing its own styling, as can be seen in this example code, used in this document, for setting the code block areas:"
      }
      CodeBlock {
        P { d"val wh2 = wh withParagraphStyling (" }
        Plate {
          -ParagraphStyleSetter(_ withIndent allIndent(12))
          P { d"_ changeMarginLeftBy 12" }
          P { d"changeMarginRightBy 24" }
          P { d"withIndent noIndent" }
          P { d"withSkip 4" }
        }
        P { d") changeFont (_ printed UnstyledMono) thenSet ..." }
      }

      -DslTransformationsSubSection
      P {
        d"$parastyle contains a $rsf which itself contains a $font object. "
        d"Each defines methods, some already seen, to transform their fields in a sentence-like structure to help define syle transformations in setting functions. "
      }
      CodeBlock {
        P { d"val newFont = font withColour red withSize 18" }
      }
      P {
        d"However, to transform the $font of a $parastyle object, or a writehead which contains a $parastyle, then these objects must provide methods allowing their internal fields to be modified. "
        d"With layered objects, this can lead to a verbose syntax for changing a $font within a writehead, as an author must chain transforming functions. "
      }
      CodeBlock {
        P {
          d"writeHead withParagraphStyling (_ withFormatting (_ withFont (_ withColour red withSize 18)))"
        }
      }
      P {
        d"While a writehead could define a ${code("withFont")} method directly using its $parastyle-transforming method, it is much less palatable to define every method like ${code("withColour")} and ${code("withSize")}. "
        d"Should $font be extended with new methods and fields, new methods would need to be added to each super-level in the styling chain as well. "
      }
      P {
        d"The solution is to use a type class to provide these transformations. "
        d"$font doesn't define any transformation methods on itself: instead, an instance of ${code("FontTransformable[Font]")} is defined. "
        d"The ${code("FontTransformable[A]")} type class extends $tA with a “${code("fontTransform(f: Font => Font): A")}”, which is used to define other methods ${code("withColour")}, ${code("withSize")}, and others. "
        d"The implementation of this typeclass on $font is simple:"
      }
      CodeBlock {
        P { d"given FontTransformable[Font] with" }
        Plate {
          -ParagraphStyleSetter(_ withIndent allIndent(12))
          P {
            d"extension (font: Font) def fontTransform(f: Font => Font): Font = f(font)"
          }
        }
      }
      P {
        d"With this done, such transformation methods can now be used directly on $font. "
        d"${code("FontTransformable")} is extended by ${code("FormattingTransformable")}, which defines a similar transformation on $rsf (and defines the previous transformation, so there remains only one method that is abstract and requires implementation in an instance). "
        d"When ${code("FormattingTransformable[RichStringFormatting]")} is implemented, it allows the direct use of font-changing methods on a $rsf, simplifying the syntax greatly. "
      }
      // trait FormattingTransformable[A] extends FontTransformable[A]:
      // extension (a: A)
      //   infix def changeFormatting(f: RichStringFormatting => RichStringFormatting): A
      //   override infix def fontTransform(f: Font => Font): A = changeFormatting(_ -> f)
      CodeBlock {
        P { d"trait FormattingTransformable[A] extends FontTransformable[A]:" }
        P { d"extension (a: A)" }
        Plate {
          -ParagraphStyleSetter(_ withIndent allIndent(12))
          P {
            d"infix def changeFormatting(f: RichStringFormatting => "
          }
          Plate {
            -ParagraphStyleSetter(_ withIndent allIndent(24))
            P {
              d"RichStringFormatting): A"
            }
          }
          P {
            d"override infix def fontTransform(f: Font => Font): A = "
          }
          Plate {
            -ParagraphStyleSetter(_ withIndent allIndent(24))
            P {
              d"changeFormatting(rsf => rsf.copy(font = f(rsf.font)))"
            }
          }
        }
      }
      P {
        d"The same process is repeated for ${code("ParagraphStylingTransformable")}, extending ${code("FormattingTransformable")} and defining a transformation on $parastyle, as well as an implementation for that structure too. "
        d"At each stage, a single transformation method is left abstract, used to define all other DSL methods and the transformations of previous stages. "
      }
      P {
        d"An implementation of ${code("ParagraphStylingTransformable")} is also provided for ${code("ParagraphStyleWriteHead")}, where the ${code("changeStyling")} method is the pre-existing ${code("withParagraphStyling")} method. "
        d"As a result, every $font, $rsf, and $parastyle transformation can be used directly on a writehead object without the need to specify transformation functions. "
        d"Should these styling objects be extended with new methods, it will be by extending these type classes, and therefore extending their containing objects for free as well."
      }
      CodeBlock {
        P { d"writeHead withColour red withSize 18" }
      }
      P {
        d"Should Scala be unable to determine the type of a function, the previous syntax can still be used to resolve ambiguities. "
      }

      def codpag = code("CodexPage")

      -pagesAndSections
      P {
        d"A $codex is a wrapper around a list of ${codpag}s. "
        d"At their most basic, a ${codpag} consists of a page size, a list of possible areas to fill with text called ${em("sections")}, and a list of stacks, each corresponding to the contents of a particular section. "
        d"The text itself is the ${code("PositionedHBox")} type seen earlier: therefore $codpag (and $codex) is generic over a content type $tA. "
        d"They also store a ${code("successorTemplate")} and a ${code("pageContentFunc")}. "
        d"${codpag}s are generated from ${code("PageTemplate")}s, which are similar but with no tracker of concrete contents and with the potential successor being made optional. "
      }
      P {
        d"When content is added to a $codex, the $codex either adds it to the current page, or generates a new page with the assumption (as outlined earlier) that the content will be able to fit on a given page. "
        d"${codpag}s are capable of choosing whether or not adding an element requires starting a new section, as they keep track of all elements and space added to them. "
        d"If only one section is present (such as the single text area in this and most single-column documents), a new page is always created. "
        d"The list of ${code("ContentTemplate")}s that make up the page’s description (which are themselves just a position, size, and rotation) are ordered, and the page will attempt to fill up these areas from the head of that list onwards. "
        d"If a graphics function is defined in an added line of content, then the section size is also used to define what that graphics function should draw: coloured backgrounds fill the entire space, for example. "
        d"$codpag is relatively blind as to the nature of its templated segments: an author can define hundreds of segments, overlapping or not, of all sizes and locations. "
        d"The $codpag will dutifully fill them up in order."
      }
      P {
        d"${code("successorTemplate")} is the template of the next page. "
        d"Typically, especially for digital display, this will be a copy of the present page, sans content: this is the default behaviour. "
        d"This successor can be generated by ${code("generateSuccessor")}. "
        d"As this function can be overriden in the constructor for $codpag, to instead pick a successor page based off of a page’s contents, quite complicated ‘page machines’ can conceivably be constructed. "
        d"The most useful case for this construct so far, however, has been the generation of recto (right-side) and verso (left-side) pages with subtly different formatting, such as page number locations. "
      }
      P {
        d"${code("pageContentFunc")} is used when summoning the final visual features of a page. "
        d"It is a function on the current page as well as all other pages in the $codex. "
        d"It returns the contents of all sections, with the appropriate rotations applied, as well as any non-content areas. "
        d"Page numbers are added here, determined simply by counting indices. "
        d"Author or document names, or arbitrary graphics such as lines, can also be added in this “decoration” step. "
        d"The background images in the examples in Appendix C are added to the list of contents here."
      }
      P {
        d"$codpag templates can quickly become unwieldy to create, so $Druckeryn provides a DSL for defining your own. "
        d"Several templates and constants are included for common page sizes and formats, specified in this DSL. "
        d"Its features are demonstrated in the specification of an A4, two-columned page:"
      }
      CodeBlock {
        P {
          d"def A4DoubleColumnPageWithNumbers[A >: FormattedString: Typeable] = ("
        }
        Plate {
          -ParagraphStyleSetter(_ withIndent allIndent(12))
          P { d"A4Portrait withMargins (30, 50, 82, 50)" }
          P { d"withTwoColumnsAndGutter 25" }
          P { d"withPageNumberPositionAndFormatting (" }
          Plate {
            -ParagraphStyleSetter(_ withIndent allIndent(24))
            P { d"(297.5f, 800)," }
            P {
              d"RichStringFormatting(font = Font(eb_garamond_regular_face, 10))"
            }
          }
          P { d")" }
        }
        P { d").asTemplateHolding[A]" }
      }
      //    def A4DoubleColumnPageWithNumbers[A >: FormattedString: Typeable] =
      // (A4Portrait withMargins (30, 50, 82, 50) withTwoColumnsAndGutter 25 withPageNumberPositionAndFormatting (
      //   (
      //     297.5f,
      //     800
      //   ),
      //   RichStringFormatting(font = Font(eb_garamond_regular_face, 10))
      // )).asTemplateHolding[A]

      SubSection("Tables")
      P {
        d"For optimisation reasons, $codpag doesn’t determine the size of its contents dynamically every time: it has a single value for progress ‘down’ the segment. "
        d"Such a feature must always be implemented carefully, in case the memoised height and the actual height fall out of sync. "
        d"One assumption that the prior method required was that all content in a segment caused the total height to grow: all content was in a vertical line relative to each other. "
        d"The memoised progress correlation removes this assumption, and the correlation can be purposefully broken for certain, specific uses: $Druckeryn uses this to implement the challenge of tabulated text. "
      }
      -Table(
        List(
          Row(
            List(
              mix"Tables are a somewhat more dangerous and experimental feature: with especially complicated $codpag layouts, section desyncing can occasionally prove fatal, and graphical features such as coloured backgrounds also are not compatible for multi-line cases. Incompatibility with complicated page machines can also be assumed. ",
              mix"However, for typical uses, the feature is sufficient: a 2x2 table is used for the side-by-side layout on the title page of this essay, and a 1x2 as well for these very paragraphs. Tables consist of multiple rows, each containing multiple columns of inlinable text, and inlinable text only. They are defined as a ${code("BookElement")}. "
            )
          )
        )
      )
      // P {
      //   d"Tables are a somewhat more dangerous and experimental feature: with especially complicated $codpag layouts, section desyncing can occasionally prove fatal, and graphical features such as coloured backgrounds also are not compatible for multi-line cases. "
      //   d"Incompatibility with complicated page machines can also be assumed. "
      //   d"However, for typical uses, the feature is sufficient: a 2x2 table is used for the side-by-side layout on the title page of this essay. "
      //   d"Tables consist of multiple rows, each containing multiple columns of inlinable text, and inlinable text only. "
      //   d"They are defined as a ${code("BookElement")}. "
      // }
      P {
        d"Table rows are set individually, as if they were separate paragraphs. "
        d"When setting a row, an attempt is made for each column individually, with the margins constrained to make that column fit its specified size. "
        d"This produces a list of pages: the original page now filled with the column’s contents (possibly across multiple segments), and any other pages that may have been generated as a result. "
        d"The new contents of those pages (each allocated to a specific segment) is then saved, and the next column set from a copy of the $codpag prior to setting the row. "
        d"Once all columns have been set, the longest column is specified, and new pages created to match as if only that column had been set. "
        d"Then, the contents from the other columns are added to the pages, without modifying the memoised segment height. "
        d"In this way, ‘illegal’ page content can be added without the segment being aware: future elements will be added after the longest column, and therefore after the entire table. "
        d"When final output for display is requested, all content from all columns is provided, and as the margins, coordinates, and expected widths are all as expected, OpenPDF can render them without any issue."
      }
      P {
        d"One of the chief issues is that the algorithm for setting contents (and therefore tables) uses a generic ${code("Page")} interface, which does not have any notion of segments: that is an internal $codpag decision. "
        d"As a result, $codpag loses knowledge of which content is in which segment in the final gathering stage. "
        d"It attempts to determine the owning segment of a ${code("PositionedHBox")} through its X and Y position: in the simple and most common cases, this determination is correct. "
        d"In edge cases, such as those with vertically adjacent segments of the same width (that would more plausibly be a single long segment), this determination can fail. "
      }

      Section("Codex Style")
      P {
        d"$Druckeryn’s typesetting thesis is typesetting-as-functions. "
        d"If the author wants an element to be of a different style, they should specify as much in a unique function in a pattern match, at top-level orchestration. "
        d"In practice, the levers an author actually wants to pull are relatively few and highly common: "
        d"it is greatly convenient to present these parameters directly. "
      }
      P {
        d"As a result, the default styling functions for ${code("BookElements")} are functions with various parameters that are specified in a ${code("CodexStyle")} object. "
        d"It contains a ${code("citationStyling")}, ${code(
            "listBulletStyling"
          )}, a ${code("sectionStyleMap")} with an entry for each ${code("SectionTitle")} level, and so on. "
        d"These styling members are their own types, for easy modification (and allowing simple ${code("withListBulletStyling")}-like functions to modify a writehead). "
      }
      P {
        d"${code("SectionStyling")} specifies the space above and below as $glu, whether or not the section title is inline with the next text, if a $kw should be inserted, the $rsf, and a custom function (for example, used for the two-line display of sections in this document). "
        d"${code("BulletListStyling")} defines the spacing between the bullet and the text after, and a function for choosing how to display the bullet. "
        d"By default, this is always the bullet character, but preset functions are provided to produce period-separated multi-depth lists. "
        d"The bibliography of this essay is styled in such a way: the ‘bullet’ is styled as its position in the list, coloured blue and surrounded with brackets. "
        d"Similar controls exist for every ${code("BookElement")}: too many to list in specificity here. "
      }
      P {
        d"These styling options are bundled in the ${code("CodexStyle")} object, which is then propagated to the elements themselves using the final writehead it is important to discuss: the ${code("CodexStyleWriteHead")}. "
        d"Modifications to text formatting are made by modifying this object, and the now-familiar DSL-like functions are present for all of the bundled element stylings: all derived, as usual, from an implemented getter and setter. "
        d"When setting bolded text actually ‘sets text to be bolded’, it is the ${code("CodexStyleWriteHead")} that is actually modified, through its extension of the ${code("ParagraphStyleWriteHead")}. "
      }
      P {
        d"It’s most typical use is to have one of its styling objects changed by an author-supplied function before then setting the desired element with the ‘default’ behaviour, but now with different parameters. "
        d"For instance, the default ${code("Bibliography")} setting function, as mentioned, changes the ${code("listBulletStyling")} to generate citation numbers, generates a list of all the distinct citations, and then uses the default setting function (using of course the ${code("=<=")} operator to prevent having its setting changed outside of the scope of a bibliography). "
        d"If the author wishes to add any more elements to a $Manuscript library and offer long-term controls, they can add their own writehead traits as has been shown."
      }

      -preventingUnstylishBehaviours
      P {
        d"There is a slight wrinkle when it comes to adding graphical content to a writehead. "
        d"It can now be seen that the ${code("WithBackground")} and ${code("BorderAround")} elements work by modifying the writehead’s $parastyle, specifically the ${code("contentGraphicsFunc")}. "
        d"When text is converted to ${hb}es, and then to ${code("Paragraphs")}, the $parastyle containing that graphics function is bundled with it. "
        d"The gap in this approach is the gaps: $glu is unstyled, and so there will be breaks between paragraphs that ought to be styled consistently. "
        d"Leaving this problem unaddressed would lead to the page background being visibe behind background-coloured paragraphs, or breaks in the borders around elements. "
      }
      P {
        d"A variety of solutions were attempted, such as looking ahead to future elements, but the simplest was to add an ${code(
            "Option[ParagraphStyling]"
          )} to $glu, with a default value of ${code("None")}. "
        d"Getting styled $glu to render its graphics correctly was no harder than doing the same for text, but an entirely new usability issue was created, related to the helper functions for creating $glu. "
        d"An author would want to be alerted to situations where they should be applying a style but were not: similarly, the option should remain open to create $glu unstyled through the existing helper functions. "
        d"This led to a situation where it was too easy to miss which helper functions were properly unstyled and which were not: even under the assumption that style should always be propagated where one exists, it was too easy, as the function writer, to miss cases. "
      }
      P {
        d"The base DSL method to add a working paragraph to the list of finished paragraphs in the writehead is ${code("addingParagraph(p: List[HBoxElem[?]])")}, an extension of ${code("Queue[VBoxElem[?]]")}. "
        d"It is used internally by ${code("commitWithStyle")}, for example, as it checks that the unfinished list is empty. "
        d"To be infix, it needs a single argument, but to add a $para object, it needs a ${parastyle} object: "
        d"as a result, it takes one contextually. "
        d"Therefore, wherever this ${code("addingParagraph")} is called, there is a $parastyle in the contextual scope. "
        d"This is also true wherever the more compact ${code(".commit")} method is used. "
        d"Necessarily, such instances are nearby where styled $glu should be added, to ensure the correct amount of paragraph skip is added afterwards. "
        d"Frequently, a $parastyle is in the contextual scope for an entire setting function, if the writehead’s current styling is used as a given instance. "
      }
      P {
        d"All of the $glu construction shortcuts come in two varieties: consider ${code("def SectionBreak(using NotGiven[ParagraphStyling])")}, and its sibling ${code("def SectionBreakStyling(using ParagraphStyling)")}. "
        d"If a $parastyle is in the contextual scope, as it usually is where a $glu construction function is called, code with ${code("SectionBreak")} or other unstyled helper functions will fail to compile, as a result of Scala’s negative contextual resolution. "
        d"It forces a user to instead use the style-preserving equivalent. "
        d"While this approach regrettably requires creating two different variations of each method (as Scala cannot overload based solely on contextual parameters), it prevents a large proportion of oversights. "
        d"Anecdotally, no bugs of this nature have been found after the initial deluge identified by this change in approach. "
      }

      Section("OpenPDF Output")
      P {
        d"Once a $codex has been generated, the remaining step is to pass it to the ${code("paginatedToPdf")} function. "
        d"As this essay is not an OpenPDF tutorial, it will be described in brief. "
      }
      P {
        d"All content addition is in the ‘direct mode’ of OpenPDF: adding glyphs in certain positions, as opposed to the more general ‘add paragraph’ functions. "
        d"When a ${code("PositionedHBox")} is added, the $glu within it is expanded to the expected width, and then each element is rendered in turn. "
        d"Underlining is accomplished by manually drawing lines, including under horizontal glue where needed, as opposed to a font transformation. "
        d"For graphical elements, OpenPDF renders the entire page as a ${code("java.awt.Graphics2D")}, which the current object’s $parastyle can draw on using its ${code("contentGraphicsFunc")}. "
      }
      P {
        d"The output function pattern matches on the interior contents of each $hb: natively, it can only deal with ${fString}s and ${code("Image")}s. "
        d"Almost everything in $Druckeryn, from chapter titles to mathematical equations, renders to be one of these. "
        d"If the user particularly desires, ${code("paginatedToPdf")} also allows supplying a partial function to extend this pattern match. "
        d"Such a function can take a variety of arguments, from position to the overall document, but as OpenPDF has many static elements, undoubtedly some have been missed, and this function signature can be expanded."
      }

      Section("Conclusion - Document Creation")
      P {
        d"$Druckeryn implements a modified form of the Knuth-Liang-Plass algorithm for typesetting, requiring content to be set to various ${hb}es. "
        d"The DSL’s advantages lie not in how advanced its layout capacities are, but instead in how simple it is to interface and modify with setting at all stages. "
        d"Elements can be set with just a few helper functions, changing style can be done with various degrees of developer control depending on the uniqueness of the use case, and powerful control is given to the author over the final page layout and even the $pdf output process itself. "
      }
      P {
        d"The notions of style represented by $parastyle and $rsf are intended to be universal, but at the moment they are not comprehensive. "
        d"There are additional text controls (including but far from limited to hyperlinking, text highlighting, title casing, or $otf features) not present within $rsf. "
        d"Even within the bounds of $Druckeryn’s included capacity, $parastyle is incomplete: backgrounds and borders relying on ${code("java.awt.Graphics2D")} presented unique issues for $html output. "
        d"It would be impossible, without significantly longer development time, to be able to account for every possible stylistic choice solely within English-language text. "
        d"However, even if $Druckeryn does not currently include the power, the patterns for their implementation would remain the same. "
        d"New features and extensions would attach themselves to $parastyle or $rsf, provide some DSL-like syntax for accessing and modifying them, and then they will function as easily as any other affordance within the library."
      }
      P {
        d"By splitting the process of setting a $Manuscript to a $codex, and then a $codex to a $pdf, the door is left open for either method to be improved while being able to utilise the extant power of the other. "
        d"The many idioms and methods enabled by Scala’s unique syntax and permissiveness allows for almost any control or common operation to be presented to the user in a simple fashion, even within a necessarily complex field such as element arrangement, while also being extensible. "
        d"The same patterns and principles developed here can be extended and emulated to enable setting to other formats, as we will see with $html setting."
      }
    }
