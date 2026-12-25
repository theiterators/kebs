package pl.iterators.kebs.jsoniter.formats

import com.github.plokhotnyuk.jsoniter_scala.core._
import pl.iterators.kebs.jsoniter.KebsJsoniter
import pl.iterators.kebs.testkit.applies._

class JsoniterCompanionApplyTests extends JsoniterTestBase {
  object Protocol extends KebsJsoniter
  import Protocol._

  test("an apply with parameter names of its own validates") {
    rejected[Interval]("""{"from":5,"to":1}""", "from after to")
    rejected[HasInterval]("""{"interval":{"from":5,"to":1},"name":"n"}""", "from after to")
    roundTrip(HasInterval(Interval(1, 5), "n"), """{"interval":{"from":1,"to":5},"name":"n"}""")
  }

  test("an apply with parameter names of its own builds what a private constructor does not") {
    val login = readFromString[Login]("""{"user":"ANN","tries":2}""")
    (login.user, login.tries) shouldBe (("ann", 2))
  }

  test("an apply with a parameter name of its own normalises the only field") {
    readFromString[Trimmed]("""{"value":" x "}""").value shouldBe "x"
  }

  test("a generic apply with parameter names of its own validates") {
    rejected[Distinct[Int]]("""{"left":1,"right":1}""", "twice the same")
    roundTrip(Distinct(1, 2), """{"left":1,"right":2}""")
  }

  test("parameters named after the fields take them in any order") {
    rejected[Segment]("""{"start":5,"end":1}""", "start after end")
    val segment = readFromString[Segment]("""{"start":1,"end":5}""")
    (segment.start, segment.end) shouldBe ((1, 5))
  }

  test("a parameter not named after a field takes the one that is left, and types go before names") {
    rejected[Slot]("""{"from":5,"to":1}""", "from after to")
    val slot = readFromString[Slot]("""{"from":1,"to":5}""")
    (slot.from, slot.to) shouldBe ((1, 5))
    val label = readFromString[Label]("""{"id":1,"text":" a "}""")
    (label.id, label.text) shouldBe ((1, "a"))
  }

  test("the apply that takes the fields as they are wins over its overloads") {
    val measure = readFromString[Measure]("""{"value":3,"unit":"m"}""")
    (measure.value, measure.unit) shouldBe ((3, "m"))
  }
}
