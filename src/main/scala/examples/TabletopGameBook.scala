package druckeryn.examples

import druckeryn.documentStructure.BookManuscript.BookConcrete
import druckeryn.typesettingConstructs.Codex.CodexStyle
import druckeryn.documentStructure.BookManuscript.CombinedElements
import druckeryn.mediumCompilers.PdfCompiler.paginatedToPdf
import druckeryn.typesettingConstructs.pageConstants.ProvidedPageTemplates.A4DoubleColumnPageWithNumbers
import druckeryn.typesettingConstructs.ParagraphDefaultStyling
import druckeryn.typesettingConstructs.CommonIndents.noIndent
import druckeryn.typesettingConstructs.TextAlignment
import druckeryn.documentStructure.BookElements.SectionStyling
import druckeryn.documentStructure.BookElements.SectionDisplayFuncType
import druckeryn.documentStructure.BookManuscript.BookToCodexWriteHead
import druckeryn.documentStructure.BookElements.SectionTitle
import druckeryn.typesettingConstructs.Codex.CodexStyleWriteHead
import druckeryn.documentStructure.DocumentStructure.ManuscriptContentsWriteHead
import druckeryn.documentStructure.DocumentStructure.ElementSetterWriteHead
import druckeryn.documentStructure.InlinableTextElementResolverWriteHead
import druckeryn.documentStructure.RichText.FormattedString
import druckeryn.maths.TexPredefinedSymbols.sec
import druckeryn.typesettingConstructs.DslAdditions.addingParagraph
import druckeryn.typesettingConstructs.ParagraphStyling
import druckeryn.documentStructure.BookElements.SvgImageHelpers.ImageFromSVG
import druckeryn.documentStructure.DocumentStructure.ElementToHBoxSetter
import druckeryn.documentStructure.BookElements.DefaultSectionDisplay
import druckeryn.documentStructure.BookElements.SubSubSectionDefaultStyle
import druckeryn.documentStructure.BookElements.EnforceWidth
import druckeryn.documentStructure.BookElements.RatioOfInitialPage
import druckeryn.documentStructure.BookElements.singleLineDisplay
import druckeryn.documentStructure.BookElements.PureTextSectionDisplay
import druckeryn.documentStructure.DocumentStructure.manuscriptToCodex
import druckeryn.typesettingConstructs.Codex.ManuscriptToCodexWriteHead
import druckeryn.documentStructure.BookElements.EnforceBothDimensions
import druckeryn.documentStructure.BookElements.AbsoluteSize
import druckeryn.typesettingConstructs.BoxAndGlue.KeepWith
import druckeryn.documentStructure.BookElements.Image
import druckeryn.typesettingConstructs.Page.Page
import druckeryn.typesettingConstructs.SemanticChannels.PositionedHBox
import druckeryn.typesettingConstructs.pageConstants.PageSizes.A4Portrait
import druckeryn.typesettingConstructs.BoxAndGlue.ContainerHBox
import druckeryn.typesettingConstructs.BoxAndGlue.PrimitiveHBox
import druckeryn.documentStructure.BookElements.ParagraphStyleSetter
import druckeryn.documentStructure.BookElements.WithFormatting
import druckeryn.font.Fonts.FontWeightCommands
import druckeryn.documentStructure.DocumentStructure.BreakElement
import druckeryn.documentStructure.BookElements.BookElements
import druckeryn.documentStructure.RichText.StringAwaitingFormatting
import druckeryn.documentStructure.RichText.<#
import druckeryn.util.SmallCaps.toSmallCaps
import druckeryn.font.presetFonts.EB_Garamond_Font.eb_garamond_regular
import druckeryn.font.presetFonts.EB_Garamond_Font.eb_garamond_bold_face
import druckeryn.font.Fonts.Font
import druckeryn.typesettingConstructs.pageConstants.PageSetup.given_Conversion_PageSize_PageSetup
import druckeryn.documentStructure.RichText.RichStringFormatting
import druckeryn.typesettingConstructs.Page.PageTemplate
import druckeryn.documentStructure.BookElements.Table
import druckeryn.documentStructure.BookElements.Row
import druckeryn.typesettingConstructs.Codex.GraphicsFunc
import druckeryn.util.TypeTestHelpers.given_Typeable_Nothing
import scala.reflect.Typeable
import druckeryn.font.presetFonts.EB_Garamond_Font.eb_garamond_regular_face
import druckeryn.typesettingConstructs.BoxAndGlue.GuaranteedVerticalSpaceAbove
import org.apache.fop.render.rtf.BorderAttributesConverter
import druckeryn.documentStructure.BookElements.BorderArgs
import java.awt.Color
import druckeryn.documentStructure.BookElements.WithBackground
import druckeryn.typesettingConstructs.BoxAndGlue.Glue
import druckeryn.typesettingConstructs.BoxAndGlue.VerticalSpace
import druckeryn.typesettingConstructs.BoxAndGlue.VerticalSpaceStyle
import druckeryn.font.presetFonts.IBM_Plex_Sans.ibm_plex_sans_regular_face
import druckeryn.html.UnextendedBookToHtml
import druckeryn.util.TypeTestHelpers.UnionTypeable
import druckeryn.html.HtmlCompiler.toHtml
import druckeryn.documentStructure.BookElements.ListBulletpointEnding
import druckeryn.documentStructure.BookToCodex
import druckeryn.documentStructure.UnextendedBookToCodex

