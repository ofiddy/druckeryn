package druckeryn.maths

import druckeryn.documentStructure.DocumentStructure.ElementToHBoxSetter
import druckeryn.documentStructure.DocumentStructure.ElementSetterWriteHead
import druckeryn.documentStructure.BookElements.Image
import druckeryn.documentStructure.DocumentStructure.ManuscriptContentsWriteHead
import druckeryn.documentStructure.BookElements.ImageStyling
import com.whitemagicsoftware.keentype.lib.KeenType
import druckeryn.documentStructure.BookElements.SvgImageHelpers.ImageFromSVGString
import druckeryn.typesettingConstructs.Codex.CodexStyleWriteHead
import druckeryn.documentStructure.BookElements.EnforceHeight
import druckeryn.documentStructure.BookElements.AbsoluteSize

object SettableEquations:
  // https://stackoverflow.com/questions/49239911/list-of-classes-implementing-a-certain-typeclass
  // Thanks to Andrey Tyukin for this pattern
  case class Equation[A](a: A, toTexInst: RegnellExp[A]):
    def toTex: String = toTexInst.toTex(a)
  object Equation:
    def toEq[A: RegnellExp](a: A): Equation[A] =
      Equation(a, summon[RegnellExp[A]])

  def equationSet[
      A >: Equation[?] | Image[?] <: AnyRef,
      M <: ElementSetterWriteHead[A, M] & ManuscriptContentsWriteHead[A] &
        CodexStyleWriteHead[A, M]
  ](
      setter: ElementToHBoxSetter[Image[A], A, M],
      typesetter: KeenType,
      styleOverride: Option[ImageStyling] = None
  ): ElementToHBoxSetter[Equation[?], A, M] = (wh, e) =>
    println(e.toTex)
    val str = typesetter.toSvg("$\\displaystyle " + e.toTex + "$")
    val i = ImageFromSVGString[A](str)
    val pointSize =
      wh.getCodexWriteHead.paragraphStyling.formatting.font.pointSize
    val DEFAULT_TEX_SIZE = 10
    val newWh =
      if styleOverride.isDefined then
        wh changingCodexStyle (_.copy(imageStyle = styleOverride.get))
      else
        wh.changingCodexStyle(
          _ changingImageStyling (_ withSize EnforceHeight(
            AbsoluteSize(i.size._2 * pointSize / DEFAULT_TEX_SIZE)
          ))
        )
    val elemsWh = setter(newWh, i)
    wh takingElementsFrom elemsWh
