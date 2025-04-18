package druckeryn

import druckeryn.Fonts.Font
import druckeryn.BoxAndGlue.HBoxElem
import druckeryn.BoxAndGlue.wordToHBox
import druckeryn.BoxAndGlue.addFinalCharGlue
import druckeryn.BoxAndGlue.ContainerHBox
import druckeryn.BoxAndGlue.PrimitiveHBox
import druckeryn.BoxAndGlue.Glue
import druckeryn.BoxAndGlue.Penalty
import druckeryn.presetFonts.EB_Garamond_Font.eb_garamond_regular
import scala.annotation.tailrec
import java.text.Normalizer.Form
import druckeryn.RichText.RichStringFormatting
import druckeryn.RichText.FormattedString
import druckeryn.DocumentStructure.WriteHead

trait InlinableElements
trait InlinableTextElementResolverWriteHead extends WriteHead:
  def resolve[A >: FormattedString](i: InlinableElements): List[HBoxElem[A]]

object RichText:
  case class FormattedString(text: String, formatting: RichStringFormatting)
      extends InlinableElements:
    // Concatenates two formatted strings, overwriting the formatting of the second with the first's
    def +(f: FormattedString): FormattedString =
      FormattedString(text + f.text, formatting)
    override def toString(): String = text
    def toPrimitiveElements[A >: FormattedString](_f: RichStringFormatting) =
      formattedStringToHBoxes[A](Nil, text, formatting)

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

  case class StringAwaitingFormatting(
      text: String,
      transformer: RichStringFormatting => RichStringFormatting
  ) extends InlinableElements:
    def toPrimitiveElements[A >: FormattedString](using
        f: RichStringFormatting
    ): List[HBoxElem[A]] =
      FormattedString(text, transformer(f)).toPrimitiveElements(f)

  given Conversion[String, StringAwaitingFormatting] with
    def apply(s: String) = StringAwaitingFormatting(s, identity)

  extension (s: String)
    def withFormatting(r: RichStringFormatting) = FormattedString(s, r)
    def <#(r: RichStringFormatting) = s.withFormatting(r)
    def awaitFormatting = StringAwaitingFormatting(s, identity)

  @tailrec
  def formattedStringToHBoxes[A >: FormattedString](
      acc: List[HBoxElem[A]],
      unspanned: String,
      formatting: RichStringFormatting
  ): List[HBoxElem[A]] =
    val (word, remainder) = unspanned.span(_ != ' ')
    val acc2 = word match
      case "" => acc
      case w  => acc :+ wordToHBox[A](FormattedString(w, formatting))._1

    remainder.headOption match
      case None => acc2
      case Some(c) => // c is always " " here
        acc2 match
          case (PrimitiveHBox(_, _, _, FormattedString(s, _))) :: _ =>
            assert(!s.isEmpty())
            val acc3 = acc2 ++ formatting.font.glueMap(s.last)
            formattedStringToHBoxes(acc3, remainder.stripLeading(), formatting)
          case Nil =>
            formattedStringToHBoxes(acc2, remainder.stripLeading(), formatting)
          case _ =>
            val acc3 =
              acc2 ++ formatting.font.glueMap('x')
            formattedStringToHBoxes(acc3, remainder.stripLeading(), formatting)
