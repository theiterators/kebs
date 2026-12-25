package pl.iterators.kebs.circe.formats

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.circe.enums.*

// on Scala 3 only: on Scala 2 assertDoesNotCompile does not see errors that are found after the typer
class CirceEnumMixingTests extends AnyFunSuite with Matchers {
  test("each enum trait compiles alone") {
    assertCompiles("object P extends KebsCirceEnums with KebsCirceValueEnums")
    assertCompiles("object P extends KebsCirceEnumsUppercase with KebsCirceValueEnums")
    assertCompiles("object P extends KebsCirceEnumsLowercase with KebsCirceValueEnums")
  }

  test("an enum trait and its variant, or two variants, do not mix") {
    assertDoesNotCompile("object P extends KebsCirceEnums with KebsCirceEnumsUppercase")
    assertDoesNotCompile("object P extends KebsCirceEnumsUppercase with KebsCirceEnums")
    assertDoesNotCompile("object P extends KebsCirceEnums with KebsCirceEnumsLowercase")
    assertDoesNotCompile("object P extends KebsCirceEnumsLowercase with KebsCirceEnums")
    assertDoesNotCompile("object P extends KebsCirceEnumsUppercase with KebsCirceEnumsLowercase")
  }
}
