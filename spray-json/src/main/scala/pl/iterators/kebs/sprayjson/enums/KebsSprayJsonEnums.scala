package pl.iterators.kebs.sprayjson.enums

import pl.iterators.kebs.core.enums.{EnumLike, EnumNaming, ValueEnumLike, ValueEnumLikeEntry}
import spray.json.{JsString, JsValue, JsonFormat}

trait KebsSprayJsonEnumsBase {
  @inline protected final def enumNameDeserializationError[E](`enum`: EnumLike[E], name: String): Nothing =
    spray.json.deserializationError(`enum`.unknownNameMessage(name))

  @inline protected final def enumValueDeserializationError[E](`enum`: EnumLike[E], value: JsValue): Nothing = {
    val enumNames = `enum`.names.mkString(", ")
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

  def namedJsonFormat[E](`enum`: EnumLike[E], naming: EnumNaming): JsonFormat[E] = {
    val named = naming.applyTo(`enum`)
    enumJsonFormat[E](named, named.getName(_), naming.lookup(named, _))
  }

  def lowercaseJsonFormat[E](`enum`: EnumLike[E]): JsonFormat[E] = namedJsonFormat(`enum`, EnumNaming.lowercase)
  def uppercaseJsonFormat[E](`enum`: EnumLike[E]): JsonFormat[E] = namedJsonFormat(`enum`, EnumNaming.uppercase)
}

trait KebsSprayJsonEnums extends KebsSprayJsonEnumsBase {
  // in each of the three traits and not in their base, so that two of them do not mix (one would silently win)
  protected def kebsSprayJsonEnums: Unit = ()

  // not in the base: next to an imported variant, it would make a call of spray's jsonFormat ambiguous
  def jsonFormat[E](`enum`: EnumLike[E]): JsonFormat[E] = namedJsonFormat(`enum`, EnumNaming.default)

  implicit def jsonEnumFormat[E](implicit ev: EnumLike[E], naming: EnumNaming): JsonFormat[E] = namedJsonFormat(ev, naming)
}

trait KebsSprayJsonEnumsUppercase extends KebsSprayJsonEnumsBase {
  protected def kebsSprayJsonEnums: Unit = ()

  implicit def jsonEnumFormat[E](implicit ev: EnumLike[E]): JsonFormat[E] = uppercaseJsonFormat(ev)
}

trait KebsSprayJsonEnumsLowercase extends KebsSprayJsonEnumsBase {
  protected def kebsSprayJsonEnums: Unit = ()

  implicit def jsonEnumFormat[E](implicit ev: EnumLike[E]): JsonFormat[E] = lowercaseJsonFormat(ev)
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
