package druckeryn.examples

import druckeryn.citation.Book
import druckeryn.documentStructure.BookManuscript.BookConcrete
import druckeryn.citation.Citation
import druckeryn.citation.unsrtnat_citationToFormattedStrings
import druckeryn.typesettingConstructs.Codex.CodexStyle
import druckeryn.documentStructure.BookManuscript.CombinedElements
import druckeryn.typesettingConstructs.Codex.defaultCodexStyle
import druckeryn.mediumCompilers.PdfCompiler.paginatedToPdf
import druckeryn.citation.Article
import druckeryn.citation.Booklet
import druckeryn.citation.InBook
import druckeryn.citation.InCollection
import druckeryn.citation.InProceedings
import druckeryn.citation.MastersThesis
import druckeryn.citation.Manual
import druckeryn.citation.Misc
import druckeryn.citation.PhdThesis
import druckeryn.citation.Proceedings
import druckeryn.citation.TechReport
import druckeryn.citation.Unpublished
import druckeryn.documentStructure.RichText.RichStringFormatting
import druckeryn.typesettingConstructs.pageConstants.ProvidedPageTemplates.A4SingleColumnPageWithNumbers
import druckeryn.documentStructure.BookManuscript.BasicBook
import druckeryn.documentStructure.UnextendedBookToCodex

object CitationsExample:
  val exampleBook = Book(
    title = "Classical mechanics: the theoretical minimum",
    author = "Leonard Susskind and George Hrabovsky",
    publisher = "Penguin Random House",
    year = 2014,
    address = Some("New York, NY")
  )

  val exampleArticle = Article(
    author = "P. J. Cohen",
    title = "The independence of the continuum hypothesis",
    journal = "Proceedings of the National Academy of Sciences",
    year = 1963,
    volume = Some("50"),
    number = Some("6"),
    pages = Some("1143–1148")
  )

  val exampleBooklet = Booklet(
    author = Some("Maria Swetla"),
    title = "Canoe tours in Sweden",
    howPublished = Some("Distributed at the Stockholm Tourist Office"),
    month = Some("July"),
    year = Some(2015)
  )

  val exampleInBook = InBook(
    title = "Photosynthesis",
    author =
      "Lisa A. Urry, Michael L. Cain, Steven A. Wasserman, Peter V. Minorsky, and Jane B. Reece",
    year = 2016,
    publisher = "Pearson",
    pages = Some("187–221"),
    address = Some("New York, NY"),
    bookTitle = Some("Photosynthesis")
  )

  val exampleInCollection = InCollection(
    title = "Flow cytometry: The glass is half full",
    author = "Howard M. Shapiro",
    bookTitle = "Flow Cytometry Protocols",
    year = 2018,
    editor = Some("Teresa S. Hawley and Robert G. Hawley"),
    pages = Some("1–10"),
    publisher = Some("Springer"),
    address = Some("New York, NY")
  )

  val exampleInProceedings = InProceedings(
    title = "Studying mobile context-aware social services in the wild",
    author = "Paul Holleis, Matthias Wagner, and Johan Koolwaaij",
    bookTitle = "Proc. of the 6th Nordic Conf. on Human-Computer Interaction",
    pages = Some("207–216"),
    address = Some("New York, NY, USA"),
    year = 2010,
    note = Some("ACM"),
    volume = Some("NordiChi’10")
  )

  val exampleMasters = MastersThesis(
    title = "Spin structure of the nucleon in the asymptotic limit",
    author = "Jian Tang",
    school = "Massachusetts Institute of Technology",
    address = Some("Cambridge, MA"),
    month = Some("September"),
    year = 1996
  )

  val exampleManual = Manual(
    author = Some("R Core Team"),
    title = "R: A Language and Environment for Statistical Computing",
    organization = Some("R Foundation for Statistical Computing"),
    address = Some("Vienna, Austria"),
    year = Some(2018)
  )

  val exampleMisc = Misc(
    title = "The ‘other’ red planet",
    author = Some("NASA"),
    howPublished = Some("https://www.nasa.gov/nh/pluto-the-other-red-planet"),
    year = Some(2015),
    note = Some("Accessed: 2018-12-06")
  )

  val examplePhd = PhdThesis(
    title = "Relaxtion Effects for Coupled Nuclear Spin",
    author = "Robert Charles Rempel",
    school = "Stanford University",
    address = Some("Stanford, CA"),
    month = Some("June"),
    year = 1956
  )

  val exampleProceedings = Proceedings(
    title =
      "Proceedings of the 17th International Conference on Computation and Natural Computation, Fontainebleau, France",
    editor = Some("Susan Stepney and Sergey Verlan"),
    volume = Some("10867"),
    series = Some("Lecture Notes in Computer Science"),
    year = 2018,
    address = Some("Cham, Switzerland"),
    publisher = Some("Springer")
  )

  val exampleTechreport = TechReport(
    title = "Wasatch Solar Project final report",
    author = "Vicki Bennett, Kate Bowman, and Sarah Wright",
    number = Some("DOE-SLC-6903-1"),
    institution = "Salt Lake City Corporation",
    address = Some("Salt Lake City, UT"),
    month = Some("September"),
    year = 2018
  )

  val exampleUnpublished = Unpublished(
    title = "Evolution: a revised theory",
    year = Some(2006),
    author = "Mohinder Suresh"
  )

  def genBook(path: String) =
    val manuscript = new BasicBook
    import manuscript.unary_-
    type Macro = manuscript.Macro
    def > : manuscript.MacroFactory = manuscript.>
    import manuscript._

    def FullCite(citation: Citation): Macro = > {
      P {
        unsrtnat_citationToFormattedStrings(
          citation,
          RichStringFormatting()
        ).foreach(-_)
      }
    }

    val text = manuscript write {
      NoIndent
      FullCite(exampleArticle)
      FullCite(exampleBook)
      FullCite(exampleBooklet)
      FullCite(exampleInBook)
      FullCite(exampleInCollection)
      FullCite(exampleInProceedings)
      FullCite(exampleMasters)
      FullCite(exampleManual)
      FullCite(exampleMisc)
      FullCite(examplePhd)
      FullCite(exampleProceedings)
      FullCite(exampleTechreport)
      FullCite(exampleUnpublished)
    }

    val codexStyle: CodexStyle[CombinedElements] =
      CodexStyle().copy(pageTemplate = A4SingleColumnPageWithNumbers)
    val codex = UnextendedBookToCodex().toCodex(text, codexStyle)
    paginatedToPdf(codex, path)
