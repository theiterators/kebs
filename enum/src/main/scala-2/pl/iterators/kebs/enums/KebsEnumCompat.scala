package pl.iterators.kebs.enums

import pl.iterators.kebs.core.enums.{EnumLike, EnumSupportMacros, EnumSupportTrait, ValueEnumLike, ValueEnumLikeEntry}
import pl.iterators.kebs.enums.internal.EnumMacrosImpl

import scala.language.experimental.macros
import scala.reflect.macros.blackbox

trait KebsEnum {
  implicit final def kebsEnumInScope: EnumSupportTrait.KebsEnum[Any] = EnumSupportTrait.KebsEnum
  implicit def enumScala[E <: Enumeration#Value]: EnumLike[E] = macro EnumSupportMacros.enumerationImpl[E]
}

trait KebsValueEnum {
  implicit final def kebsValueEnumInScope: EnumSupportTrait.KebsValueEnum[Any] = EnumSupportTrait.KebsValueEnum
  // the evidence is what lets Scala 2 infer V in codecs shaped like valueEnumCodec[V, E <: ValueEnumLikeEntry[V]]
  // format: off
  implicit def kebsValueEnumScala[V, E <: ValueEnumLikeEntry[V]](implicit ev: E <:< ValueEnumLikeEntry[V]): ValueEnumLike[V, E] = macro EnumMacros.valueEnumLikeImpl[V, E]
  // format: on
}

// an abort only skips the implicit candidate
final private[enums] class EnumMacros(val c: blackbox.Context) extends hearth.MacroCommonsScala2 with EnumMacrosImpl {
  def valueEnumLikeImpl[V: c.WeakTypeTag, E <: ValueEnumLikeEntry[V]: c.WeakTypeTag](
      ev: c.Expr[E <:< ValueEnumLikeEntry[V]]
  ): c.Expr[ValueEnumLike[V, E]] = deriveValueEnumLike[V, E](enumCases[E])
}
