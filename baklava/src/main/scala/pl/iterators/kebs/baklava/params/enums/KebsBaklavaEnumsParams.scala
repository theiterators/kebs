package pl.iterators.kebs.baklava.params.enums

import pl.iterators.baklava.{ToHeader, ToPathParam, ToQueryParam}
import pl.iterators.kebs.core.enums.{EnumLike, EnumNaming, ValueEnumLike, ValueEnumLikeEntry}

import scala.annotation.unused

trait KebsBaklavaEnumsQueryParams extends _root_.pl.iterators.kebs.core.enums.KebsQueryEnumNaming {
  def namedEnumQueryParam[T](naming: EnumNaming)(implicit `enum`: EnumLike[T]): ToQueryParam[T] = new ToQueryParam[T] {
    private val named                     = naming.applyTo(`enum`)
    override def apply(t: T): Seq[String] = Seq(named.getName(t))
  }

  implicit def toQueryParamEnum[T](implicit _enum: EnumLike[T]): ToQueryParam[T] = namedEnumQueryParam[T](kebsQueryEnumNaming)
}

trait KebsBaklavaEnumsPathParams extends _root_.pl.iterators.kebs.core.enums.KebsPathEnumNaming {
  def namedEnumPathParam[T](naming: EnumNaming)(implicit `enum`: EnumLike[T]): ToPathParam[T] = new ToPathParam[T] {
    private val named                = naming.applyTo(`enum`)
    override def apply(t: T): String = named.getName(t)
  }

  implicit def toPathParamEnum[T](implicit _enum: EnumLike[T]): ToPathParam[T] = namedEnumPathParam[T](kebsPathEnumNaming)
}

trait KebsBaklavaEnumsHeaders extends _root_.pl.iterators.kebs.core.enums.KebsHeaderEnumNaming {
  def namedEnumHeader[T](naming: EnumNaming)(implicit `enum`: EnumLike[T]): ToHeader[T] = new ToHeader[T] {
    private val named                              = naming.applyTo(`enum`)
    override def apply(value: T): Option[String]   = Some(named.getName(value))
    override def unapply(value: String): Option[T] = naming.lookup(named, value)
  }

  implicit def toHeaderEnum[T](implicit _enum: EnumLike[T]): ToHeader[T] = namedEnumHeader[T](kebsHeaderEnumNaming)
}

// a trait for each place: each reads the naming of its own usage
trait KebsBaklavaEnumsParamsBase extends KebsBaklavaEnumsQueryParams with KebsBaklavaEnumsPathParams with KebsBaklavaEnumsHeaders

trait KebsBaklavaEnumsParams extends KebsBaklavaEnumsParamsBase

@deprecated(
  "extend KebsBaklavaEnumsParams and override kebsPathEnumNaming, kebsQueryEnumNaming and kebsHeaderEnumNaming with EnumNaming.uppercase: the preset traits are removed in kebs 4",
  "3.0.0"
)
trait KebsBaklavaEnumsUppercaseParams extends KebsBaklavaEnumsParamsBase {
  override def kebsPathEnumNaming: EnumNaming   = EnumNaming.uppercase
  override def kebsQueryEnumNaming: EnumNaming  = EnumNaming.uppercase
  override def kebsHeaderEnumNaming: EnumNaming = EnumNaming.uppercase
}

@deprecated(
  "extend KebsBaklavaEnumsParams and override kebsPathEnumNaming, kebsQueryEnumNaming and kebsHeaderEnumNaming with EnumNaming.lowercase: the preset traits are removed in kebs 4",
  "3.0.0"
)
trait KebsBaklavaEnumsLowercaseParams extends KebsBaklavaEnumsParamsBase {
  override def kebsPathEnumNaming: EnumNaming   = EnumNaming.lowercase
  override def kebsQueryEnumNaming: EnumNaming  = EnumNaming.lowercase
  override def kebsHeaderEnumNaming: EnumNaming = EnumNaming.lowercase
}

trait KebsBaklavaValueEnumsParams {
  implicit def toQueryParamValueEnum[V, E <: ValueEnumLikeEntry[V]](implicit
      @unused valueEnumLike: ValueEnumLike[V, E],
      tsm: ToQueryParam[V]
  ): ToQueryParam[E] = new ToQueryParam[E] {
    override def apply(e: E): Seq[String] = tsm(e.value)
  }

  implicit def toPathParamValueEnum[V, E <: ValueEnumLikeEntry[V]](implicit
      @unused valueEnumLike: ValueEnumLike[V, E],
      tsm: ToPathParam[V]
  ): ToPathParam[E] = new ToPathParam[E] {
    override def apply(e: E): String = tsm(e.value)
  }

  implicit def toHeaderValueEnum[V, E <: ValueEnumLikeEntry[V]](implicit
      valueEnumLike: ValueEnumLike[V, E],
      tsm: ToHeader[V]
  ): ToHeader[E] = new ToHeader[E] {
    override def apply(e: E): Option[String] = tsm(e.value)

    override def unapply(value: String): Option[E] = tsm.unapply(value).flatMap(valueEnumLike.withValueOption)
  }
}
