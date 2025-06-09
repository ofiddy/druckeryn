package druckeryn.examples

import druckeryn.citation.Book
import druckeryn.citation.Misc
import druckeryn.citation.PhdThesis
import druckeryn.citation.InProceedings
import druckeryn.citation.TechReport
import druckeryn.citation.Manual
import druckeryn.citation.Article
import druckeryn.util.NonLatinSymbols.nu
import druckeryn.citation.MastersThesis
import druckeryn.citation.InBook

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

  val writerImmortality = Misc(
    author = "University College London",
    title = "The immortality of the writer",
    year = 2003,
    howPublished =
      "https://www.ucl.ac.uk/museums-static/digitalegypt/literature/authorspchb.html",
    note = "Online; accessed 4-January-2025"
  )

  val reaperMan = Book(
    author = "Terry Pratchett",
    publisher = "Victor Gollancz",
    title = "Reaper Man",
    year = 1991
  )

  val isoPdf = TechReport(
    repType = "Standard",
    month = "mar",
    year = 2020,
    title = "Document management — Portable document format",
    number = "2020",
    address = "Geneva, CH",
    institution = "International Organization for Standardization",
    author = "International Organization for Standardization"
  )

  val sileManual = Manual(
    title = "The SILE Book",
    author = "Simon Clozen and Caleb Maclennan et al.",
    note = "Online; accessed 4-January-2025"
  )

  val historyOfDocumentPreparation = Article(
    title =
      "Important papers in the history of document preparation systems: basic sources",
    year = 1992,
    volume = "5",
    number = "1",
    journal = "Electron. Publ. Origin. Dissem. Des.",
    month = "March",
    pages = "19–44",
    author = "Furuta, Richard"
  )

  val linuxCommandLine = Book(
    author = "William Shotts",
    publisher = "William Pollock",
    title = "The Linux Command Line, 2nd Edition: A Complete Introduction",
    year = 2019
  )

  val liangHyphenation = PhdThesis(
    author = "Franklin Mark Liang",
    title = "Word Hy-phen-a-tion by Com-put-er",
    school = "Stanford University",
    year = 1983
  )

  val breakingParagraphs = Article(
    author = "Donald Knuth and Michael Plass",
    title = "Breaking paragraphs into lines",
    year = 1981,
    journal = "Software: Practice and Experience",
    volume = "11",
    pages = "1119–1184"
  )

  val latexLegacy = TechReport(
    author = "Chris Rowley",
    title = "The LaTeX Legacy",
    year = 2001,
    institution = "Open University, UK"
  )

  val pdfTex = PhdThesis(
    title = "Micro-typographic extensions to the TEX typesetting system",
    school = "Masaryk University Brno",
    year = 2000,
    author = "Hàn Thế Thàn"
  )

  val latexGuide = Book(
    author = "Leslie Lamport",
    publisher = "Addision-Wesley",
    title = "LaTeX, A Document Preperation System",
    edition = "2",
    year = 1994
  )

  val memoirLatex = Article(
    title = "The memoir class",
    author = "Peter Wilson",
    journal = "The PracTeX Journal",
    year = 2006,
    volume = "3"
  )

  val typesettingMathematics = Article(
    title = "A System for Typesetting Mathematics",
    author = "Brian W. Kernighan and Lorina L. Cherry",
    year = 1975,
    journal = "Communications of the ACM",
    volume = "18",
    pages = "151–157"
  )

  val sileSnakes = Misc(
    title = "Snake Justification",
    howPublished = "https://sile-typesetter.org/examples/snakes.sil",
    note = "Online; accessed 6-January-2025"
  )

  val texLookingBack = Article(
    title = "25 Years of TeX and METAFONT: Looking Back and Looking Forward",
    author = "Nelson H. F. Beebe",
    year = 2003,
    journal = "TUGBoat",
    volume = "25",
    number = "1",
    pages = "7–30"
  )

  val htmlOriginal = Misc(
    title = "HyperText Mark-up Language",
    year = 1992,
    howPublished =
      "https://www.w3.org/History/19921103-hypertext/hypertext/WWW/MarkUp/MarkUp.html",
    note = "Online; accessed 9-January-2025"
  )

  val sgml = TechReport(
    title =
      "Information processing — Text and office systems — Standard Generalized Markup Language (SGML)",
    address = "Geneva, CH",
    institution = "International Organization for Standardization",
    author = "International Organization for Standardization",
    year = 1986,
    repType = "Standard"
  )

  val htmlStandard = Misc(
    title = "HTML Standard",
    year = 2025,
    howPublished = "https://html.spec.whatwg.org/multipage/sections.html",
    note = "Online; accessed 9-January-2025"
  )

  val typstThesis = MastersThesis(
    title = "Typst: A Programmable Markup Language for Typesetting",
    year = 2022,
    month = "September",
    author = "Laurenz Mädge",
    school = "Technical University of Berlin"
  )

  val multipurposeWebPublishing = Article(
    title = "Multipurpose Web publishing using HTML, XML, and CSS",
    year = 1999,
    volume = "42",
    number = "10",
    journal = "Commun. ACM",
    month = "oct",
    pages = "105–101",
    author = "Lie, Håkon Wium and Saarela, Janne",
    note = "DOI 10.1145/317665.317681"
  )

  val typstGithub = Misc(
    author = "Typst",
    title = "Typst",
    howPublished = "https://github.com/typst/typst",
    note = "Online; accessed 6-January-2025"
  )

  val typstLatex = Misc(
    author = "Typst",
    title = "Guide for LaTeX Users",
    howPublished = "https://typst.app/docs/guides/guide-for-latex-users/",
    note = "Online; accessed 6-January-2025"
  )

  val typstCodeMode = Misc(
    author = "Justin Pombrio",
    title = "Typst as a Language",
    howPublished = "https://justinpombrio.net/2024/11/30/typst.html",
    note = "Online; accessed 6-January-2025"
  )

  val oxfordDictionaryofInternet = Book(
    title = "A Dictionary of the Internet",
    year = 2019,
    author = "Darrel Ince",
    edition = "4",
    isbn = "0191884278",
    publisher = "Oxford University Press"
  )

  val pathfinderplayercore = Book(
    title = "Pathfinder: Player Core",
    year = 2023,
    publisher = "Paizo Inc.",
    author =
      "Logan Bonner and Jason Bulmahn and Stephen Radney-MacFarland and Mark Seifter et al."
  )

  val northernCaves = Book(
    author = "nostalgebraist",
    title = "The Northern Caves",
    year = 2015,
    publisher = "(n.p.)",
    note =
      "https://archiveofourown.org/works/3659997/chapters/8088522, Online; accessed 7-January-2025"
  )

  val gameprogrammingpatternsbook = Book(
    author = "Robert Nystrom",
    title = "Game Programming Patterns",
    year = 2014,
    publisher = "Self-published",
    note = "Online ver. at http://gameprogrammingpatterns.com/"
  )

  val playersHandbookDnd = Book(
    title = "Dungeons & Dragons: Player’s Handbook: 5th Edition",
    year = 2014,
    publisher = "Wizards of the Coast",
    author = "James Wyatt and Robert J. Schwalb and Bruce R. Cordell"
  )

  val dndBeyond = Misc(
    author = "Wizards of the Coast",
    title = "D&D Beyond",
    year = 2014,
    howPublished = "https://www.dndbeyond.com/",
    note = "Online; accessed 7-January-2025"
  )

  val cardelliTypeSystems = InBook(
    title = "Type Systems",
    bookTitle = "CRC Handbook of Computer Science and Engineering",
    year = 2004,
    publisher = "CRC Press",
    chapter = "97",
    author = "Luca Cardelli"
  )

  val logFire = Misc(
    title = "LogFire",
    author = "Klaus Havelund",
    year = 2021,
    howPublished = "https://github.com/havelund/logfire",
    note = "Online; accessed 7-January-2025"
  )

  val openPdf = Misc(
    title = "OpenPDF version 2.0.3",
    year = 2024,
    howPublished = "https://github.com/LibrePDF/OpenPDF",
    note = "Online; accessed 9-January-2025"
  )

  val wincompose = Misc(
    title = "WinCompose",
    year = 2025,
    author = "Simon Hocevar",
    howPublished = "https://github.com/samhocevar/wincompose",
    note = "Online; accessed 31-May-2025"
  )

  val googleFonts = Misc(
    title = "Google Fonts",
    year = 2025,
    author = "Google",
    howPublished = "https://fonts.google.com/",
    note = "Online; accessed 31-May-2025"
  )

  val harfBuzz = Misc(
    title = "HarfBuzz",
    year = 2025,
    author = "Behdad Esfahbod",
    howPublished = "https://github.com/harfbuzz/harfbuzz",
    note = "Online; accessed 31-May-2025"
  )

  val scalaTestCitation = Misc(
    title = "ScalaTest",
    year = 2025,
    howPublished = "https://www.scalatest.org/",
    note = "Online; accessed 31-May-2025"
  )

  val scalaTagsCitation = Misc(
    title = "ScalaTags",
    year = 2025,
    howPublished = "https://github.com/com-lihaoyi/scalatags",
    author = "Li Haoyi",
    note = "Online; accessed 31-May-2025"
  )

  val keentypeCitation = Misc(
    title = "KeenType",
    year = 2025,
    howPublished = "https://gitlab.com/DaveJarvis/KeenType",
    author = "Dave Jarvis",
    note = "Online; accessed 31-May-2025"
  )

  val bjornRegnellExpressionProblem = Misc(
    title = "Scala 3 and the Expression Problem",
    year = 2022,
    author = "Björn Regnell",
    howPublished =
      "https://gist.github.com/bjornregnell/223b6fa06450beab9e383b1adda21d11",
    note = "Online; accessed 31-May-2025"
  )

  val gangOfFour = Book(
    title = "Design patterns: elements of reusable object-oriented software",
    author = "Erich Gamma et al",
    edition = "37th Printing",
    isbn = "9786612433290",
    publisher = "Addison-Wesley",
    year = 1995,
    address = "Reading, MA"
  )

  val latexMinted = Misc(
    title = "minted - Highlighted source code for LaTeX",
    author = "Geoffrey Poore and Konrad Rudpolph",
    howPublished = "https://ctan.org/pkg/minted",
    note = "Online; accessed 9-June-2025",
    year = 2025
  )

  val jsonProceedings = InProceedings(
    title = "Foundations of JSON schema",
    author =
      "Felipe Pezoa and Juan L Rutter and Fernando Suarez and Martín Ugarte and Domagoj Vrgoč",
    year = 2016,
    pages = "263–273",
    bookTitle =
      "Proceedings of the 25th International Conference on World Wide Web",
    organization = "International World Wide Web Conferences Steering Committee"
  )

  val parselyCite = Misc(
    title = "Parsley",
    author = "Jamie Willis",
    howPublished = "https://github.com/j-mie6/Parsley",
    note = "Online; accessed 9-June-2025",
    year = 2025
  )

  val openDyslexic = Misc(
    title = "OpenDyslexic",
    author = "Abbie Gonzalez",
    howPublished = "https://github.com/antijingoist/opendyslexic",
    note = "Online; accessed 9-June-2025"
  )

  val seeItRight = Book(
    title =
      "See it Right: Making Information Accessible for People with Sight Problems",
    author = "Royal National Institute for the Blind",
    publisher = "RNIB",
    year = 2005,
    edition = "2, illustrated",
    isbn = "1858787041"
  )
