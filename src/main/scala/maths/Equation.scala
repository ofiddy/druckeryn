package druckeryn.maths

import druckeryn.DocumentStructure.ElementToHBoxSetter
import druckeryn.DocumentStructure.ElementSetterWriteHead
import druckeryn.BookElements.Image
import druckeryn.DocumentStructure.ManuscriptContentsWriteHead
import documentStructure.BookElements.ImageStyling
import com.whitemagicsoftware.keentype.lib.KeenType
import documentStructure.BookElements.SvgImageHelpers.ImageFromSVGString
import druckeryn.Codex.CodexStyleWriteHead
import documentStructure.BookElements.EnforceHeight
import documentStructure.BookElements.AbsoluteSize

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
    val str = typesetter.toSvg("$\\displaystyle " + e.toTex + "$")
    val i = ImageFromSVGString[A](str)
    val pointSize =
      wh.getCodexWriteHead.paragraphStyling.formatting.font.pointSize
    val DEFAULT_TEX_SIZE = 10
    val newWh = wh.updateCodexWriteHead(
      wh.getCodexWriteHead.copy(imageStyle =
        if styleOverride.isDefined then styleOverride.get
        else
          wh.getCodexWriteHead.imageStyle
            .copy(size =
              EnforceHeight(
                AbsoluteSize(i.size._2 * pointSize / DEFAULT_TEX_SIZE)
              )
            )
      )
    )
    val elemsWh = setter(newWh, i)
    wh takingElementsFrom elemsWh
