package pl.iterators.kebs.sprayjson.formats

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.valueclasses.CaseClass1ToValueClass
import pl.iterators.kebs.sprayjson.KebsSprayJson
import pl.iterators.kebs.testkit.recursion._
import spray.json._

object SprayRecursionTestDomain {
  final case class Node(edges: Map[String, Node])
  final case class TNode(name: String, children: List[(String, TNode)])
}

class SprayRecursionTests extends AnyFunSuite with Matchers {
  import SprayRecursionTestDomain._

  object Protocol extends DefaultJsonProtocol with KebsSprayJson with CaseClass1ToValueClass
  import Protocol._

  private def roundTrip[T](value: T, expected: String)(implicit format: RootJsonFormat[T]) = {
    format.write(value) shouldBe expected.parseJson
    format.read(expected.parseJson) shouldBe value
  }

  test("recursion through Option") {
    roundTrip(Thing("c", Some(Thing("p", None))), """{"id":"c","parent":{"id":"p"}}""")
  }

  test("recursion through List") {
    roundTrip(Tree(1, List(Tree(2, Nil))), """{"value":1,"children":[{"value":2,"children":[]}]}""")
  }

  test("recursion through Map") {
    roundTrip(Node(Map("x" -> Node(Map.empty))), """{"edges":{"x":{"edges":{}}}}""")
  }

  test("mutual recursion") {
    roundTrip(A("a", Some(B(List(A("b", None)), 1))), """{"name":"a","b":{"as":[{"name":"b"}],"n":1}}""")
  }

  test("recursion through a flat single-field wrapper") {
    roundTrip(Tree2(1, Children2(List(Tree2(2, Children2(Nil))))), """{"value":1,"children":[{"value":2,"children":[]}]}""")
  }

  test("recursion through a tuple or an Either") {
    roundTrip(TNode("a", List("k" -> TNode("b", Nil))), """{"name":"a","children":[["k",{"name":"b","children":[]}]]}""")
    roundTrip(RecE("a", Right(List(RecE("b", Left("end"))))), """{"name":"a","next":[{"name":"b","next":"end"}]}""")
  }

  test("a single-field case class wrapping a derived one is flat") {
    roundTrip(HasWrapper(Wrapper(InnerPair(1, "x")), 2), """{"w":{"a":1,"b":"x"},"n":2}""")
  }
}