def generateTabletopGameBook(path: String) =
  val manuscript = BookConcrete[Nothing]
  import manuscript._

  type BookElems = CombinedElements

  def itP(
      init: (BookConcrete[Nothing] ?=> ?)
  ): BookConcrete[Nothing] ?=> ParagraphStyleSetter =
    (b: BookConcrete[Nothing]) ?=>
      manuscript.P {
        ChangeFont(_ printed FontWeightCommands.Italic)
        init
      }

  val text = manuscript write {
    Chapter("Spellcasting")
    P {
      set"Magic permeates the worlds of D&D and most often appears in the form of a spell. This chapter provides the rules for casting spells. Different character classes have distinctive ways of learning and preparing their spells, and monsters use spells in unique ways. Regardless of its source, a spell follows the rules here."
    }
    Section("What Is a Spell?")
    P {
      set"""A spell is a discrete magical effect, a single shaping of the magical energies that suffuse the multiverse into a specific, limited expression. In casting a spell, a character carefully plucks at the invisible strands of raw magic suffusing the world, pins them in place in a particular pattern, sets them vibrating in a specific way, and then releases them to unleash the desired effect — in most cases, all in the span of seconds."""
    }
    P {
      set"""Spells can be versatile tools, weapons, or protective wards. They can deal damage or undo it, impose or remove conditions, drain life energy away, and restore life to the dead."""
    }
    P {
      set"""Uncounted thousands of spells have been created over the course of the multiverse’s history, and many of them are long forgotten. Some might yet lie recorded in crumbling spellbooks hidden in ancient ruins or trapped in the minds of dead gods. Or they might someday be reinvented by a character who has amassed enough power and wisdom to do so."""
    }
    SubSection("Spell Level")
    P {
      set"""Every spell has a level from 0 to 9. A spell’s level is a general indicator of how powerful it is, with the lowly (but still impressive) magic missile at 1st level and the earth-shaking wish at 9th. Cantrips — simple but powerful spells that characters can cast almost by rote — are level 0. The higher a spell’s level, the higher level a spellcaster must be to use that spell."""
    }
    P {
      set"""Spell level and character level don’t correspond directly. Typically, a character has to be at least 17th level, not 9th level, to cast a 9th-level spell."""
    }
    SubSection("Known and Prepared Spells")
    P {
      set"""Before a spellcaster can use a spell, he or she must have the spell firmly fixed in mind, or must have access to the spell in a magic item. Members of a few classes, including bards and sorcerers, have a limited list of spells they know that are always fixed in mind. The same thing is true of many magic-using monsters. Other spellcasters, such as clerics and wizards, undergo a process of preparing spells. This process varies for different classes, as detailed in their descriptions."""
    }
    P {
      -WithBackground(Color(200, 255, 200), (0, 6, 0, 6))
      -ParagraphStyleSetter(
        _ changeMarginLeftBy 6 changeMarginRightBy 6 withFormatting (_ -> (_.copy(
          face = ibm_plex_sans_regular_face,
          pointSize = 8
        )))
      )
      withBorder(BorderArgs(Color(10, 10, 10), (1, 1, 1, 1), (0, 6, 0, 6))) {
        SubSubSection("Casting in Armor")
        P {
          set"Because of the mental focus and precise geestures required for spellcasting, you must be proficient with the armor you are wearing to cast a spell. "
          set"You are otherwise too distracted and physically hampered by your armor for spellcasting."
        }
      }
    }
    P {
      set"""In every case, the number of spells a caster can have fixed in mind at any given time depends on the character’s level."""
    }
    SubSection("Spell Slots")
    P {
      set"""Regardless of how many spells a caster knows or prepares, he or she can cast only a limited number of spells before resting. Manipulating the fabric of magic and channeling its energy into even a simple spell is physically and mentally taxing, and higher- level spells are even more so. Thus, each spellcasting class’s description (except that of the warlock) includes a table showing how many spell slots of each spell level a character can use at each character level. For example, the 3rd-level wizard Umara has four 1st-level spell slots and two 2nd-level slots."""
    }
    P {
      -em(
        """When a character casts a spell, he or she expends a slot of that spell’s level or higher, effectively "filling" a slot with the spell. You can think of a spell slot as a groove of a certain size — small for a 1st-level slot, larger for a spell of higher level. A 1st-level spell fits into a slot of any size, but a 9th-level spell fits only in a 9th-level slot. So when Umara casts magic missile, a 1st-level spell, she spends one of her four 1st-level slots and has three remaining."""
      )
    }
    P {
      set"""Finishing a long rest restores any expended spell slots (see chapter 8 for the rules on resting)."""
    }
    P {
      set"""Some characters and monsters have special abilities that let them cast spells without using spell slots. For example, a monk who follows the Way of the Four Elements, a warlock who chooses certain eldritch invocations, and a pit fiend from the Nine Hells can all cast spells in such a way."""
    }
    SubSubSection("Casting a Spell at a Higher Level")
    P {
      set"""When a spellcaster casts a spell using a slot that is of a higher level than the spell, the spell assumes the higher level for that casting. For instance, if Umara casts magic missile using one of her 2nd-level slots, that magic missile is 2nd level. Effectively, the spell expands to fill the slot it is put into."""
    }
    P {
      set"""Some spells, such as magic missile and cure wounds, have more powerful effects when cast at a higher level, as detailed in a spell’s description."""
    }
    StartList {
      +; P { -"Number 1" }; -ListBulletpointEnding()
      +; P { -"Number 2" }; -ListBulletpointEnding()
    }
    -Table(
      // List(
      //   Row(
      //     List(
      //       mix"Beebo is just a really cool guy I admire him very much he's done a lot for us.".toList,
      //       mix"Scrimblo".toList
      //     )
      //   ),
      //   Row(List(mix"Tell em ".toList, mix"Jack!".toList))
      // )
      Range(0, 500)
        .map(i =>
          Row(
            List(
              mix"${i.toString()}".toList,
              mix"${i.toString()}Tell ’em, Jack!".toList
            )
          )
        )
        .toList
    )
  }

  val chapterLineDifferencePoints = Glue(10, 0, 0)
  val afterLinePoints = Glue(25, 0, 0)

  class Setting extends UnextendedBookToCodex:
    def ChapterDisplayFunc: SectionDisplayFuncType = [
        A >: BookElements | FormattedString |
          StringAwaitingFormatting <: AnyRef,
        M <: CodexStyleWriteHead[A, M] & ManuscriptContentsWriteHead[A] &
          ElementSetterWriteHead[A, M] &
          InlinableTextElementResolverWriteHead[A]
    ] =>
      (styling: SectionStyling) =>
        (writeHead, sectionTitle) =>
          val n = 10
          given style: ParagraphStyling =
            (writeHead withParagraphStyling styling.contentStyling).currentStyling
          ((
            (writeHead commitWithStyle writeHead.currentStyling) :# styling.spaceAbove
          ) updatingSetting (
            _ addingParagraph ((s"Chapter $n: "
              <# style.formatting)
              .setAmong[A] ++ sectionTitle.titleBody.flatMap(i =>
              writeHead
                .withParagraphStyling(styling.contentStyling)
                .resolve(i)
            )) withSpaceAfter styling.spaceBelow.keepBg
          )) :# KeepWith()

    def SectionDisplayFunc: SectionDisplayFuncType = [
        A >: BookElements | FormattedString |
          StringAwaitingFormatting <: AnyRef,
        M <: CodexStyleWriteHead[A, M] & ManuscriptContentsWriteHead[A] &
          ElementSetterWriteHead[A, M] &
          InlinableTextElementResolverWriteHead[A]
    ] =>
      (styling: SectionStyling) =>
        (writeHead, sectionTitle) =>
          given style: ParagraphStyling =
            (writeHead withParagraphStyling styling.contentStyling).currentStyling
          val paraWords = sectionTitle.titleBody.flatMap(i =>
            writeHead.withParagraphStyling(styling.contentStyling).resolve(i)
          )
          (((writeHead commitWithStyle writeHead.currentStyling) :# styling.spaceAbove.keepBg :++ paraWords) commitWithStyle style) :# KeepWith()

    def gameBookStylingFunc =
      (ss: SectionStyling) =>
        (wh: BookToCodexWriteHead[BookElems], s: SectionTitle[BookElems]) =>
          val sectionWh = (wh commitWithStyle wh.currentStyling)
            .withParagraphStyling(ss.contentStyling)
          given ParagraphStyling = sectionWh.currentStyling
          val preLine = (sectionWh
            :# ss.spaceAbove.keepBg
            updatingSetting (_ addingParagraph s.titleBody
              .flatMap(i =>
                sectionWh.resolve(i)
              ) withSpaceAfter chapterLineDifferencePoints.keepBg))
          preLine takingElementsFrom (hboxGenerator(
            preLine,
            ImageFromSVG("images/straight_line.svg")
          ))

    def withBg(pt: PageTemplate[BookElems]): PageTemplate[BookElems] =
      pt.copy(pageContentFunc =
        (ps: List[Page[BookElems]]) =>
          (p: Page[BookElems]) =>
            PositionedHBox(
              (0, A4Portrait._2),
              A4Portrait._1,
              ContainerHBox(
                List(
                  PrimitiveHBox[BookElems](
                    A4Portrait._2,
                    A4Portrait._1,
                    0,
                    Image(
                      com.lowagie.text.Image.getInstance("images/pageBG.jpg"),
                      Nil,
                      true
                    )
                  )
                )
              ),
              None
            ) +: pt.pageContentFunc(ps)(p)
      )

    val pageMargins = (30f, 50f, 82f, 50f)
    val pageGutter = 25
    val pageFolioRsf = RichStringFormatting(font =
      eb_garamond_regular withSize 10 printed FontWeightCommands.Italic
    )

    def leftPage: PageTemplate[BookElems] =
      withBg(
        (A4Portrait withMargins pageMargins withTwoColumnsAndGutter pageGutter withPageNumberPositionAndFormatting (
          (
            30f,
            800
          ),
          pageFolioRsf
        )).asTemplateHolding[BookElems]
          .copy(successor = Some(() => rightPage))
      )
    def rightPage: PageTemplate[BookElems] =
      withBg(
        (A4Portrait withMargins pageMargins withTwoColumnsAndGutter pageGutter withPageNumberPositionAndFormatting (
          (
            565f,
            800
          ),
          pageFolioRsf
        )).asTemplateHolding[BookElems]
          .copy(successor = Some(() => leftPage))
      )

    val style = CodexStyle[BookElems](
      pageTemplate = leftPage,
      paragraphStyling = ParagraphDefaultStyling.copy(
        interParagraphSkip = 8,
        justification = TextAlignment.RightRagged,
        indentationScheme = noIndent
      )
    ) changingSectionStyling (1, _.copy(displayFunc =
      PureTextSectionDisplay
    )) changingSectionStyling (1, (
        (ss: SectionStyling) =>
          (ss withDisplayFunc ChapterDisplayFunc) changeStyling (_ withFormatting (_.copy(
            smallCaps = true,
            font = druckeryn.font.Fonts.Font(eb_garamond_bold_face, 18)
          ))) withBelowSpacing 2 withAboveSpacing GuaranteedVerticalSpaceAbove(
            8
          )
    )) changingSectionStyling (2, (
        (ss: SectionStyling) =>
          (ss withDisplayFunc SectionDisplayFunc) changeStyling (_ withFormatting (_.copy(
            smallCaps = true,
            font = druckeryn.font.Fonts.Font(eb_garamond_regular_face, 16)
          ))) withBelowSpacing (2)
    )) changingSectionStyling (3, (
        (ss: SectionStyling) =>
          (ss withDisplayFunc SectionDisplayFunc) changeStyling (_ withFormatting (_.copy(
            smallCaps = true,
            font = druckeryn.font.Fonts.Font(eb_garamond_regular_face, 14)
          ))) withBelowSpacing (2)
    )) changingSectionStyling (4, (
        (ss: SectionStyling) =>
          (ss withDisplayFunc SectionDisplayFunc) changeStyling (_ withFormatting (
            p =>
              p.copy(
                smallCaps = true,
                font = druckeryn.font.Fonts.Font(eb_garamond_regular_face, 12)
              )
          )) withBelowSpacing (2)
    ))

    override def hboxGenerator(
        wh: BookToCodexWriteHead[CombinedElements],
        element: CombinedElements
    ): BookToCodexWriteHead[CombinedElements] = element match
      case s2: SectionTitle[?] =>
        val s = s2.asInstanceOf[SectionTitle[BookElems]]
        val wh2 = wh takingElementsFrom bookGenerator(wh, element)
        val cont =
          if s2.level <= 3 then
            given ParagraphStyling = wh2.currentStyling
            wh2 takingElementsFrom bookGenerator(
              (wh2 changingCodexStyle (_ changingImageStyling (_ withSize EnforceWidth(
                RatioOfInitialPage(0.37)
              ) withBeforeSpacing VerticalSpaceStyle(
                2
              ) withAfterSpacing VerticalSpaceStyle(6)))),
              ImageFromSVG("images/straight_line.svg")
            ) :# KeepWith()
          else wh2
        cont
      case _ => bookGenerator(wh, element)

    def toCodex(text: BookConcrete[Nothing]) = super.toCodex(text, style)

  val codex = Setting().toCodex(text)

  paginatedToPdf(codex, path)

  val generator =
    UnextendedBookToHtml(using UnionTypeable[Nothing, CombinedElements])
  toHtml(path + ".html", generator.toHtml(text))
