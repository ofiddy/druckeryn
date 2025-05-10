package druckeryn.examples

import druckeryn.documentStructure.BookManuscript.BookConcrete
import druckeryn.documentStructure.BookManuscript.defaultCodexSet
import druckeryn.typesettingConstructs.Codex.CodexStyle
import druckeryn.documentStructure.BookManuscript.CombinedElements
import druckeryn.mediumCompilers.PdfCompiler.paginatedToPdf

def generateTabletopGameBook(path: String) =
  val manuscript = BookConcrete[Nothing]
  import manuscript._

  val text = manuscript write {
    Chapter("Adventuring Rules")
  }

  val style = CodexStyle[CombinedElements]()

  paginatedToPdf(defaultCodexSet(text, style), path)
