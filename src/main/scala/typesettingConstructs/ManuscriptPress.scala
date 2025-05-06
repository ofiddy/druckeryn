package druckeryn.typesettingConstructs

import druckeryn.RichText.FormattedString
import druckeryn.DocumentStructure.ManuscriptContentsWriteHead
import druckeryn.Codex.CodexStyleWriteHead
import druckeryn.DocumentStructure.ElementSetterWriteHead
import druckeryn.BoxAndGlue.VBoxElem
import druckeryn.BoxAndGlue.Paragraph
import druckeryn.BoxAndGlue.ContainerHBox
import druckeryn.BoxAndGlue.finishingGlue
import druckeryn.paragraphStyling.ParagraphStyling
import scala.annotation.meta.setter
import druckeryn.DocumentStructure.ElementToHBoxSetter
import druckeryn.BoxAndGlue.finishingPenalty
import scala.annotation.tailrec
import druckeryn.DocumentStructure.PressWriteHead
import druckeryn.typesettingConstructs.Page.Page
import druckeryn.BoxAndGlue.breakIntoLines
import druckeryn.BoxAndGlue.normalizeHboxes
import druckeryn.DocumentStructure.recombineSpaceSeperated
import druckeryn.BoxAndGlue.HBoxElem
import druckeryn.BoxAndGlue.Glue
import druckeryn.Codex.CodexPage

final case class ManuscriptPress[
    A >: FormattedString <: AnyRef,
    M <: ManuscriptContentsWriteHead[A] & CodexStyleWriteHead[A, M] &
      ElementSetterWriteHead[A, M]
](
    contentsToHBoxes: (
        ElementToHBoxSetter[A, A, M],
        List[A],
        M
    ) => List[VBoxElem[A]],
    paragraphsToVBoxes: (
        ElementToHBoxSetter[A, A, M],
        List[A],
        M
    ) => List[VBoxElem[A]],
    setParagraph: (
        List[Page[A]],
        List[VBoxElem[A]],
        Int,
        (List[Page[A]], List[VBoxElem[A]])
    ) = ???,
    recombineSpaceSeparated: (List[HBoxElem[A]], M) => List[HBoxElem[A]] = ???,
    fillPagesFromLines: (
        M,
        List[ContainerHBox[A] | Glue],
        List[Page[A]]
    ) => List[Page[A]]
)

@tailrec
def defaultContentsToHBoxes[
    A >: FormattedString <: AnyRef,
    M <: ManuscriptContentsWriteHead[A] & CodexStyleWriteHead[A, M] &
      ElementSetterWriteHead[A, M]
](
    setter: ElementToHBoxSetter[A, A, M],
    xs: List[A],
    writeHead: M
): List[VBoxElem[A]] =
  val currentParagraph = writeHead.unfinishedParagraph
  val overall = writeHead.setContents
  xs match
    case Nil if !currentParagraph.isEmpty =>
      (overall enqueue Paragraph(
        ContainerHBox(
          currentParagraph :+ finishingGlue :+ finishingPenalty
        ),
        ParagraphStyling()
      )).toList

    case Nil => overall.toList

    case x :: xs2 =>
      val newWriteHead =
        setter(writeHead, x)
      defaultContentsToHBoxes(
        setter,
        xs2,
        newWriteHead
      )

def defaultParagraphsToVBoxes[
    A >: FormattedString <: AnyRef,
    M <: ManuscriptContentsWriteHead[A] & CodexStyleWriteHead[A, M] &
      ElementSetterWriteHead[A, M] & PressWriteHead[A, M]
](
    setter: ElementToHBoxSetter[A, A, M],
    ps: List[A],
    writeHead: M
): List[VBoxElem[A]] = writeHead.manuscriptPress.contentsToHBoxes(
  setter,
  ps,
  writeHead
)

// def defaultSetParagraph[
//     A >: FormattedString <: AnyRef,
//     M <: ManuscriptContentsWriteHead[A] & CodexStyleWriteHead[A, M] &
//       ElementSetterWriteHead[A, M] & PressWriteHead[A, M]
// ](
//     pagesAcc: List[Page[A]],
//     vs: List[VBoxElem[A]],
//     keepWithLookahead: Int,
//     lastState: (List[Page[A]], List[VBoxElem[A]])
// ): List[Page[A]] = vs match
//   case Nil => pagesAcc
//   case e :: vs2 => {
//     val (plainSet, overwriteLastState) = e match

//       case g @ Glue(ideal, shrink, stretch) =>
//         (fillPagesFromLines(List(g), pagesAcc)(using None), false)

//       case Paragraph(contents, styling) if contents.hasPrimitiveContent =>
//         val getLineWidth =
//           pagesAcc.head.predictTextWidth

