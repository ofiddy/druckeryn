package druckeryn.util

final case class SettableOnce[A](private var value: Option[A] = None):
  def get = value
  def getOrElse = value.getOrElse
  def set(a: A) = if value.isEmpty then value = Some(a)
