package druckeryn

object IndexedSeqUtilities:
  extension [A](i: IndexedSeq[A])
    def getSubSlices(
        is: List[Int],
        excludeSliced: Boolean = false
    ): List[List[A]] =
      is match
        case i1 :: i2 :: Nil =>
          List(i.slice(i1, if excludeSliced then i2 - 1 else i2).toList)
        case i1 :: i2 :: is2 =>
          i.slice(i1, if excludeSliced then i2 - 1 else i2).toList :: i
            .getSubSlices(
              i2 :: is2,
              excludeSliced
            )
        case i1 :: Nil =>
          List(i.slice(i1, if excludeSliced then i.size - 1 else i.size).toList)
        case Nil => List(i.toList)

object StringUtilities:
  import IndexedSeqUtilities.getSubSlices
  extension (s: String)
    def getSubStrings(is: List[Int]): List[String] =
      s.toIndexedSeq.getSubSlices(is).map(_.mkString)
