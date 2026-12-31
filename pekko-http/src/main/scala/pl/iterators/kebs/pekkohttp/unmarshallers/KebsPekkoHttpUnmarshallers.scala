package pl.iterators.kebs.pekkohttp.unmarshallers

import org.apache.pekko.http.scaladsl.unmarshalling.{FromStringUnmarshaller, Unmarshaller}
import org.apache.pekko.http.scaladsl.util.FastFuture
import pl.iterators.kebs.core.instances.InstanceConverter
import pl.iterators.kebs.core.valueclasses.ValueClassLike

// value classes and types with a converter; enums come with KebsPekkoHttpEnums and KebsPekkoHttpValueEnums,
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

@deprecated("use KebsPekkoHttpEnums of pl.iterators.kebs.pekkohttp.enums: the old names are removed in kebs 4", "3.0.0")
trait KebsPekkoHttpEnumUnmarshallers extends _root_.pl.iterators.kebs.pekkohttp.enums.KebsPekkoHttpEnums

@deprecated("use KebsPekkoHttpValueEnums of pl.iterators.kebs.pekkohttp.enums: the old names are removed in kebs 4", "3.0.0")
trait KebsPekkoHttpValueEnumUnmarshallers extends _root_.pl.iterators.kebs.pekkohttp.enums.KebsPekkoHttpValueEnums
