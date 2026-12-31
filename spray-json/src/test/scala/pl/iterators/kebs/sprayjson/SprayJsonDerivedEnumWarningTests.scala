package pl.iterators.kebs.sprayjson

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.testkit.SnippetCompiler

// Color is an Enumeratum enum of the test kit and Level a value enum
class SprayJsonDerivedEnumWarningTests extends AnyFunSuite with Matchers {
  private def warnings(protocol: String, body: String): List[String] = SnippetCompiler
    .warnings(s"""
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
      }""")
    .filter(_.contains("derived as for a sealed hierarchy"))

  test("an enum that is derived is reported, with the trait of kebs-spray-json") {
    val found = warnings("KebsSprayJson", "val format = implicitly[JsonFormat[Card]]")
    found should have size 1
    found.head should include("Color is an enum, but spray.json.JsonFormat[")
    found.head should include("Mix in KebsSprayJsonEnums to have its name instead, or import from an object that does.")
  }

  test("a value enum is reported with the trait for value enums") {
    val found = warnings("KebsSprayJson with KebsSprayJsonEnums", "val format = implicitly[JsonFormat[Gauge]]")
    found should have size 1
    found.head should include("Level is a value enum, but")
    found.head should include("Mix in KebsSprayJsonValueEnums to have its value instead, or import from an object that does.")
  }

  test("it is reported for a derivation that is asked for by name") {
    warnings("KebsSprayJson", "val format = P.deriveFormat[Card]").map(_.contains("Color is an enum")) shouldBe List(true)
  }

  test("nothing is reported with the enum traits") {
    val body = "val a = implicitly[JsonFormat[Card]]; val b = implicitly[JsonFormat[Gauge]]"
    warnings("KebsSprayJson with KebsSprayJsonEnums with KebsSprayJsonValueEnums", body) shouldBe empty
  }
}
