package pl.iterators.kebs.circe

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.testkit.SnippetCompiler

// Inside an implicit search the error is that of a definition the expansion makes, which may not be referred to.
class CirceEnumNotDerivedScala2Tests extends AnyFunSuite with Matchers {
  private def errors(body: String, options: List[String] = Nil): List[String] = SnippetCompiler.errorsOf(
    List(s"""
    import io.circe.Encoder
    import pl.iterators.kebs.testkit.model._
    object Snippet {
      final case class Card(color: Color)
      object P extends pl.iterators.kebs.circe.KebsCirce
      import P._
      $body
    }"""),
    options
  )

  test("it is the only thing reported, with -Xlint as well") {
    val found = errors("val encoder: Encoder[Card] = implicitly[Encoder[Card]]", List("-Xlint", "-Xfatal-warnings"))
    found should have size 1
    found.head should include("Color is an enum: mix in KebsCirceEnums")
  }

  // shapeless types again what it finds: the annotation of the definition is lost, and the code would fail when it runs
  test("inside a derivation of circe-generic it still does not compile") {
    val found = errors("final case class Box(card: Card); val encoder = io.circe.generic.semiauto.deriveEncoder[Box]")
    info(found.mkString("\n"))
    found should have size 1
    found.head should include("Kebs has no instance for an enum here. Mix in the enum traits of the JSON module")
  }
}
