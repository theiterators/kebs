package pl.iterators.kebs.playjson

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.testkit.SnippetCompiler

// Color is an Enumeratum enum of the test kit and Level a value enum
class PlayJsonEnumNotDerivedTests extends AnyFunSuite with Matchers {
  private def snippet(protocol: String, body: String): String = s"""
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
    }"""

  private def errors(protocol: String, body: String): List[String]   = SnippetCompiler.errors(snippet(protocol, body))
  private def warnings(protocol: String, body: String): List[String] = SnippetCompiler.warnings(snippet(protocol, body))

  private val Color = "pl.iterators.kebs.testkit.model.Color"

  test("an enum has no instance without the enum trait, and the error names the trait of kebs-play-json") {
    val found = errors("KebsPlayJson", "val writes = implicitly[Writes[Color]]")
    found should have size 1
    found.head should include(
      s"No play.api.libs.json.Writes[$Color] in scope. $Color is an enum: mix in KebsPlayJsonEnums to have its name or import from an object that does, or define or import an implicit play.api.libs.json.Writes[$Color]. Derived by name, $Color is a sealed hierarchy, with a JSON object for every case."
    )
    errors("KebsPlayJson", "val reads = implicitly[Reads[Color]]").map(
      _.contains(s"No play.api.libs.json.Reads[$Color] in scope.")
    ) shouldBe
    List(true)
  }

  test("nor has a case class with it, and the error names the field") {
    val found = errors("KebsPlayJson", "val writes = implicitly[Writes[Card]]")
    found should have size 1
    found.head should include(s"No play.api.libs.json.Writes[$Color] in scope, and the field color of")
    found.head should include(s"$Color is an enum: mix in KebsPlayJsonEnums to have its name or import from an object that does")
    errors("KebsPlayJson", "val reads = implicitly[Reads[Card]]").map(_.contains(s"$Color is an enum: mix in")) shouldBe List(true)
  }

  test("a value enum has none without the trait for value enums, which the error names") {
    val found = errors("KebsPlayJson with KebsPlayJsonEnums", "val reads = implicitly[Reads[Gauge]]")
    found should have size 1
    found.head should include("Level is a value enum: mix in KebsPlayJsonValueEnums to have its value or import from an object that does")
  }

  test("a case class that is asked for by name has no instance of its enum either") {
    errors("KebsPlayJson", "val format = P.deriveFormat[Card]").exists(_.contains(s"$Color is an enum: mix in")) shouldBe true
  }

  test("an enum that is asked for by name is derived as a sealed hierarchy") {
    val body = "val reads = P.deriveReads[Color]; val writes = P.deriveWrites[Color]; val format = P.deriveFormat[Level]"
    warnings("KebsPlayJson", body) shouldBe empty
    warnings("KebsPlayJson with KebsPlayJsonEnums", "val format = P.deriveFormat[Color]") shouldBe empty
  }

  test("with the enum traits the instances are theirs") {
    val body = "val a = implicitly[Writes[Card]]; val b = implicitly[Reads[Gauge]]"
    warnings("KebsPlayJson with KebsPlayJsonEnums with KebsPlayJsonValueEnums", body) shouldBe empty
  }

  test("an enum with an instance of its own needs no trait") {
    warnings("KebsPlayJson", "val writes = implicitly[Writes[Diary]]") shouldBe empty
  }

  // Json.format is a macro that moves the instances it was given into code of its own
  test("Json.format of play-json does not compile for a class with the enum") {
    val found = errors("KebsPlayJson", "val format = Json.format[Card]")
    info(found.mkString("\n"))
    found should not be empty
  }
}
