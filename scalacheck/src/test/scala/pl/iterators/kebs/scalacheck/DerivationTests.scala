package pl.iterators.kebs.scalacheck

import org.scalacheck.rng.Seed
import org.scalacheck.{Arbitrary, Gen}
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

object DerivationTestDomain {
  sealed trait Shape
  final case class Circle(radius: Double) extends Shape
  sealed trait Polygon                    extends Shape
  final case class Square(side: Double)   extends Polygon
  final case class Triangle(a: Double)    extends Polygon
  case object Dot                         extends Shape

  sealed trait Tree
  final case class Leaf(value: Int)              extends Tree
  final case class Node(left: Tree, right: Tree) extends Tree

  final case class Rose(label: Int, children: List[Rose])
  final case class Chain(head: Int, tail: Option[Chain])
  final case class Bin(left: Option[Bin], right: Option[Bin])

  final case class Folder(name: String, entry: Entry)
  sealed trait Entry
  final case class File(size: Long)                  extends Entry
  final case class Subfolder(folder: Option[Folder]) extends Entry

  final case class Positive(a: Int, b: Int) { require(a > 0, "not positive") }

  final case class Lower private (value: String, n: Int)
  object Lower {
    def apply(value: String, n: Int): Lower = new Lower(value.toLowerCase, n)
  }

  final case class Fixed(n: Int)
  object Fixed {
    implicit val arbitrary: Arbitrary[Fixed] = Arbitrary(Gen.const(Fixed(42)))
  }
  final case class UsesFixed(fixed: Fixed, fixeds: List[Fixed])

  final case class Page[A](items: List[A], total: Int)
  final case class Empty()
  final case class Wide(
      f1: Int,
      f2: Int,
      f3: Int,
      f4: Int,
      f5: Int,
      f6: Int,
      f7: Int,
      f8: Int,
      f9: Int,
      f10: Int,
      f11: Int,
      f12: Int,
      f13: Int,
      f14: Int,
      f15: Int,
      f16: Int,
      f17: Int,
      f18: Int,
      f19: Int,
      f20: Int,
      f21: Int,
      f22: Int,
      f23: String,
      f24: Option[Long]
  )
}

class DerivationTests extends AnyFunSuite with Matchers {
  import DerivationTestDomain._
  import KebsArbitrarySupport._

  private def generated[T](size: Int = 100, n: Int = 300)(implicit arbitrary: Arbitrary[T]): List[T] =
    (1 to n).toList.map(seed => arbitrary.arbitrary.pureApply(Gen.Parameters.default.withSize(size), Seed(seed.toLong)))

  private def depth(tree: Tree): Int = tree match {
    case Leaf(_)    => 0
    case Node(l, r) => 1 + depth(l).max(depth(r))
  }
  private def nodes(rose: Rose): Int       = 1 + rose.children.map(nodes).sum
  private def length(chain: Chain): Int    = 1 + chain.tail.map(length).getOrElse(0)
  private def size(bin: Bin): Int          = 1 + bin.left.map(size).getOrElse(0) + bin.right.map(size).getOrElse(0)
  private def nesting(folder: Folder): Int = folder.entry match {
    case Subfolder(Some(inner)) => 1 + nesting(inner)
    case _                      => 0
  }

  test("every case of a sealed hierarchy, nested ones too") {
    generated[Shape]().map(_.getClass).toSet shouldBe Set(classOf[Circle], classOf[Square], classOf[Triangle], Dot.getClass)
  }

  test("a sealed hierarchy without recursion has all its cases at size 0") {
    generated[Shape](size = 0).map(_.getClass).toSet shouldBe Set(classOf[Circle], classOf[Square], classOf[Triangle], Dot.getClass)
  }

  test("recursive types are finite and of varying depth") {
    val trees = generated[Tree]()
    trees.map(depth).max should be > 1
    trees.count(_.isInstanceOf[Leaf]) should be > 0
    val roses = generated[Rose](n = 50)
    all(roses.map(nodes)) should be < 100000
    roses.map(nodes).max should be > 1
    generated[Chain]().map(length).max should be > 1
    // ScalaCheck's Option is Some nine times in ten at any size
    all(generated[Bin]().map(size)) should be < 100000
    generated[Bin]().map(size).max should be > 1
    generated[Folder]().map(nesting).max should be > 0
  }

  test("at size 0, a recursive sealed hierarchy is one of its cases that does not lead back to it") {
    all(generated[Tree](size = 0)) shouldBe a[Leaf]
  }

  test("case classes are built through their apply") {
    val values = generated[Lower]()
    values.map(_.value) shouldBe values.map(_.value.toLowerCase)
    values.map(_.value).exists(_.exists(_.isLetter)) shouldBe true
  }

  test("a value that the constructor rejects is not generated") {
    all(generated[Positive]().map(_.a)) should be > 0
  }

  test("an instance in the companion wins") {
    generated[Fixed]().toSet shouldBe Set(Fixed(42))
    val holders = generated[UsesFixed]()
    holders.map(_.fixed).toSet shouldBe Set(Fixed(42))
    holders.flatMap(_.fixeds).toSet shouldBe Set(Fixed(42))
  }

  test("standard library types keep ScalaCheck's own instances") {
    val options = generated[Option[Int]](size = 0)
    options should contain(None)
    options.flatten should not be empty
    generated[List[Int]](size = 0).toSet shouldBe Set(Nil)
  }

  test("generic case classes, case classes without fields and with more than 22") {
    generated[Page[Int]]().map(_.items).exists(_.nonEmpty) shouldBe true
    generated[Empty]().toSet shouldBe Set(Empty())
    generated[Wide]().map(_.f22).toSet.size should be > 1
  }

  test("a case class that cannot be built here is not generated") {
    SnippetCompiler.errors(DerivationSnippets.closed).mkString should include("Closed")
  }
}

object DerivationSnippets {
  val closed: String = """
    object Snippet {
      import pl.iterators.kebs.scalacheck.KebsArbitrarySupport._
      final case class Closed private (value: String, n: Int)
      object Closed { private def apply(value: String, n: Int): Closed = new Closed(value, n) }
      val arbitrary = implicitly[org.scalacheck.Arbitrary[Closed]]
    }"""
}
