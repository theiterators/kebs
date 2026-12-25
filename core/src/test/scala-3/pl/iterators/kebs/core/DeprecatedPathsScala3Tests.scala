package pl.iterators.kebs.core

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

import scala.annotation.nowarn

@nowarn("cat=deprecation")
object DeprecatedPathsScala3Domain {
  final case class Token(value: String) derives macros.ValueClass
}

class DeprecatedPathsScala3Tests extends AnyFunSuite with Matchers {
  import DeprecatedPathsScala3Domain.*

  test("derives ValueClass through core.macros") {
    summon[valueclasses.ValueClassLike[Token, String]].apply("t") shouldBe Token("t")
  }
}
