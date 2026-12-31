package pl.iterators.kebs.scalacheck

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.testkit.SnippetCompiler

// in this module, because its tests have a compiler for snippets
class DeprecatedObjectsTests extends AnyFunSuite with Matchers {
  private def warnings(imports: String): List[String] = SnippetCompiler.warnings(s"""
    object Snippet {
      $imports
      val arbitrary = implicitly[org.scalacheck.Arbitrary[Seq[Int]]]
    }""")

  test("an implicit of an object of kebs is reported, with what to do instead") {
    val reported = warnings("import pl.iterators.kebs.scalacheck.KebsArbitrarySupport._")
    reported should not be empty
    all(reported) should include(
      "extend the trait KebsScalacheck in an object of your own and import that: the ready-made objects are removed in kebs 4"
    )
  }

  test("an object of your own that extends the trait is not reported") {
    warnings("object Generators extends pl.iterators.kebs.scalacheck.KebsScalacheck; import Generators._") shouldBe empty
  }

  test("the name the trait had in kebs 2 is reported, with the new one") {
    val reported = warnings("object Generators extends pl.iterators.kebs.scalacheck.KebsArbitrarySupport; import Generators._")
    reported should not be empty
    all(reported) should include("use KebsScalacheck: the old names are removed in kebs 4")
  }
}
