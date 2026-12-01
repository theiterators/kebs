import org.scalacheck.Arbitrary
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.scalacheck.KebsArbitrarySupport

// in the empty package, a type was known by two names, and derived twice
object ScalacheckEmptyPackageDomain {
  sealed trait Tree
  final case class Leaf(value: Int)                      extends Tree
  final case class Node(left: Tree, right: Option[Tree]) extends Tree
  final case class Dto(id: Long, tree: Tree)
}

class ScalacheckEmptyPackageTests extends AnyFunSuite with Matchers {
  object Protocol extends KebsArbitrarySupport
  import Protocol._
  import ScalacheckEmptyPackageDomain._

  test("a recursive type of the empty package, reached directly and through an Option") {
    implicitly[Arbitrary[Dto]].arbitrary.sample should not be empty
  }
}
