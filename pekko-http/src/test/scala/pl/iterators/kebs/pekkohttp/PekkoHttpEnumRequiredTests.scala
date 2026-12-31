package pl.iterators.kebs.pekkohttp

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.testkit.SnippetCompiler

// Of the test kit: Color is an Enumeratum enum, Level a value enum of Int, and Size has a name and a value
class PekkoHttpEnumRequiredTests extends AnyFunSuite with Matchers {
  private def errors(traits: String, body: String): List[String] = SnippetCompiler.errors(s"""
    import org.apache.pekko.http.scaladsl.server.Directives._
    import org.apache.pekko.http.scaladsl.unmarshalling.{FromStringUnmarshaller, Unmarshaller}
    import org.apache.pekko.util.ByteString
    import pl.iterators.kebs.core.enums.ValueEnumLikeEntry
    import pl.iterators.kebs.pekkohttp.unmarshallers.{
      KebsPekkoHttpEnumUnmarshallers,
      KebsPekkoHttpUnmarshallers,
      KebsPekkoHttpValueEnumUnmarshallers
    }
    import pl.iterators.kebs.testkit.model._
    object Snippet {
      sealed abstract class Ratio(val value: Double) extends ValueEnumLikeEntry[Double]
      object Ratio {
        case object Half extends Ratio(0.5)
        case object Full extends Ratio(1.0)
      }
      sealed trait Mood extends enumeratum.EnumEntry
      object Mood extends enumeratum.Enum[Mood] {
        case object Calm extends Mood
        val values = findValues
        implicit val unmarshaller: FromStringUnmarshaller[Mood] = Unmarshaller.strict(_ => Calm)
      }
      object P extends $traits
      import P._
      $body
    }""")

  private val Main   = "KebsPekkoHttpUnmarshallers"
  private val Names  = s"$Main with KebsPekkoHttpEnumUnmarshallers"
  private val Values = s"$Main with KebsPekkoHttpValueEnumUnmarshallers"
  private val Both   = s"$Names with KebsPekkoHttpValueEnumUnmarshallers"

  private val NoEnum =
    "No FromStringUnmarshaller of this enum in scope: mix in KebsPekkoHttpEnumUnmarshallers to read it by its name, or KebsPekkoHttpValueEnumUnmarshallers if it is a value enum, or import from an object that does, or define or import an implicit FromStringUnmarshaller of it. One in the companion of the enum has to be imported"
  private val NoValueEnum =
    "No FromStringUnmarshaller of this value enum in scope: mix in KebsPekkoHttpValueEnumUnmarshallers to read it by its value, which has to be a String, Int, Long, Short or Byte, or import from an object that does, or define or import an implicit FromStringUnmarshaller of it. One in the companion of the enum has to be imported"

  test("an enum has no unmarshaller without the trait for enums, and the error names the trait") {
    val found = errors(Main, "val unmarshaller = implicitly[FromStringUnmarshaller[Color]]")
    found should have size 1
    found.head should include(NoEnum)
  }

  test("so it is as a parameter of a route") {
    val found = errors(Main, """val route = parameter("color".as[Color]) { color => complete(color.toString) }""")
    found should have size 1
    found.head should include(NoEnum)
  }

  // pekko-http makes an unmarshaller of a String from one of bytes, which is what a JSON support supplies
  test("it is not left to an unmarshaller of bytes") {
    val bytes = "implicit def json[A]: Unmarshaller[ByteString, A] = Unmarshaller.strict(_ => throw new IllegalStateException)"
    val found = errors(Main, s"$bytes; val unmarshaller = implicitly[FromStringUnmarshaller[Color]]")
    found should have size 1
    found.head should include(NoEnum)
  }

  test("a value enum has none without the trait for value enums, which the error names") {
    val found = errors(Names, "val unmarshaller = implicitly[FromStringUnmarshaller[Level]]")
    found should have size 1
    found.head should include(NoValueEnum)
    errors(Main, "val unmarshaller = implicitly[FromStringUnmarshaller[Level]]").map(_.contains(NoValueEnum)) shouldBe List(true)
  }

  test("an enum has none with the trait for value enums alone") {
    errors(Values, "val unmarshaller = implicitly[FromStringUnmarshaller[Color]]").map(_.contains(NoEnum)) shouldBe List(true)
  }

  test("an entry with a name and a value is reported as an enum") {
    errors(Main, "val unmarshaller = implicitly[FromStringUnmarshaller[Size]]").map(_.contains(NoEnum)) shouldBe List(true)
  }

  test("a value enum of a value that is not read from a String is reported with both traits") {
    errors(Both, "val unmarshaller = implicitly[FromStringUnmarshaller[Ratio]]").map(_.contains(NoValueEnum)) shouldBe List(true)
  }

  test("with the traits the unmarshallers are theirs") {
    val body = "val a = implicitly[FromStringUnmarshaller[Color]]; val b = implicitly[FromStringUnmarshaller[Level]]; " +
      "val c = implicitly[FromStringUnmarshaller[Size]]"
    errors(Both, body) shouldBe empty
    errors(Names, "val a = implicitly[FromStringUnmarshaller[Color]]; val c = implicitly[FromStringUnmarshaller[Size]]") shouldBe empty
    errors(Values, "val b = implicitly[FromStringUnmarshaller[Level]]; val c = implicitly[FromStringUnmarshaller[Size]]") shouldBe empty
  }

  test("an unmarshaller of your own in scope needs no trait") {
    val own = "implicit val own: FromStringUnmarshaller[Color] = Unmarshaller.strict(_ => Color.Red)"
    errors(Main, s"$own; val unmarshaller = implicitly[FromStringUnmarshaller[Color]]") shouldBe empty
    errors(Main, "import Mood.unmarshaller; val found = implicitly[FromStringUnmarshaller[Mood]]") shouldBe empty
  }

  // as in kebs 2, whose unmarshaller of enums came before one in a companion
  test("one in the companion of the enum has to be imported, and the error says so") {
    val found = errors(Main, "val found = implicitly[FromStringUnmarshaller[Mood]]")
    found.map(_.contains(NoEnum)) shouldBe List(true)
    found.head should include("One in the companion of the enum has to be imported")
  }

  test("what is no enum is not reported") {
    val found = errors(Main, "final class Plain; val unmarshaller = implicitly[FromStringUnmarshaller[Plain]]")
    found should have size 1
    found.head should not include "KebsPekkoHttp"
  }
}
