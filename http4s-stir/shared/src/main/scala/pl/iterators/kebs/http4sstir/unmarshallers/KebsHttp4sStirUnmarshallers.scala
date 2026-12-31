package pl.iterators.kebs.http4sstir.unmarshallers

import pl.iterators.kebs.core.instances.InstanceConverter
import pl.iterators.kebs.core.valueclasses.ValueClassLike
import pl.iterators.stir.unmarshalling.{FromStringUnmarshaller, Unmarshaller}
import pl.iterators.stir.unmarshalling.PredefinedFromStringUnmarshallers._
import cats.effect.IO
import pl.iterators.kebs.core.enums.{EnumLike, EnumNaming, ValueEnumLike, ValueEnumLikeEntry}

trait KebsHttp4sStirEnumUnmarshallers extends _root_.pl.iterators.kebs.core.enums.KebsQueryEnumNaming with KebsHttp4sStirEnumsRequired {
  final def enumUnmarshaller[E](`enum`: EnumLike[E]): FromStringUnmarshaller[E] = namedEnumUnmarshaller(`enum`, EnumNaming.default)

  final def namedEnumUnmarshaller[E](`enum`: EnumLike[E], naming: EnumNaming): FromStringUnmarshaller[E] = {
    val named = naming.applyTo(`enum`)
    Unmarshaller { name =>
      naming.lookup(named, name) match {
        case Some(enumEntry) => IO.pure(enumEntry)
        case None            => IO.raiseError(new IllegalArgumentException(named.unknownNameMessage(name)))
      }
    }
  }

  implicit def kebsEnumUnmarshaller[E](implicit ev: EnumLike[E]): FromStringUnmarshaller[E] =
    namedEnumUnmarshaller(ev, kebsQueryEnumNaming)
}

private[http4sstir] trait LowerPriorityKebsHttp4sStirValueEnumUnmarshallers extends KebsHttp4sStirEnumsRequired {
  final def valueEnumUnmarshaller[V, E <: ValueEnumLikeEntry[V]](`enum`: ValueEnumLike[V, E]): Unmarshaller[V, E] = Unmarshaller { v =>
    `enum`.values.find(e => e.value == v) match {
      case Some(enumEntry) => IO.pure(enumEntry)
      case None            => IO.raiseError(new IllegalArgumentException(`enum`.unknownValueMessage(v)))
    }
  }

  implicit def kebsValueEnumUnmarshaller[V, E <: ValueEnumLikeEntry[V]](implicit ev: ValueEnumLike[V, E]): Unmarshaller[V, E] =
    valueEnumUnmarshaller(ev)
}

// those from a String come first: they are more specific than the unmarshaller of an enum by name,
// so an entry with a name and a value is read by its value
trait KebsHttp4sStirValueEnumUnmarshallers extends LowerPriorityKebsHttp4sStirValueEnumUnmarshallers {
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

// value classes and types with a converter; enums come with KebsHttp4sStirEnumUnmarshallers and KebsHttp4sStirValueEnumUnmarshallers
trait KebsHttp4sStirUnmarshallers extends LowPriorityKebsHttp4sStirUnmarshallers {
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

private[http4sstir] trait LowPriorityKebsHttp4sStirUnmarshallers extends KebsHttp4sStirEnumsRequired {
  implicit def kebsInstancesUnmarshaller[A, B](implicit ico: InstanceConverter[B, A]): Unmarshaller[A, B] =
    eitherUnmarshaller(InstanceConverter.reading(ico))

  implicit def kebsUnmarshaller[A, B](implicit rep: ValueClassLike[B, A]): Unmarshaller[A, B] =
    eitherUnmarshaller(rep.from)

  private def eitherUnmarshaller[A, B](read: A => Either[String, B]): Unmarshaller[A, B] =
    Unmarshaller(value => IO.fromEither(read(value).left.map(new IllegalArgumentException(_))))
}
