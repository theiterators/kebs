package pl.iterators.kebs.core.enums

import scala.collection.immutable

trait EnumLike[T] {
  def values: immutable.Seq[T]
  def getName(e: T): String

  private lazy val allNames: immutable.Seq[String]       = values.map(getName)
  private lazy val namesByValue: Map[T, String]          = values.map(v => v -> getName(v)).toMap
  private lazy val valuesByName: Map[String, T]          = values.map(v => getName(v) -> v).toMap
  private lazy val valuesByFoldedName: Map[String, T]    = firstByKey(EnumLike.foldCase)
  private lazy val valuesByLowercaseName: Map[String, T] = firstByKey(EnumLike.lowercase)
  private lazy val valuesByUppercaseName: Map[String, T] = firstByKey(EnumLike.uppercase)
  private lazy val indices: Map[T, Int]                  = values.zipWithIndex.toMap

  def names: immutable.Seq[String]                         = allNames
  def valuesToNamesMap: Map[T, String]                     = namesByValue
  def getNamesToValuesMap: Map[String, T]                  = valuesByName
  def withNameOption(name: String): Option[T]              = valuesByName.get(name)
  def withNameUppercaseOnlyOption(name: String): Option[T] = valuesByUppercaseName.get(name)
  def withNameInsensitiveOption(name: String): Option[T]   = valuesByFoldedName.get(EnumLike.foldCase(name))
  def withNameLowercaseOnlyOption(name: String): Option[T] = valuesByLowercaseName.get(name)
  def withNameUppercaseOnly(name: String): T               =
    withNameUppercaseOnlyOption(name).getOrElse(throw new NoSuchElementException(buildNotFoundMessage(name)))
  def withNameLowercaseOnly(name: String): T =
    withNameLowercaseOnlyOption(name).getOrElse(throw new NoSuchElementException(buildNotFoundMessage(name)))
  def withName(name: String): T =
    withNameOption(name).getOrElse(throw new NoSuchElementException(buildNotFoundMessage(name)))
  def valueOf(name: String): T =
    withNameOption(name).getOrElse(throw new IllegalArgumentException(s"enum case not found: $name"))
  def valueOfIgnoreCase(name: String): T =
    withNameInsensitiveOption(name).getOrElse(throw new IllegalArgumentException(s"enum case not found: $name"))
  def withNameIgnoreCase(name: String): T =
    withNameInsensitiveOption(name).getOrElse(throw new NoSuchElementException(buildNotFoundMessage(name)))
  def withNameIgnoreCaseOption(name: String): Option[T] = withNameInsensitiveOption(name)
  def fromOrdinal(ordinal: Int): T = values.lift(ordinal).getOrElse(throw new NoSuchElementException(ordinal.toString))
  def indexOf(member: T): Int      = indices.getOrElse(member, -1)

  private def buildNotFoundMessage(name: String): String = s"$name should be one of ${names.mkString(", ")}"

  // declaration order, the first entry wins when two names map to the same key
  private def firstByKey(key: String => String): Map[String, T] =
    values.foldLeft(Map.empty[String, T]) { (acc, v) =>
      val k = key(getName(v))
      if (acc.contains(k)) acc else acc.updated(k, v)
    }
}

object EnumLike {
  def apply[T](entries: => immutable.Seq[T], name: T => String): EnumLike[T] = new EnumLike[T] {
    override lazy val values: immutable.Seq[T] = entries
    override def getName(e: T): String         = name(e)
  }

  // what equalsIgnoreCase compares, independent of the default locale
  private def foldCase(name: String): String = name.map(c => Character.toLowerCase(Character.toUpperCase(c)))

  // String's case mappings follow the default locale, Character's do not. String's still do the one-to-many ones and the
  // final sigma, which are the same in every locale
  private def lowercase(name: String): String =
    name.replace("\u0130", "i\u0307").map(c => if (c == '\u03a3') c else Character.toLowerCase(c)).toLowerCase
  private def uppercase(name: String): String = name.map(c => Character.toUpperCase(c)).toUpperCase
}
