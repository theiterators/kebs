package pl.iterators.kebs.enumeratum

import enumeratum.EnumEntry
import enumeratum.values.ValueEnumEntry
import pl.iterators.kebs.core.enums.{EnumLike, EnumSupportTrait, ValueEnumLike, ValueEnumLikeEntry}
import pl.iterators.kebs.enumeratum.internal.EnumeratumMacrosImpl

import scala.deriving.Mirror
import scala.quoted.*

// selected via the Mirror, so never abort: without an Enum companion the case objects are listed (kebs 2 behaviour)
@deprecated(
  "kebs 3 finds enums without it. While it is in scope, only the enums of the support traits in scope are found: see \"Enums are found without a support trait\" in the migration guide before you take it out. The support traits of kebs 2 are removed in kebs 4",
  "3.0.0"
)
trait KebsEnumeratum {
  implicit final def kebsEnumeratumInScope: EnumSupportTrait.KebsEnumeratum[Any]                    = EnumSupportTrait.KebsEnumeratum
  inline implicit def enumLikeFromEnumeratum[E <: EnumEntry](using m: Mirror.SumOf[E]): EnumLike[E] = ${ EnumeratumMacros.enumLike[E] }
}

@deprecated(
  "kebs 3 finds enums without it. While it is in scope, only the enums of the support traits in scope are found: see \"Enums are found without a support trait\" in the migration guide before you take it out. The support traits of kebs 2 are removed in kebs 4",
  "3.0.0"
)
trait KebsValueEnumeratum {
  implicit final def kebsValueEnumeratumInScope: EnumSupportTrait.KebsValueEnumeratum[Any] = EnumSupportTrait.KebsValueEnumeratum
  inline implicit def valueEnumLikeFromEnumeratum[V, E <: ValueEnumEntry[V] & ValueEnumLikeEntry[V]](using
      m: Mirror.SumOf[E]
  ): ValueEnumLike[V, E] = ${ EnumeratumMacros.valueEnumLike[V, E] }
}

final private[enumeratum] class EnumeratumMacros(q: Quotes) extends hearth.MacroCommonsScala3(using q), EnumeratumMacrosImpl

private[enumeratum] object EnumeratumMacros {
  def enumLike[E <: EnumEntry: Type](using q: Quotes): Expr[EnumLike[E]] = {
    val macros = new EnumeratumMacros(q)
    macros.deriveEnumLike[E](macros.enumeratumEntries[E](macros.caseObjectsOf[E]))
  }

  def valueEnumLike[V: Type, E <: ValueEnumEntry[V] & ValueEnumLikeEntry[V]: Type](using q: Quotes): Expr[ValueEnumLike[V, E]] = {
    val macros = new EnumeratumMacros(q)
    macros.deriveValueEnumLike[V, E](macros.enumeratumEntries[E](macros.caseObjectsOf[E]))
  }
}
