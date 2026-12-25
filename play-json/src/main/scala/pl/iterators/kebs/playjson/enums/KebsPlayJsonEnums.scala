package pl.iterators.kebs.playjson.enums

import pl.iterators.kebs.core.enums.{EnumLike, EnumNaming, ValueEnumLike, ValueEnumLikeEntry}
import play.api.libs.json.{JsError, JsSuccess, Reads, Writes}

trait KebsPlayJsonEnumsBase {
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

  def enumReads[E](`enum`: EnumLike[E]): Reads[E]            = namedEnumReads(`enum`, EnumNaming.default)
  def enumWrites[E](`enum`: EnumLike[E]): Writes[E]          = namedEnumWrites(`enum`, EnumNaming.default)
  def lowercaseEnumReads[E](`enum`: EnumLike[E]): Reads[E]   = namedEnumReads(`enum`, EnumNaming.lowercase)
  def lowercaseEnumWrites[E](`enum`: EnumLike[E]): Writes[E] = namedEnumWrites(`enum`, EnumNaming.lowercase)
  def uppercaseEnumReads[E](`enum`: EnumLike[E]): Reads[E]   = namedEnumReads(`enum`, EnumNaming.uppercase)
  def uppercaseEnumWrites[E](`enum`: EnumLike[E]): Writes[E] = namedEnumWrites(`enum`, EnumNaming.uppercase)
}

trait KebsPlayJsonEnums extends KebsPlayJsonEnumsBase {
  // in each of the three traits and not in their base, so that two of them do not mix (one would silently win)
  protected def kebsPlayJsonEnums: Unit = ()

  implicit def enumDecoderImpl[E](implicit ev: EnumLike[E], naming: EnumNaming): Reads[E]  = namedEnumReads(ev, naming)
  implicit def enumEncoderImpl[E](implicit ev: EnumLike[E], naming: EnumNaming): Writes[E] = namedEnumWrites(ev, naming)

  // final: the implicits do not call the deprecated methods, so an override would be ignored
  @deprecated("Use enumReads", "3.0.0")
  protected final def enumDecoder[E](`enum`: EnumLike[E], _comap: String => Option[E]): Reads[E] = enumReads(`enum`, _comap)
  @deprecated("Use enumWrites", "3.0.0")
  protected final def enumEncoder[E](`enum`: EnumLike[E], _map: E => String): Writes[E] = enumWrites(`enum`, _map)
  @deprecated("Use enumReads", "3.0.0")
  final def enumDecoder[E](`enum`: EnumLike[E]): Reads[E] = enumReads(`enum`)
  @deprecated("Use enumWrites", "3.0.0")
  final def enumEncoder[E](`enum`: EnumLike[E]): Writes[E] = enumWrites(`enum`)
  @deprecated("Use lowercaseEnumReads", "3.0.0")
  final def lowercaseEnumDecoder[E](`enum`: EnumLike[E]): Reads[E] = lowercaseEnumReads(`enum`)
  @deprecated("Use lowercaseEnumWrites", "3.0.0")
  final def lowercaseEnumEncoder[E](`enum`: EnumLike[E]): Writes[E] = lowercaseEnumWrites(`enum`)
  @deprecated("Use uppercaseEnumReads", "3.0.0")
  final def uppercaseEnumDecoder[E](`enum`: EnumLike[E]): Reads[E] = uppercaseEnumReads(`enum`)
  @deprecated("Use uppercaseEnumWrites", "3.0.0")
  final def uppercaseEnumEncoder[E](`enum`: EnumLike[E]): Writes[E] = uppercaseEnumWrites(`enum`)
}

trait KebsPlayJsonEnumsUppercase extends KebsPlayJsonEnumsBase {
  protected def kebsPlayJsonEnums: Unit = ()

  implicit def enumDecoderImpl[E](implicit ev: EnumLike[E]): Reads[E]  = uppercaseEnumReads(ev)
  implicit def enumEncoderImpl[E](implicit ev: EnumLike[E]): Writes[E] = uppercaseEnumWrites(ev)
}

trait KebsPlayJsonEnumsLowercase extends KebsPlayJsonEnumsBase {
  protected def kebsPlayJsonEnums: Unit = ()

  implicit def enumDecoderImpl[E](implicit ev: EnumLike[E]): Reads[E]  = lowercaseEnumReads(ev)
  implicit def enumEncoderImpl[E](implicit ev: EnumLike[E]): Writes[E] = lowercaseEnumWrites(ev)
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
