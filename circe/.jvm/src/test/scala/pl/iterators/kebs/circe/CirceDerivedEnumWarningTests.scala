package pl.iterators.kebs.circe

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.testkit.SnippetCompiler

// Of the test kit: Color and Shipping are Enumeratum enums, Level is a value enum, Size has a name and a value, Priority is a
// scala.Enumeration, and Greeting is an enum of Scala 3 there and of Enumeratum on Scala 2.
class CirceDerivedEnumWarningTests extends AnyFunSuite with Matchers {
  private def snippet(protocol: String, body: String, imported: Boolean = true): String = s"""
    import io.circe.{Decoder, Encoder}
    import pl.iterators.kebs.circe.{KebsCirce, KebsCirceSemiauto}
    import pl.iterators.kebs.circe.enums.{KebsCirceEnums, KebsCirceValueEnums}
    import pl.iterators.kebs.testkit.enums.Greeting
    import pl.iterators.kebs.testkit.model._
    object Snippet {
      sealed trait Command
      case object Start extends Command
      case object Stop  extends Command
      final case class Card(color: Color)
      final case class Parcel(color: Color, shipping: Shipping)
      final case class Gauge(level: Level)
      final case class Order(command: Command)
      final case class Task(priority: Priority.Value)
      sealed trait Mood extends enumeratum.EnumEntry
      object Mood extends enumeratum.Enum[Mood] {
        case object Calm extends Mood
        val values = findValues
        implicit val encoder: Encoder[Mood] = Encoder.encodeString.contramap(_.entryName)
      }
      final case class Diary(mood: Mood)
      object P extends $protocol
      ${if (imported) "import P._" else ""}
      $body
    }"""

  private def warnings(protocol: String, body: String, imported: Boolean = true): List[String] =
    SnippetCompiler.warnings(snippet(protocol, body, imported)).filter(_.contains("derived as for a sealed hierarchy"))

  private def errors(body: String): String = SnippetCompiler.errors(snippet("KebsCirceSemiauto", body)).mkString("\n")

  test("an enum that is derived is reported, with the trait that has its instance") {
    val found = warnings("KebsCirce", "val encoder = implicitly[Encoder[Color]]")
    found should have size 1
    found.head should include(
      "Color is an enum, but io.circe.Encoder[pl.iterators.kebs.testkit.model.Color] is derived as for a sealed hierarchy, with a JSON object for every case. Mix in KebsCirceEnums to have its name instead, or import from an object that does."
    )
  }

  test("it is reported where it is a field of a derived case class") {
    val found = warnings("KebsCirce", "val encoder = implicitly[Encoder[Card]]")
    found should have size 1
    found.head should include("Color is an enum")
  }

  test("it is reported for each instance that is derived") {
    warnings("KebsCirce", "val encoder = implicitly[Encoder[Card]]; val decoder = implicitly[Decoder[Card]]") should have size 2
  }

  // the compiler hides a diagnostic at a place that has one already, and has to tell the files of a build apart for that
  test("it is reported in each file, also at the same places in two of them") {
    val protocol          = "package snippet\nobject P extends pl.iterators.kebs.circe.KebsCirce"
    def use(name: String) = s"""
      package snippet
      import io.circe.{Decoder, Encoder}
      import pl.iterators.kebs.testkit.model._
      import P._
      object $name {
        val encoder = implicitly[Encoder[Color]]
        val decoder = P.deriveDecoder[Level]
      }"""
    val found = SnippetCompiler.warningsOf(List(protocol, use("A"), use("B"))).filter(_.contains("derived as for a sealed hierarchy"))
    found should have size 4
  }

  test("it is reported for a derivation that is asked for by name") {
    val found = warnings("KebsCirceSemiauto", "val decoder = P.deriveDecoder[Card]")
    found should have size 1
    found.head should include("Color is an enum, but io.circe.Decoder[")
  }

  test("an enum that is itself derived by name is reported with the trait as well, and told so") {
    val found = warnings("KebsCirceSemiauto with KebsCirceEnums", "val encoder = P.deriveEncoder[Color]")
    found should have size 1
    found.head should include("Derived by name, pl.iterators.kebs.testkit.model.Color itself stays a sealed hierarchy.")
  }

  // the instances of the parts are looked for where the method is called
  test("it is reported where a protocol with the enum trait derives by name and is not imported") {
    val found = warnings("KebsCirceSemiauto with KebsCirceEnums", "val encoder = P.deriveEncoder[Card]", imported = false)
    found should have size 1
    found.head should include("Color is an enum")
  }

  test("an enum of Scala 3 is reported") {
    warnings("KebsCirce", "val encoder = implicitly[Encoder[Greeting]]").map(_.contains("Greeting is an enum")) shouldBe List(true)
  }

  test("a value enum is reported with the trait for value enums") {
    val found = warnings("KebsCirce with KebsCirceEnums", "val encoder = implicitly[Encoder[Gauge]]")
    found should have size 1
    found.head should include("Level is a value enum, but")
    found.head should include("Mix in KebsCirceValueEnums to have its value instead, or import from an object that does.")
  }

  test("an enum with a name and a value is reported with both traits") {
    val found = warnings("KebsCirce", "val encoder = implicitly[Encoder[Size]]")
    found should have size 1
    found.head should include("Size is an enum, but")
    found.head should include(
      "Mix in KebsCirceEnums to have its name or KebsCirceValueEnums to have its value instead, or import from an object that does."
    )
  }

  test("nothing is reported with the enum traits") {
    val body = "val a = implicitly[Encoder[Card]]; val b = implicitly[Encoder[Gauge]]; val c = implicitly[Decoder[Size]]"
    warnings("KebsCirce with KebsCirceEnums with KebsCirceValueEnums", body) shouldBe empty
  }

  test("nothing is reported for an enum with an instance of its own") {
    warnings("KebsCirce", "val encoder = implicitly[Encoder[Diary]]") shouldBe empty
  }

  test("nothing is reported for a sealed hierarchy of objects that is no enum") {
    warnings("KebsCirce", "val encoder = implicitly[Encoder[Order]]") shouldBe empty
  }

  test("with a support trait of kebs 2 in scope, an enum that it covers is reported") {
    val found = warnings("KebsCirce with pl.iterators.kebs.enumeratum.KebsEnumeratum", "val encoder = implicitly[Encoder[Card]]")
    found.map(_.contains("Color is an enum")) shouldBe List(true)
  }

  // the enum trait would not have an instance for it either
  test("with a support trait of kebs 2 in scope, an enum that it does not cover is not reported") {
    warnings("KebsCirce with pl.iterators.kebs.enums.KebsEnum", "val encoder = implicitly[Encoder[Card]]") shouldBe empty
  }

  test("a scala.Enumeration has no instance without the enum trait, and the error names the trait") {
    val error = errors("val encoder = P.deriveEncoder[Task]")
    error should include("the field priority of")
    error should include(
      "Priority.Value is an enum: mix in KebsCirceEnums to have its name or import from an object that does, or define or import an implicit"
    )
  }

  test("so does the error of asking for the instance of a scala.Enumeration by name") {
    errors("val encoder = P.deriveEncoder[Priority.Value]") should include(
      "Priority.Value is an enum, and its instance comes from KebsCirceEnums"
    )
  }
}
