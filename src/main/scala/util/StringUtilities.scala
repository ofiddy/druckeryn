package druckeryn

object StringUtilities:
  import druckeryn.IndexedSeqUtilities.getSubSlices
  extension (s: String)
    def getSubStrings(is: List[Int]): List[String] =
      s.toIndexedSeq.getSubSlices(is).map(_.mkString)
