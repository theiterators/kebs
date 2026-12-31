package pl.iterators.kebs.http4sstir.unmarshallers

import pl.iterators.stir.unmarshalling.{FromStringUnmarshaller, Unmarshaller}
import cats.effect.IO
import pl.iterators.kebs.core.instances.InstanceConverter
import pl.iterators.kebs.core.valueclasses.ValueClassLike

// value classes and types with a converter; enums come with KebsHttp4sStirEnums and KebsHttp4sStirValueEnums,
// and without them an enum does not compile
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

@deprecated("use KebsHttp4sStirEnums of pl.iterators.kebs.http4sstir.enums: the old names are removed in kebs 4", "3.0.0")
trait KebsHttp4sStirEnumUnmarshallers extends _root_.pl.iterators.kebs.http4sstir.enums.KebsHttp4sStirEnums

@deprecated("use KebsHttp4sStirValueEnums of pl.iterators.kebs.http4sstir.enums: the old names are removed in kebs 4", "3.0.0")
trait KebsHttp4sStirValueEnumUnmarshallers extends _root_.pl.iterators.kebs.http4sstir.enums.KebsHttp4sStirValueEnums
