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
    bulletFunc: (List[Int], RichStringFormatting) => FormattedString =
      numberedListFunc, // (_, f) =>
    // FormattedString("•", f),
    bulletTextSpacing: Float = 24,
    inlined: Boolean = false
)

def numberedListFunc(
    depth: List[Int],
    f: RichStringFormatting
): FormattedString =
  FormattedString(depth.mkString("."), f)

def bulletToGlues[A >: FormattedString](
    style: BulletListStyling,
    depth: List[Int],
    formatting: RichStringFormatting
): ContainerHBox[A] =
  val bullet = style.bulletFunc(depth, formatting)
  val bulletHBox = ContainerHBox(
    formattedStringToHBoxes[A](
      Nil,
      bullet.text,
      bullet.formatting
    )
  )
  ContainerHBox(
    (if style.inlined then Nil
     else List(Glue(-style.bulletTextSpacing - bulletHBox.width, 0, 0)))
      ++ bulletHBox.contents :+
      Glue(style.bulletTextSpacing, 0, 0)
  )

def BulletListDefaultStyling = BulletListStyling()
