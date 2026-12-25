package pl.iterators.kebs.circe.formats

import io.circe.Decoder
import io.circe.parser.decode
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.circe.KebsCirce
import pl.iterators.kebs.testkit.applies._

class CirceCompanionApplyTests extends AnyFunSuite with Matchers {
  object Protocol extends KebsCirce
  import Protocol._

  private def failure[T: Decoder](json: String): String =
    decode[T](json).fold(_.getMessage, decoded => fail(s"expected a failure, got $decoded"))

  test("an apply with parameter names of its own validates") {
    failure[Interval]("""{"from":5,"to":1}""") should include("from after to")
    failure[HasInterval]("""{"interval":{"from":5,"to":1},"name":"n"}""") should include("from after to")
    decode[HasInterval]("""{"interval":{"from":1,"to":5},"name":"n"}""") shouldBe Right(HasInterval(Interval(1, 5), "n"))
  }

  test("an apply with parameter names of its own builds what a private constructor does not") {
    decode[Login]("""{"user":"ANN","tries":2}""").map(login => (login.user, login.tries)) shouldBe Right(("ann", 2))
  }

  test("an apply with a parameter name of its own normalises the only field") {
    decode[Trimmed]("""{"value":" x "}""").map(_.value) shouldBe Right("x")
  }

  test("a generic apply with parameter names of its own validates") {
    failure[Distinct[Int]]("""{"left":1,"right":1}""") should include("twice the same")
    decode[Distinct[Int]]("""{"left":1,"right":2}""") shouldBe Right(Distinct(1, 2))
  }

  test("parameters named after the fields take them in any order") {
    failure[Segment]("""{"start":5,"end":1}""") should include("start after end")
    decode[Segment]("""{"start":1,"end":5}""").map(segment => (segment.start, segment.end)) shouldBe Right((1, 5))
  }

  test("a parameter not named after a field takes the one that is left, and types go before names") {
    failure[Slot]("""{"from":5,"to":1}""") should include("from after to")
    decode[Slot]("""{"from":1,"to":5}""").map(slot => (slot.from, slot.to)) shouldBe Right((1, 5))
    decode[Label]("""{"id":1,"text":" a "}""").map(label => (label.id, label.text)) shouldBe Right((1, "a"))
  }

  test("the apply that takes the fields as they are wins over its overloads") {
    decode[Measure]("""{"value":3,"unit":"m"}""").map(measure => (measure.value, measure.unit)) shouldBe Right((3, "m"))
  }
}
