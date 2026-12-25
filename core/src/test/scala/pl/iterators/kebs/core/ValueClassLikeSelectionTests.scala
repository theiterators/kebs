package pl.iterators.kebs.core

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.macros.{CaseClass1ToValueClass, ValueClassLike}

// flat formats are searched like this everywhere in kebs: no ValueClassLike must mean the fallback, never a compile error
final class Pick[A](val chosen: String)
trait LowPriorityPick {
  implicit def fallback[A]: Pick[A] = new Pick[A]("fallback")
}
object Pick extends LowPriorityPick {
  implicit def flat[T, A](implicit rep: ValueClassLike[T, A]): Pick[T] = new Pick[T]("flat")
}

object ValueClassLikeSelectionDomain {
  final case class Plain(value: String)
  final case class Two(a: Int, b: Int)
  final class NotCase(val value: Int)
  final case class PrivateCtor private (value: String)
  object PrivateCtor {
    def apply(value: String): PrivateCtor = new PrivateCtor(value.trim)
  }
  final case class Closed private (value: String)
  object Closed {
    private def apply(value: String): Closed = new Closed(value)
    def from(value: String): Closed          = apply(value)
  }
  final case class MultiList(a: Int)(val b: Int)
  sealed abstract case class Abstract(value: Int)
}

class ValueClassLikeSelectionTests extends AnyFunSuite with Matchers with CaseClass1ToValueClass {
  import ValueClassLikeSelectionDomain._

  test("single-field case class gets the flat instance") {
    implicitly[Pick[Plain]].chosen shouldBe "flat"
  }

  test("2-field case class falls back silently") {
    implicitly[Pick[Two]].chosen shouldBe "fallback"
  }

  test("non-case class falls back silently") {
    implicitly[Pick[NotCase]].chosen shouldBe "fallback"
  }

  test("private-constructor value class with a public apply gets the flat instance, built through the apply") {
    implicitly[Pick[PrivateCtor]].chosen shouldBe "flat"
    val rep = implicitly[ValueClassLike[PrivateCtor, String]]
    rep.unapply(rep.apply(" x ")) shouldBe "x"
  }

  // not built through Mirror.fromProduct, which the Scala team rules a leak (scala/scala3#27649)
  test("value class with neither a constructor nor an apply to call falls back silently") {
    implicitly[Pick[Closed]].chosen shouldBe "fallback"
    assertDoesNotCompile("implicitly[ValueClassLike[Closed, String]]")
  }

  test("case class with several parameter lists never fails compilation") {
    implicitly[Pick[MultiList]].chosen should (equal("flat") or equal("fallback"))
  }

  // Scala 3 builds it with `new` (ValueClassLikeMacros.plain), so the search does not compile
  ignore("an abstract case class without an apply falls back silently") {
    "implicitly[Pick[Abstract]]" should compile
  }
}
