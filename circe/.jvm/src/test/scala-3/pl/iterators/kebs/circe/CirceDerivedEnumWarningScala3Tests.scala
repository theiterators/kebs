package pl.iterators.kebs.circe

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.testkit.SnippetCompiler

class CirceDerivedEnumWarningScala3Tests extends AnyFunSuite with Matchers {
  // the compiler shows one diagnostic at a place, and an expansion has one place
  test("of the enums of a class the first is reported") {
    val found = SnippetCompiler.warnings("""
      import io.circe.Encoder
      import pl.iterators.kebs.testkit.model.*
      object Snippet {
        final case class Parcel(color: Color, shipping: Shipping)
        object P extends pl.iterators.kebs.circe.KebsCirce
        import P.*
        val encoder: Encoder[Parcel] = summon[Encoder[Parcel]]
      }""")
    found should have size 1
    found.head should include("Color is an enum")
  }
}
