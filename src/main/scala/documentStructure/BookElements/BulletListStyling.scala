package druckeryn.documentStructure.BookElements

import druckeryn.typesettingConstructs.ParagraphStyling
import druckeryn.documentStructure.RichText.FormattedString
import druckeryn.documentStructure.RichText.RichStringFormatting
import druckeryn.font.presetFonts.EB_Garamond_Font.eb_garamond_regular
import druckeryn.typesettingConstructs.BoxAndGlue.ContainerHBox
import druckeryn.typesettingConstructs.BoxAndGlue.wordFragmentToHBox
import druckeryn.typesettingConstructs.BoxAndGlue.Glue
import druckeryn.documentStructure.RichText.formattedStringToHBoxes
import scala.reflect.Typeable

case class BulletListStyling(
    bulletFunc: (List[Int], RichStringFormatting) => List[FormattedString] =
      numberedListFunc,
    bulletTextSpacing: Float = 24,
    inlined: Boolean = false
):
  infix def withBulleting(
      f: (List[Int], RichStringFormatting) => List[FormattedString]
  ) = copy(bulletFunc = f)
  infix def changeSpacingBy(f: Float) =
    copy(bulletTextSpacing = bulletTextSpacing + f)
  infix def withSpacing(f: Float) = copy(bulletTextSpacing = f)
  infix def withInlined(b: Boolean) = copy(inlined = false)

def numberedListFunc(
    depth: List[Int],
    f: RichStringFormatting
): List[FormattedString] =
  if depth.isEmpty then Nil else List(FormattedString(depth.mkString("."), f))

def bulletToGlues[A >: FormattedString: Typeable](
    style: BulletListStyling,
    depth: List[Int],
    formatting: RichStringFormatting
): ContainerHBox[A] =
  val bullet = style.bulletFunc(depth, formatting)
  val bulletHBox = ContainerHBox(
    bullet.flatMap(b =>
      formattedStringToHBoxes[A](
        Nil,
        b.text,
        b.formatting
      )
    )
  )
  ContainerHBox(
    (if style.inlined then Nil
     else List(Glue(-style.bulletTextSpacing, 0, 0)))
      ++ bulletHBox.contents :+
      Glue(style.bulletTextSpacing - bulletHBox.width, 0, 0)
  )

def BulletListDefaultStyling = BulletListStyling()
