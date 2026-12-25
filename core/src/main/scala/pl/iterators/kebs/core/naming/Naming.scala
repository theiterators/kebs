package pl.iterators.kebs.core.naming

import java.util.concurrent.ConcurrentHashMap

final class Naming private (label: String, rename: String => String) {
  // a derived codec is built wherever it is summoned, and renames then; names are entry and field names, so the set is
  // small (the cap guards against a naming applied to arbitrary runtime strings)
  private val memo = new ConcurrentHashMap[String, String]

  def apply(name: String): String = {
    val cached = memo.get(name)
    if (cached ne null) cached
    else {
      val renamed = rename(name)
      if (memo.size < Naming.MemoLimit) memo.put(name, renamed)
      renamed
    }
  }

  def andThen(that: Naming): Naming = new Naming(s"$label.andThen($that)", name => that(rename(name)))

  override def toString: String = label
}

object Naming {
  private val MemoLimit = 4096

  private val PASS_1 = """([A-Z\d]+)([A-Z][a-z])""".r
  private val PASS_2 = """([a-z\d])([A-Z])""".r

  val identity: Naming           = named("identity")(name => name)
  val snakeCase: Naming          = named("snakeCase")(snakify)
  val screamingSnakeCase: Naming = named("screamingSnakeCase")(name => PlatformCase.upper(snakify(name)))
  val kebabCase: Naming          = named("kebabCase")(snakify(_).replace('_', '-'))
  val camelCase: Naming          = named("camelCase")(camelize)
  val pascalCase: Naming         = named("pascalCase")(camelize(_).capitalize)
  val capitalized: Naming        = named("capitalized")(_.capitalize)
  val lowercase: Naming          = named("lowercase")(PlatformCase.lower)
  val uppercase: Naming          = named("uppercase")(PlatformCase.upper)

  def custom(f: String => String): Naming = named("custom")(f)

  private def named(name: String)(rename: String => String): Naming = new Naming(s"Naming.$name", rename)

  private def isCamelCased(name: String): Boolean = name.exists(ch => ch == '-' || ch.isUpper)

  private def snakify(name: String): String =
    if (!isCamelCased(name)) name
    else {
      val afterPass1 = PASS_1.replaceAllIn(name, "$1_$2")
      val afterPass2 = PASS_2.replaceAllIn(afterPass1, "$1_$2")

      PlatformCase.lower(afterPass2.replace('-', '_'))
    }

  private def camelize(name: String): String =
    snakify(name).split('_').filter(_.nonEmpty).toList match {
      case first :: rest => (first :: rest.map(_.capitalize)).mkString
      case Nil           => name
    }
}
