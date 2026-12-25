package pl.iterators.kebs.sprayjson.formats

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.sprayjson.enums.*

// on Scala 3 only: on Scala 2 assertDoesNotCompile does not see errors that are found after the typer
class SprayEnumMixingTests extends AnyFunSuite with Matchers {
  test("each enum trait compiles alone") {
    assertCompiles("object P extends KebsSprayJsonEnums with KebsSprayJsonValueEnums")
    assertCompiles("object P extends KebsSprayJsonEnumsUppercase with KebsSprayJsonValueEnums")
    assertCompiles("object P extends KebsSprayJsonEnumsLowercase with KebsSprayJsonValueEnums")
  }

  test("an enum trait and its variant, or two variants, do not mix") {
    assertDoesNotCompile("object P extends KebsSprayJsonEnums with KebsSprayJsonEnumsUppercase")
    assertDoesNotCompile("object P extends KebsSprayJsonEnumsUppercase with KebsSprayJsonEnums")
    assertDoesNotCompile("object P extends KebsSprayJsonEnums with KebsSprayJsonEnumsLowercase")
    assertDoesNotCompile("object P extends KebsSprayJsonEnumsLowercase with KebsSprayJsonEnums")
    assertDoesNotCompile("object P extends KebsSprayJsonEnumsUppercase with KebsSprayJsonEnumsLowercase")
  }
}
