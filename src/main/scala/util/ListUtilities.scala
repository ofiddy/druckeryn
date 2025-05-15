package druckeryn.util

import scala.annotation.tailrec
import scala.reflect.Typeable
import druckeryn.documentStructure.DocumentStructure.BreakElement
import druckeryn.util.TypeTestHelpers.IterableTypeable

object ListUtilities:
  @tailrec
  def splitByDelimiter[A](
      list: List[A],
      acc: List[List[A]],
      delimeterPredicate: A => Boolean
  ): List[List[A]] =
    list match
      case Nil => acc.reverse
      case x :: Nil if delimeterPredicate(x) =>
        acc.reverse
      case x :: xs if delimeterPredicate(x) =>
        val (pref, suff) = xs.span(!delimeterPredicate(_))
        splitByDelimiter(suff, (x :: pref) :: acc, delimeterPredicate)
      case _ :: xs =>
        val (pref, suff) = list.span(!delimeterPredicate(_))
        splitByDelimiter(suff, pref :: acc, delimeterPredicate)

  def insertBetweenElements[A](l: List[A], a: A): List[A] =
    l.flatMap(e => List(e, a)).dropRight(1)

  def mixFlatten[A: Typeable](xs: Seq[A | List[A]]): Seq[A] =
    val tt = IterableTypeable[A, List[A]]
    xs.flatMap(_ match
      case tt(x: List[A]) => x
      case x: A           => List(x)
      case _              => Nil
    // Unreachable with a correct tt
    )
