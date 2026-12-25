package pl.iterators.kebs.enums.internal

import pl.iterators.kebs.core.enums.{EnumLike, ValueEnumLike, ValueEnumLikeEntry}
import pl.iterators.kebs.core.macros.internal.EnumCasesMacrosImpl

private[enums] trait EnumMacrosImpl extends EnumCasesMacrosImpl { this: hearth.MacroCommons =>

  def enumCases[E: Type]: Expr[List[E]] =
    caseObjectsOf[E].getOrElse(
      Environment.reportErrorAndAbort(s"${Type[E].plainPrint} must be an enum whose cases are all objects (no parameters)")
    )

  // names are toString, as in kebs 2
  def deriveEnumLike[E: Type](cases: Expr[List[E]]): Expr[EnumLike[E]] =
    Expr.quote(EnumLike[E](Expr.splice(cases), (e: E) => e.toString))

  def deriveValueEnumLike[V: Type, E <: ValueEnumLikeEntry[V]: Type](cases: Expr[List[E]]): Expr[ValueEnumLike[V, E]] =
    Expr.quote(ValueEnumLike[V, E](Expr.splice(cases)))
}
