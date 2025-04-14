package druckeryn.citation

import druckeryn.RichText.FormattedString
import druckeryn.RichText.RichStringFormatting
import druckeryn.Fonts.FontWeightCommands
import druckeryn.RichText.<#
import druckeryn.ListUtilities.insertBetweenElements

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
    author: String,
    publisher: String,
    year: Int,
    volume: Option[String] = None,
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
    author: String,
    year: Int,
    publisher: String,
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
    author: String,
    bookTitle: String,
    year: Int,
    editor: Option[String] = None,
    publisher: Option[String] = None,
    address: Option[String] = None,
    pages: Option[String] = None,
    volume: Option[String] = None,
    edition: Option[String] = None,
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
    author: String,
    year: Int,
    bookTitle: String,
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
    author: String,
    school: String,
    year: Int,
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
  def volumeOfSeries(
      volume: Option[String],
      series: Option[String],
      pre: String = ""
  ) =
    if volume.isDefined then
      List(
        pre + s"volume ${volume.get}" <# base
      ) ++ (if series.isDefined then
              List(
                " of " <# base,
                series.get <# base -> (_ printed FontWeightCommands.Italic)
              )
            else List())
    else List()

  def fieldsToFormattedStrings(
      xs: List[
        Option[String] | (Option[String], RichStringFormatting) |
          (Option[String], String => String) | List[FormattedString]
      ]
  ): List[FormattedString] =
    val individualFields = xs
      .map(_ match
        case x: Option[String] =>
          if x.isDefined then Some(List(x.get <# base)) else None
        case (Some(s: String), f: RichStringFormatting) => Some(List(s <# f))
        case (Some(s: String), f: Function[?, ?]) =>
          Some(List(f.asInstanceOf[Function[String, String]](s) <# base))
        case (None, _)                => None
        case x: List[FormattedString] => if x.isEmpty then None else List(x)
      )
      .flatten
    val withCommas =
      if individualFields.isEmpty then Nil
      else
        insertBetweenElements(individualFields, List(", " <# base)) :+ List(
          ". " <# base
        )
    withCommas.flatten

  def monthYear(month: Option[String], year: Int): Option[String] =
    Some(
      (if month.isDefined then s"${month.get} " else "") + s"${year}"
    )

  cite match
    case a: Article =>
      val authorAndTitle = List(s"${a.author}. ${a.title}. " <# base)
      val loc = List(
        Some(
          s"${a.journal}" <# base -> (_ printed FontWeightCommands.Italic)
        ),
        Some(", " <# base),
        if a.volume.isDefined then
          Some(
            a.volume.get + (if a.number.isDefined then s"(${a.number.get})"
                            else "")
              + (if a.pages.isDefined then s":${a.pages.get}"
                 else "") + ", " <# base
          )
        else None,
        Some(
          (if a.month.isDefined then a.month.get + " "
           else "") + a.year.toString <# base
        )
      ).flatten
      val note = List(
        if a.note.isDefined then Some(a.note.get <# base) else None
      ).flatten
      authorAndTitle ++ loc ++ note

    case b: Book =>
      val author = List(b.author + ". " <# base)
      val title = List(
        b.title <# base -> (_ printed FontWeightCommands.Italic)
      )
      val afterTitle =
        volumeOfSeries(b.volume, b.series, ", ") ++ List(". " <# base)
      val loc = List(
        if b.address.isDefined then Some(b.address.get + ", " <# base)
        else None,
        if b.edition.isDefined then Some(b.edition.get + ", " <# base)
        else None,
        if b.month.isDefined then Some(b.month.get + " " <# base) else None,
        Some(b.year.toString() + "." <# base)
      ).flatten
      val other = List(
        if b.isbn.isDefined then Some(s" ISBN ${b.isbn.get}." <# base)
        else None,
        if b.note.isDefined then Some(s" ${b.note.get}" <# base) else None
      ).flatten
      author ++ title ++ afterTitle ++ loc ++ other

    case b: Booklet =>
      val preamble = List(
        if b.author.isDefined then Some(b.author.get + ". " <# base)
        else None,
        Some(b.title + ". " <# base)
      ).flatten
      val locUnseperated = List(
        if b.howPublished.isDefined then Some(b.howPublished.get <# base)
        else None,
        if b.address.isDefined then Some(b.address.get <# base) else None,
        if b.year.isDefined then
          val s =
            (if b.month.isDefined then b.month.get + " " else "") + b.year.get
          Some(s <# base)
        else None
      ).flatten
      val loc =
        if locUnseperated.isEmpty then Nil
        else
          locUnseperated
            .dropRight(1)
            .map(f =>
              f.text + ", " <# f.formatting
            ) :+ (locUnseperated.last.text + ". " <# locUnseperated.last.formatting)
      val note =
        if b.note.isDefined then List(b.note.get + "." <# base) else Nil
      preamble ++ loc ++ note

    case i: InBook =>
      val author = List(i.author + ". " <# base)
      val bTitle =
        if i.bookTitle.isDefined then
          List(i.bookTitle.get <# base -> (_ printed FontWeightCommands.Italic))
        else Nil
      val volAndSeries = volumeOfSeries(i.volume, i.series)
      val chapAndPage =
        List(
          if i.chapter.isDefined then Some(s"chapter ${i.chapter.get}" <# base)
          else None,
          if i.pages.isDefined then
            Some(
              s"page ${i.pages.get}" <# base
            )
          else None
        ).flatten
      val locUnstopped = insertBetweenElements(
        bTitle ++ volAndSeries ++ chapAndPage,
        ", " <# base
      )
      val loc =
        if locUnstopped.isEmpty then Nil else locUnstopped :+ (". " <# base)
      val names = insertBetweenElements(
        List(
          Some(i.publisher <# base),
          if i.address.isDefined then Some(i.address.get <# base) else None,
          if i.edition.isDefined then Some(i.edition.get <# base) else None,
          if i.month.isDefined then Some(s"${i.month.get} ${i.year}." <# base)
          else Some(s"${i.year}." <# base)
        ).flatten,
        ", " <# base
      )
      val note = if i.note.isDefined then List(i.note.get <# base) else Nil
      author ++ loc ++ names ++ note

    case i: InCollection =>
      val authorTitle = List(i.author + ". " <# base, i.title + ". In " <# base)
      val locUnstopped = List(
        if i.editor.isDefined then Some(s"${i.editor.get} editor" <# base)
        else None,
        Some(i.bookTitle <# base -> (_ printed FontWeightCommands.Italic))
      ).flatten ++ volumeOfSeries(i.volume, i.series)
        ++ List(
          if i.chapter.isDefined then Some("chapter " + i.chapter.get <# base)
          else None,
          if i.pages.isDefined then Some("pages " + i.pages.get <# base)
          else None
        ).flatten
      val loc =
        insertBetweenElements(locUnstopped, ", " <# base) :+ (". " <# base)
      val names = insertBetweenElements(
        List(
          if i.publisher.isDefined then Some(i.publisher.get <# base) else None,
          if i.edition.isDefined then Some(i.edition.get <# base) else None,
          if i.month.isDefined then Some(s"${i.month.get} ${i.year}. " <# base)
          else Some(s"${i.year}. " <# base)
        ).flatten,
        ", " <# base
      )
      val note = if i.note.isDefined then List(i.note.get <# base) else Nil
      authorTitle ++ loc ++ names ++ note

    case i: InProceedings =>
      val authorTitle = List(i.author + ". " <# base, i.title + ". In " <# base)
      val locUnstopped = List(
        if i.editor.isDefined then Some(s"${i.editor.get} editor" <# base)
        else None,
        Some(i.bookTitle <# base -> (_ printed FontWeightCommands.Italic))
      ).flatten ++ volumeOfSeries(i.volume, i.series)
        ++ List(
          if i.pages.isDefined then Some("pages " + i.pages.get <# base)
          else None,
          if i.address.isDefined then Some(i.address.get <# base) else None,
          if i.month.isDefined then Some(s"${i.month.get} ${i.year}. " <# base)
          else Some(s"${i.year}. " <# base)
        ).flatten
      val loc =
        insertBetweenElements(locUnstopped, ", " <# base)
      val namesUnstopped = List(
        if i.organization.isDefined then Some(i.organization.get <# base)
        else None,
        if i.publisher.isDefined then Some(i.publisher.get <# base) else None
      ).flatten
      val names =
        insertBetweenElements(namesUnstopped, ", " <# base) ++
          (if namesUnstopped.isEmpty
           then Nil
           else
             List(
               ". " <# base
             )
          )
      val note =
        if i.note.isDefined then List(i.note.get <# base)
        else Nil
      authorTitle ++ loc ++ names ++ note

    case m: MastersThesis =>
      List(
        fieldsToFormattedStrings(List(Some(m.author))),
        fieldsToFormattedStrings(List(Some(m.title))),
        fieldsToFormattedStrings(
          List(
            Some("Master’s Thesis"),
            Some(m.school),
            m.address,
            monthYear(m.month, m.year)
          )
        ),
        fieldsToFormattedStrings(List(m.note))
      ).flatten

    case _ => ???
