package pl.iterators.kebs.core.enums

import scala.collection.immutable

trait ValueEnumLikeEntry[ValueType] {
  def value: ValueType
}

trait ValueEnumLike[ValueType, EntryType <: ValueEnumLikeEntry[ValueType]] {
  def values: immutable.Seq[EntryType]

  private lazy val entriesByValue: Map[ValueType, EntryType] = values.map(v => v.value -> v).toMap

  def getValuesToEntriesMap: Map[ValueType, EntryType] = entriesByValue
  def withValue(i: ValueType): EntryType               =
    withValueOption(i).getOrElse(throw new NoSuchElementException(unknownValueMessage(i)))
  def withValueOption(i: ValueType): Option[EntryType] = entriesByValue.get(i)
  def valueOf(value: ValueType): EntryType             =
    values.find(entry => value == entry.value).getOrElse(throw new IllegalArgumentException(s"enum case not found: $value"))
  def valueOfOption(value: ValueType): Option[EntryType] = entriesByValue.get(value)
  def fromOrdinal(ordinal: Int): EntryType = values.lift(ordinal).getOrElse(throw new NoSuchElementException(ordinal.toString))
  def indexOf(member: EntryType): Int      = values.indexOf(member)

  def unknownValueMessage(value: ValueType): String = s"$value is not a member of ${values.map(_.value).mkString(", ")}"
}

object ValueEnumLike extends ValueEnumLikeDerivation {
  def apply[ValueType, EntryType <: ValueEnumLikeEntry[ValueType]](
      entries: => immutable.Seq[EntryType]
  ): ValueEnumLike[ValueType, EntryType] = new ValueEnumLike[ValueType, EntryType] {
    override lazy val values: immutable.Seq[EntryType] = entries
  }
}
