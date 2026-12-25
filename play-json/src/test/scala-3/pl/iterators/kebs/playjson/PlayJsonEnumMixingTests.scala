package pl.iterators.kebs.playjson

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.playjson.enums.*

// on Scala 3 only: on Scala 2 assertDoesNotCompile does not see errors that are found after the typer
class PlayJsonEnumMixingTests extends AnyFunSuite with Matchers {
  test("each enum trait compiles alone") {
    assertCompiles("object P extends KebsPlayJsonEnums with KebsPlayJsonValueEnums")
    assertCompiles("object P extends KebsPlayJsonEnumsUppercase with KebsPlayJsonValueEnums")
    assertCompiles("object P extends KebsPlayJsonEnumsLowercase with KebsPlayJsonValueEnums")
  }

  test("an enum trait and its variant, or two variants, do not mix") {
    assertDoesNotCompile("object P extends KebsPlayJsonEnums with KebsPlayJsonEnumsUppercase")
    assertDoesNotCompile("object P extends KebsPlayJsonEnumsUppercase with KebsPlayJsonEnums")
    assertDoesNotCompile("object P extends KebsPlayJsonEnums with KebsPlayJsonEnumsLowercase")
    assertDoesNotCompile("object P extends KebsPlayJsonEnumsLowercase with KebsPlayJsonEnums")
    assertDoesNotCompile("object P extends KebsPlayJsonEnumsUppercase with KebsPlayJsonEnumsLowercase")
  }
}
