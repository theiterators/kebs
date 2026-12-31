package pl.iterators.kebs.core.enums

import pl.iterators.kebs.core.naming.PlatformCase

import scala.collection.immutable

trait EnumLike[T] {
  def values: immutable.Seq[T]
  def getName(e: T): String

  private lazy val allNames: immutable.Seq[String]       = values.map(getName)
  private lazy val namesByValue: Map[T, String]          = values.map(v => v -> getName(v)).toMap
  private lazy val valuesByName: Map[String, T]          = values.map(v => getName(v) -> v).toMap
  private lazy val valuesByFoldedName: Map[String, T]    = firstByKey(EnumLike.foldCase)
  private lazy val valuesByLowercaseName: Map[String, T] = firstByKey(PlatformCase.lower)
  private lazy val valuesByUppercaseName: Map[String, T] = firstByKey(PlatformCase.upper)
  private lazy val indices: Map[T, Int]                  = values.zipWithIndex.toMap

  def names: immutable.Seq[String]                         = allNames
  def valuesToNamesMap: Map[T, String]                     = namesByValue
  def getNamesToValuesMap: Map[String, T]                  = valuesByName
  def withNameOption(name: String): Option[T]              = valuesByName.get(name)
  def withNameUppercaseOnlyOption(name: String): Option[T] = valuesByUppercaseName.get(name)
  def withNameInsensitiveOption(name: String): Option[T]   = valuesByFoldedName.get(EnumLike.foldCase(name))
  def withNameLowercaseOnlyOption(name: String): Option[T] = valuesByLowercaseName.get(name)
  def withNameUppercaseOnly(name: String): T               =
    withNameUppercaseOnlyOption(name).getOrElse(throw new NoSuchElementException(unknownNameMessage(name)))
  def withNameLowercaseOnly(name: String): T =
    withNameLowercaseOnlyOption(name).getOrElse(throw new NoSuchElementException(unknownNameMessage(name)))
  def withName(name: String): T =
    withNameOption(name).getOrElse(throw new NoSuchElementException(unknownNameMessage(name)))
  def valueOf(name: String): T =
    withNameOption(name).getOrElse(throw new IllegalArgumentException(s"enum case not found: $name"))
  def valueOfIgnoreCase(name: String): T =
    withNameInsensitiveOption(name).getOrElse(throw new IllegalArgumentException(s"enum case not found: $name"))
  def withNameIgnoreCase(name: String): T =
    withNameInsensitiveOption(name).getOrElse(throw new NoSuchElementException(unknownNameMessage(name)))
  def withNameIgnoreCaseOption(name: String): Option[T] = withNameInsensitiveOption(name)
  def fromOrdinal(ordinal: Int): T = values.lift(ordinal).getOrElse(throw new NoSuchElementException(ordinal.toString))
  def indexOf(member: T): Int      = indices.getOrElse(member, -1)

  /** The wording of every integration for a name that no entry has. */
  def unknownNameMessage(name: String): String = s"$name should be one of ${names.mkString(", ")}"

  // declaration order, the first entry wins when two names map to the same key
  private def firstByKey(key: String => String): Map[String, T] =
    values.foldLeft(Map.empty[String, T]) { (acc, v) =>
      val k = key(getName(v))
      if (acc.contains(k)) acc else acc.updated(k, v)
    }
}

object EnumLike extends EnumLikeDerivation {
  def apply[T](entries: => immutable.Seq[T], name: T => String): EnumLike[T] = new EnumLike[T] {
    override lazy val values: immutable.Seq[T] = entries
    override def getName(e: T): String         = name(e)
  }

  // what equalsIgnoreCase compares, independent of the default locale
  private def foldCase(name: String): String = name.map(c => Character.toLowerCase(Character.toUpperCase(c)))
}
