package pl.iterators.kebs.enums

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

// users hide and call them by name, so the names are the same on both Scala versions
class ImplicitNamesTests extends AnyFunSuite with Matchers {
  import DeclarationOrderTestDomain._

  test("enumScala gives the EnumLike of a scala.Enumeration") {
    KebsEnumNames.enumScala[Weekday.Value].values shouldBe Weekday.values.toList
  }

  test("kebsValueEnumScala gives the ValueEnumLike of a value enum") {
    KebsEnumNames.kebsValueEnumScala[Int, Step].withValue(10) shouldBe Alpha
  }
}

object KebsEnumNames extends KebsEnum with KebsValueEnum
