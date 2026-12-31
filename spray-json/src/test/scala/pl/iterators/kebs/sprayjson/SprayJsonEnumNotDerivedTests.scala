package pl.iterators.kebs.sprayjson

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.testkit.SnippetCompiler

// Color is an Enumeratum enum of the test kit and Level a value enum
class SprayJsonEnumNotDerivedTests extends AnyFunSuite with Matchers {
  private def snippet(protocol: String, body: String): String = s"""
    import spray.json._
    import pl.iterators.kebs.sprayjson.KebsSprayJson
    import pl.iterators.kebs.sprayjson.enums.{KebsSprayJsonEnums, KebsSprayJsonValueEnums}
    import pl.iterators.kebs.testkit.model._
    object Snippet {
      final case class Card(color: Color)
      final case class Gauge(level: Level)
      object P extends DefaultJsonProtocol with $protocol
      import P._
      $body
    }"""

  private def errors(protocol: String, body: String): List[String]   = SnippetCompiler.errors(snippet(protocol, body))
  private def warnings(protocol: String, body: String): List[String] = SnippetCompiler.warnings(snippet(protocol, body))

  private val Color = "pl.iterators.kebs.testkit.model.Color"

  test("an enum has no format without the enum trait, and the error names the trait of kebs-spray-json") {
    val found = errors("KebsSprayJson", "val format = implicitly[JsonFormat[Color]]")
    found should have size 1
    found.head should include(
      s"No spray.json.JsonFormat[$Color] in scope. $Color is an enum: mix in KebsSprayJsonEnums to have its name or import from an object that does, or define or import an implicit spray.json.JsonFormat[$Color]. Derived by name, $Color is a sealed hierarchy, with a JSON object for every case."
    )
  }

  test("nor has a case class with it, and the error names the field") {
    val found = errors("KebsSprayJson", "val format = implicitly[JsonFormat[Card]]")
    found should have size 1
    found.head should include(s"No spray.json.JsonFormat[$Color] in scope, and the field color of")
    found.head should include(s"$Color is an enum: mix in KebsSprayJsonEnums to have its name or import from an object that does")
  }

  test("a value enum has none without the trait for value enums, which the error names") {
    val found = errors("KebsSprayJson with KebsSprayJsonEnums", "val format = implicitly[JsonFormat[Gauge]]")
    found should have size 1
    found.head should include("Level is a value enum: mix in KebsSprayJsonValueEnums to have its value or import from an object that does")
  }

  test("a case class that is asked for by name has no format of its enum either") {
    errors("KebsSprayJson", "val format = P.deriveFormat[Card]").map(_.contains(s"$Color is an enum: mix in")) shouldBe List(true)
  }

  test("an enum that is asked for by name is derived as a sealed hierarchy") {
    warnings("KebsSprayJson", "val format = P.deriveFormat[Color]") shouldBe empty
    warnings("KebsSprayJson with KebsSprayJsonEnums", "val format = P.deriveFormat[Color]") shouldBe empty
  }

  test("with the enum traits the formats are theirs") {
    val body = "val a = implicitly[JsonFormat[Card]]; val b = implicitly[JsonFormat[Gauge]]"
    warnings("KebsSprayJson with KebsSprayJsonEnums with KebsSprayJsonValueEnums", body) shouldBe empty
  }
}
