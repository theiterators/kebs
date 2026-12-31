package pl.iterators.kebs.pureconfig.enums

import pl.iterators.kebs.core.enums.{EnumLike, EnumNaming, ValueEnumLike, ValueEnumLikeEntry}
import pl.iterators.kebs.pureconfig.KebsPureConfigEnumsRequired
import pureconfig.error.CannotConvert
import pureconfig.{ConfigReader, ConfigWriter}

trait KebsPureConfigEnums extends _root_.pl.iterators.kebs.core.enums.KebsConfigEnumNaming with KebsPureConfigEnumsRequired {
  def namedEnumReader[E](naming: EnumNaming)(implicit `enum`: EnumLike[E]): ConfigReader[E] = {
    val named = naming.applyTo(`enum`)
    ConfigReader[String].emap(name => naming.lookup(named, name).toRight(KebsPureConfigEnums.notOneOf(name, named.names.distinct)))
  }
  def namedEnumWriter[E](naming: EnumNaming)(implicit `enum`: EnumLike[E]): ConfigWriter[E] = {
    val named = naming.applyTo(`enum`)
    ConfigWriter[String].contramap(named.getName)
  }

  implicit def enumReader[E](implicit e: EnumLike[E]): ConfigReader[E] = namedEnumReader[E](kebsConfigEnumNaming)
  implicit def enumWriter[E](implicit e: EnumLike[E]): ConfigWriter[E] = namedEnumWriter[E](kebsConfigEnumNaming)
}

trait KebsPureConfigValueEnums extends KebsPureConfigEnumsRequired {
  implicit def valueEnumReader[V, E <: ValueEnumLikeEntry[V]](implicit e: ValueEnumLike[V, E], reader: ConfigReader[V]): ConfigReader[E] =
    reader.emap(value => e.withValueOption(value).toRight(KebsPureConfigEnums.notOneOf(value, e.values.map(_.value))))
  implicit def valueEnumWriter[V, E <: ValueEnumLikeEntry[V]](implicit e: ValueEnumLike[V, E], writer: ConfigWriter[V]): ConfigWriter[E] =
    writer.contramap(_.value)
}

private[enums] object KebsPureConfigEnums {
  def notOneOf(value: Any, expected: Seq[Any]): CannotConvert =
    CannotConvert(value.toString, "a value of the enum", s"expected one of: ${expected.mkString(", ")}")
}
