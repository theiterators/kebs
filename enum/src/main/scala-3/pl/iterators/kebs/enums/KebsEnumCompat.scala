package pl.iterators.kebs.enums

import pl.iterators.kebs.core.enums.{EnumLike, EnumSupportMacros, EnumSupportTrait, ValueEnumLike, ValueEnumLikeEntry}
import pl.iterators.kebs.enums.internal.EnumMacrosImpl

import scala.deriving.Mirror
import scala.quoted.*

@deprecated(
  "kebs 3 finds enums without it. While it is in scope, only the enums of the support traits in scope are found: see \"Enums are found without a support trait\" in the migration guide before you take it out. The support traits of kebs 2 are removed in kebs 4",
  "3.0.0"
)
trait KebsEnum {
  implicit final def kebsEnumInScope: EnumSupportTrait.KebsEnum[Any]                                = EnumSupportTrait.KebsEnum
  inline implicit def kebsEnumScala[E <: scala.reflect.Enum](using m: Mirror.SumOf[E]): EnumLike[E] = ${ EnumMacros.enumLike[E] }
  // transparent: an abstract E (no Enumeration object to list) must skip the candidate instead of failing
  transparent inline implicit def enumScala[E <: Enumeration#Value]: EnumLike[E] = ${ EnumMacros.enumeration[E] }
}

@deprecated(
  "kebs 3 finds enums without it. While it is in scope, only the enums of the support traits in scope are found: see \"Enums are found without a support trait\" in the migration guide before you take it out. The support traits of kebs 2 are removed in kebs 4",
  "3.0.0"
)
trait KebsValueEnum {
  implicit final def kebsValueEnumInScope: EnumSupportTrait.KebsValueEnum[Any] = EnumSupportTrait.KebsValueEnum
  inline implicit def kebsValueEnumScala[V, E <: ValueEnumLikeEntry[V]](using m: Mirror.SumOf[E]): ValueEnumLike[V, E] = ${
    EnumMacros.valueEnumLike[V, E]
  }
}

final private[enums] class EnumMacros(q: Quotes) extends hearth.MacroCommonsScala3(using q), EnumMacrosImpl

private[enums] object EnumMacros {
  def enumLike[E: Type](using q: Quotes): Expr[EnumLike[E]] = {
    val macros = new EnumMacros(q)
    macros.deriveEnumLike[E](macros.enumCases[E])
  }

  // spliced from here: for a macro of another package the trait gets an accessor that Java reflection fails on
  def enumeration[E: Type](using q: Quotes): Expr[EnumLike[E]] = EnumSupportMacros.enumeration[E]

  def valueEnumLike[V: Type, E <: ValueEnumLikeEntry[V]: Type](using q: Quotes): Expr[ValueEnumLike[V, E]] = {
    val macros = new EnumMacros(q)
    macros.deriveValueEnumLike[V, E](macros.enumCases[E])
  }
}
