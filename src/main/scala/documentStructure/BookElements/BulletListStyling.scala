package druckeryn.BookElements

import druckeryn.paragraphStyling.ParagraphStyling
import druckeryn.RichText.FormattedString
import druckeryn.RichText.RichStringFormatting
import druckeryn.presetFonts.EB_Garamond_Font.eb_garamond_regular
import druckeryn.BoxAndGlue.ContainerHBox
import druckeryn.BoxAndGlue.wordFragmentToHBox
import druckeryn.BoxAndGlue.Glue
import druckeryn.RichText.formattedStringToHBoxes

case class BulletListStyling(
    contentStyling: ParagraphStyling = ParagraphStyling(), // Unimplemented
    bulletSymbol: String = "•", // Unimplemented
    bulletOnlyFormatting: Option[RichStringFormatting] = None, // Unimplemented
    bulletTextSpacing: Float = 12, // Unimplemented
    inlined: Boolean = false // Unimplemented
)

def bulletToGlues[A >: FormattedString](
    style: BulletListStyling
): ContainerHBox[A] =
  val bulletHBox = ContainerHBox(
    formattedStringToHBoxes[A](
      Nil,
      style.bulletSymbol,
      style.bulletOnlyFormatting.getOrElse(style.contentStyling.formatting)
    )
  )
  ContainerHBox(
    Glue(-style.bulletTextSpacing, 0, 0)
      +: bulletHBox.contents :+
      Glue(style.bulletTextSpacing - bulletHBox.width, 0, 0)
  )

def BulletListDefaultStyling = BulletListStyling()
