package pl.iterators.kebs.playjson

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.playjson.enums.{KebsPlayJsonEnums, KebsPlayJsonValueEnums}
import pl.iterators.kebs.testkit.model._
import play.api.libs.json._

// no support trait of kebs 2: kebs finds the entries by itself
class PlayJsonEnumsFoundTests extends AnyFunSuite with Matchers {
  object Protocol extends KebsPlayJsonEnums with KebsPlayJsonValueEnums

  // Json.format is a macro that moves the formats it was given into code of its own
  test("Json.format of play-json takes the formats of an enum and of a value enum") {
    import Protocol._
    implicit val paintFormat: OFormat[Paint] = Json.format[Paint]
    Json.toJson(Paint(Color.DarkBlue, Level.High)) shouldBe Json.parse("""{"color":"DarkBlue","level":2}""")
    Json.parse("""{"color":"DarkBlue","level":2}""").as[Paint] shouldBe Paint(Color.DarkBlue, Level.High)
  }
}
