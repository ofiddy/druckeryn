package druckeryn.examples

import druckeryn.documentStructure.BookManuscript.BookConcrete
import druckeryn.typesettingConstructs.pageConstants.PageSizes.A4Portrait
import druckeryn.typesettingConstructs.Page.PageTemplate
import druckeryn.documentStructure.BookManuscript.CombinedElements
import druckeryn.typesettingConstructs.Page.ContentTemplate
import druckeryn.typesettingConstructs.Codex.withFolio
import druckeryn.typesettingConstructs.pageConstants.ProvidedPageTemplates.A4SingleColumnPageWithNumbers
import druckeryn.documentStructure.BookManuscript.defaultCodexSet
import druckeryn.typesettingConstructs.Codex.CodexStyle
import druckeryn.mediumCompilers.PdfCompiler.paginatedToPdf

object HouseOfComplexLayout:
  def generate(path: String) =
    val manuscript = BookConcrete[Nothing]
    import manuscript._

    val text = manuscript write { P { set"Wow! Got some stuff!" } }

    val page = A4SingleColumnPageWithNumbers[CombinedElements].copy(
      contentAreas =
        List(ContentTemplate((120, 420), (300, 300), Math.PI.toFloat * 0.75f))
    )
    paginatedToPdf(
      defaultCodexSet(manuscript, CodexStyle(pageTemplate = page)),
      path
    )
