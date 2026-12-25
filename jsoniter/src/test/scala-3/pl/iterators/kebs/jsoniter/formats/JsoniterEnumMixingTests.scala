package pl.iterators.kebs.jsoniter.formats

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.jsoniter.enums.*

// on Scala 3 only: on Scala 2 assertDoesNotCompile does not see errors that are found after the typer
class JsoniterEnumMixingTests extends AnyFunSuite with Matchers {
  test("each enum trait compiles alone") {
    assertCompiles("object P extends KebsJsoniterEnums with KebsJsoniterValueEnums")
    assertCompiles("object P extends KebsJsoniterEnumsUppercase with KebsJsoniterValueEnums")
    assertCompiles("object P extends KebsJsoniterEnumsLowercase with KebsJsoniterValueEnums")
  }

  test("an enum trait and its variant, or two variants, do not mix") {
    assertDoesNotCompile("object P extends KebsJsoniterEnums with KebsJsoniterEnumsUppercase")
    assertDoesNotCompile("object P extends KebsJsoniterEnumsUppercase with KebsJsoniterEnums")
    assertDoesNotCompile("object P extends KebsJsoniterEnums with KebsJsoniterEnumsLowercase")
    assertDoesNotCompile("object P extends KebsJsoniterEnumsLowercase with KebsJsoniterEnums")
    assertDoesNotCompile("object P extends KebsJsoniterEnumsUppercase with KebsJsoniterEnumsLowercase")
  }
}
