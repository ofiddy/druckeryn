package druckeryn.documentStructure.BookElements

import druckeryn.typesettingConstructs.BoxAndGlue.Glue
import druckeryn.typesettingConstructs.BoxAndGlue.GuaranteedVerticalSpaceAbove
import druckeryn.typesettingConstructs.BoxAndGlue.VerticalSpace
import druckeryn.typesettingConstructs.Page.PageTemplate

final case class ImageStyling(
    spacingLeft: Glue = Glue(0, 0, Integer.MAX_VALUE),
    spacingRight: Glue = Glue(0, 0, Integer.MAX_VALUE),
    size: ImageSizeEnforcer = EnforceWidth(RatioOfInitialPage(0.4)),
    spaceBefore: Glue = GuaranteedVerticalSpaceAbove(20),
    spaceAfter: Glue = VerticalSpace(20)
):
  infix def changeLeftSpacingBy(f: Float) =
    copy(spacingLeft = spacingLeft + Glue(0, 0, f))
  infix def changeLeftSpacingBy(g: Glue) = copy(spacingLeft = spacingLeft + g)
  infix def withLeftSpacing(f: Float) = copy(spacingLeft = Glue(0, 0, f))
  infix def withLeftSpacing(g: Glue) = copy(spacingLeft = g)

  infix def changeRightSpacingBy(f: Float) =
    copy(spacingRight = spacingRight + Glue(0, 0, f))
  infix def changeRightSpacingBy(g: Glue) =
    copy(spacingRight = spacingRight + g)
  infix def withRightSpacing(f: Float) =
    copy(spacingRight = Glue(0, 0, f))
  infix def withRightSpacing(g: Glue) =
    copy(spacingRight = g)

  infix def withSize(i: ImageSizeEnforcer) = copy(size = i)

  infix def changeBeforeSpacingBy(f: Float) =
    copy(spaceBefore = spaceBefore + GuaranteedVerticalSpaceAbove(f))
  infix def changeBeforeSpacingBy(g: Glue) = copy(spaceBefore = g + spaceBefore)
  infix def withBeforeSpacing(f: Float) =
    copy(spaceBefore = GuaranteedVerticalSpaceAbove(f))
  infix def withBeforeSpacing(g: Glue) = copy(spaceBefore = g)

  infix def changeAfterSpacingBy(f: Float) =
    copy(spaceAfter = spaceAfter + VerticalSpace(f))
  infix def changeAfterSpacingBy(g: Glue) = copy(spaceAfter = spaceAfter + g)
  infix def withAfterSpacing(f: Float) = copy(spaceAfter = VerticalSpace(f))
  infix def withAfterSpacing(g: Glue) = copy(spaceAfter = g)

sealed trait ImageSizeEnforcer
final case class EnforceBothDimensions(
    width: ImageSizeGetter,
    height: ImageSizeGetter
) extends ImageSizeEnforcer
final case class EnforceWidth(width: ImageSizeGetter) extends ImageSizeEnforcer
final case class EnforceHeight(height: ImageSizeGetter)
    extends ImageSizeEnforcer

sealed trait ImageSizeGetter
final case class AbsoluteSize(sizeInPoints: Float) extends ImageSizeGetter
final case class RatioOfInitialPage(ratio: Float) extends ImageSizeGetter

val DefaultImageStyling = ImageStyling()

val getImageWidthAndHeight =
  (
      dims: (Float, Float),
      imageSize: ImageSizeEnforcer,
      consideredPage: PageTemplate[?]
  ) =>
    imageSize match
      case EnforceWidth(width) =>
        val absWidth = getWidth(width, consideredPage)
        val absHeight =
          dims._2 * (absWidth / dims._1)
        (absWidth, absHeight)

      case EnforceHeight(height) =>
        val absHeight = getHeight(height, consideredPage)
        val absWidth =
          dims._1 * (absHeight / dims._2)
        (absWidth, absHeight)

      case EnforceBothDimensions(width, height) =>
        val absWidth = getWidth(width, consideredPage)
        val absHeight = getHeight(height, consideredPage)
        (absWidth, absHeight)

val getWidth = (size: ImageSizeGetter, consideredPage: PageTemplate[?]) =>
  size match
    case AbsoluteSize(sizeInPoints) => sizeInPoints
    case RatioOfInitialPage(ratio)  => ratio * consideredPage.size._1

val getHeight = (size: ImageSizeGetter, consideredPage: PageTemplate[?]) =>
  size match
    case AbsoluteSize(sizeInPoints) => sizeInPoints
    case RatioOfInitialPage(ratio)  => ratio * consideredPage.size._2
