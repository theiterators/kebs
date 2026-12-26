package pl.iterators.kebs.playjson

import pl.iterators.kebs.core.instances.InstanceConverter
import pl.iterators.kebs.core.json.{JsonConfig, NoneHandling}
import pl.iterators.kebs.core.valueclasses.ValueClassLike
import pl.iterators.kebs.core.naming.Naming
import play.api.libs.json._

/** All of KebsPlayJson but its implicit derivation: instances come from deriveReads, deriveWrites and deriveFormat. */
trait KebsPlayJsonSemiauto extends KebsPlayJsonDeriveCompat {
  // read through the protocol, not implicitly: another protocol imported in the same scope would make it ambiguous
  def kebsJsonConfig: JsonConfig = JsonConfig.default.withNoneHandling(NoneHandling.Omit)

  implicit def flatReads[T, A](implicit rep: ValueClassLike[T, A], reads: Reads[A]): Reads[T] = reads.flatMapResult { obj =>
    rep.from(obj).fold(JsError(_), JsSuccess(_))
  }
  implicit def flatWrites[T, B](implicit rep: ValueClassLike[T, B], writes: Writes[B]): Writes[T] =
    Writes((obj: T) => writes.writes(rep.unapply(obj)))

  implicit def instanceConverterReads[T, A](implicit rep: InstanceConverter[T, A], reads: Reads[A]): Reads[T] = reads.flatMapResult {
    obj =>
      InstanceConverter.reading(rep)(obj).fold(JsError(_), JsSuccess(_))

  }
  implicit def instanceConverterWrites[T, B](implicit rep: InstanceConverter[T, B], writes: Writes[B]): Writes[T] =
    Writes((obj: T) => writes.writes(rep.encode(obj)))
}

trait KebsPlayJson extends KebsPlayJsonSemiauto with KebsPlayJsonAutoCompat {
  // defined in a subclass of KebsPlayJsonAutoCompat, so that they win by owner
  implicit override def flatReads[T, A](implicit rep: ValueClassLike[T, A], reads: Reads[A]): Reads[T] =
    super.flatReads[T, A](rep, reads)
  implicit override def flatWrites[T, B](implicit rep: ValueClassLike[T, B], writes: Writes[B]): Writes[T] =
    super.flatWrites[T, B](rep, writes)
  implicit override def instanceConverterReads[T, A](implicit rep: InstanceConverter[T, A], reads: Reads[A]): Reads[T] =
    super.instanceConverterReads[T, A](rep, reads)
  implicit override def instanceConverterWrites[T, B](implicit rep: InstanceConverter[T, B], writes: Writes[B]): Writes[T] =
    super.instanceConverterWrites[T, B](rep, writes)
}

@deprecated(
  "extend KebsPlayJson and override kebsJsonConfig with super.kebsJsonConfig.withFieldNaming(Naming.snakeCase): the preset traits are removed in kebs 4",
  "3.0.0"
)
trait KebsPlayJsonSnakified extends KebsPlayJson {
  override def kebsJsonConfig: JsonConfig = super.kebsJsonConfig.withFieldNaming(Naming.snakeCase)
}
@deprecated(
  "extend KebsPlayJson and override kebsJsonConfig with super.kebsJsonConfig.withFieldNaming(Naming.capitalized): the preset traits are removed in kebs 4",
  "3.0.0"
)
trait KebsPlayJsonCapitalized extends KebsPlayJson {
  override def kebsJsonConfig: JsonConfig = super.kebsJsonConfig.withFieldNaming(Naming.capitalized)
}
