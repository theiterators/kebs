package pl.iterators.kebs.enumtests

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.enums.EnumLike
import pl.iterators.kebs.enumtests.EnumsWithoutSupportTestDomain.Kebs2Domain

// On Scala 2 this is ambiguous, as it was in kebs 2: the package object of kebs-enum is in the implicit scope of such a type too.
class EnumsOfAnObjectWithKebsEnumScala3Tests extends AnyFunSuite with Matchers {
  test("an enum declared in an object that has KebsEnum is found through the trait, and once") {
    implicitly[EnumLike[Kebs2Domain.Signal.Value]].names shouldBe List("Red", "Green")
  }
}
