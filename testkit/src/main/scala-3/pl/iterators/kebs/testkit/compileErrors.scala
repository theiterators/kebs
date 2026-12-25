package pl.iterators.kebs.testkit

import scala.compiletime.testing.typeCheckErrors

object compileErrors {
  inline def apply(inline code: String): List[String] = typeCheckErrors(code).map(_.message)
}
