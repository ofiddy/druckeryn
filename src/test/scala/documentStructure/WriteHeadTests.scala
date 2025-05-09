package druckeryn.test.documentStructure

import org.scalatest._
import flatspec._
import matchers._
import druckeryn.documentStructure.HoldsOtherElements
import druckeryn.documentStructure.DocumentStructure.ManuscriptContentsWriteHead

class MiscWriteHeadSpec extends AnyFlatSpec with should.Matchers:
  "ManuscriptContentsWriteHead" should "get expanded contents if expandable contents are present" in {
    case class Elem(n: Int)
    case class ContainerElem(ns: List[Elem])
        extends HoldsOtherElements[Combined]:
      def subElems: List[Combined] = ns
    type Combined = Elem | ContainerElem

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
