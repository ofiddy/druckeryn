package druckeryn.util
import scala.reflect.Typeable

object TypeTestHelpers:
  given Typeable[Nothing] with
    def unapply(x: Any) = None

  given [A: Typeable, B: Typeable]: Typeable[A | B] with
    def unapply(x: Any): Option[x.type & (A | B)] = x match
      case a: A => summon[Typeable[A]].unapply(x)
      case b: B => summon[Typeable[B]].unapply(x)
      case _    => None
