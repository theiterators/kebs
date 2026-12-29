package pl.iterators.kebs.circe.enums

import io.circe._
import pl.iterators.kebs.core.enums.{EnumLike, EnumNaming, ValueEnumLike, ValueEnumLikeEntry}

trait KebsCirceEnumsBase extends _root_.pl.iterators.kebs.core.enums.KebsJsonEnumNaming {
  @inline protected final def enumValueDeserializationError[E](`enum`: EnumLike[E], value: Json): String = {
    val enumNames = `enum`.names.distinct.mkString(", ")
    s"$value should be a string of value $enumNames"
  }

  protected final def enumDecoder[E](`enum`: EnumLike[E], _comap: String => Option[E]): Decoder[E] =
    (c: HCursor) =>
      Decoder.decodeString(c) match {
        case Right(name)   => _comap(name).toRight(DecodingFailure(`enum`.unknownNameMessage(name), c.history))
        case Left(failure) => Left(failure.withMessage(enumValueDeserializationError(`enum`, c.value)))
      }

  protected final def enumEncoder[E](`enum`: EnumLike[E], _map: E => String): Encoder[E] =
    (obj: E) => Encoder.encodeString(_map(obj))

  def namedEnumDecoder[E](`enum`: EnumLike[E], naming: EnumNaming): Decoder[E] = {
    val named = naming.applyTo(`enum`)
    enumDecoder[E](named, (name: String) => naming.lookup(named, name))
  }
  def namedEnumEncoder[E](`enum`: EnumLike[E], naming: EnumNaming): Encoder[E] = {
    val named = naming.applyTo(`enum`)
    enumEncoder[E](named, (e: E) => named.getName(e))
  }

  def enumDecoder[E](`enum`: EnumLike[E]): Decoder[E] = namedEnumDecoder(`enum`, EnumNaming.default)
  def enumEncoder[E](`enum`: EnumLike[E]): Encoder[E] = namedEnumEncoder(`enum`, EnumNaming.default)
  @deprecated("use namedEnumDecoder with EnumNaming.lowercase: the preset methods are removed in kebs 4", "3.0.0")
  def lowercaseEnumDecoder[E](`enum`: EnumLike[E]): Decoder[E] = namedEnumDecoder(`enum`, EnumNaming.lowercase)
  @deprecated("use namedEnumEncoder with EnumNaming.lowercase: the preset methods are removed in kebs 4", "3.0.0")
  def lowercaseEnumEncoder[E](`enum`: EnumLike[E]): Encoder[E] = namedEnumEncoder(`enum`, EnumNaming.lowercase)
  @deprecated("use namedEnumDecoder with EnumNaming.uppercase: the preset methods are removed in kebs 4", "3.0.0")
  def uppercaseEnumDecoder[E](`enum`: EnumLike[E]): Decoder[E] = namedEnumDecoder(`enum`, EnumNaming.uppercase)
  @deprecated("use namedEnumEncoder with EnumNaming.uppercase: the preset methods are removed in kebs 4", "3.0.0")
  def uppercaseEnumEncoder[E](`enum`: EnumLike[E]): Encoder[E] = namedEnumEncoder(`enum`, EnumNaming.uppercase)

  implicit def enumDecoderImpl[E](implicit ev: EnumLike[E]): Decoder[E] = namedEnumDecoder(ev, kebsJsonEnumNaming)
  implicit def enumEncoderImpl[E](implicit ev: EnumLike[E]): Encoder[E] = namedEnumEncoder(ev, kebsJsonEnumNaming)
}

trait KebsCirceEnums extends KebsCirceEnumsBase

@deprecated(
  "extend KebsCirceEnums and override kebsJsonEnumNaming with EnumNaming.uppercase: the preset traits are removed in kebs 4",
  "3.0.0"
)
trait KebsCirceEnumsUppercase extends KebsCirceEnumsBase {
  override def kebsJsonEnumNaming: EnumNaming = EnumNaming.uppercase
}

@deprecated(
  "extend KebsCirceEnums and override kebsJsonEnumNaming with EnumNaming.lowercase: the preset traits are removed in kebs 4",
  "3.0.0"
)
trait KebsCirceEnumsLowercase extends KebsCirceEnumsBase {
  override def kebsJsonEnumNaming: EnumNaming = EnumNaming.lowercase
}

trait KebsCirceValueEnums {
  @inline protected final def valueEnumDeserializationError[V, E <: ValueEnumLikeEntry[V]](
      `enum`: ValueEnumLike[V, E],
      value: Json
  ): String = {
    val enumValues = `enum`.values.map(_.value).mkString(", ")
    s"$value is not a member of $enumValues"
  }

  def valueEnumDecoder[V, E <: ValueEnumLikeEntry[V]](`enum`: ValueEnumLike[V, E])(implicit decoder: Decoder[V]): Decoder[E] =
    (c: HCursor) =>
      decoder(c) match {
        case Right(value)  => `enum`.withValueOption(value).toRight(DecodingFailure(`enum`.unknownValueMessage(value), c.history))
        case Left(failure) => Left(failure.withMessage(valueEnumDeserializationError(`enum`, c.value)))
      }

  def valueEnumEncoder[V, E <: ValueEnumLikeEntry[V]](`enum`: ValueEnumLike[V, E])(implicit encoder: Encoder[V]): Encoder[E] =
    (obj: E) => encoder(obj.value)

  implicit def valueEnumDecoderImpl[V, E <: ValueEnumLikeEntry[V]](implicit ev: ValueEnumLike[V, E], decoder: Decoder[V]): Decoder[E] =
    valueEnumDecoder(ev)

  implicit def valueEnumEncoderImpl[V, E <: ValueEnumLikeEntry[V]](implicit ev: ValueEnumLike[V, E], encoder: Encoder[V]): Encoder[E] =
    valueEnumEncoder(ev)
}
