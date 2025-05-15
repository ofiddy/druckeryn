package druckeryn.util
import scala.reflect.Typeable

object TypeTestHelpers:
  class UnionTypeable[A: Typeable, B: Typeable] extends Typeable[A | B]:
    def unapply(x: Any): Option[x.type & (A | B)] = x match
      case a: A => summon[Typeable[A]].unapply(x)
      case b: B => summon[Typeable[B]].unapply(x)
      case _    => None

  given [A: Typeable]: UnionTypeable[A, Nothing] with
    override def unapply(x: Any): Option[x.type & (A | Nothing)] = x match
      case a: A => summon[Typeable[A]].unapply(x)
      case _    => None

  given Typeable[Nothing] with
    def unapply(x: Any) = None

  given [A: Typeable, B: Typeable]: Typeable[A | B] with
    def unapply(x: Any): Option[x.type & (A | B)] = x match
      case a: A => summon[Typeable[A]].unapply(x)
      case b: B => summon[Typeable[B]].unapply(x)
      case _    => None

  class IterableTypeable[A: Typeable, B <: Iterable[A]] extends Typeable[B]:
    def unapply(x: Any): Option[x.type & B] =
      x match
        case a: Iterable[?] =>
          if a.isEmpty then Some(x.asInstanceOf[x.type & B])
          else
            a.head match
              case b: A => Some(x.asInstanceOf[x.type & B])
              case _    => None
        case _ => None

  class IntersectTypeable[A: Typeable, B: Typeable] extends Typeable[A & B]:
    def unapply(x: Any): Option[x.type & (A & B)] = x match
      case a: A =>
        a match
          case b: B =>
            summon[Typeable[B]]
              .unapply(x)
              .asInstanceOf[Option[x.type & (A & B)]]
          case _ => None
      case _ => None
