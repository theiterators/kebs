package pl.iterators.kebs.playjson.enums

import pl.iterators.kebs.core.enums.{EnumLike, EnumNaming, ValueEnumLike, ValueEnumLikeEntry}
import play.api.libs.json.{JsError, JsSuccess, Reads, Writes}

trait KebsPlayJsonEnumsBase extends _root_.pl.iterators.kebs.core.enums.KebsJsonEnumNaming {
  protected final def enumReads[E](`enum`: EnumLike[E], _comap: String => Option[E]): Reads[E] =
    Reads.StringReads.flatMapResult { str =>
      _comap(str) match {
        case Some(e) => JsSuccess(e)
        case None    => JsError(`enum`.unknownNameMessage(str))
      }
    }

  protected final def enumWrites[E](`enum`: EnumLike[E], _map: E => String): Writes[E] =
    Writes.StringWrites.contramap(_map)

  def namedEnumReads[E](`enum`: EnumLike[E], naming: EnumNaming): Reads[E] = {
    val named = naming.applyTo(`enum`)
    enumReads[E](named, (name: String) => naming.lookup(named, name))
  }
  def namedEnumWrites[E](`enum`: EnumLike[E], naming: EnumNaming): Writes[E] = {
    val named = naming.applyTo(`enum`)
    enumWrites[E](named, (e: E) => named.getName(e))
  }

  def enumReads[E](`enum`: EnumLike[E]): Reads[E]   = namedEnumReads(`enum`, EnumNaming.default)
  def enumWrites[E](`enum`: EnumLike[E]): Writes[E] = namedEnumWrites(`enum`, EnumNaming.default)
  @deprecated("use namedEnumReads with EnumNaming.lowercase: the preset methods are removed in kebs 4", "3.0.0")
  def lowercaseEnumReads[E](`enum`: EnumLike[E]): Reads[E] = namedEnumReads(`enum`, EnumNaming.lowercase)
  @deprecated("use namedEnumWrites with EnumNaming.lowercase: the preset methods are removed in kebs 4", "3.0.0")
  def lowercaseEnumWrites[E](`enum`: EnumLike[E]): Writes[E] = namedEnumWrites(`enum`, EnumNaming.lowercase)
  @deprecated("use namedEnumReads with EnumNaming.uppercase: the preset methods are removed in kebs 4", "3.0.0")
  def uppercaseEnumReads[E](`enum`: EnumLike[E]): Reads[E] = namedEnumReads(`enum`, EnumNaming.uppercase)
  @deprecated("use namedEnumWrites with EnumNaming.uppercase: the preset methods are removed in kebs 4", "3.0.0")
  def uppercaseEnumWrites[E](`enum`: EnumLike[E]): Writes[E] = namedEnumWrites(`enum`, EnumNaming.uppercase)

  implicit def enumDecoderImpl[E](implicit ev: EnumLike[E]): Reads[E]  = namedEnumReads(ev, kebsJsonEnumNaming)
  implicit def enumEncoderImpl[E](implicit ev: EnumLike[E]): Writes[E] = namedEnumWrites(ev, kebsJsonEnumNaming)
}

trait KebsPlayJsonEnums extends KebsPlayJsonEnumsBase {
  // final: the implicits do not call the deprecated methods, so an override would be ignored
  @deprecated("Use enumReads", "3.0.0")
  protected final def enumDecoder[E](`enum`: EnumLike[E], _comap: String => Option[E]): Reads[E] = enumReads(`enum`, _comap)
  @deprecated("Use enumWrites", "3.0.0")
  protected final def enumEncoder[E](`enum`: EnumLike[E], _map: E => String): Writes[E] = enumWrites(`enum`, _map)
  @deprecated("Use enumReads", "3.0.0")
  final def enumDecoder[E](`enum`: EnumLike[E]): Reads[E] = enumReads(`enum`)
  @deprecated("Use enumWrites", "3.0.0")
  final def enumEncoder[E](`enum`: EnumLike[E]): Writes[E] = enumWrites(`enum`)
  @deprecated("Use namedEnumReads with EnumNaming.lowercase", "3.0.0")
  final def lowercaseEnumDecoder[E](`enum`: EnumLike[E]): Reads[E] = namedEnumReads(`enum`, EnumNaming.lowercase)
  @deprecated("Use namedEnumWrites with EnumNaming.lowercase", "3.0.0")
  final def lowercaseEnumEncoder[E](`enum`: EnumLike[E]): Writes[E] = namedEnumWrites(`enum`, EnumNaming.lowercase)
  @deprecated("Use namedEnumReads with EnumNaming.uppercase", "3.0.0")
  final def uppercaseEnumDecoder[E](`enum`: EnumLike[E]): Reads[E] = namedEnumReads(`enum`, EnumNaming.uppercase)
  @deprecated("Use namedEnumWrites with EnumNaming.uppercase", "3.0.0")
  final def uppercaseEnumEncoder[E](`enum`: EnumLike[E]): Writes[E] = namedEnumWrites(`enum`, EnumNaming.uppercase)
}

@deprecated(
  "extend KebsPlayJsonEnums and override kebsJsonEnumNaming with EnumNaming.uppercase: the preset traits are removed in kebs 4",
  "3.0.0"
)
trait KebsPlayJsonEnumsUppercase extends KebsPlayJsonEnumsBase {
  override def kebsJsonEnumNaming: EnumNaming = EnumNaming.uppercase
}

@deprecated(
  "extend KebsPlayJsonEnums and override kebsJsonEnumNaming with EnumNaming.lowercase: the preset traits are removed in kebs 4",
  "3.0.0"
)
trait KebsPlayJsonEnumsLowercase extends KebsPlayJsonEnumsBase {
  override def kebsJsonEnumNaming: EnumNaming = EnumNaming.lowercase
}

trait KebsPlayJsonValueEnums {
  def valueEnumReads[V, E <: ValueEnumLikeEntry[V]](`enum`: ValueEnumLike[V, E])(implicit reads: Reads[V]): Reads[E] =
    Reads.of[V].flatMapResult { v =>
      `enum`.withValueOption(v) match {
        case Some(e) => JsSuccess(e)
        case None    => JsError(`enum`.unknownValueMessage(v))
      }
    }

  def valueEnumWrites[V, E <: ValueEnumLikeEntry[V]](`enum`: ValueEnumLike[V, E])(implicit writes: Writes[V]): Writes[E] =
    Writes.of[V].contramap(_.value)

  implicit def valueEnumDecoderImpl[V, E <: ValueEnumLikeEntry[V]](implicit ev: ValueEnumLike[V, E], decoder: Reads[V]): Reads[E] =
    valueEnumReads(ev)

  implicit def valueEnumEncoderImpl[V, E <: ValueEnumLikeEntry[V]](implicit ev: ValueEnumLike[V, E], encoder: Writes[V]): Writes[E] =
    valueEnumWrites(ev)

  @deprecated("Use valueEnumReads", "3.0.0")
  final def valueEnumDecoder[V, E <: ValueEnumLikeEntry[V]](`enum`: ValueEnumLike[V, E])(implicit decoder: Reads[V]): Reads[E] =
    valueEnumReads(`enum`)
  @deprecated("Use valueEnumWrites", "3.0.0")
  final def valueEnumEncoder[V, E <: ValueEnumLikeEntry[V]](`enum`: ValueEnumLike[V, E])(implicit encoder: Writes[V]): Writes[E] =
    valueEnumWrites(`enum`)
}
