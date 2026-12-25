package pl.iterators.kebs.core.macros.namingconventions

import pl.iterators.kebs.core.naming.Naming

@deprecated("Use Naming.snakeCase", "3.0.0")
object SnakifyVariant {
  def snakify(word: String): String = Naming.snakeCase(word)
}

@deprecated("Use Naming.capitalized", "3.0.0")
object CapitalizeVariant {
  def capitalize(word: String): String = Naming.capitalized(word)
}
