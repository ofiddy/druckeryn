package druckeryn.test.documentStructure

import org.scalatest._
import flatspec._
import matchers._
import druckeryn.documentStructure.HoldsOtherElements
import druckeryn.documentStructure.DocumentStructure.ManuscriptContentsWriteHead
import druckeryn.util.TypeTestHelpers.UnionTypeable
import scala.reflect.Typeable

class MiscWriteHeadSpec extends AnyFlatSpec with should.Matchers:
  case class Elem(n: Int)
  case class ContainerElem(ns: List[Elem]) extends HoldsOtherElements[Combined]:
    def subElems: List[Combined] = ns
  type Combined = Elem | ContainerElem
  given Typeable[Combined] = UnionTypeable[Elem, ContainerElem]

  "ManuscriptContentsWriteHead" should "get expanded contents if expandable contents are present" in {
    class ElemWriteHead extends ManuscriptContentsWriteHead[Combined]:
      override def getManuscriptContents: List[Combined] = List(
        Elem(1),
        ContainerElem(List(Elem(2), Elem(3))),
        Elem(4),
        Elem(5),
        ContainerElem(List(Elem(6), Elem(7))),
        ContainerElem(List(Elem(8)))
      )

    ElemWriteHead().getExpandedContents shouldBe List(
      Elem(1),
      ContainerElem(List(Elem(2), Elem(3))),
      Elem(2),
      Elem(3),
      Elem(4),
      Elem(5),
      ContainerElem(List(Elem(6), Elem(7))),
      Elem(6),
      Elem(7),
      ContainerElem(List(Elem(8))),
      Elem(8)
    )

  }
