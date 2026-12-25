package pl.iterators.kebs.circe.formats

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.circe.KebsCirce
import pl.iterators.kebs.testkit.compileErrors

object CirceUnderivableTypesTestDomain {
  object Protocol extends KebsCirce

  trait Open
  final case class ByOpen(counts: Map[Open, Int])
}

class CirceUnderivableTypesTests extends AnyFunSuite with Matchers {
  import CirceUnderivableTypesTestDomain._
  import Protocol._

  private val open = "pl.iterators.kebs.circe.formats.CirceUnderivableTypesTestDomain.Open"
  private def cannotDerive(typeClass: String, tpe: String, why: String): String =
    s"Kebs cannot derive io.circe.$typeClass[$tpe]: $tpe $why. " +
      s"Use the instance in scope, if there is one, or define an implicit io.circe.$typeClass[$tpe]"

  test("a derive method says why it does not derive a type") {
    val notDerived = "is not a case class or a sealed hierarchy"
    compileErrors("deriveEncoder[Open]") shouldBe List(cannotDerive("Encoder", open, notDerived))
    compileErrors("deriveDecoder[Open]") shouldBe List(cannotDerive("Decoder", open, notDerived))
    compileErrors("deriveCodec[Open]") shouldBe List(cannotDerive("Decoder", open, notDerived))
    compileErrors("deriveEncoder[Option[Int]]") shouldBe List(
      cannotDerive("Encoder", "scala.Option[scala.Int]", "belongs to the standard library")
    )
  }

  test("a field that is a map whose keys have no KeyEncoder") {
    compileErrors("deriveEncoder[ByOpen]").mkString should endWith(
      s"or what it lacks: io.circe.KeyEncoder[$open] for its keys or io.circe.Encoder[scala.Int] for its values"
    )
  }
}
