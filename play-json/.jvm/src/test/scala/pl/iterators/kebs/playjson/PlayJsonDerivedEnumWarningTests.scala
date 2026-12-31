package pl.iterators.kebs.playjson

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.testkit.SnippetCompiler

// Color is an Enumeratum enum of the test kit and Level a value enum
class PlayJsonDerivedEnumWarningTests extends AnyFunSuite with Matchers {
  private def warnings(protocol: String, body: String): List[String] = SnippetCompiler
    .warnings(s"""
      import play.api.libs.json._
      import pl.iterators.kebs.playjson.KebsPlayJson
      import pl.iterators.kebs.playjson.enums.{KebsPlayJsonEnums, KebsPlayJsonValueEnums}
      import pl.iterators.kebs.testkit.model._
      object Snippet {
        final case class Card(color: Color)
        final case class Gauge(level: Level)
        sealed trait Mood extends enumeratum.EnumEntry
        object Mood extends enumeratum.Enum[Mood] {
          case object Calm extends Mood
          val values = findValues
          implicit val writes: Writes[Mood] = Writes(mood => JsString(mood.entryName))
        }
        final case class Diary(mood: Mood)
        object P extends $protocol
        import P._
        $body
      }""")
    .filter(_.contains("derived as for a sealed hierarchy"))

  test("an enum that is derived is reported, with the trait of kebs-play-json") {
    val found = warnings("KebsPlayJson", "val writes = implicitly[Writes[Card]]")
    found should have size 1
    found.head should include("Color is an enum, but play.api.libs.json.Writes[")
    found.head should include("Mix in KebsPlayJsonEnums to have its name instead, or import from an object that does.")
  }

  test("a value enum is reported with the trait for value enums") {
    val found = warnings("KebsPlayJson with KebsPlayJsonEnums", "val reads = implicitly[Reads[Gauge]]")
    found should have size 1
    found.head should include("Level is a value enum, but play.api.libs.json.Reads[")
    found.head should include("Mix in KebsPlayJsonValueEnums to have its value instead, or import from an object that does.")
  }

  test("nothing is reported with the enum traits") {
    val body = "val a = implicitly[Writes[Card]]; val b = implicitly[Reads[Gauge]]"
    warnings("KebsPlayJson with KebsPlayJsonEnums with KebsPlayJsonValueEnums", body) shouldBe empty
  }

  test("nothing is reported for an enum with an instance of its own") {
    warnings("KebsPlayJson", "val writes = implicitly[Writes[Diary]]") shouldBe empty
  }

  // Json.format is a macro that moves the instances it was given into code of its own
  test("Json.format of play-json takes the reported instances") {
    warnings("KebsPlayJson", "val format = Json.format[Card]") should not be empty
  }
}
