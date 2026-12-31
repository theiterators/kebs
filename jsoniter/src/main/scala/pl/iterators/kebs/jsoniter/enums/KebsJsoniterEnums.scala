package pl.iterators.kebs.jsoniter.enums

import com.github.plokhotnyuk.jsoniter_scala.core.{JsonReader, JsonValueCodec, JsonWriter}
import pl.iterators.kebs.core.enums.{EnumLike, EnumNaming, ValueEnumLike, ValueEnumLikeEntry}

trait KebsJsoniterEnumsBase extends _root_.pl.iterators.kebs.core.enums.KebsJsonEnumNaming {
  def namedEnumCodec[E](`enum`: EnumLike[E], naming: EnumNaming): JsonValueCodec[E] = {
    val named = naming.applyTo(`enum`)
    new JsonValueCodec[E] {
      def decodeValue(in: JsonReader, default: E): E = {
        val name = in.readString(null)
        if (name eq null) in.decodeError("unexpected null")
        naming.lookup(named, name).getOrElse(in.decodeError(named.unknownNameMessage(name)))
      }
      def encodeValue(x: E, out: JsonWriter): Unit = out.writeVal(named.getName(x))
      def nullValue: E                             = null.asInstanceOf[E]
    }
  }

  def enumCodec[E](`enum`: EnumLike[E]): JsonValueCodec[E] = namedEnumCodec(`enum`, EnumNaming.default)
  @deprecated("use namedEnumCodec with EnumNaming.uppercase: the preset methods are removed in kebs 4", "3.0.0")
  def uppercaseEnumCodec[E](`enum`: EnumLike[E]): JsonValueCodec[E] = namedEnumCodec(`enum`, EnumNaming.uppercase)
  @deprecated("use namedEnumCodec with EnumNaming.lowercase: the preset methods are removed in kebs 4", "3.0.0")
  def lowercaseEnumCodec[E](`enum`: EnumLike[E]): JsonValueCodec[E] = namedEnumCodec(`enum`, EnumNaming.lowercase)

  implicit def enumCodecImpl[E](implicit ev: EnumLike[E]): JsonValueCodec[E] = namedEnumCodec(ev, kebsJsonEnumNaming)
}

trait KebsJsoniterEnums extends KebsJsoniterEnumsBase

@deprecated(
  "extend KebsJsoniterEnums and override kebsJsonEnumNaming with EnumNaming.uppercase: the preset traits are removed in kebs 4",
  "3.0.0"
)
trait KebsJsoniterEnumsUppercase extends KebsJsoniterEnumsBase {
  override def kebsJsonEnumNaming: EnumNaming = EnumNaming.uppercase
}

@deprecated(
  "extend KebsJsoniterEnums and override kebsJsonEnumNaming with EnumNaming.lowercase: the preset traits are removed in kebs 4",
  "3.0.0"
)
trait KebsJsoniterEnumsLowercase extends KebsJsoniterEnumsBase {
  override def kebsJsonEnumNaming: EnumNaming = EnumNaming.lowercase
}

trait KebsJsoniterValueEnums {
  def valueEnumCodec[V, E <: ValueEnumLikeEntry[V]](`enum`: ValueEnumLike[V, E])(implicit value: EnumValueCodec[V]): JsonValueCodec[E] =
    new JsonValueCodec[E] {
      def decodeValue(in: JsonReader, default: E): E = {
        val read = value.codec.decodeValue(in, value.codec.nullValue)
        `enum`.withValueOption(read).getOrElse(in.decodeError(`enum`.unknownValueMessage(read)))
      }
      def encodeValue(x: E, out: JsonWriter): Unit = value.codec.encodeValue(x.value, out)
      def nullValue: E                             = null.asInstanceOf[E]
    }

  implicit def valueEnumCodecImpl[V, E <: ValueEnumLikeEntry[V]](implicit
      ev: ValueEnumLike[V, E],
      value: EnumValueCodec[V]
  ): JsonValueCodec[E] = valueEnumCodec(ev)
}
