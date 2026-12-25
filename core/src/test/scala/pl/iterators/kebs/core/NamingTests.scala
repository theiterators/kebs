package pl.iterators.kebs.core

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.macros.namingconventions.{CapitalizeVariant, SnakifyVariant}
import pl.iterators.kebs.core.naming.Naming

import scala.annotation.nowarn

class NamingTests extends AnyFunSuite with Matchers {
  private val words = List("someField", "field1Name", "httpURL", "HTTPServer", "InProgress", "already_snake")

  test("snake case") {
    words.map(Naming.snakeCase(_)) shouldBe List("some_field", "field1_name", "http_url", "http_server", "in_progress", "already_snake")
  }

  test("screaming snake, kebab and camel case") {
    Naming.screamingSnakeCase("InProgress") shouldBe "IN_PROGRESS"
    Naming.kebabCase("InProgress") shouldBe "in-progress"
    Naming.camelCase("InProgress") shouldBe "inProgress"
    Naming.camelCase("in_progress") shouldBe "inProgress"
  }

  test("pascal case, upper and lower case") {
    List("someField", "in_progress", "userId", "httpURL", "field-name").map(Naming.pascalCase(_)) shouldBe
    List("SomeField", "InProgress", "UserId", "HttpUrl", "FieldName")
    Naming.pascalCase("__") shouldBe "__"
    Naming.uppercase("DarkBlue") shouldBe "DARKBLUE"
    Naming.lowercase("DarkBlue") shouldBe "darkblue"
    Naming.identity("DarkBlue") shouldBe "DarkBlue"
  }

  test("capitalized changes only the first letter") {
    List("someField", "in_progress", "httpURL", "field-name", "").map(Naming.capitalized(_)) shouldBe
    List("SomeField", "In_progress", "HttpURL", "Field-name", "")
  }

  test("styles compose and custom ones are allowed") {
    (Naming.snakeCase andThen Naming.uppercase)("InProgress") shouldBe "IN_PROGRESS"
    Naming.custom(_.reverse)("abc") shouldBe "cba"
  }

  test("a name is transformed once per naming") {
    var calls  = 0
    val naming = Naming.custom { name => calls += 1; name.reverse }
    naming("abc") shouldBe "cba"
    naming("abc") shouldBe "cba"
    calls shouldBe 1
  }

  test("toString names the style") {
    Naming.snakeCase.toString shouldBe "Naming.snakeCase"
    Naming.custom(_.reverse).toString shouldBe "Naming.custom"
    Naming.snakeCase.andThen(Naming.uppercase).toString shouldBe "Naming.snakeCase.andThen(Naming.uppercase)"
  }

  test("kebs 2's SnakifyVariant and CapitalizeVariant still work") {
    words.map(SnakifyVariant.snakify) shouldBe words.map(Naming.snakeCase(_))
    words.map(CapitalizeVariant.capitalize) shouldBe words.map(Naming.capitalized(_))
  }: @nowarn("cat=deprecation")
}
