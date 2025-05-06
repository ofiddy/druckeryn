package druckeryn.citation

import druckeryn.RichText.FormattedString
import druckeryn.RichText.RichStringFormatting
import druckeryn.Fonts.FontWeightCommands
import druckeryn.RichText.<#
import druckeryn.ListUtilities.insertBetweenElements
import java.awt.Color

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
    school: String,
    author: String,
    year: Int,
    address: Option[String] = None,
    month: Option[String] = None,
    thesisType: Option[String] = None,
    note: Option[String] = None,
    annote: Option[String] = None
) extends Citation

case class Proceedings(
    title: String,
    year: Int,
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
    author: String,
    institution: String,
    year: Int,
    address: Option[String] = None,
    number: Option[String] = None,
    month: Option[String] = None,
    repType: Option[String] = None,
    note: Option[String] = None,
    annote: Option[String] = None
) extends Citation

case class Unpublished(
    title: String,
    author: String,
    year: Option[Int] = None,
    month: Option[String] = None,
    note: Option[String] = None,
    annote: Option[String] = None
) extends Citation

def citationNumber(
    c: Citation,
    cs: List[Citation],
    baseStyle: RichStringFormatting,
    annotation: Option[String] = None
): List[FormattedString] =
  val n = cs.indexOf(c) + 1
  val fontsize = baseStyle.font.pointSize
  List(
    Some("[" <# baseStyle.copy(kerning = 0.06f * fontsize)),
    Some(
      n.toString <# baseStyle.copy(kerning =
        0.12f * fontsize
      ) -> (_ withColour Color(0, 0, 255))
    ),
    annotation.map(s => s <# baseStyle),
    Some("]" <# baseStyle)
  ).flatten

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
          List[FormattedString]
      ]
  ): List[FormattedString] =
    val individualFields = xs
      .map(_ match
        case x: Option[String] =>
          if x.isDefined then Some(List(x.get <# base)) else None
        case (Some(s: String), f: RichStringFormatting) => Some(List(s <# f))
        case (None, _)                                  => None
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

  def putList = fieldsToFormattedStrings
  def put(s: String) = fieldsToFormattedStrings(List(Some(s)))
  def putOpt(s: Option[String]) = fieldsToFormattedStrings(List(s))

  def monthYear(month: Option[String], year: Option[Int]): Option[String] =
    if year.isDefined then
      Some(
        (if month.isDefined then s"${month.get} " else "") + s"${year.get}"
      )
    else None

  cite match
    case a: Article =>
      val volNumPages =
        if !a.volume.isDefined then None
        else
          Some(
            a.volume.get + (if a.number.isDefined then s"(${a.number.get})"
                            else "") + (if a.pages.isDefined then
                                          s":${a.pages.get}"
                                        else "")
          )
      List(
        put(a.author),
        put(a.title),
        putList(
          List(
            (Some(a.journal), base -> (_ printed FontWeightCommands.Italic)),
            volNumPages,
            monthYear(a.month, Some(a.year))
          )
        ),
        putOpt(a.note)
      ).flatten

    case b: Book =>
      List(
        put(b.author),
        putList(
          List(
            (Some(b.title), base -> (_ printed FontWeightCommands.Italic)),
            volumeOfSeries(b.volume, b.series)
          )
        ),
        putList(
          List(
            Some(b.publisher),
            b.address,
            b.edition,
            monthYear(b.month, Some(b.year))
          )
        ),
        putOpt(b.isbn.map(s => s"ISBN ${s}")),
        putOpt(b.note)
      ).flatten

    case b: Booklet =>
      List(
        putOpt(b.author),
        put(b.title),
        putList(List(b.howPublished, b.address, monthYear(b.month, b.year))),
        putOpt(b.note)
      ).flatten

    case i: InBook =>
      List(
        put(i.author),
        putList(
          List(
            (
              Some(i.bookTitle.getOrElse(i.title)),
              base -> (_ printed FontWeightCommands.Italic)
            ),
            volumeOfSeries(i.volume, i.series),
            i.chapter.map(s => s"chapter ${s}"),
            i.pages.map(s => s"page ${s}")
          )
        ),
        putList(
          List(
            Some(i.publisher),
            i.address,
            i.edition,
            monthYear(i.month, Some(i.year))
          )
        ),
        putOpt(i.note)
      ).flatten

    case i: InCollection =>
      List(
        put(i.author),
        put(i.title),
        List("In " <# base),
        putList(
          List(
            i.editor.map(s => s"${s}, editor"),
            (Some(i.bookTitle), base -> (_ printed FontWeightCommands.Italic)),
            volumeOfSeries(i.volume, i.series),
            i.chapter.map(s => s"chapter ${s}"),
            i.pages.map(s => s"page ${s}")
          )
        ),
        putList(
          List(
            i.publisher,
            i.address,
            i.edition,
            monthYear(i.month, Some(i.year))
          )
        ),
        putOpt(i.note)
      ).flatten

    case i: InProceedings =>
      List(
        put(i.author),
        put(i.title),
        List("In " <# base),
        putList(
          List(
            i.editor.map(s => s"${s}, editor"),
            (Some(i.bookTitle), base -> (_ printed FontWeightCommands.Italic)),
            volumeOfSeries(i.volume, i.series),
            i.pages.map(s => s"page ${s}"),
            i.address,
            monthYear(i.month, Some(i.year))
          )
        ),
        putList(
          List(
            i.organization,
            i.publisher
          )
        ),
        putOpt(i.note)
      ).flatten

    case m: MastersThesis =>
      List(
        fieldsToFormattedStrings(List(Some(m.author))),
        fieldsToFormattedStrings(List(Some(m.title))),
        fieldsToFormattedStrings(
          List(
            Some("Master’s Thesis"),
            Some(m.school),
            m.address,
            monthYear(m.month, Some(m.year))
          )
        ),
        fieldsToFormattedStrings(List(m.note))
      ).flatten

    case m: Manual =>
      List(
        putOpt(m.author),
        putList(
          List((Some(m.title), base -> (_ printed FontWeightCommands.Italic)))
        ),
        putList(
          List(m.organization, m.address, m.edition, monthYear(m.month, m.year))
        ),
        putOpt(m.note)
      ).flatten

    case m: Misc =>
      List(
        putOpt(m.author),
        put(m.title),
        putList(List(m.howPublished, monthYear(m.month, m.year))),
        putOpt(m.note)
      ).flatten

    case p: PhdThesis =>
      List(
        put(p.author),
        putList(
          List((Some(p.title), base -> (_ printed FontWeightCommands.Italic)))
        ),
        putList(
          List(
            Some("PhD Thesis"),
            Some(p.school),
            p.address,
            monthYear(p.month, Some(p.year))
          )
        ),
        putOpt(p.note)
      ).flatten

    case p: Proceedings =>
      List(
        putOpt(p.editor.map(s => s"${s}, editor")),
        putList(
          List(
            (Some(p.title), base -> (_ printed FontWeightCommands.Italic)),
            volumeOfSeries(p.volume, p.series),
            p.address,
            monthYear(p.month, Some(p.year))
          )
        ),
        putList(List(p.organization, p.publisher)),
        putOpt(p.note)
      ).flatten

    case t: TechReport =>
      List(
        put(t.author),
        put(t.title),
        putList(
          List(
            t.number.map(s => s"Technical Report ${s}"),
            Some(t.institution),
            t.address,
            monthYear(t.month, Some(t.year))
          )
        ),
        putOpt(t.note)
      ).flatten

    case u: Unpublished =>
      List(
        put(u.author),
        put(u.title),
        putList(List(u.note, monthYear(u.month, u.year)))
      ).flatten
