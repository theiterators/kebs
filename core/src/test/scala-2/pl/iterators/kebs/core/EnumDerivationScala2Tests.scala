package pl.iterators.kebs.core

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

class EnumDerivationScala2Tests extends AnyFunSuite with Matchers {
  import EnumDerivationTestDomain._

  // as with kebs-enumeratum on Scala 2
  test("a sealed type with an entryName and no companion with values is no enum") {
    implicitly[PickEnum[Tree]].chosen shouldBe "fallback"
  }
}
