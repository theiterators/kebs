package pl.iterators.kebs.scalacheck.internal

import org.scalacheck.Arbitrary
import pl.iterators.kebs.scalacheck.KebsArbitraryMacros

import scala.language.experimental.macros

// called by the code the entry point generates
object LocalArbitraries {
  def level[T](recursive: String): Arbitrary[T] = macro KebsArbitraryMacros.level[T]
}
