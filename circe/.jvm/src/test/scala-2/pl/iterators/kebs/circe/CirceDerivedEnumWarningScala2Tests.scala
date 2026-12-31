package pl.iterators.kebs.circe

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.testkit.SnippetCompiler

// Inside an implicit search the warning is a deprecation of a method that the expansion defines.
class CirceDerivedEnumWarningScala2Tests extends AnyFunSuite with Matchers {
  private def snippet(of: String) = s"""
    import io.circe.Encoder
    import pl.iterators.kebs.testkit.model._
    object Snippet {
      final case class Parcel(color: Color, shipping: Shipping)
      object P extends pl.iterators.kebs.circe.KebsCirce
      import P._
      val encoder: Encoder[$of] = implicitly[Encoder[$of]]
    }"""

  test("the method of the warning is nothing for -Xlint to report") {
    val found = SnippetCompiler.warningsOf(List(snippet("Color")), List("-Xlint"))
    found should have size 1
    found.head should include("Color is an enum")
  }

  // by the compiler: sbt shows one warning at a place
  test("each enum of a class is reported") {
    val found = SnippetCompiler.warnings(snippet("Parcel"))
    found should have size 2
    found.head should include("Color is an enum")
    found.last should include("Shipping is an enum")
  }
}
