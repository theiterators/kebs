package pl.iterators.kebs.core.macros.internal

import scala.annotation.compileTimeOnly

// what an entry point returns to a root that is only finding out what it needs; never part of the generated code
object JsonPlaceholder {
  @compileTimeOnly("a kebs derivation left a placeholder behind; please report it at https://github.com/theiterators/kebs/issues")
  def apply[A](key: String): A = throw new IllegalStateException(s"No instance: $key")

  @compileTimeOnly(
    "kebs cannot derive this inside another implicit search with this compiler; define the instance outside it, as an implicit val with its type written out and the derive method of the module: implicit val codec: JsonValueCodec[A] = deriveCodec[A]"
  )
  def unavailable[A]: A = throw new IllegalStateException("Not derived")
}
