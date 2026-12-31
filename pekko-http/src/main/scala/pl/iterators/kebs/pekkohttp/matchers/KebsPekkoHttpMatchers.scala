package pl.iterators.kebs.pekkohttp.matchers

import org.apache.pekko.http.scaladsl.server.PathMatcher1
import pl.iterators.kebs.core.instances.InstanceConverter
import pl.iterators.kebs.core.valueclasses.ValueClassLike
import pl.iterators.kebs.core.enums._

// not a PathMatchers: its Segment would make the one of Directives ambiguous where both are imported
trait KebsPekkoHttpMatchers extends _root_.pl.iterators.kebs.core.enums.KebsPathEnumNaming {
  implicit class SegmentIsomorphism[U](segment: PathMatcher1[U]) {
    def as[T](implicit rep: ValueClassLike[T, U]): PathMatcher1[T]                                = segment.flatMap(rep.from(_).toOption)
    def asValueEnum[T <: ValueEnumLikeEntry[U]](implicit e: ValueEnumLike[U, T]): PathMatcher1[T] = segment.flatMap(e.withValueOption)
  }

  implicit class SegmentConversion[Source](segment: PathMatcher1[Source]) {
    def to[Type](implicit ico: InstanceConverter[Type, Source]): PathMatcher1[Type] =
      segment.flatMap(InstanceConverter.reading(ico)(_).toOption)
  }

  implicit class SegmentEnumIsomorphism(segment: PathMatcher1[String]) {
    def asEnum[T](implicit e: EnumLike[T]): PathMatcher1[T] = asNamedEnum[T](kebsPathEnumNaming)

    def asNamedEnum[T](naming: EnumNaming)(implicit e: EnumLike[T]): PathMatcher1[T] = {
      val named = naming.applyTo(e)
      segment.flatMap(naming.lookup(named, _))
    }
  }
}
