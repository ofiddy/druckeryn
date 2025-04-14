package documentStructure.BookElements

import druckeryn.RichText.FormattedString
import druckeryn.RichText.RichStringFormatting
import druckeryn.Fonts.FontWeightCommands
import druckeryn.RichText.<#

sealed trait Citation:
  def title: String

  // Almost all fields other than "title" are left optional
  // This invalidates the BibTex format, which specify several of these
  // fields as required.
  // However, specifying this would also invalidate many of BibTex's own examples.
  // The path of greatest permissiveness was chosen
  case class Article(
      title: String,
      author: String,
      journal: String,
      year: Int,
      volume: Option[String] = None,
      number: Option[String] = None,
      pages: Option[String] = None,
      month: Option[String] = None,
      note: Option[String] = None,
      annote: Option[String] = None,
      doi: Option[String] = None
  ) extends Citation

  case class Book(
      title: String,
      author: Option[String] = None,
      publisher: Option[String] = None,
      year: Option[String] = None,
      volume: Option[Int] = None,
      number: Option[Int] = None,
      series: Option[String] = None,
      edition: Option[String] = None,
      editor: Option[String] = None,
      address: Option[String] = None,
      isbn: Option[String] = None,
      month: Option[String] = None,
      pages: Option[String] = None,
      note: Option[String] = None,
      annote: Option[String] = None
  ) extends Citation

  case class Booklet(
      title: String,
      author: Option[String] = None,
      howPublished: Option[String] = None,
      address: Option[String] = None,
      month: Option[String] = None,
      year: Option[Int] = None,
      note: Option[String] = None,
      annote: Option[String] = None
  ) extends Citation

  case class InBook(
      title: String,
      author: Option[String] = None,
      year: Option[String] = None,
      publisher: Option[String] = None,
      chapter: Option[String] = None,
      volume: Option[String] = None,
      series: Option[String] = None,
      bookTitle: Option[String] = None,
      address: Option[String] = None,
      pages: Option[String] = None,
      bookType: Option[String] = None,
      edition: Option[String] = None,
      month: Option[String] = None,
      note: Option[String] = None,
      annote: Option[String] = None
  ) extends Citation

  case class InCollection(
      title: String,
      author: Option[String] = None,
      editor: Option[String] = None,
      bookTitle: Option[String] = None,
      year: Option[Int] = None,
      publisher: Option[String] = None,
      address: Option[String] = None,
      pages: Option[String] = None,
      volume: Option[String] = None,
      number: Option[String] = None,
      series: Option[String] = None,
      chapter: Option[String] = None,
      collectionType: Option[String] = None,
      month: Option[String] = None,
      note: Option[String] = None,
      annote: Option[String] = None
  ) extends Citation

  case class InProceedings(
      title: String,
      booktitle: Option[String] = None,
      year: Option[Int] = None,
      editor: Option[String] = None,
      volume: Option[String] = None,
      number: Option[String] = None,
      series: Option[String] = None,
      pages: Option[String] = None,
      month: Option[String] = None,
      address: Option[String] = None,
      organization: Option[String] = None,
      publisher: Option[String] = None,
      note: Option[String] = None,
      annote: Option[String] = None
  ) extends Citation

  case class Manual(
      title: String,
      author: Option[String] = None,
      organization: Option[String] = None,
      address: Option[String] = None,
      year: Option[Int] = None,
      edition: Option[String] = None,
      note: Option[String] = None,
      annote: Option[String] = None,
      month: Option[String] = None
  ) extends Citation

  case class MastersThesis(
      title: String,
      author: Option[String] = None,
      school: Option[String] = None,
      year: Option[Int] = None,
      address: Option[String] = None,
      month: Option[String] = None,
      thesisType: Option[String] = None,
      note: Option[String] = None,
      annote: Option[String] = None
  ) extends Citation

  case class Misc(
      title: String,
      author: Option[String] = None,
      howPublished: Option[String] = None,
      year: Option[Int] = None,
      month: Option[String] = None,
      note: Option[String] = None,
      annote: Option[String] = None
  ) extends Citation

  case class PhdThesis(
      title: String,
      school: Option[String] = None,
      author: Option[String] = None,
      address: Option[String] = None,
      year: Option[Int] = None,
      month: Option[String] = None,
      thesisType: Option[String] = None,
      note: Option[String] = None,
      annote: Option[String] = None
  ) extends Citation

  case class Proceedings(
      title: String,
      year: Option[Int] = None,
      booktitle: Option[String] = None,
      editor: Option[String] = None,
      volume: Option[String] = None,
      number: Option[String] = None,
      series: Option[String] = None,
      address: Option[String] = None,
      month: Option[String] = None,
      organization: Option[String] = None,
      publisher: Option[String] = None,
      note: Option[String] = None,
      annote: Option[String] = None
  ) extends Citation

  case class TechReport(
      title: String,
      author: Option[String] = None,
      institution: Option[String] = None,
      address: Option[String] = None,
      number: Option[String] = None,
      year: Option[Int] = None,
      month: Option[String] = None,
      repType: Option[String] = None,
      note: Option[String] = None,
      annote: Option[String] = None
  ) extends Citation

  case class Unpublished(
      title: String,
      author: Option[String] = None,
      year: Option[Int] = None,
      month: Option[String] = None,
      note: Option[String] = None,
      annote: Option[String] = None
  ) extends Citation

  def unsrtnat_citationToFormattedStrings(
      cite: Citation,
      base: RichStringFormatting
  ): List[FormattedString] =
    cite match
      case a: Article =>
        List(
          a.author + ". " <# base,
          a.title + ". " <# (base -> (_ printed FontWeightCommands.Italic))
        )

      case _ => ???
