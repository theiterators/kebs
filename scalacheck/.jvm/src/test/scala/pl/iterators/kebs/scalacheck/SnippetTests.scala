package pl.iterators.kebs.scalacheck

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.testkit.SnippetCompiler

// compiling snippets needs the compiler, so on the JVM only
class SnippetTests extends AnyFunSuite with Matchers {
  private def error(expression: String): String = SnippetCompiler.errors(DerivationSnippets.of(expression)) match {
    case List(only) => only
    case errors     => fail(s"Expected one error: $errors")
  }

  test("a case class that cannot be built here is not generated") {
    error("implicitly[Arbitrary[Closed]]") should include("Closed")
  }

  // the implicit search hides kebs' errors on Scala 2, and some of them on Scala 3
  test("kebsAutoArbitrary called directly: why a type has no instance") {
    error("kebsAutoArbitrary[Closed]") should include("cannot be built here")
    error("kebsAutoArbitrary[Holder]") should startWith(
      "No org.scalacheck.Arbitrary[Snippet.Plain] in scope, and the field plain of Snippet.Holder needs it."
    )
    error("kebsAutoArbitrary[NoCases]") shouldBe
    "No org.scalacheck.Arbitrary[Snippet.NoCases] in scope. Kebs derives one only for case classes and sealed hierarchies outside the standard library: define or import an implicit org.scalacheck.Arbitrary[Snippet.NoCases]"
  }

  test("kebsAutoArbitrary called directly: a type that is never derived") {
    error("kebsAutoArbitrary[Plain]") shouldBe
    "Kebs derives an org.scalacheck.Arbitrary only for case classes and sealed hierarchies outside the standard library, not for Snippet.Plain: define or import an implicit org.scalacheck.Arbitrary[Snippet.Plain]"
    error("kebsAutoArbitrary[Option[Int]]") should include("outside the standard library, not for ")
  }

  test("kebsAutoArbitrary called directly: a type that has an instance") {
    error("kebsAutoArbitrary[Own]") shouldBe
    "An org.scalacheck.Arbitrary[Snippet.Own] is in scope already, and wins over a derived one: use it, for example with implicitly[org.scalacheck.Arbitrary[Snippet.Own]]"
  }

  test("errors have no colour codes") {
    List("Closed", "Holder", "NoCases", "Plain", "Own").map(tpe => error(s"kebsAutoArbitrary[$tpe]")).mkString should not include "\u001b"
  }
}

object DerivationSnippets {
  def of(expression: String): String = s"""
    object Snippet {
      import org.scalacheck.{Arbitrary, Gen}
      import pl.iterators.kebs.scalacheck.KebsArbitrarySupport._
      final case class Closed private (value: String, n: Int)
      object Closed { private def apply(value: String, n: Int): Closed = new Closed(value, n) }
      final class Plain(val i: Int)
      final case class Holder(name: String, plain: Plain)
      sealed trait NoCases
      final case class Own(i: Int)
      object Own { implicit val arbitrary: Arbitrary[Own] = Arbitrary(Gen.const(Own(1))) }
      val arbitrary = $expression
    }"""
}
