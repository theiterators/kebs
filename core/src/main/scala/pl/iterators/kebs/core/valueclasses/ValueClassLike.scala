package pl.iterators.kebs.core.valueclasses

import scala.annotation.implicitNotFound
import scala.util.control.NonFatal

// an implicit macro that gives up is silent on both versions (Scala 3 only says it was stopped), hence the message
@implicitNotFound(
  "No ValueClassLike[${VC}, ${F1}]. Kebs derives one for a case class with exactly one field, of type ${F1}, that is marked as a value class (" + ValueClassLikeHints.mark + ") and has an apply or a constructor accessible here. " + ValueClassLikeHints.opaqueType + "Otherwise, define one in the type's companion"
)
final class ValueClassLike[VC, F1](val apply: F1 => VC, val unapply: VC => F1, validate: F1 => Either[String, VC]) {
  def this(apply: F1 => VC, unapply: VC => F1) = this(apply, unapply, (value: F1) => Right(apply(value)))

  /** Modules read values through `from`, so that a rejected value is their decoding error, not an exception: also when `apply` or
    * `validate` throws.
    */
  val from: F1 => Either[String, VC] = ValueClassLike.guarded(validate)
}

/** Derived in implicit scope, not where CaseClass1ToValueClass is imported: an instance in the type's companion is more specific and wins.
  */
object ValueClassLike extends ValueClassLikeCompat {
  private[kebs] def catching[A, B](f: A => B): A => Either[String, B] = guarded(a => Right(f(a)))

  private[core] def guarded[A, B](read: A => Either[String, B]): A => Either[String, B] =
    a =>
      try read(a)
      catch { case NonFatal(e) => Left(Option(e.getMessage).getOrElse(e.toString)) }
}

/** A single-field case class whose ValueClassLike kebs derives, so that modules treat it as its field. */
sealed trait ValueClass[VC]
object ValueClass extends ValueClassCompat {
  private object Marker extends ValueClass[Any]

  /** What `derived` returns once the type is checked. */
  def unchecked[VC]: ValueClass[VC] = Marker.asInstanceOf[ValueClass[VC]]
}

trait CaseClass1ToValueClass {
  implicit def everyValueClass[VC]: ValueClass[VC] = ValueClass.unchecked[VC]
}
@deprecated(
  "extend the trait CaseClass1ToValueClass in an object of your own and import that: the ready-made objects are removed in kebs 4",
  "3.0.0"
)
object CaseClass1ToValueClass extends CaseClass1ToValueClass