//         val lines1 = breakIntoLines(
//           ContainerHBox(
//             contents.contents.filter(c =>
//               c match
//                 case Penalty(_, true, _) => false
//                 case _                   => true
//             )
//           ),
//           lineLengths = getLineWidth,
//           paragraphStyle = styling
//         )
//         val lines = (if lines1.isEmpty then
//                        breakIntoLines(
//                          contents,
//                          lineLengths = getLineWidth,
//                          paragraphStyle = styling
//                        )
//                      else lines1)
//           .map(l =>
//             // Normalize for final content generation
//             val normal = normalizeHboxes(l)
//             ContainerHBox(recombineSpaceSeperated(normal))
//           )

//         lines match
//           case l1 :: l2 :: Nil
//               if styling.preventOrphans || styling.preventWidows =>
//             val firstResult =
//               fillPagesFromLines(List(l1), pagesAcc)(using Some(styling))
//             val secondResult =
//               fillPagesFromLines(List(l2), firstResult)(using Some(styling))
//             if secondResult.head isBrokenPostPageOf firstResult.head then
//               (
//                 setParagraph(
//                   lastState._1,
//                   (SectionBreak :: lastState._2).takeWhile(_ ne e) :+ e,
//                   keepWithLookahead,
//                   (lastState._1, SectionBreak :: lastState._2)
//                 ),
//                 true
//               )
//             else (secondResult, true)

//           case l1 :: l2 :: l3 :: Nil
//               if styling.preventOrphans && styling.preventWidows =>
//             val firstResult =
//               fillPagesFromLines(List(l1), pagesAcc)(using Some(styling))
//             val secondResult =
//               fillPagesFromLines(List(l2), firstResult)(using Some(styling))
//             val thirdResult = fillPagesFromLines(List(l3), secondResult)(using
//               Some(styling)
//             )
//             if (thirdResult.head isBrokenPostPageOf secondResult.head) || (secondResult.head isBrokenPostPageOf firstResult.head)
//             then
//               (
//                 setParagraph(
//                   lastState._1,
//                   (SectionBreak :: lastState._2).takeWhile(_ ne e) :+ e,
//                   keepWithLookahead,
//                   (lastState._1, SectionBreak :: lastState._2)
//                 ),
//                 true
//               )
//             else (thirdResult, true)

//           case _ :: _ :: _ :: _ // 4 or more elements
//               if styling.preventOrphans || styling.preventWidows =>
//             val firstResult =
//               fillPagesFromLines(List(lines.head), pagesAcc)(using
//                 Some(styling)
//               )
//             val secondResult =
//               fillPagesFromLines(
//                 if styling.preventOrphans then List(lines(1)) else Nil,
//                 firstResult
//               )(using
//                 Some(styling)
//               )

//             val orphanPreventedSetting =
//               if (secondResult.head isBrokenPostPageOf firstResult.head) && styling.preventOrphans
//               then
//                 setParagraph(
//                   lastState._1,
//                   (SectionBreak :: lastState._2).takeWhile(_ ne e) :+ e,
//                   keepWithLookahead,
//                   (lastState._1, SectionBreak :: lastState._2)
//                 )
//               else secondResult

//             val startConsidered = if styling.preventOrphans then 2 else 1
//             val intermediateResults =
//               fillPagesFromLines(
//                 lines.drop(startConsidered).dropRight(2),
//                 orphanPreventedSetting
//               )(using
//                 Some(styling)
//               )
//             val penultimateResult = fillPagesFromLines(
//               lines
//                 .drop(startConsidered)
//                 .dropRight(1)
//                 .lastOption
//                 .map(h => List(h))
//                 .getOrElse(Nil),
//               intermediateResults
//             )(using
//               Some(styling)
//             )
//             val lastResult =
//               fillPagesFromLines(List(lines.last), penultimateResult)(using
//                 Some(styling)
//               )

//             val widowPreventedSetting =
//               if (lastResult.head isBrokenPostPageOf penultimateResult.head) && styling.preventWidows
//               then
//                 setParagraph(
//                   intermediateResults,
//                   List(
//                     SectionBreak,
//                     Paragraph(
//                       ContainerHBox(
//                         lines
//                           .takeRight(2)
//                           .flatMap(
//                             _.flattenedContents :+ finishingPenalty // Reinsert glue so original breakpoints can be used
//                           )
//                       ),
//                       styling.copy(indentationScheme = noIndent)
//                     )
//                   ),
//                   keepWithLookahead,
//                   lastState
//                 )
//               else lastResult
//             (widowPreventedSetting, true)

//           case _ =>
//             (fillPagesFromLines(lines, pagesAcc)(using Some(styling)), true)

//       case KeepWith() =>
//         // Generally encountered after processing a maximal keepWithLookahead
//         (pagesAcc, false)
//       case Paragraph(contents, styling) => (pagesAcc, false)

