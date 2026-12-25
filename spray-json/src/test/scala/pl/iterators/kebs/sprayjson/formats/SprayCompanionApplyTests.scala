package pl.iterators.kebs.sprayjson.formats

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.sprayjson.KebsSprayJson
import pl.iterators.kebs.testkit.applies._
import spray.json._

class SprayCompanionApplyTests extends AnyFunSuite with Matchers {
  object Protocol extends DefaultJsonProtocol with KebsSprayJson
  import Protocol._

  private def failure[T: JsonReader](json: String): String =
    intercept[DeserializationException](json.parseJson.convertTo[T]).getMessage

  test("an apply with parameter names of its own validates") {
    failure[Interval]("""{"from":5,"to":1}""") should include("from after to")
    failure[HasInterval]("""{"interval":{"from":5,"to":1},"name":"n"}""") should include("from after to")
    """{"interval":{"from":1,"to":5},"name":"n"}""".parseJson.convertTo[HasInterval] shouldBe HasInterval(Interval(1, 5), "n")
  }

  test("an apply with parameter names of its own builds what a private constructor does not") {
    val login = """{"user":"ANN","tries":2}""".parseJson.convertTo[Login]
    (login.user, login.tries) shouldBe (("ann", 2))
  }

  test("an apply with a parameter name of its own normalises the only field") {
    """{"value":" x "}""".parseJson.convertTo[Trimmed].value shouldBe "x"
  }

  test("a generic apply with parameter names of its own validates") {
    failure[Distinct[Int]]("""{"left":1,"right":1}""") should include("twice the same")
    """{"left":1,"right":2}""".parseJson.convertTo[Distinct[Int]] shouldBe Distinct(1, 2)
  }

  test("parameters named after the fields take them in any order") {
    failure[Segment]("""{"start":5,"end":1}""") should include("start after end")
    val segment = """{"start":1,"end":5}""".parseJson.convertTo[Segment]
    (segment.start, segment.end) shouldBe ((1, 5))
  }

  test("a parameter not named after a field takes the one that is left, and types go before names") {
    failure[Slot]("""{"from":5,"to":1}""") should include("from after to")
    val slot = """{"from":1,"to":5}""".parseJson.convertTo[Slot]
    (slot.from, slot.to) shouldBe ((1, 5))
    val label = """{"id":1,"text":" a "}""".parseJson.convertTo[Label]
    (label.id, label.text) shouldBe ((1, "a"))
  }

  test("the apply that takes the fields as they are wins over its overloads") {
    val measure = """{"value":3,"unit":"m"}""".parseJson.convertTo[Measure]
    (measure.value, measure.unit) shouldBe ((3, "m"))
  }
}
