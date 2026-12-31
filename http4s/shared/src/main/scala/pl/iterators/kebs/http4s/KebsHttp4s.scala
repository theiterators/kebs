package pl.iterators.kebs.http4s

import org.http4s._
import pl.iterators.kebs.core.enums.{EnumLike, EnumNaming, ValueEnumLike, ValueEnumLikeEntry}
import pl.iterators.kebs.core.instances.InstanceConverter
import pl.iterators.kebs.core.valueclasses.ValueClassLike

import java.util.UUID
import scala.util.Try

final class PathVar[A] private[http4s] (read: String => Option[A]) {
  // parsing throws, which may not become a 500
  def unapply(str: String): Option[A] =
    if (str.nonEmpty) Try(read(str)).toOption.flatten else None
}

trait KebsHttp4sPathVars extends _root_.pl.iterators.kebs.core.enums.KebsPathEnumNaming {
  object WrappedString {
    def apply[T](implicit rep: ValueClassLike[T, String]): PathVar[T] = new PathVar(str => rep.from(str).toOption)
  }

  object InstanceString {
    def apply[T](implicit rep: InstanceConverter[T, String]): PathVar[T] = new PathVar(str => InstanceConverter.reading(rep)(str).toOption)
  }

  object EnumString {
    def apply[T](implicit e: EnumLike[T]): PathVar[T] = NamedEnumString[T](kebsPathEnumNaming)
  }

  object NamedEnumString {
    def apply[T](naming: EnumNaming)(implicit e: EnumLike[T]): PathVar[T] = {
      val named = naming.applyTo(e)
      new PathVar(naming.lookup(named, _))
    }
  }

  object ValueEnumString {
    def apply[T <: ValueEnumLikeEntry[String]](implicit e: ValueEnumLike[String, T]): PathVar[T] =
      new PathVar(str => e.withValueOption(str))
  }

  object ValueEnumInt {
    def apply[T <: ValueEnumLikeEntry[Int]](implicit e: ValueEnumLike[Int, T]): PathVar[T] =
      new PathVar(str => e.withValueOption(str.toInt))
  }

  object ValueEnumLong {
    def apply[T <: ValueEnumLikeEntry[Long]](implicit e: ValueEnumLike[Long, T]): PathVar[T] =
      new PathVar(str => e.withValueOption(str.toLong))
  }

  object ValueEnumShort {
    def apply[T <: ValueEnumLikeEntry[Short]](implicit e: ValueEnumLike[Short, T]): PathVar[T] =
      new PathVar(str => e.withValueOption(str.toShort))
  }

  object ValueEnumByte {
    def apply[T <: ValueEnumLikeEntry[Byte]](implicit e: ValueEnumLike[Byte, T]): PathVar[T] =
      new PathVar(str => e.withValueOption(str.toByte))
  }

  object WrappedInt {
    def apply[T](implicit rep: ValueClassLike[T, Int]): PathVar[T] = new PathVar(str => rep.from(str.toInt).toOption)
  }

  object InstanceInt {
    def apply[T](implicit rep: InstanceConverter[T, Int]): PathVar[T] =
      new PathVar(str => InstanceConverter.reading(rep)(str.toInt).toOption)
  }

  object WrappedLong {
    def apply[T](implicit rep: ValueClassLike[T, Long]): PathVar[T] = new PathVar(str => rep.from(str.toLong).toOption)
  }

  object InstanceLong {
    def apply[T](implicit rep: InstanceConverter[T, Long]): PathVar[T] =
      new PathVar(str => InstanceConverter.reading(rep)(str.toLong).toOption)
  }

  object WrappedUUID {
    def apply[T](implicit rep: ValueClassLike[T, UUID]): PathVar[T] = new PathVar(str => rep.from(UUID.fromString(str)).toOption)
  }

  object InstanceUUID {
    def apply[T](implicit rep: InstanceConverter[T, UUID]): PathVar[T] =
      new PathVar(str => InstanceConverter.reading(rep)(UUID.fromString(str)).toOption)
  }
}

// value classes and types with a converter; enums come with KebsHttp4sEnumQueryParamDecoders and KebsHttp4sValueEnumQueryParamDecoders
trait KebsHttp4sQueryParamDecoders {
  implicit def valueClassLikeQueryParamDecoder[T, U](implicit rep: ValueClassLike[T, U], qpd: QueryParamDecoder[U]): QueryParamDecoder[T] =
    qpd.emap(rep.from(_).left.map(QueryParamFailure(_)))
  @deprecated("use valueClassLikeQueryParamDecoder", "3.0.0")
  def vcLikeQueryParamDecoder[T, U](implicit rep: ValueClassLike[T, U], qpd: QueryParamDecoder[U]): QueryParamDecoder[T] =
    valueClassLikeQueryParamDecoder[T, U]
  implicit def instanceConverterQueryParamDecoder[T, U](implicit
      rep: InstanceConverter[T, U],
      qpd: QueryParamDecoder[U]
  ): QueryParamDecoder[T] = qpd.emap(InstanceConverter.reading(rep)(_).left.map(QueryParamFailure(_)))
}

trait KebsHttp4sEnumQueryParamDecoders extends _root_.pl.iterators.kebs.core.enums.KebsQueryEnumNaming {
  def namedEnumQueryParamDecoder[E](`enum`: EnumLike[E], naming: EnumNaming): QueryParamDecoder[E] = {
    val named = naming.applyTo(`enum`)
    QueryParamDecoder[String].emap(str => naming.lookup(named, str).toRight(QueryParamFailure(named.unknownNameMessage(str))))
  }
  implicit def enumQueryParamDecoder[E](implicit e: EnumLike[E]): QueryParamDecoder[E] = namedEnumQueryParamDecoder(e, kebsQueryEnumNaming)
}

trait KebsHttp4sValueEnumQueryParamDecoders {
  implicit def valueEnumQueryParamDecoder[V, E <: ValueEnumLikeEntry[V]](implicit
      e: ValueEnumLike[V, E],
      qpd: QueryParamDecoder[V]
  ): QueryParamDecoder[E] = qpd.emap(value => e.withValueOption(value).toRight(QueryParamFailure(e.unknownValueMessage(value))))
}

// path variables, and query parameter decoders of value classes and types with a converter
trait KebsHttp4s extends KebsHttp4sPathVars with KebsHttp4sQueryParamDecoders

private[http4s] object QueryParamFailure {
  def apply(message: String): ParseFailure = ParseFailure(message, message)
}
