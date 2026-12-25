package pl.iterators.kebs.baklava.schema.enums

import pl.iterators.baklava.{Schema, SchemaType}
import pl.iterators.kebs.core.enums.{EnumLike, EnumNaming, ValueEnumLike, ValueEnumLikeEntry}

import scala.reflect.ClassTag

trait KebsBaklavaEnumsSchemaBase {
  protected def namedEnumSchema[T](enumLike: EnumLike[T], naming: EnumNaming)(implicit cls: ClassTag[T]): Schema[T] =
    new Schema[T] {
      val className: String                  = cls.runtimeClass.getName
      val `type`: SchemaType                 = SchemaType.StringType
      val format: Option[String]             = None
      val properties: Map[String, Schema[?]] = Map.empty
      val items: Option[Schema[?]]           = None
      val `enum`: Option[Set[String]]        = Some(naming.applyTo(enumLike).names.toSet)
      val required: Boolean                  = true
      val additionalProperties: Boolean      = false
      val default: Option[T]                 = None
      val description: Option[String]        = None
    }
}

trait KebsBaklavaEnumsSchema extends KebsBaklavaEnumsSchemaBase {
  // mixing the base trait with one of its presets must not compile (it would silently pick one of them)
  protected def kebsBaklavaEnumsSchema: Unit = ()

  implicit def enumLikeSchema[T](implicit enumLike: EnumLike[T], naming: EnumNaming, cls: ClassTag[T]): Schema[T] =
    namedEnumSchema(enumLike, naming)
}

trait KebsBaklavaEnumsUppercaseSchema extends KebsBaklavaEnumsSchemaBase {
  protected def kebsBaklavaEnumsSchema: Unit = ()

  implicit def enumLikeSchema[T](implicit enumLike: EnumLike[T], cls: ClassTag[T]): Schema[T] =
    namedEnumSchema(enumLike, EnumNaming.uppercase)
}

trait KebsBaklavaEnumsLowercaseSchema extends KebsBaklavaEnumsSchemaBase {
  protected def kebsBaklavaEnumsSchema: Unit = ()

  implicit def enumLikeSchema[T](implicit enumLike: EnumLike[T], cls: ClassTag[T]): Schema[T] =
    namedEnumSchema(enumLike, EnumNaming.lowercase)
}

trait KebsBaklavaValueEnumsSchema {
  implicit def valueEnumLikeSchema[V, E <: ValueEnumLikeEntry[V]](implicit
      valueEnumLike: ValueEnumLike[V, E],
      schema: Schema[V],
      cls: ClassTag[E]
  ): Schema[E] = {
    new Schema[E] {
      val className: String                  = cls.runtimeClass.getName
      val `type`: SchemaType                 = schema.`type`
      val format: Option[String]             = schema.format
      val properties: Map[String, Schema[?]] = schema.properties
      val items: Option[Schema[?]]           = schema.items
      val `enum`: Option[Set[String]]        = Some(valueEnumLike.values.map(_.value.toString).toSet)
      val required: Boolean                  = schema.required
      val additionalProperties: Boolean      = schema.additionalProperties
      override val nullable: Boolean         = schema.nullable
      val default: Option[E]                 = None
      val description: Option[String]        = schema.description
    }
  }
}
