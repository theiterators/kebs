package pl.iterators.kebs.playjson.golden

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.valueclasses.CaseClass1ToValueClass
import pl.iterators.kebs.enumeratum.{KebsEnumeratum, KebsValueEnumeratum}
import pl.iterators.kebs.instances.TimeInstances
import pl.iterators.kebs.playjson.KebsPlayJson
import pl.iterators.kebs.testkit.model._
import play.api.libs.json._

import java.time.Instant

// kebs 2.x output next to user-written Json.format codecs (verified against v2.3.0); those codecs must keep winning over derivation
class PlayJsonGoldenTests extends AnyFunSuite with Matchers {
  private def golden[A](value: A, expected: String)(implicit format: Format[A]): Unit = {
    format.writes(value) shouldBe Json.parse(expected)
    format.reads(Json.parse(expected)) shouldBe JsSuccess(value)
  }

  object Flat extends KebsPlayJson with CaseClass1ToValueClass with KebsEnumeratum with KebsValueEnumeratum with TimeInstances

  test("a value class is flat") {
    import Flat._
    golden(Id("x"), "\"x\"")
  }

  test("the user's Json.format with the field formats of kebs") {
    import Flat._
    implicit val personFormat: OFormat[Person] = Json.format[Person]
    golden(Person(Id("x"), "Ann", 30, None), """{"id":"x","name":"Ann","age":30}""")
  }

  test("an enum is written by name and a value enum by value") {
    import Flat._
    import pl.iterators.kebs.playjson.enums._
    implicit val paintFormat: OFormat[Paint] = Json.format[Paint]
    golden(Paint(Color.DarkBlue, Level.High), """{"color":"DarkBlue","level":2}""")
  }

  test("an enum is written in upper case with the uppercase variant") {
    import Flat._
    import pl.iterators.kebs.playjson.enums.uppercase._
    implicit val paintFormat: OFormat[Paint] = Json.format[Paint]
    golden(Paint(Color.DarkBlue, Level.High), """{"color":"DARKBLUE","level":2}""")
  }

  test("an enum is written in lower case with the lowercase variant") {
    import Flat._
    import pl.iterators.kebs.playjson.enums.lowercase._
    implicit val paintFormat: OFormat[Paint] = Json.format[Paint]
    golden(Paint(Color.DarkBlue, Level.High), """{"color":"darkblue","level":2}""")
  }

  test("a field with an InstanceConverter is written as what it converts to") {
    import Flat._
    implicit val eventFormat: OFormat[Event] = Json.format[Event]
    golden(Event(Id("e"), Instant.parse("2026-01-02T03:04:05Z")), """{"id":"e","at":"2026-01-02T03:04:05Z"}""")
  }

  test("a value class with a private constructor is read through its apply") {
    import Flat._
    implicit val contactFormat: OFormat[Contact] = Json.format[Contact]
    golden(Contact(Email("A@b.pl"), "n"), """{"email":"a@b.pl","name":"n"}""")
  }
}
