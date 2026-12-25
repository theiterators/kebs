package pl.iterators.kebs.core.naming

import java.util.concurrent.ConcurrentHashMap

final case class Naming(transform: String => String) {
  // enum codecs rename on every encode; names are entry and field names, so the set is small (the cap guards against a
  // naming applied to arbitrary runtime strings)
  private val memo = new ConcurrentHashMap[String, String]

  def apply(name: String): String = {
    val cached = memo.get(name)
    if (cached ne null) cached
    else {
      val renamed = transform(name)
      if (memo.size < Naming.MemoLimit) memo.put(name, renamed)
      renamed
    }
  }

  def andThen(that: Naming): Naming = Naming(transform.andThen(that.transform))
}

object Naming {
  private val MemoLimit = 4096

  private val PASS_1 = """([A-Z\d]+)([A-Z][a-z])""".r
  private val PASS_2 = """([a-z\d])([A-Z])""".r

  val identity: Naming           = Naming(name => name)
  val snakeCase: Naming          = Naming(snakify)
  val screamingSnakeCase: Naming = Naming(name => PlatformCase.upper(snakify(name)))
  val kebabCase: Naming          = Naming(snakify(_).replace('_', '-'))
  val camelCase: Naming          = Naming(camelize)
  val pascalCase: Naming         = Naming(camelize(_).capitalize)
  val capitalized: Naming        = Naming(_.capitalize)
  val lowercase: Naming          = Naming(PlatformCase.lower)
  val uppercase: Naming          = Naming(PlatformCase.upper)

  def custom(f: String => String): Naming = Naming(f)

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
