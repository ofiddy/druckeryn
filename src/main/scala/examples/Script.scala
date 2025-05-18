package druckeryn.examples

import druckeryn.documentStructure.BookManuscript.BookConcrete
import druckeryn.documentStructure.InlinableElements
import druckeryn.documentStructure.BookManuscript.CombinedElements
import druckeryn.documentStructure.HoldsOtherElements
import druckeryn.typesettingConstructs.Codex.CodexStyle
import druckeryn.typesettingConstructs.pageConstants.ProvidedPageTemplates.A4SingleColumnPageWithNumbers
import druckeryn.typesettingConstructs.ParagraphStyling
import druckeryn.typesettingConstructs.Codex.CodexStyleWriteHead
import druckeryn.documentStructure.DocumentStructure.ManuscriptContentsWriteHead
import druckeryn.documentStructure.DocumentStructure.ElementSetterWriteHead
import druckeryn.documentStructure.InlinableTextElementResolverWriteHead
import druckeryn.documentStructure.DocumentStructure.ElementToHBoxSetter
import druckeryn.documentStructure.DocumentStructure.manuscriptToCodex
import druckeryn.documentStructure.BookManuscript.BookToCodexWriteHead
import druckeryn.typesettingConstructs.Codex.ManuscriptToCodexWriteHead
import druckeryn.typesettingConstructs.DslAdditions.addingParagraph
import druckeryn.documentStructure.RichText.RichStringFormatting
import druckeryn.font.Fonts.FontWeightCommands
import druckeryn.documentStructure.RichText.<#
import druckeryn.typesettingConstructs.DefaultManuscriptPress
import druckeryn.mediumCompilers.PdfCompiler.paginatedToPdf
import druckeryn.typesettingConstructs.BoxAndGlue.HBoxElem
import druckeryn.typesettingConstructs.BoxAndGlue.VerticalSpaceStyle
import scala.reflect.Typeable
import druckeryn.typesettingConstructs.BoxAndGlue.GuaranteedVerticalSpaceAbove
import druckeryn.typesettingConstructs.BoxAndGlue.GuaranteedVerticalSpaceAboveStyle
import druckeryn.typesettingConstructs.BoxAndGlue.VerticalSpace
import druckeryn.documentStructure.BookToCodex
import druckeryn.util.TypeTestHelpers.UnionTypeable
import org.apache.batik.svggen.font.table.Script
import druckeryn.documentStructure.BookElements.BookElements
import druckeryn.documentStructure.PlainTextSource.Elements
import scala.reflect.Typeable

object VirgilAntionScene:
  sealed trait ScriptObjects
  type Elems = ScriptObjects | CombinedElements
  type Inline = Elems & InlinableElements

  case class Character(name: String, shortname: Option[String])
      extends InlinableElements
      with ScriptObjects:
    def getShort = shortname.getOrElse(name)

  case class Part(c: Character, dialog: List[Inline])
      extends HoldsOtherElements[Inline]
      with ScriptObjects:
    def subElems: List[Inline] = c :: dialog

  case class StageDirections(text: Seq[Inline])
      extends ScriptObjects
      with HoldsOtherElements[Inline]:
    def subElems: List[Inline] = text.toList

  def genBook() =
    val manuscript = BookConcrete[ScriptObjects]
    val > : manuscript.MacroFactory = manuscript.>
    import manuscript.Macro

    val Antion = Character("Virgil Antion", None)
    val Madsrey = Character("Duke Alor Madsrey", Some("Madsrey"))

    inline def AntionSays(
        text: Seq[Inline]
    ): Macro = > { -Part(Antion, text.toList) }

    inline def MadsreySays(
        text: Seq[Inline]
    ): Macro = > { -Part(Madsrey, text.toList) }

    val text = manuscript write {
      -StageDirections(
        mix"A guy named $Antion enters the room and does some really cool stuff to $Madsrey before being mentioned again by $Madsrey"
      )
      AntionSays(
        mix"‘Tis a terrible series of events we've found ourselves in, old friend."
      )
      MadsreySays(mix"How so?")
    }

    val codexStyle: CodexStyle[Elems] =
      CodexStyle().copy(
        pageTemplate = A4SingleColumnPageWithNumbers,
        paragraphStyling = ParagraphStyling().copy(interParagraphSkip = 8)
      )

    val speakerFormatting =
      RichStringFormatting() -> (_ printed FontWeightCommands.Bold printed FontWeightCommands.Italic)

    class ScriptToCodex() extends BookToCodex[ScriptObjects]:
      def setter
          : ElementToHBoxSetter[Elems, Elems, BookToCodexWriteHead[Elems]] =
        (wh, x) =>
          x match
            case p @ Part(c, d) =>
              given style: ParagraphStyling = wh.currentStyling
              val isFirstLine = wh.getManuscriptContents
                .collectFirst {
                  case p: Part if p.c == c =>
                    p
                }
                .map(_ eq p)
                .getOrElse(false)
              val text =
                ((if isFirstLine then c.name.toUpperCase()
                  else c.getShort.toUpperCase()) <# speakerFormatting)
                  .setAmong[Elems]
              wh updatingSetting (
                _ addingParagraph wh.unfinishedParagraph withSpaceAfter GuaranteedVerticalSpaceAboveStyle(
                  style.interParagraphSkip
                ) addingParagraph text withSpaceAfter VerticalSpaceStyle(
                  style.interParagraphSkip
                ) addingParagraph (d
                  .flatMap(wh.resolve)) withSpaceAfter VerticalSpaceStyle(
                  style.interParagraphSkip
                )
              )

            case StageDirections(text) =>
              given style: ParagraphStyling = wh.currentStyling
              val italics = wh.withParagraphStyling(
                _ fontChange (_ printed FontWeightCommands.Italic)
              )
              wh updatingSetting (_ addingParagraph wh.unfinishedParagraph withSpaceAfter GuaranteedVerticalSpaceAboveStyle(
                style.interParagraphSkip
              ) addingParagraph (text
                .flatMap(
                  italics.resolve
                ))
                .toList withSpaceAfter VerticalSpaceStyle(
                style.interParagraphSkip
              ))

            case Character(name, shortname) => wh

            case a: CombinedElements =>
              hboxGenerator(wh, a)

      val characterResolver: BookToCodexWriteHead[Elems] => PartialFunction[
        Elems & InlinableElements,
        List[HBoxElem[
          Elems
        ]]
      ] = (b) => { case c @ Character(name, short) =>
        val nameToUse = if b.getExpandedContents.collectFirst {
            case c: Character =>
              c
          }.get eq c
        then name
        else c.getShort
        (nameToUse.toUpperCase <# b.currentFormatting).setAmong[Elems]
      }

      val wh =
        BookToCodexWriteHead[Elems](
          ManuscriptToCodexWriteHead(
            codexStyle,
            text.contents.toList
          ),
          untypedPress = (tt) =>
            DefaultManuscriptPress[Elems, BookToCodexWriteHead[
              Elems
            ]](using tt),
          inlineResolve = characterResolver
        )

      def toCodex = writeHeadToCodex(wh)

      def hboxGenerator(
          writeHead: BookToCodexWriteHead[ScriptObjects | CombinedElements],
          element: ScriptObjects | CombinedElements
      ): BookToCodexWriteHead[ScriptObjects | CombinedElements] = element match
        case c: CombinedElements => bookGenerator(writeHead, c)
        case s: ScriptObjects    => setter(writeHead, s)

    val codex = ScriptToCodex().toCodex
    paginatedToPdf(codex, "Antion.pdf")
