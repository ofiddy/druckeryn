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
    bulletFormatted: (List[Int], RichStringFormatting) => FormattedString =
      (_, f) => FormattedString("•", f),
    bulletTextSpacing: Float = 12,
    inlined: Boolean = true
)

def bulletToGlues[A >: FormattedString](
    style: BulletListStyling,
    depth: List[Int],
    formatting: RichStringFormatting
): ContainerHBox[A] =
  val bullet = style.bulletFormatted(depth, formatting)
  val bulletHBox = ContainerHBox(
    formattedStringToHBoxes[A](
      Nil,
      bullet.text,
      bullet.formatting
    )
  )
  ContainerHBox(
    (if style.inlined then Nil
     else List(Glue(-style.bulletTextSpacing, 0, 0)))
      ++ bulletHBox.contents :+
      Glue(style.bulletTextSpacing - bulletHBox.width, 0, 0)
  )

def BulletListDefaultStyling = BulletListStyling()
