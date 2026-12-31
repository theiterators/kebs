package pl.iterators.kebs.pureconfig

import pl.iterators.kebs.core.instances.InstanceConverter
import pl.iterators.kebs.core.valueclasses.ValueClassLike
import pureconfig.error.UserValidationFailed
import pureconfig.{ConfigReader, ConfigWriter}

// value classes and types with a converter; enums come with KebsPureConfigEnums and KebsPureConfigValueEnums,
// and without them an enum does not compile
trait KebsPureConfig extends KebsPureConfigEnumsRequired {
  implicit def valueClassLikeReader[T, P](implicit valueClassLike: ValueClassLike[T, P], reader: ConfigReader[P]): ConfigReader[T] =
    reader.emap(valueClassLike.from(_).left.map(UserValidationFailed(_)))
  implicit def valueClassLikeWriter[T, P](implicit valueClassLike: ValueClassLike[T, P], writer: ConfigWriter[P]): ConfigWriter[T] =
    writer.contramap(valueClassLike.unapply)

  implicit def instanceConverterReader[T, V](implicit converter: InstanceConverter[T, V], reader: ConfigReader[V]): ConfigReader[T] =
    reader.emap(InstanceConverter.reading(converter)(_).left.map(UserValidationFailed(_)))
  implicit def instanceConverterWriter[T, V](implicit converter: InstanceConverter[T, V], writer: ConfigWriter[V]): ConfigWriter[T] =
    writer.contramap(converter.encode)
}
