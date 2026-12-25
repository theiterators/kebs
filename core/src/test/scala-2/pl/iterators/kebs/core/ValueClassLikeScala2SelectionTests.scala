package pl.iterators.kebs.core

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.valueclasses.{CaseClass1ToValueClass, ValueClassLike}

object ValueClassLikeScala2SelectionDomain {
  final case class PrivateField(private val value: Int)
  final case class PrivateCtor private (value: String)
  final class Suffix(val text: String)
  final case class Stamped private (value: String)
  object Stamped {
    def apply(value: String)(implicit suffix: Suffix): Stamped = new Stamped(value + suffix.text)
  }
}

// a private case field has no accessor on Scala 2: no instance, as in kebs 2
class ValueClassLikeScala2SelectionTests extends AnyFunSuite with Matchers with CaseClass1ToValueClass {
  import ValueClassLikeScala2SelectionDomain._

  test("case class with a private field falls back silently") {
    implicitly[Pick[PrivateField]].chosen shouldBe "fallback"
  }

  // unless -Xsource-features:case-apply-copy-access makes it as private as the constructor
  test("private-constructor value class is built through its synthetic apply, which is public on Scala 2") {
    implicitly[Pick[PrivateCtor]].chosen shouldBe "flat"
    implicitly[ValueClassLike[PrivateCtor, String]].apply("x").value shouldBe "x"
  }

  test("so is one next to an apply with an implicit parameter list, which is not used") {
    implicitly[ValueClassLike[Stamped, String]].from("a").map(_.value) shouldBe Right("a")
  }
}
