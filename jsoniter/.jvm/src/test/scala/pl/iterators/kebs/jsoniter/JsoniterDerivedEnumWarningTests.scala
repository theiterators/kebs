package pl.iterators.kebs.jsoniter

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.testkit.SnippetCompiler

// Color is an Enumeratum enum of the test kit and Level a value enum
class JsoniterDerivedEnumWarningTests extends AnyFunSuite with Matchers {
  private def warnings(protocol: String, body: String): List[String] = SnippetCompiler
    .warnings(s"""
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
      }""")
    .filter(_.contains("derived as for a sealed hierarchy"))

  test("an enum that is derived is reported, with the trait of kebs-jsoniter") {
    val found = warnings("KebsJsoniter", "val codec = implicitly[JsonValueCodec[Card]]")
    found should have size 1
    found.head should include("Color is an enum, but com.github.plokhotnyuk.jsoniter_scala.core.JsonValueCodec[")
    found.head should include("Mix in KebsJsoniterEnums to have its name instead, or import from an object that does.")
  }

  test("a value enum is reported with the trait for value enums") {
    val found = warnings("KebsJsoniter with KebsJsoniterEnums", "val codec = implicitly[JsonValueCodec[Gauge]]")
    found should have size 1
    found.head should include("Level is a value enum, but")
    found.head should include("Mix in KebsJsoniterValueEnums to have its value instead, or import from an object that does.")
  }

  test("it is reported for a derivation that is asked for by name") {
    warnings("KebsJsoniter", "val codec = P.deriveCodec[Card]").map(_.contains("Color is an enum")) shouldBe List(true)
  }

  test("nothing is reported with the enum traits") {
    val body = "val a = implicitly[JsonValueCodec[Card]]; val b = implicitly[JsonValueCodec[Gauge]]"
    warnings("KebsJsoniter with KebsJsoniterEnums with KebsJsoniterValueEnums", body) shouldBe empty
  }
}
