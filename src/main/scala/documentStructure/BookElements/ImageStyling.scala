package documentStructure.BookElements

import druckeryn.BoxAndGlue.Glue
import druckeryn.BoxAndGlue.GuaranteedVerticalSpaceAbove
import druckeryn.BoxAndGlue.VerticalSpace
import druckeryn.typesettingConstructs.Page.PageTemplate

final case class ImageStyling(
    spacingLeft: [A] => () => Glue[A] = [A] =>
      () => Glue[A](0, 0, Integer.MAX_VALUE),
    spacingRight: [A] => () => Glue[A] = [A] =>
      () => Glue[A](0, 0, Integer.MAX_VALUE),
    size: ImageSizeEnforcer = EnforceWidth(RatioOfInitialPage(0.8)),
    spaceBefore: [A] => () => Glue[A] = [A] =>
      () => GuaranteedVerticalSpaceAbove(20),
    spaceAfter: [A] => () => Glue[A] = [A] => () => VerticalSpace[A](20)
)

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
