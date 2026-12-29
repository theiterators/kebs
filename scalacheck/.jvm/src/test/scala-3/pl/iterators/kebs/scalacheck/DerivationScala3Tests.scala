package pl.iterators.kebs.scalacheck

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.testkit.SnippetCompiler

// on Scala 2, an implicit macro that gives up only says that there is no instance
class DerivationScala3Tests extends AnyFunSuite with Matchers {
  test("a case class that cannot be built here: the error says why") {
    SnippetCompiler.errors(DerivationSnippets.of("implicitly[Arbitrary[Closed]]")).mkString should include("cannot be built here")
  }
}
