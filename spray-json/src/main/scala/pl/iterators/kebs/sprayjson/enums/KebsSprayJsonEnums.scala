package pl.iterators.kebs.sprayjson.enums

import pl.iterators.kebs.core.enums.{EnumLike, EnumNaming, ValueEnumLike, ValueEnumLikeEntry}
import spray.json.{JsString, JsValue, JsonFormat}

trait KebsSprayJsonEnumsBase extends _root_.pl.iterators.kebs.core.enums.KebsJsonEnumNaming {
  @inline protected final def enumNameDeserializationError[E](`enum`: EnumLike[E], name: String): Nothing =
    spray.json.deserializationError(`enum`.unknownNameMessage(name))

  @inline protected final def enumValueDeserializationError[E](`enum`: EnumLike[E], value: JsValue): Nothing = {
    val enumNames = `enum`.names.distinct.mkString(", ")
    spray.json.deserializationError(s"$value should be a string of value $enumNames")
  }

  protected final def enumJsonFormat[E](`enum`: EnumLike[E], map: E => String, comap: String => Option[E]): JsonFormat[E] =
    new JsonFormat[E] {
      override def write(obj: E): JsValue = JsString(map(obj))
      override def read(json: JsValue): E = json match {
        case JsString(name) => comap(name).getOrElse(enumNameDeserializationError(`enum`, name))
        case _              => enumValueDeserializationError(`enum`, json)
      }
    }

  def namedEnumJsonFormat[E](naming: EnumNaming)(implicit `enum`: EnumLike[E]): JsonFormat[E] = {
    val named = naming.applyTo(`enum`)
    enumJsonFormat[E](named, named.getName(_), naming.lookup(named, _))
  }

  @deprecated("use namedEnumJsonFormat with EnumNaming.lowercase: the preset methods are removed in kebs 4", "3.0.0")
  def lowercaseJsonFormat[E](`enum`: EnumLike[E]): JsonFormat[E] = namedEnumJsonFormat(EnumNaming.lowercase)(`enum`)
  @deprecated("use namedEnumJsonFormat with EnumNaming.uppercase: the preset methods are removed in kebs 4", "3.0.0")
  def uppercaseJsonFormat[E](`enum`: EnumLike[E]): JsonFormat[E] = namedEnumJsonFormat(EnumNaming.uppercase)(`enum`)

  implicit def jsonEnumFormat[E](implicit ev: EnumLike[E]): JsonFormat[E] = namedEnumJsonFormat[E](kebsJsonEnumNaming)
}

trait KebsSprayJsonEnums extends KebsSprayJsonEnumsBase {
  // not in the base: next to an imported preset, it would make a call of spray's jsonFormat ambiguous
  def jsonFormat[E](`enum`: EnumLike[E]): JsonFormat[E] = namedEnumJsonFormat(EnumNaming.default)(`enum`)
}

@deprecated(
  "extend KebsSprayJsonEnums and override kebsJsonEnumNaming with EnumNaming.uppercase: the preset traits are removed in kebs 4",
  "3.0.0"
)
trait KebsSprayJsonEnumsUppercase extends KebsSprayJsonEnumsBase {
  override def kebsJsonEnumNaming: EnumNaming = EnumNaming.uppercase
}

@deprecated(
  "extend KebsSprayJsonEnums and override kebsJsonEnumNaming with EnumNaming.lowercase: the preset traits are removed in kebs 4",
  "3.0.0"
)
trait KebsSprayJsonEnumsLowercase extends KebsSprayJsonEnumsBase {
  override def kebsJsonEnumNaming: EnumNaming = EnumNaming.lowercase
}

trait KebsSprayJsonValueEnums {
  @inline protected final def valueEnumDeserializationError[V, E <: ValueEnumLikeEntry[V]](
      `enum`: ValueEnumLike[V, E],
      value: V
  ): Nothing = spray.json.deserializationError(`enum`.unknownValueMessage(value))

  def jsonFormatValue[V, E <: ValueEnumLikeEntry[V]](`enum`: ValueEnumLike[V, E])(implicit baseJsonFormat: JsonFormat[V]): JsonFormat[E] =
    new JsonFormat[E] {
      override def write(obj: E): JsValue = baseJsonFormat.write(obj.value)
      override def read(json: JsValue): E = {
        val value = baseJsonFormat.read(json)
        `enum`.withValueOption(value).getOrElse(valueEnumDeserializationError(`enum`, value))
      }
    }

  implicit def jsonValueEnumFormat[V, E <: ValueEnumLikeEntry[V]](implicit
      ev: ValueEnumLike[V, E],
      baseJsonFormat: JsonFormat[V]
  ): JsonFormat[E] = jsonFormatValue(ev)
}
