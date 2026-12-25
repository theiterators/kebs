package pl.iterators.kebs.core.macros.internal

import scala.annotation.compileTimeOnly

// what an entry point returns to a root that is only finding out what it needs; never part of the generated code
object JsonPlaceholder {
  @compileTimeOnly("a kebs derivation left a placeholder behind; please report it at https://github.com/theiterators/kebs/issues")
  def apply[A](key: String): A = throw new IllegalStateException(s"No instance: $key")

  @compileTimeOnly(
    "Kebs cannot derive this inside another implicit search with this compiler. Define the instance outside it, as an implicit val with its type written out: with a derive method of the protocol (deriveEncoder, deriveFormat, deriveReads, deriveCodec and so on) if it has one, or by hand"
  )
  def unavailable[A]: A = throw new IllegalStateException("Not derived")
}
