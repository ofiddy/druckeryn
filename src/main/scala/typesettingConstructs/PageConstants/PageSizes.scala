package druckeryn.typesettingConstructs.pageConstants

object PageSizes:
  type Points = Float
  type PageSize = (Points, Points)

  def swap[A](x: (A, A)) = (x._2, x._1)

  val A4Portrait: PageSize = (595, 842)
  val A4Landscape: PageSize = swap(A4Portrait)
  val A5Portrait: PageSize = (420, 595)
  val A5Landscape: PageSize = swap(A5Portrait)

  val letterPortrait: PageSize = (612, 792)
  val letterLandscape: PageSize = swap(letterPortrait)
  val legalPortrait: PageSize = (612, 1008)
  val legalLandscape: PageSize = swap(legalPortrait)

  val royalOctavoPortrait: PageSize = (366, 561)
  val royalOctavoLandscape: PageSize = swap(royalOctavoPortrait)
  val crownQuartoPortrait: PageSize = (536, 697)
  val crownQuartoLandscape: PageSize = swap(crownQuartoPortrait)
