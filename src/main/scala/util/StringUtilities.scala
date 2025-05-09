package druckeryn.util

object StringUtilities:
  import druckeryn.util.IndexedSeqUtilities.getSubSlices
  extension (s: String)
    def getSubStrings(is: List[Int]): List[String] =
      s.toIndexedSeq.getSubSlices(is).map(_.mkString)
