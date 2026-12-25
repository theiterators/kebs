package pl.iterators.kebs.playjson.formats

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.playjson.KebsPlayJson
import pl.iterators.kebs.testkit.applies._
import play.api.libs.json._

class PlayCompanionApplyTests extends AnyFunSuite with Matchers {
  object Protocol extends KebsPlayJson
  import Protocol._

  private def failure[T: Reads](json: String): String = Json.parse(json).validate[T] match {
    case JsError(errors) => errors.flatMap(_._2).flatMap(_.messages).mkString(", ")
    case read            => fail(s"expected an error, got $read")
  }

  test("an apply with parameter names of its own validates") {
    failure[Interval]("""{"from":5,"to":1}""") should include("from after to")
    failure[HasInterval]("""{"interval":{"from":5,"to":1},"name":"n"}""") should include("from after to")
    Json.parse("""{"interval":{"from":1,"to":5},"name":"n"}""").as[HasInterval] shouldBe HasInterval(Interval(1, 5), "n")
  }

  test("an apply with parameter names of its own builds what a private constructor does not") {
    val login = Json.parse("""{"user":"ANN","tries":2}""").as[Login]
    (login.user, login.tries) shouldBe (("ann", 2))
  }

  test("an apply with a parameter name of its own normalises the only field") {
    Json.parse("""{"value":" x "}""").as[Trimmed].value shouldBe "x"
  }

  test("a generic apply with parameter names of its own validates") {
    failure[Distinct[Int]]("""{"left":1,"right":1}""") should include("twice the same")
    Json.parse("""{"left":1,"right":2}""").as[Distinct[Int]] shouldBe Distinct(1, 2)
  }

  test("parameters named after the fields take them in any order") {
    failure[Segment]("""{"start":5,"end":1}""") should include("start after end")
    val segment = Json.parse("""{"start":1,"end":5}""").as[Segment]
    (segment.start, segment.end) shouldBe ((1, 5))
  }

  test("a parameter not named after a field takes the one that is left, and types go before names") {
    failure[Slot]("""{"from":5,"to":1}""") should include("from after to")
    val slot = Json.parse("""{"from":1,"to":5}""").as[Slot]
    (slot.from, slot.to) shouldBe ((1, 5))
    val label = Json.parse("""{"id":1,"text":" a "}""").as[Label]
    (label.id, label.text) shouldBe ((1, "a"))
  }

  test("the apply that takes the fields as they are wins over its overloads") {
    val measure = Json.parse("""{"value":3,"unit":"m"}""").as[Measure]
    (measure.value, measure.unit) shouldBe ((3, "m"))
  }
}
