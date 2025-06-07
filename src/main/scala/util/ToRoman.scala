package druckeryn.util

import scala.collection.immutable.TreeMap

// Credit to Ben-Hur Langoni Junior
// https://stackoverflow.com/questions/12967896/converting-integers-to-roman-numerals-java
object ToRoman:
  private val romanMap = TreeMap(
    (1000, "M"),
    (900, "CM"),
    (500, "D"),
    (400, "CD"),
    (100, "C"),
    (90, "XC"),
    (50, "L"),
    (40, "XL"),
    (10, "X"),
    (9, "IX"),
    (5, "V"),
    (4, "IV"),
    (1, "I")
  )

  def toRoman(i: Int): String =
    val l = romanMap.to(i).lastKey
    if i == l then romanMap(i) else romanMap(l) + toRoman(i - l)
