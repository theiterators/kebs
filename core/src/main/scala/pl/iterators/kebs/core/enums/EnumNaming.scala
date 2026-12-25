package pl.iterators.kebs.core.enums

import pl.iterators.kebs.core.naming.Naming

// the implicit default lives in a supertype's companion, so `import EnumNaming._` cannot make it ambiguous
sealed abstract class EnumNamingDefaults
object EnumNamingDefaults {
  // a def: a val would make the two objects initialise each other
  implicit def default: EnumNaming = EnumNaming.default
}

final class EnumNaming private (val naming: Naming, val caseInsensitive: Boolean) extends EnumNamingDefaults {
  def applyTo[E](enumLike: EnumLike[E]): EnumLike[E] =
    if (naming eq Naming.identity) enumLike
    else {
      def rename(entry: E): String = naming(enumLike.getName(entry))
      lazy val names               = enumLike.values.map(entry => entry -> rename(entry)).toMap
      // an EnumLike's `values` may leave an entry out
      EnumLike[E](enumLike.values, entry => names.getOrElse(entry, rename(entry)))
    }

  // an exact match first: names that differ only in case must not resolve to another entry
  def lookup[E](named: EnumLike[E], name: String): Option[E] =
    named.withNameOption(name) match {
      case None if caseInsensitive => named.withNameInsensitiveOption(name)
      case exact                   => exact
    }

  def lookupOrThrow[E](named: EnumLike[E], name: String): E =
    lookup(named, name).getOrElse(throw new NoSuchElementException(s"$name should be one of ${named.names.mkString(", ")}"))

  override def toString: String = s"EnumNaming($naming, caseInsensitive = $caseInsensitive)"
}

object EnumNaming {
  def apply(naming: Naming, caseInsensitive: Boolean = true): EnumNaming = new EnumNaming(naming, caseInsensitive)

  val default: EnumNaming            = EnumNaming(Naming.identity)
  val uppercase: EnumNaming          = EnumNaming(Naming.uppercase)
  val lowercase: EnumNaming          = EnumNaming(Naming.lowercase)
  val snakeCase: EnumNaming          = EnumNaming(Naming.snakeCase)
  val screamingSnakeCase: EnumNaming = EnumNaming(Naming.screamingSnakeCase)
  val kebabCase: EnumNaming          = EnumNaming(Naming.kebabCase)
}
