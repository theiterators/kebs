package pl.iterators.kebs.circe

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.testkit.SnippetCompiler

// Of the test kit: Color and Shipping are Enumeratum enums, Level is a value enum, Size has a name and a value, Priority is a
// scala.Enumeration, and Greeting is an enum of Scala 3 there and of Enumeratum on Scala 2.
class CirceEnumNotDerivedTests extends AnyFunSuite with Matchers {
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
      sealed trait Label extends enumeratum.EnumEntry
      object Label extends enumeratum.Enum[Label] {
        case object Plain                      extends Label
        final case class Custom(text: String) extends Label
        val values: IndexedSeq[Label] = IndexedSeq(Plain)
      }
      sealed trait Figure { def entryName: String }
      object Figure {
        case object Dot                    extends Figure { def entryName: String = "dot" }
        final case class Circle(r: Double) extends Figure { def entryName: String = "circle" }
        val values: List[Figure] = List(Dot)
      }
      object P extends $protocol
      ${if (imported) "import P._" else ""}
      $body
    }"""

  private def errors(protocol: String, body: String, imported: Boolean = true): List[String] =
    SnippetCompiler.errors(snippet(protocol, body, imported))

  // what is said about code that compiles
  private def warnings(protocol: String, body: String): List[String] = SnippetCompiler.warnings(snippet(protocol, body))

  private val Color = "pl.iterators.kebs.testkit.model.Color"

  test("an enum has no instance without the enum trait, and the error names the trait") {
    val found = errors("KebsCirce", "val encoder = implicitly[Encoder[Color]]")
    found should have size 1
    found.head should include(
      s"No io.circe.Encoder[$Color] in scope. $Color is an enum: mix in KebsCirceEnums to have its name or import from an object that does, or define or import an implicit io.circe.Encoder[$Color]. Derived by name, $Color is a sealed hierarchy, with a JSON object for every case."
    )
  }

  test("nor has a case class with it, and the error names the field") {
    val found = errors("KebsCirce", "val encoder = implicitly[Encoder[Card]]")
    found should have size 1
    found.head should include(s"No io.circe.Encoder[$Color] in scope, and the field color of")
    found.head should include(s"$Color is an enum: mix in KebsCirceEnums to have its name or import from an object that does")
  }

  test("nor has a class with a collection of it, and the error names the enum") {
    val found = errors("KebsCirce", "final case class Palette(colors: List[Color]); val encoder = implicitly[Encoder[Palette]]")
    found should have size 1
    found.head should include("in scope, and the field colors of")
    found.head should include(s"$Color is an enum: mix in KebsCirceEnums to have its name or import from an object that does")
  }

  test("of the enums of a class the first is reported") {
    val found = errors("KebsCirce", "val decoder = implicitly[Decoder[Parcel]]")
    found should have size 1
    found.head should include(s"No io.circe.Decoder[$Color] in scope, and the field color of")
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
        final case class Card(color: Color)
        val encoder = implicitly[Encoder[Color]]
        val decoder = implicitly[Decoder[Card]]
      }"""
    val found = SnippetCompiler.errorsOf(List(protocol, use("A"), use("B"))).filter(_.contains("Color is an enum"))
    found should have size 4
  }

  test("a case class that is asked for by name has no instance of its enum either") {
    val found = errors("KebsCirceSemiauto", "val decoder = P.deriveDecoder[Card]")
    found should have size 1
    found.head should include(s"No io.circe.Decoder[$Color] in scope, and the field color of")
    found.head should include(s"$Color is an enum: mix in KebsCirceEnums")
  }

  test("an enum that is asked for by name is derived as a sealed hierarchy") {
    warnings("KebsCirceSemiauto", "val encoder = P.deriveEncoder[Color]; val decoder = P.deriveDecoder[Level]") shouldBe empty
    warnings("KebsCirce with KebsCirceEnums", "val codec = P.deriveCodec[Color]") shouldBe empty
  }

  // the instances of the parts are looked for where the method is called
  test("a protocol with the enum trait that derives by name where it is not imported has no instance of the enum") {
    val found = errors("KebsCirceSemiauto with KebsCirceEnums", "val encoder = P.deriveEncoder[Card]", imported = false)
    found should have size 1
    found.head should include(s"$Color is an enum: mix in KebsCirceEnums to have its name or import from an object that does")
  }

  test("an enum of Scala 3 has no instance without the enum trait") {
    errors("KebsCirce", "val encoder = implicitly[Encoder[Greeting]]").map(_.contains("Greeting is an enum: mix in")) shouldBe List(true)
  }

  test("a value enum has none without the trait for value enums, which the error names") {
    val found = errors("KebsCirce with KebsCirceEnums", "val encoder = implicitly[Encoder[Gauge]]")
    found should have size 1
    found.head should include(
      "Level is a value enum: mix in KebsCirceValueEnums to have its value or import from an object that does"
    )
  }

  test("the error of an enum with a name and a value names both traits") {
    val found = errors("KebsCirce", "val encoder = implicitly[Encoder[Size]]")
    found should have size 1
    found.head should include(
      "Size is an enum: mix in KebsCirceEnums to have its name or KebsCirceValueEnums to have its value or import from an object that does"
    )
  }

  test("with the enum traits the instances are theirs") {
    val body = "val a = implicitly[Encoder[Card]]; val b = implicitly[Encoder[Gauge]]; val c = implicitly[Decoder[Size]]"
    warnings("KebsCirce with KebsCirceEnums with KebsCirceValueEnums", body) shouldBe empty
  }

  test("an enum with an instance of its own needs no trait") {
    warnings("KebsCirce", "val encoder = implicitly[Encoder[Diary]]") shouldBe empty
  }

  test("a sealed hierarchy of objects that is no enum is derived") {
    warnings("KebsCirce", "val encoder = implicitly[Encoder[Order]]") shouldBe empty
  }

  test("an Enumeratum enum with a case class among its entries is an enum, with a support trait of kebs 2 or without") {
    val found = errors("KebsCirce", "val encoder = implicitly[Encoder[Label]]")
    found.map(_.contains("Label is an enum: mix in KebsCirceEnums")) shouldBe List(true)
    val withSupport = errors("KebsCirce with pl.iterators.kebs.enumeratum.KebsEnumeratum", "val encoder = implicitly[Encoder[Label]]")
    withSupport.map(_.contains("Label is an enum: mix in KebsCirceEnums")) shouldBe List(true)
  }

  // an entryName and values do not make an enum of a hierarchy with a case class in it, where it is not one of Enumeratum
  test("a sealed type that only looks like an Enumeratum enum, with a case class among its cases, is a sealed hierarchy") {
    warnings("KebsCirce", "val encoder = implicitly[Encoder[Figure]]") shouldBe empty
    warnings("KebsCirce with KebsCirceEnums", "val encoder = implicitly[Encoder[Figure]]") shouldBe empty
  }

  test("with a support trait of kebs 2 in scope, an enum that it covers has no instance") {
    val found = errors("KebsCirce with pl.iterators.kebs.enumeratum.KebsEnumeratum", "val encoder = implicitly[Encoder[Card]]")
    found.map(_.contains(s"$Color is an enum: mix in KebsCirceEnums")) shouldBe List(true)
  }

  // the enum trait would not have an instance for it either
  test("with a support trait of kebs 2 in scope, an enum that it does not cover is derived as a sealed hierarchy") {
    val found = warnings("KebsCirce with pl.iterators.kebs.enums.KebsEnum", "val encoder = implicitly[Encoder[Card]]")
    found.filterNot(_.contains("KebsEnum")) shouldBe empty
  }

  test("a scala.Enumeration has no instance without the enum trait, and the error names the trait") {
    val error = errors("KebsCirceSemiauto", "val encoder = P.deriveEncoder[Task]").mkString("\n")
    error should include("the field priority of")
    error should include(
      "Priority.Value is an enum: mix in KebsCirceEnums to have its name or import from an object that does, or define or import an implicit"
    )
    error should not include "Derived by name"
  }

  test("as a part of a class a scala.Enumeration is reported in automatic derivation too") {
    val found = errors("KebsCirce", "val encoder = implicitly[Encoder[Task]]")
    found should have size 1
    found.head should include("Priority.Value is an enum: mix in KebsCirceEnums to have its name")
  }

  test("asked for by itself, a scala.Enumeration is left to the compiler's own error") {
    val found = errors("KebsCirce", "val encoder = implicitly[Encoder[Priority.Value]]")
    found should have size 1
    found.head should not include "KebsCirceEnums"
  }

  test("so does the error of asking for the instance of a scala.Enumeration by name") {
    errors("KebsCirceSemiauto", "val encoder = P.deriveEncoder[Priority.Value]").mkString("\n") should include(
      "Priority.Value is an enum, and its instance comes from KebsCirceEnums"
    )
  }
}
