package pl.iterators.kebs.pekkohttp.enums

import org.apache.pekko.http.scaladsl.unmarshalling.{FromStringUnmarshaller, Unmarshaller}
import org.apache.pekko.http.scaladsl.unmarshalling.PredefinedFromStringUnmarshallers._
import org.apache.pekko.http.scaladsl.util.FastFuture
import pl.iterators.kebs.core.enums.{EnumLike, EnumNaming, ValueEnumLike, ValueEnumLikeEntry}
import pl.iterators.kebs.pekkohttp.unmarshallers.KebsPekkoHttpEnumsRequired

trait KebsPekkoHttpEnums extends _root_.pl.iterators.kebs.core.enums.KebsQueryEnumNaming with KebsPekkoHttpEnumsRequired {
  final def enumUnmarshaller[E](`enum`: EnumLike[E]): FromStringUnmarshaller[E] = namedEnumUnmarshaller(EnumNaming.default)(`enum`)

  final def namedEnumUnmarshaller[E](naming: EnumNaming)(implicit `enum`: EnumLike[E]): FromStringUnmarshaller[E] = {
    val named = naming.applyTo(`enum`)
    Unmarshaller { _ => name =>
      naming.lookup(named, name) match {
        case Some(enumEntry) => FastFuture.successful(enumEntry)
        case None            => FastFuture.failed(new IllegalArgumentException(named.unknownNameMessage(name)))
      }
    }
  }

  implicit def kebsEnumUnmarshaller[E](implicit ev: EnumLike[E]): FromStringUnmarshaller[E] =
    namedEnumUnmarshaller[E](kebsQueryEnumNaming)
}

private[pekkohttp] trait LowerPriorityKebsPekkoHttpValueEnums extends KebsPekkoHttpEnumsRequired {
  final def valueEnumUnmarshaller[V, E <: ValueEnumLikeEntry[V]](`enum`: ValueEnumLike[V, E]): Unmarshaller[V, E] = Unmarshaller {
    _ => v =>
      `enum`.values.find(e => e.value == v) match {
        case Some(enumEntry) => FastFuture.successful(enumEntry)
        case None            => FastFuture.failed(new IllegalArgumentException(`enum`.unknownValueMessage(v)))
      }
  }

  implicit def kebsValueEnumUnmarshaller[V, E <: ValueEnumLikeEntry[V]](implicit ev: ValueEnumLike[V, E]): Unmarshaller[V, E] =
    valueEnumUnmarshaller(ev)
}

// those from a String come first: they are more specific than the unmarshaller of an enum by name,
// so an entry with a name and a value is read by its value
trait KebsPekkoHttpValueEnums extends LowerPriorityKebsPekkoHttpValueEnums {
  implicit def kebsValueEnumFromStringUnmarshaller[E <: ValueEnumLikeEntry[String]](implicit
      ev: ValueEnumLike[String, E]
  ): FromStringUnmarshaller[E] = valueEnumUnmarshaller(ev)

  implicit def kebsIntValueEnumFromStringUnmarshaller[E <: ValueEnumLikeEntry[Int]](implicit
      ev: ValueEnumLike[Int, E]
  ): FromStringUnmarshaller[E] =
    intFromStringUnmarshaller andThen valueEnumUnmarshaller(ev)
  implicit def kebsLongValueEnumFromStringUnmarshaller[E <: ValueEnumLikeEntry[Long]](implicit
      ev: ValueEnumLike[Long, E]
  ): FromStringUnmarshaller[E] =
    longFromStringUnmarshaller andThen valueEnumUnmarshaller(ev)
  implicit def kebsShortValueEnumFromStringUnmarshaller[E <: ValueEnumLikeEntry[Short]](implicit
      ev: ValueEnumLike[Short, E]
  ): FromStringUnmarshaller[E] =
    shortFromStringUnmarshaller andThen valueEnumUnmarshaller(ev)
  implicit def kebsByteValueEnumFromStringUnmarshaller[E <: ValueEnumLikeEntry[Byte]](implicit
      ev: ValueEnumLike[Byte, E]
  ): FromStringUnmarshaller[E] =
    byteFromStringUnmarshaller andThen valueEnumUnmarshaller(ev)
}
