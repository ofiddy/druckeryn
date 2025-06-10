package druckeryn.documentStructure

import druckeryn.font.Fonts.Font
import druckeryn.typesettingConstructs.BoxAndGlue.HBoxElem
import druckeryn.typesettingConstructs.BoxAndGlue.wordToHBox
import druckeryn.typesettingConstructs.BoxAndGlue.ContainerHBox
import druckeryn.typesettingConstructs.BoxAndGlue.PrimitiveHBox
import druckeryn.typesettingConstructs.BoxAndGlue.Glue
import druckeryn.typesettingConstructs.BoxAndGlue.Penalty
import druckeryn.font.presetFonts.EB_Garamond_Font.eb_garamond_regular
import scala.annotation.tailrec
import druckeryn.documentStructure.RichText.RichStringFormatting
import druckeryn.documentStructure.RichText.FormattedString
import druckeryn.documentStructure.DocumentStructure.WriteHead
import scala.reflect.Typeable
import druckeryn.font.Fonts.FontTransformable

trait InlinableElements
trait HoldsOtherElements[A]:
  def subElems: List[A]
given [A: Typeable as tt] => Typeable[HoldsOtherElements[A]]:
  def unapply(x: Any): Option[x.type & HoldsOtherElements[A]] =
    x match
      case es: HoldsOtherElements[?] if es.subElems.forall(tt.unapply(_).isDefined) =>
        Some(x.asInstanceOf[x.type & HoldsOtherElements[A]])
      case _ => None

object RichText:
  case class FormattedString(text: String, formatting: RichStringFormatting)
      extends InlinableElements:
    // Concatenates two formatted strings, overwriting the formatting of the second with the first's
    def +(f: FormattedString): FormattedString =
      FormattedString(text + f.text, formatting)
    def setAmong[A >: FormattedString: Typeable]: List[HBoxElem[A]] =
      formattedStringToHBoxes(Nil, text, formatting)
    override def toString(): String = text

  case class RichStringFormatting(
      font: Font = eb_garamond_regular,
      xPointOffset: Float = 0,
      yPointOffset: Float = 0,
      kerning: Float = 0,
      smallCaps: Boolean = false,
      underlined: Boolean = false
  ):
    infix def withFont(f: Font => Font): RichStringFormatting =
      this.copy(font = f(font))
    infix def -> = withFont

  trait FormattingTransformable[A] extends FontTransformable[A]:
    extension (a: A)
      infix def changeFormatting(f: RichStringFormatting => RichStringFormatting): A
      override infix def fontTransform(f: Font => Font): A = changeFormatting(_ -> f)

  given FormattingTransformable[RichStringFormatting] with
    extension (a: RichStringFormatting) infix def changeFormatting(f: RichStringFormatting => RichStringFormatting): RichStringFormatting = f(a)

  case class StringAwaitingFormatting(
      text: String,
      transformer: RichStringFormatting => RichStringFormatting
  ) extends InlinableElements

  given Conversion[String, StringAwaitingFormatting] with
    def apply(s: String) = StringAwaitingFormatting(s, identity)

  extension (s: String)
    def withFormatting(r: RichStringFormatting) = FormattedString(s, r)
    def <#(r: RichStringFormatting) = s.withFormatting(r)
    def awaitFormatting = StringAwaitingFormatting(s, identity)

  @tailrec
  def formattedStringToHBoxes[A >: FormattedString: Typeable](
      acc: List[HBoxElem[A]],
      unspanned: String,
      formatting: RichStringFormatting
  ): List[HBoxElem[A]] =
    val (word, remainder) = unspanned.span(_ != ' ')
    val acc2 = word match
      case "" => acc
      case w  => acc :+ wordToHBox[A](FormattedString(w, formatting))

    remainder.headOption match
      case None => acc2
      case Some(c) => // c is always " " here
        acc2 match
          case (PrimitiveHBox(_, _, _, FormattedString(s, _))) :: _ =>
            val acc3 = acc2 ++ formatting.font.glueMap(s.last)
            formattedStringToHBoxes(acc3, remainder.stripLeading(), formatting)
          case _ =>
            val acc3 =
              acc2 ++ formatting.font.glueMap('x')
            formattedStringToHBoxes(acc3, remainder.stripLeading(), formatting)
