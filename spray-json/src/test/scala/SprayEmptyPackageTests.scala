import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.sprayjson.KebsSprayJson
import spray.json._

// in the empty package, a type was known by two names, and derived twice
object SprayEmptyPackageDomain {
  sealed trait Tree
  final case class Leaf(value: Int)                      extends Tree
  final case class Node(left: Tree, right: Option[Tree]) extends Tree
  final case class Dto(id: Long, tree: Tree)
}

class SprayEmptyPackageTests extends AnyFunSuite with Matchers {
  object Protocol extends DefaultJsonProtocol with KebsSprayJson
  import Protocol._
  import SprayEmptyPackageDomain._

  test("a recursive type of the empty package, reached directly and through an Option") {
    val dto = Dto(1, Node(Leaf(1), Some(Leaf(2))))
    dto.toJson.convertTo[Dto] shouldBe dto
  }
}
