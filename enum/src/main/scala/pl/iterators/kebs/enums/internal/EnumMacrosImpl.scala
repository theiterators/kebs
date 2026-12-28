package pl.iterators.kebs.enums.internal

import pl.iterators.kebs.core.enums.{EnumLike, ValueEnumLike, ValueEnumLikeEntry}
import pl.iterators.kebs.core.macros.internal.EnumSupportMacrosImpl

private[enums] trait EnumMacrosImpl extends EnumSupportMacrosImpl { this: hearth.MacroCommons =>

  def enumCases[E: Type]: Expr[List[E]] = casesOf[E]

  def deriveEnumLike[E: Type](cases: Expr[List[E]]): Expr[EnumLike[E]] = enumLikeOf[E](cases, byToString[E])

  def deriveValueEnumLike[V: Type, E <: ValueEnumLikeEntry[V]: Type](cases: Expr[List[E]]): Expr[ValueEnumLike[V, E]] =
    valueEnumLikeOf[V, E](cases)
}
