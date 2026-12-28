package pl.iterators.kebs.enumeratum.internal

import enumeratum.EnumEntry
import pl.iterators.kebs.core.enums.{EnumLike, ValueEnumLike, ValueEnumLikeEntry}
import pl.iterators.kebs.core.macros.internal.EnumSupportMacrosImpl

private[enumeratum] trait EnumeratumMacrosImpl extends EnumSupportMacrosImpl { this: hearth.MacroCommons =>

  def enumeratumEntries[E: Type](fallback: Option[Expr[List[E]]]): Expr[List[E]] =
    entriesOf[E](fallback, s"${Type[E].plainPrint} has no companion object extending enumeratum.Enum or ValueEnum")

  def deriveEnumLike[E: Type](entries: Expr[List[E]]): Expr[EnumLike[E]] = {
    implicit val EnumEntryType: Type[EnumEntry] = Type.of[EnumEntry]
    Expr.quote {
      EnumLike[E](Expr.splice(entries), (e: E) => Expr.splice(Expr.quote(e).upcast[EnumEntry]).entryName)
    }
  }

  def deriveValueEnumLike[V: Type, E <: ValueEnumLikeEntry[V]: Type](entries: Expr[List[E]]): Expr[ValueEnumLike[V, E]] =
    valueEnumLikeOf[V, E](entries)
}
