package pl.iterators.kebs.circe.formats

import io.circe.{Decoder, Encoder}
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.circe.KebsCirce
import pl.iterators.kebs.core.valueclasses.ValueClass

import scala.compiletime.testing.typeCheckErrors

object CirceScala3PrivateConstructorDomain {
  object Protocol extends KebsCirce

  // on Scala 3 their synthetic apply is as private as the constructor
  final case class Span private (from: Int, to: Int)
  final case class Badge private (value: String) derives ValueClass
  final case class Holder(badge: Badge)
}

// kebs 2 built these through Mirror.fromProduct, which the Scala team rules a leak (scala/scala3#27649)
class CirceScala3PrivateConstructorTests extends AnyFunSuite with Matchers {
  import CirceScala3PrivateConstructorDomain._

  test("a case class with a private constructor and no public apply is not decoded, and the error says why") {
    import Protocol._
    typeCheckErrors("Decoder[Span]").map(_.message).mkString should include("cannot be built here")
  }

  test("a value class with a private constructor and no public apply is not written as an object") {
    import Protocol._
    typeCheckErrors("Encoder[Holder]").map(_.message).mkString should include("cannot be built here")
  }
}
