package druckeryn

object StringUtilities:
  extension (s: String)
    def getSubStrings(is: List[Int]): List[String] = is match
      case i1 :: i2 :: Nil => List(s.substring(i1, i2))
      case i1 :: i2 :: is2 => s.substring(i1, i2) :: s.getSubStrings(i2 :: is2)
      case i :: Nil        => List(s.substring(i))
      case Nil             => List(s)
