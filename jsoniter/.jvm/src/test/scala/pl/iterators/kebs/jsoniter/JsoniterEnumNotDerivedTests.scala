package pl.iterators.kebs.jsoniter

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.testkit.SnippetCompiler

// Color is an Enumeratum enum of the test kit and Level a value enum
class JsoniterEnumNotDerivedTests extends AnyFunSuite with Matchers {
  private def snippet(protocol: String, body: String): String = s"""
    import com.github.plokhotnyuk.jsoniter_scala.core.JsonValueCodec
    import pl.iterators.kebs.jsoniter.KebsJsoniter
    import pl.iterators.kebs.jsoniter.enums.{KebsJsoniterEnums, KebsJsoniterValueEnums}
    import pl.iterators.kebs.testkit.model._
    object Snippet {
      final case class Card(color: Color)
      final case class Gauge(level: Level)
      object P extends $protocol
      import P._
      $body
    }"""

  private def errors(protocol: String, body: String): List[String]   = SnippetCompiler.errors(snippet(protocol, body))
  private def warnings(protocol: String, body: String): List[String] = SnippetCompiler.warnings(snippet(protocol, body))

  private val Color = "pl.iterators.kebs.testkit.model.Color"
  private val Codec = "com.github.plokhotnyuk.jsoniter_scala.core.JsonValueCodec"

  test("an enum has no codec without the enum trait, and the error names the trait of kebs-jsoniter") {
    val found = errors("KebsJsoniter", "val codec = implicitly[JsonValueCodec[Color]]")
    found should have size 1
    found.head should include(
      s"No $Codec[$Color] in scope. $Color is an enum: mix in KebsJsoniterEnums to have its name or import from an object that does, or define or import an implicit $Codec[$Color]. Derived by name, $Color is a sealed hierarchy, with a JSON object for every case."
    )
  }

  test("nor has a case class with it, and the error names the field") {
    val found = errors("KebsJsoniter", "val codec = implicitly[JsonValueCodec[Card]]")
    found should have size 1
    found.head should include(s"No $Codec[$Color] in scope, and the field color of")
    found.head should include(s"$Color is an enum: mix in KebsJsoniterEnums to have its name or import from an object that does")
  }

  test("a value enum has none without the trait for value enums, which the error names") {
    val found = errors("KebsJsoniter with KebsJsoniterEnums", "val codec = implicitly[JsonValueCodec[Gauge]]")
    found should have size 1
    found.head should include("Level is a value enum: mix in KebsJsoniterValueEnums to have its value or import from an object that does")
  }

  test("a case class that is asked for by name has no codec of its enum either") {
    errors("KebsJsoniter", "val codec = P.deriveCodec[Card]").map(_.contains(s"$Color is an enum: mix in")) shouldBe List(true)
  }

  test("an enum that is asked for by name is derived as a sealed hierarchy") {
    warnings("KebsJsoniter", "val codec = P.deriveCodec[Color]") shouldBe empty
    warnings("KebsJsoniter with KebsJsoniterEnums", "val codec = P.deriveCodec[Color]") shouldBe empty
  }

  test("with the enum traits the codecs are theirs") {
    val body = "val a = implicitly[JsonValueCodec[Card]]; val b = implicitly[JsonValueCodec[Gauge]]"
    warnings("KebsJsoniter with KebsJsoniterEnums with KebsJsoniterValueEnums", body) shouldBe empty
  }
}
