package pl.iterators.kebs.playjson.formats

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.valueclasses.CaseClass1ToValueClass
import pl.iterators.kebs.playjson.KebsPlayJson
import pl.iterators.kebs.testkit.recursion._
import play.api.libs.json._

object PlayRecursionTestDomain {
  final case class Node(label: String, edges: Map[String, Node])
}

class PlayRecursionTests extends AnyFunSuite with Matchers {
  import PlayRecursionTestDomain._

  object Protocol extends KebsPlayJson with CaseClass1ToValueClass
  import Protocol._

  private def roundTrip[T](value: T, expected: String)(implicit reads: Reads[T], writes: Writes[T]) = {
    writes.writes(value) shouldBe Json.parse(expected)
    reads.reads(Json.parse(expected)) shouldBe JsSuccess(value)
  }

  test("recursion through Option") {
    roundTrip(Thing("c", Some(Thing("p", None))), """{"id":"c","parent":{"id":"p"}}""")
  }

  test("recursion through List") {
    roundTrip(Tree(1, List(Tree(2, Nil))), """{"value":1,"children":[{"value":2,"children":[]}]}""")
  }

  test("recursion through Map") {
    roundTrip(Node("a", Map("x" -> Node("b", Map.empty))), """{"label":"a","edges":{"x":{"label":"b","edges":{}}}}""")
  }

  test("mutual recursion") {
    roundTrip(A("a", Some(B(List(A("b", None)), 1))), """{"name":"a","b":{"as":[{"name":"b"}],"n":1}}""")
  }

  test("recursion through a flat single-field wrapper") {
    roundTrip(Tree2(1, Children2(List(Tree2(2, Children2(Nil))))), """{"value":1,"children":[{"value":2,"children":[]}]}""")
  }

  test("recursion through an Either is reported") {
    "implicitly[Writes[RecE]]" shouldNot typeCheck
  }

  test("a single-field case class wrapping a derived one is flat") {
    roundTrip(HasWrapper(Wrapper(InnerPair(1, "x")), 2), """{"w":{"a":1,"b":"x"},"n":2}""")
  }
}
