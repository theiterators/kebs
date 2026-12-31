package pl.iterators.kebs.core.enums

import scala.annotation.unused

// That a type is a value enum, whatever its values are: an instance that asks for this is no more specific than one for
// enums, as one that names the type of the values would be.
final class IsValueEnum[E] private ()

object IsValueEnum {
  private val instance = new IsValueEnum[Nothing]

  implicit def of[V, E <: ValueEnumLikeEntry[V]](implicit @unused ev: ValueEnumLike[V, E]): IsValueEnum[E] =
    instance.asInstanceOf[IsValueEnum[E]]
}
