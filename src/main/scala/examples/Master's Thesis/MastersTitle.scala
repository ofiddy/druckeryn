package druckeryn.examples.mastersThesis

import druckeryn.examples.mastersThesis.mastersExample.TotalElements
import druckeryn.typesettingConstructs.Page.Page
import druckeryn.documentStructure.BookManuscript.BookConcrete
import druckeryn.documentStructure.BookElements.SvgImageHelpers.ImageFromSVG
import druckeryn.documentStructure.BookManuscript.CombinedElements
import druckeryn.documentStructure.UnextendedBookToCodex
import druckeryn.util.TypeTestHelpers.given_Typeable_Nothing
import druckeryn.mediumCompilers.PdfCompiler.paginatedToPdf
import druckeryn.typesettingConstructs.Codex.CodexStyle
import druckeryn.typesettingConstructs.BoxAndGlue.finishingGlue
import druckeryn.typesettingConstructs.BoxAndGlue.Glue
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import druckeryn.typesettingConstructs.ParagraphStyling
import druckeryn.documentStructure.BookElements.ParagraphStyleSetter
import druckeryn.font.Fonts.FontWeightCommands
import druckeryn.documentStructure.BookElements.Table
import druckeryn.documentStructure.BookElements.Row
import druckeryn.documentStructure.RichText.StringAwaitingFormatting
import druckeryn.documentStructure.BookToCodex
import druckeryn.documentStructure.BookManuscript.BookToCodexWriteHead
import druckeryn.documentStructure.PlainTextSource.Elements
import druckeryn.typesettingConstructs.Codex.Codex
import druckeryn.typesettingConstructs.BoxAndGlue.VerticalSpace
import druckeryn.typesettingConstructs.paragraphOps

object MastersTitle:
  private case class Crowbar(am: Float)

  def titlePage[A]: Page[A] =

    val man = BookConcrete[Crowbar]
    import man.*

    man write {
      -ImageFromSVG("images/imperial.svg")
      CentredText
      -Crowbar(100)

      P {
        ChangeFont(_ withSize 24)
        set"$Druckeryn: A Typesetting DSL for Scala"
      }
      -Crowbar(30)

      P { ChangeFont(_ withSize 18); set"Oliver Fiddy" }
      -Crowbar(60)

      -Table[CombinedElements](
        List(
          Row(
            List(
              List(
                StringAwaitingFormatting(
                  "Supervisor",
                  _ printed FontWeightCommands.Italic
                )
              ),
              List(it("Second Maker"))
            )
          ),
          Row(
            List(
              List(StringAwaitingFormatting("Dr Jamie Willis", identity)),
              List(StringAwaitingFormatting("Dr Tom Crossland", identity))
            )
          )
        )
      )
      -Crowbar(160)

      P {
        ChangeFont(_ withSize 18)
        -(LocalDateTime
          .now()
          .format(DateTimeFormatter.ofPattern("MMM dd, yyyy")))
      }
      -Crowbar(60)

      P {
        -ParagraphStyleSetter(_ changeMarginLeftBy 100 changeMarginRightBy 100)
        set"A dissertation submitted in fulfilment of the requirements for the degree of Masters of Engineering in the"
      }

      P {
        set"Department of Computing"
      }

      P {
        set"${SmallCaps("Imperial College London")}"
      }
    }

    var style = CodexStyle[Crowbar | CombinedElements]()
    style = style.copy(imageStyle =
      style.imageStyle
        .copy(spacingLeft = Glue(0, 0, 0), spacingRight = finishingGlue)
    )

    class TitleToCodex extends BookToCodex[Crowbar]:
      override def hboxGenerator(
          writeHead: BookToCodexWriteHead[Crowbar | CombinedElements],
          element: Crowbar | CombinedElements | Elements
      ): BookToCodexWriteHead[Crowbar | CombinedElements] =
        element match
          case Crowbar(am)         => writeHead :# VerticalSpace(am)
          case e: CombinedElements => bookGenerator(writeHead, e)

    val codex = TitleToCodex().toCodex(man, style)
    codex.getPages.head.asInstanceOf[Page[A]]
