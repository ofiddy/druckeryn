package druckeryn

object StringUtilities:
  extension (s: String)
    def getSubStrings(is: List[Int]): List[String] = is match
      case i1 :: i2 :: Nil => List(s.substring(i1, i2))
      case i1 :: i2 :: is2 => s.substring(i1, i2) :: s.getSubStrings(i2 :: is2)
      case i :: Nil        => List(s.substring(i))
      case Nil             => List(s)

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

// TODO
// object StringUtilities:
//   import IndexedSeqUtilities.getSubSlices
//   extension (s: String)
//     def getSubStrings(is: List[Int]): List[String] =
//       s.toIndexedSeq.getSubSlices(is).map(_.mkString)
