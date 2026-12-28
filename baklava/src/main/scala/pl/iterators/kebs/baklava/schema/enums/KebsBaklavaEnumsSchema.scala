package pl.iterators.kebs.baklava.schema.enums

import pl.iterators.baklava.{Schema, SchemaType}
import pl.iterators.kebs.core.enums.{EnumLike, EnumNaming, ValueEnumLike, ValueEnumLikeEntry}

import scala.reflect.ClassTag

trait KebsBaklavaEnumsSchemaBase extends _root_.pl.iterators.kebs.core.enums.KebsSchemaEnumNaming {
  def namedEnumSchema[T](`enum`: EnumLike[T], naming: EnumNaming)(implicit cls: ClassTag[T]): Schema[T] = {
    val names = naming.applyTo(`enum`).names.toSet
    new Schema[T] {
      val className: String                  = cls.runtimeClass.getName
      val `type`: SchemaType                 = SchemaType.StringType
      val format: Option[String]             = None
      val properties: Map[String, Schema[?]] = Map.empty
      val items: Option[Schema[?]]           = None
      val `enum`: Option[Set[String]]        = Some(names)
      val required: Boolean                  = true
      val additionalProperties: Boolean      = false
      val default: Option[T]                 = None
      val description: Option[String]        = None
    }
  }

  implicit def enumLikeSchema[T](implicit enumLike: EnumLike[T], cls: ClassTag[T]): Schema[T] =
    namedEnumSchema(enumLike, kebsSchemaEnumNaming)
}

trait KebsBaklavaEnumsSchema extends KebsBaklavaEnumsSchemaBase

@deprecated(
  "extend KebsBaklavaEnumsSchema and override kebsSchemaEnumNaming with EnumNaming.uppercase: the preset traits are removed in kebs 4",
  "3.0.0"
)
trait KebsBaklavaEnumsUppercaseSchema extends KebsBaklavaEnumsSchemaBase {
  override def kebsSchemaEnumNaming: EnumNaming = EnumNaming.uppercase
}

@deprecated(
  "extend KebsBaklavaEnumsSchema and override kebsSchemaEnumNaming with EnumNaming.lowercase: the preset traits are removed in kebs 4",
  "3.0.0"
)
trait KebsBaklavaEnumsLowercaseSchema extends KebsBaklavaEnumsSchemaBase {
  override def kebsSchemaEnumNaming: EnumNaming = EnumNaming.lowercase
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