//     val nextConcrete = vs2.collect {
//       case k @ KeepWith()      => k
//       case p @ Paragraph(_, _) => p
//     }
//     val nextSavedState =
//       if overwriteLastState then (plainSet, vs2) else lastState
//     nextConcrete.headOption match
//       case Some(KeepWith()) =>
//         val finalElemInChain = alternatingKeepWithAndParagraph(
//           nextConcrete.take(keepWithLookahead)
//         ).last
//         val (searchChainRough, remainderRough) =
//           vs2.span(_ ne finalElemInChain)
//         val (searchChain, remainder) =
//           if !remainderRough.isEmpty then
//             (
//               searchChainRough :+ remainderRough.head,
//               remainderRough.drop(1)
//             )
//           else (searchChainRough, remainderRough)
//         val exploratoryFutureSet =
//           setParagraph(
//             plainSet,
//             searchChain,
//             keepWithLookahead,
//             nextSavedState
//           )
//         if exploratoryFutureSet.head isBrokenPostPageOf plainSet.head then
//           // KeepWith promise is broken, so break preemptively
//           setParagraph(
//             lastState._1,
//             SectionBreak :: lastState._2,
//             keepWithLookahead,
//             (lastState._1, SectionBreak :: lastState._2)
//           )
//         else
//           setParagraph(
//             exploratoryFutureSet,
//             remainder,
//             keepWithLookahead,
//             (exploratoryFutureSet, remainder)
//           )

//       case _ =>
//         setParagraph(
//           plainSet,
//           vs2,
//           keepWithLookahead,
//           nextSavedState
//         )
//   }

def DefaultManuscriptPress[
    A >: FormattedString <: AnyRef,
    M <: ManuscriptContentsWriteHead[A] & CodexStyleWriteHead[A, M] &
      ElementSetterWriteHead[A, M] & PressWriteHead[A, M]
] =
  ManuscriptPress[A, M](
    contentsToHBoxes = defaultContentsToHBoxes,
    paragraphsToVBoxes = defaultParagraphsToVBoxes[A, M],
    fillPagesFromLines = defaultFillPagesFromLines
  )

@tailrec
def defaultFillPagesFromLines[
    A >: FormattedString <: AnyRef,
    M <: ManuscriptContentsWriteHead[A] & CodexStyleWriteHead[A, M] &
      ElementSetterWriteHead[A, M] & PressWriteHead[A, M]
](
    writeHead: M,
    lines: List[ContainerHBox[A] | Glue],
    pages: List[Page[A]]
): List[Page[A]] =
  lines match
    case Nil => pages
    case (l: ContainerHBox[A]) :: ls =>
      pages match
        case Nil =>
          defaultFillPagesFromLines(
            writeHead,
            lines,
            List(CodexPage(writeHead.getCodexWriteHead.pageTemplate))
          )
        case p :: ps if !p.canFit(l.overallHeightNeeded) =>
          defaultFillPagesFromLines(
            writeHead,
            l :: ls,
            p.generateSuccessor :: p :: ps
          )
        case p :: ps =>
          val (leftMargin, rightMargin) = (
            writeHead.getCodexWriteHead.paragraphStyling.marginLeft,
            writeHead.getCodexWriteHead.paragraphStyling.marginRight
          )

          p.addLine(l, l.overallHeightNeeded, leftMargin, rightMargin) match
            case Right(_) =>
              writeHead.logError(s"Failed to set line ${l}")
              defaultFillPagesFromLines(
                writeHead,
                l :: ls,
                p.generateSuccessor :: p :: ps
              )
            case Left(p) =>
              defaultFillPagesFromLines(writeHead, ls, p :: ps)

    case (g @ (Glue(i, shrink, stretch))) :: ls =>
      pages match
        // If current glue won't fit on a page template area, start the next area
        case Nil =>
          defaultFillPagesFromLines(
            writeHead,
            g :: ls,
            List(CodexPage(writeHead.getCodexWriteHead.pageTemplate))
          )
        case p :: ps if {
              val usedShrink = Math.min(p.getCurrentSpacing, shrink)
              !p.canFit(i - usedShrink + stretch)
            } =>
          defaultFillPagesFromLines(
            writeHead,
            Glue(i, 0, 0) +: ls,
            p.generateSuccessor :: p :: ps
          )
        // And if it does, just add a spacing
        case p :: ps =>
          val usedShrink = Math.min(p.getCurrentSpacing, shrink)
          p.addVerticalSpace(i - usedShrink + stretch) match
            case Right(_) =>
              writeHead.logError(s"Failed to insert space ${i}"); Nil
            case Left(p) =>
              if p.getCurrentSpacing == 0 && i != 0
              then // Indicating a new section has been started
                defaultFillPagesFromLines(
                  writeHead,
                  Glue(i, 0, 0) +: ls,
                  p :: ps
                )
              else defaultFillPagesFromLines(writeHead, ls, p :: ps)
