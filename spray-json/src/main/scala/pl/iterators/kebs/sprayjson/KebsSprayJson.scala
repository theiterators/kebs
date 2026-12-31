package pl.iterators.kebs.sprayjson

import pl.iterators.kebs.core.instances.InstanceConverter
import pl.iterators.kebs.core.json.{JsonConfig, NoneHandling}
import pl.iterators.kebs.core.valueclasses.ValueClassLike
import pl.iterators.kebs.core.naming.Naming
import spray.json.{deserializationError, DefaultJsonProtocol, JsValue, JsonFormat, NullOptions}

/** All of KebsSprayJson but its implicit derivation: formats come from deriveFormat. */
trait KebsSprayJsonSemiauto extends KebsSprayJsonDeriveCompat { self: DefaultJsonProtocol =>
  // read through the protocol, not implicitly: another protocol imported in the same scope would make it ambiguous
  def kebsJsonConfig: JsonConfig =
    JsonConfig.default.withNoneHandling(if (this.isInstanceOf[NullOptions]) NoneHandling.WriteNull else NoneHandling.Omit)

  implicit def jsonFlatFormat[T, A](implicit rep: ValueClassLike[T, A], baseJsonFormat: JsonFormat[A]): JsonFormat[T] = {
    val reader: JsValue => T = json => rep.from(baseJsonFormat.read(json)).fold(deserializationError(_), identity)
    val writer: T => JsValue = obj => baseJsonFormat.write(rep.unapply(obj))
    jsonFormat[T](reader, writer)
  }
  implicit def instanceConverterFormat[T, A](implicit rep: InstanceConverter[T, A], baseJsonFormat: JsonFormat[A]): JsonFormat[T] = {
    val reader: JsValue => T = json => InstanceConverter.reading(rep)(baseJsonFormat.read(json)).fold(deserializationError(_), identity)
    val writer: T => JsValue = obj => baseJsonFormat.write(rep.encode(obj))
    jsonFormat[T](reader, writer)
  }
}

trait KebsSprayJson extends KebsSprayJsonSemiauto with KebsSprayJsonAutoCompat { self: DefaultJsonProtocol =>
  // defined in a subclass of KebsSprayJsonAutoCompat, so that they win a JsonFormat request for a value class (as in kebs 2)
  implicit override def jsonFlatFormat[T, A](implicit rep: ValueClassLike[T, A], baseJsonFormat: JsonFormat[A]): JsonFormat[T] =
    super.jsonFlatFormat[T, A](rep, baseJsonFormat)
  implicit override def instanceConverterFormat[T, A](implicit
      rep: InstanceConverter[T, A],
      baseJsonFormat: JsonFormat[A]
  ): JsonFormat[T] =
    super.instanceConverterFormat[T, A](rep, baseJsonFormat)
}

@deprecated(
  "extend KebsSprayJson and override kebsJsonConfig with super.kebsJsonConfig.withFieldNaming(Naming.snakeCase): the preset traits are removed in kebs 4",
  "3.0.0"
)
trait KebsSprayJsonSnakified extends KebsSprayJson { self: DefaultJsonProtocol =>
  override def kebsJsonConfig: JsonConfig = super.kebsJsonConfig.withFieldNaming(Naming.snakeCase)
}
@deprecated(
  "extend KebsSprayJson and override kebsJsonConfig with super.kebsJsonConfig.withFieldNaming(Naming.capitalized): the preset traits are removed in kebs 4",
  "3.0.0"
)
trait KebsSprayJsonCapitalized extends KebsSprayJson { self: DefaultJsonProtocol =>
  override def kebsJsonConfig: JsonConfig = super.kebsJsonConfig.withFieldNaming(Naming.capitalized)
}
