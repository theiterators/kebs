package pl.iterators.kebs.pureconfig

import pl.iterators.kebs.core.enums.{EnumLike, EnumNaming, ValueEnumLike, ValueEnumLikeEntry}
import pl.iterators.kebs.core.instances.InstanceConverter
import pl.iterators.kebs.core.valueclasses.ValueClassLike
import pureconfig.error.{CannotConvert, UserValidationFailed}
import pureconfig.{ConfigReader, ConfigWriter}

trait KebsPureConfig extends _root_.pl.iterators.kebs.core.enums.KebsEnumNaming {
  implicit def valueClassLikeReader[T, P](implicit valueClassLike: ValueClassLike[T, P], reader: ConfigReader[P]): ConfigReader[T] =
    reader.emap(valueClassLike.from(_).left.map(UserValidationFailed(_)))
  implicit def valueClassLikeWriter[T, P](implicit valueClassLike: ValueClassLike[T, P], writer: ConfigWriter[P]): ConfigWriter[T] =
    writer.contramap(valueClassLike.unapply)

  implicit def instanceConverterReader[T, V](implicit converter: InstanceConverter[T, V], reader: ConfigReader[V]): ConfigReader[T] =
    reader.emap(InstanceConverter.reading(converter)(_).left.map(UserValidationFailed(_)))
  implicit def instanceConverterWriter[T, V](implicit converter: InstanceConverter[T, V], writer: ConfigWriter[V]): ConfigWriter[T] =
    writer.contramap(converter.encode)

  def namedEnumReader[E](`enum`: EnumLike[E], naming: EnumNaming): ConfigReader[E] = {
    val named = naming.applyTo(`enum`)
    ConfigReader[String].emap(name => naming.lookup(named, name).toRight(notOneOf(name, named.names)))
  }
  def namedEnumWriter[E](`enum`: EnumLike[E], naming: EnumNaming): ConfigWriter[E] = {
    val named = naming.applyTo(`enum`)
    ConfigWriter[String].contramap(named.getName)
  }

  implicit def enumReader[E](implicit e: EnumLike[E]): ConfigReader[E] = namedEnumReader(e, kebsEnumNaming)
  implicit def enumWriter[E](implicit e: EnumLike[E]): ConfigWriter[E] = namedEnumWriter(e, kebsEnumNaming)

  implicit def valueEnumReader[V, E <: ValueEnumLikeEntry[V]](implicit e: ValueEnumLike[V, E], reader: ConfigReader[V]): ConfigReader[E] =
    reader.emap(value => e.withValueOption(value).toRight(notOneOf(value, e.values.map(_.value))))
  implicit def valueEnumWriter[V, E <: ValueEnumLikeEntry[V]](implicit e: ValueEnumLike[V, E], writer: ConfigWriter[V]): ConfigWriter[E] =
    writer.contramap(_.value)

  private def notOneOf(value: Any, expected: Seq[Any]): CannotConvert =
    CannotConvert(value.toString, "a value of the enum", s"expected one of: ${expected.mkString(", ")}")
}
