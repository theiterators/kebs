package pl.iterators.kebs.core.instances

import pl.iterators.kebs.core.valueclasses.ValueClassLike

import scala.reflect.{ClassTag, classTag}
import scala.util.control.NonFatal

trait InstanceConverter[Obj, Val] {
  def encode(obj: Obj): Val
  def decode(value: Val): Obj
  def decodeEither(value: Val): Either[String, Obj] = ValueClassLike.catching(decode)(value)
}
object InstanceConverter {
  // what modules read with: a decodeEither written by hand can throw
  private[kebs] def reading[Obj, Val](converter: InstanceConverter[Obj, Val]): Val => Either[String, Obj] =
    ValueClassLike.guarded(converter.decodeEither)

  private def errorMessage(clazz: String, value: String, formatOpt: Option[String]): String = {
    s"$clazz cannot be parsed from $value".concat(formatOpt.fold("")(format => s" - should be in format $format"))
  }

  final class DecodeErrorException(e: Throwable, msg: String) extends IllegalArgumentException(msg, e)

  def apply[Obj: ClassTag, Val](_encode: Obj => Val, _decode: Val => Obj, format: Option[String] = None): InstanceConverter[Obj, Val] = {
    new InstanceConverter[Obj, Val] {
      override def decode(value: Val): Obj =
        try {
          _decode(value)
        } catch {
          case NonFatal(e) =>
            throw new DecodeErrorException(e, errorMessage(classTag[Obj].runtimeClass.getName, value.toString, format))
        }

      override def encode(obj: Obj): Val = _encode(obj)
    }
  }
}
