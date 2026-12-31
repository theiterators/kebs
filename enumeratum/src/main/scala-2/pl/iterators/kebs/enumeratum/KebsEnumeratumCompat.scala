package pl.iterators.kebs.enumeratum

import enumeratum.EnumEntry
import enumeratum.values.ValueEnumEntry
import pl.iterators.kebs.core.enums.{EnumLike, EnumSupportTrait, ValueEnumLike, ValueEnumLikeEntry}
import pl.iterators.kebs.enumeratum.internal.EnumeratumMacrosImpl

import scala.language.experimental.macros
import scala.reflect.macros.blackbox

trait KebsEnumeratum {
  implicit final def kebsEnumeratumInScope: EnumSupportTrait.KebsEnumeratum[Any] = EnumSupportTrait.KebsEnumeratum
  implicit def enumLikeFromEnumeratum[E <: EnumEntry]: EnumLike[E] = macro EnumeratumMacros.enumLikeImpl[E]
}

trait KebsValueEnumeratum {
  implicit final def kebsValueEnumeratumInScope: EnumSupportTrait.KebsValueEnumeratum[Any] = EnumSupportTrait.KebsValueEnumeratum
  // the evidence is what lets Scala 2 infer V in codecs shaped like valueEnumCodec[V, E <: ValueEnumLikeEntry[V]]
  // format: off
  implicit def valueEnumLikeFromEnumeratum[V, E <: ValueEnumEntry[V] with ValueEnumLikeEntry[V]](implicit ev: E <:< ValueEnumLikeEntry[V]): ValueEnumLike[V, E] = macro EnumeratumMacros.valueEnumLikeImpl[V, E]
  // format: on
}

// an abort (e.g. no Enum companion) only skips this implicit candidate
final private[enumeratum] class EnumeratumMacros(val c: blackbox.Context) extends hearth.MacroCommonsScala2 with EnumeratumMacrosImpl {
  def enumLikeImpl[E <: EnumEntry: c.WeakTypeTag]: c.Expr[EnumLike[E]] = deriveEnumLike[E](enumeratumEntries[E](None))

  def valueEnumLikeImpl[V: c.WeakTypeTag, E <: ValueEnumEntry[V] with ValueEnumLikeEntry[V]: c.WeakTypeTag](
      ev: c.Expr[E <:< ValueEnumLikeEntry[V]]
  ): c.Expr[ValueEnumLike[V, E]] = deriveValueEnumLike[V, E](enumeratumEntries[E](None))
}
