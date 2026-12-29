package pl.iterators.kebs.core

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

class EnumDerivationScala2Tests extends AnyFunSuite with Matchers {
  import EnumDerivationTestDomain._

  // as with kebs-enumeratum on Scala 2
  test("a sealed type with an entryName and no companion with values is no enum") {
    implicitly[PickEnum[Tree]].chosen shouldBe "fallback"
    implicitly[PickEnum[Season]].chosen shouldBe "fallback"
    implicitly[PickEnum[Metal.Noble]].chosen shouldBe "fallback"
  }

  test("a sealed type inside a class, and one with an overloaded entryName, are enums") {
    val garden = new Garden
    implicitly[PickEnum[garden.Flower]].chosen shouldBe "enum"
    implicitly[PickEnum[Coin]].chosen shouldBe "enum"
  }
}
