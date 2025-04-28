package documentStructure.BookElements

import druckeryn.BookElements.SectionTitle
import druckeryn.BoxAndGlue.HBoxElem
import scala.collection.immutable.Queue
import druckeryn.BoxAndGlue.VBoxElem
import druckeryn.RichText.FormattedString
import druckeryn.Codex.CodexStyleWriteHead
import druckeryn.DocumentStructure.ManuscriptContentsWriteHead
import druckeryn.InlinableTextElementResolverWriteHead
import druckeryn.BoxAndGlue.Paragraph
import druckeryn.BoxAndGlue.ContainerHBox
import druckeryn.BoxAndGlue.finishingGlue
import druckeryn.BoxAndGlue.finishingPenalty
import druckeryn.InspectionElements.PageNumberOf
import druckeryn.RichText.formattedStringToHBoxes
import druckeryn.BoxAndGlue.Glue
import druckeryn.RichText.RichStringFormatting
import druckeryn.Fonts.FontWeightCommands
import druckeryn.typesettingConstructs.DslAdditions._
import druckeryn.paragraphStyling.ParagraphStyling

type TOCStyleFunc = [A >: FormattedString <: AnyRef, M <: CodexStyleWriteHead[
  A,
  M
] & ManuscriptContentsWriteHead[A] & InlinableTextElementResolverWriteHead[A]] => (
    M,
    SectionTitle[A],
    Queue[VBoxElem[A]],
    List[HBoxElem[A]]
) => (Queue[VBoxElem[A]], List[HBoxElem[A]], M)

final case class TableOfContentsStyling(
    stylingFunc: TOCStyleFunc = DefaultTableOfContentsStyle,
    forceNewPage: Boolean = true // Unimplemented
)

def DefaultTableOfContentsStyle: TOCStyleFunc =
  [A >: FormattedString <: AnyRef, M <: CodexStyleWriteHead[
    A,
    M
  ] & ManuscriptContentsWriteHead[A] & InlinableTextElementResolverWriteHead[A]] =>
    (wh, section, overall, currentParagraph) =>
      val style: RichStringFormatting => RichStringFormatting =
        section.level match
          case 1 =>
            _ -> (_ printed FontWeightCommands.Bold)
          case 3 => _ -> (_ printed FontWeightCommands.Italic)
          case _ => identity
      uniformElementSetter(5, style)(wh, section, overall, currentParagraph)

def uniformElementSetter
    : (Float, RichStringFormatting => RichStringFormatting) => TOCStyleFunc = (
    afterLineSkip,
    format
) =>
  [A >: FormattedString <: AnyRef, M <: CodexStyleWriteHead[
    A,
    M
  ] & ManuscriptContentsWriteHead[A] & InlinableTextElementResolverWriteHead[A]] =>
    (wh, section, overall, currentParagraph) =>
      given ParagraphStyling = wh.getCodexWriteHead.paragraphStyling
      val overall2 =
        overall addingParagraph currentParagraph withSpaceAfter 0
      val locator =
        for
          c <- wh.previousCodexSetting
          x <- PageNumberOf(section).generateEstimate(c)
        yield (x.toInt + 1).toString()
      val pageNumConstruction: List[HBoxElem[A]] = locator match
        case None => Nil
        case Some(s) =>
          formattedStringToHBoxes[A](
            Nil,
            s,
            format(wh.getCodexWriteHead.paragraphStyling.formatting)
          )
      val title = section.titleBody.flatMap(
        wh.updateCodexWriteHead(wh.getCodexWriteHead.changeWorkingStyle(format))
          .resolve(_)
      )
      val p = Paragraph[A](
        ContainerHBox[A](
          (title :+ Glue(
            0,
            0,
            Integer.MAX_VALUE
          )) ++ pageNumConstruction :+ finishingPenalty
        ),
        wh.getCodexWriteHead.paragraphStyling
      )
      (overall2 enqueue p enqueue Glue(afterLineSkip, 0, 0), Nil, wh)
