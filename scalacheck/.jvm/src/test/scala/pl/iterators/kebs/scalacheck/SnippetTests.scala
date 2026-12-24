package pl.iterators.kebs.scalacheck

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

// compiling snippets needs the compiler, so on the JVM only
class SnippetTests extends AnyFunSuite with Matchers {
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
