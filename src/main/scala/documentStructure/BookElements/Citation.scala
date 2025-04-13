package documentStructure.BookElements

import druckeryn.RichText.FormattedString

sealed trait Citation:
  def title: String

  case class Article(
      title: String,
      author: Option[String] = None,
      journal: Option[String] = None,
      year: Option[Int] = None,
      volume: Option[String] = None,
      number: Option[String] = None,
      pages: Option[String] = None
  ) extends Citation

  case class Book(
      title: String,
      author: Option[String] = None,
      publisher: Option[String] = None,
      address: Option[String] = None,
      year: Option[Int] = None
  ) extends Citation

  case class Booklet(
      title: String,
      author: Option[String] = None,
      howPublished: Option[String] = None,
      month: Option[String] = None,
      year: Option[Int] = None
  ) extends Citation

  case class InBook(
      title: String,
      author: Option[String] = None,
      bookTitle: Option[String] = None,
      year: Option[Int] = None,
      publisher: Option[String] = None,
      address: Option[String] = None,
      pages: Option[String] = None
  ) extends Citation

  case class InCollection(
      title: String,
      author: Option[String] = None,
      editor: Option[String] = None,
      bookTitle: Option[String] = None,
      year: Option[Int] = None,
      publisher: Option[String] = None,
      address: Option[String] = None,
      pages: Option[String] = None
  ) extends Citation

  case class InProceedings(
      title: String,
      author: Option[String] = None,
      bookTitle: Option[String] = None,
      series: Option[String] = None,
      year: Option[String] = None,
      pages: Option[String] = None,
      publisher: Option[String] = None,
      address: Option[String] = None
  ) extends Citation

  case class Manual(
      title: String,
      author: Option[String] = None,
      organization: Option[String] = None,
      address: Option[String] = None,
      year: Option[Int] = None
  ) extends Citation

  case class MastersThesis(
      title: String,
      author: Option[String] = None,
      school: Option[String] = None,
      year: Option[Int] = None,
      address: Option[String] = None,
      month: Option[String] = None
  ) extends Citation

  case class Misc(
      title: String,
      author: Option[String] = None,
      howPublished: Option[String] = None,
      year: Option[Int] = None,
      note: Option[String] = None
  ) extends Citation

  case class PhdThesis(
      title: String,
      school: Option[String] = None,
      author: Option[String] = None,
      address: Option[String] = None,
      year: Option[Int] = None,
      month: Option[String] = None
  ) extends Citation

  case class Proceedings(
      title: String,
      editor: Option[String] = None,
      series: Option[String] = None,
      year: Option[String] = None,
      volume: Option[String] = None,
      publisher: Option[String] = None,
      address: Option[String] = None
  ) extends Citation

  case class TechReport(
      title: String,
      author: Option[String] = None,
      institution: Option[String] = None,
      address: Option[String] = None,
      number: Option[String] = None,
      year: Option[Int] = None,
      month: Option[String] = None
  ) extends Citation

  case class Unpublished(
      title: String,
      author: Option[String] = None,
      year: Option[Int] = None
  ) extends Citation

  def unsrtnat_citationToFormattedStrings(cite: Citation): FormattedString = ???
