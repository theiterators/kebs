package pl.iterators.kebs.core

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.valueclasses.{CaseClass1ToValueClass, ValueClassLike}

import scala.compiletime.testing.typeCheckErrors

object ValueClassLikeScala3SelectionDomain {
  // on Scala 3 their synthetic apply is as hidden as the constructor
  final case class ProtectedCtor protected (value: Int)
  object ProtectedCtor {
    def from(value: Int): ProtectedCtor = new ProtectedCtor(value)
  }
  final case class PrivateCtor private (value: String)
  object PrivateCtor {
    def from(value: String): PrivateCtor = new PrivateCtor(value)
  }
  final case class PrivateField(private val value: Int)

  final class Suffix(val text: String)
  final case class Contextual(value: String)
  object Contextual {
    def apply(value: String)(using suffix: Suffix): Contextual = new Contextual(value + suffix.text)
  }
  final case class Stamped private (value: String)
  object Stamped {
    def apply(value: String)(using suffix: Suffix): Stamped = new Stamped(value + suffix.text)
  }
}

// kebs 2 built these through Mirror.fromProduct, which the Scala team rules a leak (scala/scala3#27649)
class ValueClassLikeScala3SelectionTests extends AnyFunSuite with Matchers with CaseClass1ToValueClass {
  import ValueClassLikeScala3SelectionDomain._

  test("private-constructor value class without a public apply falls back silently") {
    implicitly[Pick[PrivateCtor]].chosen shouldBe "fallback"
  }

  test("a direct search for a ValueClassLike kebs cannot derive says what kebs needs") {
    typeCheckErrors("implicitly[ValueClassLike[PrivateCtor, String]]").map(_.message).mkString should include("accessible here")
  }

  test("what marks a value class, in Scala 3's terms") {
    val message = typeCheckErrors("implicitly[ValueClassLike[PrivateCtor, String]]").map(_.message).mkString
    message should include("(derives ValueClass, CaseClass1ToValueClass in scope, or an implicit ValueClass.derived in its companion)")
    message should include("An opaque type has one if its companion extends Opaque of kebs-opaque. Otherwise")
  }

  test("an apply with a using clause is not used, also where it could be called") {
    given Suffix = new Suffix("!")
    implicitly[ValueClassLike[Contextual, String]].from("a").map(_.value) shouldBe Right("a")
    implicitly[Pick[Stamped]].chosen shouldBe "fallback"
  }

  test("protected-constructor value class without a public apply falls back silently") {
    implicitly[Pick[ProtectedCtor]].chosen shouldBe "fallback"
  }

  test("case class with a private field gets the flat instance and round-trips") {
    implicitly[Pick[PrivateField]].chosen shouldBe "flat"
    val rep = implicitly[ValueClassLike[PrivateField, Int]]
    rep.unapply(rep.apply(7)) shouldBe 7
  }
}
