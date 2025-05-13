package druckeryn.util

object MathUtilities:
  def rotateAboutPoint(
      origin: (Float, Float),
      pos: (Float, Float),
      clockwiseRotationInRadians: Float
  ): (Float, Float) =
    val translated = (pos._1 - origin._1, pos._2 - origin._2)
    val rotated = (
      translated._1 * Math.cos(
        clockwiseRotationInRadians
      ) - translated._2 * Math.sin(clockwiseRotationInRadians),
      translated._1 * Math.sin(
        clockwiseRotationInRadians
      ) + translated._2 * Math.cos(clockwiseRotationInRadians)
    )
    (rotated._1.toFloat + origin._1, rotated._2.toFloat + origin._2)
