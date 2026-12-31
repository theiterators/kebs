package pl.iterators.kebs.pekkohttp.unmarshallers

import org.apache.pekko.http.scaladsl.unmarshalling.{FromStringUnmarshaller, Unmarshaller}
import pl.iterators.kebs.core.instances.InstanceConverter
import pl.iterators.kebs.core.valueclasses.ValueClassLike
import org.apache.pekko.http.scaladsl.unmarshalling.PredefinedFromStringUnmarshallers._
import org.apache.pekko.http.scaladsl.util.FastFuture
import pl.iterators.kebs.core.enums.{EnumLike, EnumNaming, ValueEnumLike, ValueEnumLikeEntry}

trait KebsPekkoHttpEnumUnmarshallers extends _root_.pl.iterators.kebs.core.enums.KebsQueryEnumNaming with KebsPekkoHttpEnumsRequired {
  final def enumUnmarshaller[E](`enum`: EnumLike[E]): FromStringUnmarshaller[E] = namedEnumUnmarshaller(`enum`, EnumNaming.default)

  final def namedEnumUnmarshaller[E](`enum`: EnumLike[E], naming: EnumNaming): FromStringUnmarshaller[E] = {
    val named = naming.applyTo(`enum`)
    Unmarshaller { _ => name =>
      naming.lookup(named, name) match {
        case Some(enumEntry) => FastFuture.successful(enumEntry)
        case None            => FastFuture.failed(new IllegalArgumentException(named.unknownNameMessage(name)))
      }
    }
  }

  implicit def kebsEnumUnmarshaller[E](implicit ev: EnumLike[E]): FromStringUnmarshaller[E] =
    namedEnumUnmarshaller(ev, kebsQueryEnumNaming)
}

private[pekkohttp] trait LowerPriorityKebsPekkoHttpValueEnumUnmarshallers extends KebsPekkoHttpEnumsRequired {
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
trait KebsPekkoHttpValueEnumUnmarshallers extends LowerPriorityKebsPekkoHttpValueEnumUnmarshallers {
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

// value classes and types with a converter; enums come with KebsPekkoHttpEnumUnmarshallers and KebsPekkoHttpValueEnumUnmarshallers,
// and without them an enum does not compile
trait KebsPekkoHttpUnmarshallers extends LowPriorityKebsPekkoHttpUnmarshallers {
  implicit def kebsFromStringUnmarshaller[A, B](implicit
      rep: ValueClassLike[B, A],
      fsu: FromStringUnmarshaller[A]
  ): FromStringUnmarshaller[B] =
    fsu andThen kebsUnmarshaller(rep)

  implicit def kebsInstancesFromStringUnmarshaller[A, B](implicit
      ico: InstanceConverter[B, A],
      fsu: FromStringUnmarshaller[A]
  ): FromStringUnmarshaller[B] =
    fsu andThen kebsInstancesUnmarshaller(ico)
}

private[pekkohttp] trait LowPriorityKebsPekkoHttpUnmarshallers extends KebsPekkoHttpEnumsRequired {
  implicit def kebsInstancesUnmarshaller[A, B](implicit ico: InstanceConverter[B, A]): Unmarshaller[A, B] =
    eitherUnmarshaller(InstanceConverter.reading(ico))

  implicit def kebsUnmarshaller[A, B](implicit rep: ValueClassLike[B, A]): Unmarshaller[A, B] =
    eitherUnmarshaller(rep.from)

  private def eitherUnmarshaller[A, B](read: A => Either[String, B]): Unmarshaller[A, B] =
    Unmarshaller(_ =>
      value =>
        read(value) match {
          case Right(result) => FastFuture.successful(result)
          case Left(message) => FastFuture.failed(new IllegalArgumentException(message))
        }
    )
}
