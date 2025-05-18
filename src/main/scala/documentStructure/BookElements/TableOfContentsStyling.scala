package druckeryn.documentStructure.BookElements

import druckeryn.documentStructure.BookElements.SectionTitle
import druckeryn.typesettingConstructs.BoxAndGlue.HBoxElem
import scala.collection.immutable.Queue
import druckeryn.typesettingConstructs.BoxAndGlue.VBoxElem
import druckeryn.documentStructure.RichText.FormattedString
import druckeryn.typesettingConstructs.Codex.CodexStyleWriteHead
import druckeryn.documentStructure.DocumentStructure.ManuscriptContentsWriteHead
import druckeryn.typesettingConstructs.BoxAndGlue.Paragraph
import druckeryn.typesettingConstructs.BoxAndGlue.ContainerHBox
import druckeryn.typesettingConstructs.BoxAndGlue.finishingGlue
import druckeryn.typesettingConstructs.BoxAndGlue.finishingPenalty
import druckeryn.typesettingConstructs.InspectionElements.PageNumberOf
import druckeryn.documentStructure.RichText.formattedStringToHBoxes
import druckeryn.typesettingConstructs.BoxAndGlue.Glue
import druckeryn.documentStructure.RichText.RichStringFormatting
import druckeryn.font.Fonts.FontWeightCommands
import druckeryn.typesettingConstructs.DslAdditions._
import druckeryn.typesettingConstructs.ParagraphStyling
import druckeryn.documentStructure.DocumentStructure.ElementSetterWriteHead
import druckeryn.typesettingConstructs.BoxAndGlue.VerticalSpace
import druckeryn.typesettingConstructs.BoxAndGlue.VerticalSpaceStyle
import druckeryn.typesettingConstructs.BoxAndGlue.SectionBreak
import scala.reflect.Typeable

type TOCStyleFunc = [A >: FormattedString <: AnyRef: Typeable, M <: CodexStyleWriteHead[
  A,
  M
] & ManuscriptContentsWriteHead[A] & ElementSetterWriteHead[A, M]] => ((M, A) => M) => (
    M,
    SectionTitle[A]
) => (M)

final case class TableOfContentsStyling(
    stylingFunc: TOCStyleFunc = DefaultTableOfContentsStyle,
    spaceBefore: Glue = VerticalSpace(0),
    spaceAfter: Glue = SectionBreak
):
  infix def withSpaceAfter(g: Glue) = copy(spaceAfter = g)
  infix def withSpaceBefore(g: Glue) = copy(spaceBefore = g)
  infix def withStylingFunc(f: TOCStyleFunc) = copy(stylingFunc = f)

def DefaultTableOfContentsStyle: TOCStyleFunc =
  [A >: FormattedString <: AnyRef, M <: CodexStyleWriteHead[
    A,
    M
  ] & ManuscriptContentsWriteHead[A] & ElementSetterWriteHead[A, M]] =>
    (setter) =>
    (wh, section) =>
      val style: RichStringFormatting => RichStringFormatting =
        section.level match
          case 1 =>
            _ -> (_ printed FontWeightCommands.Bold)
          case 3 => _ -> (_ printed FontWeightCommands.Italic)
          case _ => identity
      uniformElementSetter(5, style)(setter)(wh, section)

def uniformElementSetter
    : (Float, RichStringFormatting => RichStringFormatting) => TOCStyleFunc = (
    afterLineSkip,
    format
) =>
  [A >: FormattedString <: AnyRef: Typeable, M <: CodexStyleWriteHead[
    A,
    M
  ] & ManuscriptContentsWriteHead[A] & ElementSetterWriteHead[A, M]] => (setter) =>
    (wh, section) =>
      given ParagraphStyling = wh.getCodexWriteHead.paragraphStyling
      val overall = wh.setContents
      val currentParagraph = wh.unfinishedParagraph
      val overall2 =
        overall addingParagraph currentParagraph withSpaceAfter VerticalSpaceStyle(0)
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
      // val title = section.titleBody.flatMap(
      //   wh.updateCodexWriteHead(wh.getCodexWriteHead.changeWorkingStyle(format))
      //     .resolve(_)
      // )
      val title = wh.updateCodexWriteHead(wh.getCodexWriteHead.changeWorkingStyle(format)).mapWorking(section.titleBody)(e => setter(_, e))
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
      wh :# p :# Glue(afterLineSkip, 0, 0) startingNewParagraphWith Nil
