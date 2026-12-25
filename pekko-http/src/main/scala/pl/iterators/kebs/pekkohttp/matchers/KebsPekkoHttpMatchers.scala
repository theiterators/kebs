package pl.iterators.kebs.pekkohttp.matchers

import org.apache.pekko.http.scaladsl.server.PathMatcher1
import pl.iterators.kebs.core.instances.InstanceConverter
import pl.iterators.kebs.core.macros.ValueClassLike
import pl.iterators.kebs.core.enums._

// not a PathMatchers: its Segment would make the one of Directives ambiguous where both are imported
trait KebsPekkoHttpMatchers {
  implicit class SegmentIsomorphism[U](segment: PathMatcher1[U]) {
    def as[T](implicit rep: ValueClassLike[T, U]): PathMatcher1[T]                                = segment.flatMap(orUnmatched(rep.from))
    def asValueEnum[T <: ValueEnumLikeEntry[U]](implicit e: ValueEnumLike[U, T]): PathMatcher1[T] = segment.flatMap(e.withValueOption)
  }

  implicit class SegmentConversion[Source](segment: PathMatcher1[Source]) {
    def to[Type](implicit ico: InstanceConverter[Type, Source]): PathMatcher1[Type] = segment.flatMap(orUnmatched(ico.decodeEither))
  }

  implicit class SegmentEnumIsomorphism(segment: PathMatcher1[String]) {
    def asEnum[T](implicit e: EnumLike[T], naming: EnumNaming): PathMatcher1[T] = {
      val named = naming.applyTo(e)
      segment.flatMap(naming.lookup(named, _))
    }
  }

  // a hand-written from or decodeEither can throw
  private def orUnmatched[A, B](read: A => Either[String, B]): A => Option[B] =
    ValueClassLike.catching(read)(_).flatten.toOption
}
