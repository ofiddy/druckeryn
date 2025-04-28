package documentStructure.BookElements

import druckeryn.BoxAndGlue.Glue
import druckeryn.BoxAndGlue.GuaranteedVerticalSpaceAbove
import druckeryn.BoxAndGlue.VerticalSpace

final case class ImageStyling(
    spacingLeft: [A] => () => Glue[A] = [A] =>
      () => Glue[A](0, 0, Integer.MAX_VALUE),
    spacingRight: [A] => () => Glue[A] = [A] =>
      () => Glue[A](0, 0, Integer.MAX_VALUE),
    size: ImageSizeEnforcer = ForceBothDimensions(
      AbsoluteSize(100),
      AbsoluteSize(100)
    ), // Unimplemented
    spaceBefore: [A] => () => Glue[A] = [A] =>
      () => GuaranteedVerticalSpaceAbove(20),
    spaceAfter: [A] => () => Glue[A] = [A] => () => VerticalSpace[A](20)
)

sealed trait ImageSizeEnforcer
final case class ForceBothDimensions(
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
