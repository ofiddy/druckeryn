package druckeryn.examples

import druckeryn.citation.Book
import druckeryn.citation.Misc
import druckeryn.citation.PhdThesis
import druckeryn.citation.InProceedings

object mastersCitations:
  given Conversion[String, Option[String]] with
    def apply(s: String) = Some(s)
  given Conversion[Int, Option[Int]] with
    def apply(i: Int) = Some(i)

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

  val craftingInterpreters = Misc(
    author = "Robert Nystrom",
    year = 2021,
    title = "640 Pages in 15 Months",
    howPublished =
      "https://journal.stuffwithstuff.com/2021/07/29/640-pages-in-15-months/",
    note = "Online; accessed 6-January-2025"
  )

  val domainSpecificLanguages = Book(
    author = "Martin Fowler and Rebecca Parsons",
    publisher = "Addision–Wesley Professional",
    title = "Domain Specific Languages [Internet]",
    year = 2010
  )

  val dslsWithScala = InProceedings(
    title = "Domain-Specific Languages with Scala",
    author =
      "Cyrille Artho and Klaus Havelund and Rahul Kumar and Yoriyuki Yamagata",
    year = 2015,
    bookTitle = "IEEE International Conference on Formal Engineering Methods"
  )

  val oxfordDictionaryOfPublishing = Book(
    author = "Adrian Bullock and Chris Jennings and and Nicola Timbrell",
    publisher = "Oxford University Press",
    title = "Oxford Dictionary of Publishing",
    year = 2019
  )

  val bringhurst = Book(
    author = "Robert Bringhurst",
    publisher = "Hartley & Marks Publishers",
    title = "The Elements of Typographic Style",
    year = 2004
  )

  val practicalTypography = Misc(
    author = "Matthew Butterick",
    title = "Practical Typography",
    year = 2013,
    howPublished = "https://practicaltypography.com/",
    note = "Online; accessed 4-January-2025"
  )
