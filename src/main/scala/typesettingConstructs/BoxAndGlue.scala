package druckeryn

import java.awt.font.GlyphVector

object BoxAndGlue:
  // Stores all elements within it as a list of boxes, glue, or penalties
  // Implements the Knuth-Liang-Plass algorithms
  trait HBoxElem[A]
  trait HBox[A] extends HBoxElem[A]:
    def height: Float
    def width: Float
    def depth: Float
  case class PrimitiveHBox[A](
      height: Float,
      width: Float,
      depth: Float,
      contents: A
  ) extends HBox[A]
      with VBoxElem[A]:
    override def toString(): String = contents.toString()
  case class Glue[A](ideal: Float, shrink: Float, stretch: Float)
      extends HBoxElem[A]
      with VBoxElem[A]:
    override def toString(): String = " "
  case class Penalty[A](value: Float, consequentTag: Boolean)
      extends HBoxElem[A]:
    override def toString(): String = "-"

  case class ContainerHBox[A](contents: List[HBoxElem[A]])
      extends HBox[A]
      with VBoxElem[A]:
    override def height: Float =
      contents
        .collect {
          case p: PrimitiveHBox[_] => p.height
          case c: ContainerHBox[_] => c.height
        }
        .max()

    override def width: Float = contents
      .collect {
        case p: PrimitiveHBox[_] => p.width
        case c: ContainerHBox[_] => c.width
        case g: Glue[_]          => g.ideal
      }
      .sum()

    override def depth: Float = contents
      .collect {
        case p: PrimitiveHBox[_] => p.depth
        case c: ContainerHBox[_] => c.depth
      }
      .max()
    override def toString(): String =
      contents.flatMap(c => c.toString()).mkString

  trait VBoxElem[A]

  case class ContainerVBox[A](contents: List[VBoxElem[A]])

  def finishingGlue[A]: Glue[A] = Glue(0, 0, 100000)

  def finishingPenalty[A]: Penalty[A] = Penalty(Integer.MIN_VALUE, false)

  def interwordGlue[A]: Glue[A] = Glue(4, 2, 1.5)

  def totalWidth(bs: List[HBoxElem[?]]): Float = bs
    .map(b =>
      b match
        case Glue(ideal, _, _) => ideal
        case p: Penalty[?]     => 0
        case h: HBox[?]        => h.width
    )
    .sum()

  def totalShrink(bs: List[HBoxElem[?]]): Float = bs
    .map(b =>
      b match
        case ContainerHBox(contents) => totalShrink(contents)
        case Glue(_, shrink, _)      => shrink
        case _                       => 0
    )
    .sum()

  def totalStretch(bs: List[HBoxElem[?]]): Float = bs
    .map(b =>
      b match
        case ContainerHBox(contents) => totalStretch(contents)
        case Glue(_, _, stretch)     => stretch
        case _                       => 0
    )
    .sum()
