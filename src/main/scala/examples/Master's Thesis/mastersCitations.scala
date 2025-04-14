package druckeryn.examples

import druckeryn.citation.Book
import druckeryn.citation.Misc
import druckeryn.citation.PhdThesis

object mastersCitations:
  given Conversion[String, Option[String]] with
    def apply(s: String) = Some(s)

  val wordBible = Book(
    author = "Bucki, Lisa",
    address = "Indianapolis, Ind",
    edition = "4th ed.",
    isbn = "9781299385207",
    publisher = "John Wiley & Sons, Inc.",
    title = "Microsoft Word 2013 bible [Internet]",
    year = 2013
  )

  val overleafLatexUsers = Misc(
    author = "Lee Shalit and Mary Anne Baynes and John Lees-Miller",
    title = "Starting a New Era with 11 Million Users and 100 Million Projects",
    year = Some(2022),
    howPublished =
      "https://www.overleaf.com/blog/starting-a-new-era-with-11-million-users-and-100-million-projects",
    note = "Online; accessed 4-January-2025"
  )

  val texbook = Book(
    author = "Donald Knuth",
    publisher = "Addison-Wesley Professional",
    title = "The TeXBook",
    year = 1984
  )

  val cssThesis = PhdThesis(
    author = "H. W. Lie",
    title = "Cascading Style Sheets",
    school = "University of Oslo",
    year = 2005
  )
