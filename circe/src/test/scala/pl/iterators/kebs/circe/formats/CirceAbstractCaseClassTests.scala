package pl.iterators.kebs.circe.formats

import io.circe.parser.decode
import io.circe.syntax._
import io.circe.{Decoder, Encoder}
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.circe.KebsCirce
import pl.iterators.kebs.testkit.compileErrors

object CirceAbstractCaseClassTestDomain {
  object Protocol extends KebsCirce

  // no synthetic apply and no copy: every value goes through the companion
  sealed abstract case class Ascending private (low: Int, high: Int)
  object Ascending {
    def apply(low: Int, high: Int): Ascending = {
      require(low <= high, "low above high")
      new Ascending(low, high) {}
    }
  }

  sealed abstract case class Unbuildable(low: Int, high: Int)
}

class CirceAbstractCaseClassTests extends AnyFunSuite with Matchers {
  import CirceAbstractCaseClassTestDomain._
  import Protocol._

  test("an abstract case class is built through its companion's apply") {
    implicit val decoder: Decoder[Ascending] = deriveDecoder[Ascending]
    implicit val encoder: Encoder[Ascending] = deriveEncoder[Ascending]
    Ascending(1, 2).asJson.noSpaces shouldBe """{"low":1,"high":2}"""
    decode[Ascending]("""{"low":1,"high":2}""") shouldBe Right(Ascending(1, 2))
    decode[Ascending]("""{"low":2,"high":1}""").left.map(_.getMessage).left.toOption.get should include("low above high")
  }

  test("an abstract case class without an apply is not decoded, and the error says how to have it built") {
    compileErrors("deriveDecoder[Unbuildable]").mkString should include("Unbuildable cannot be built here")
  }

  test("an abstract case class is written, apply or not") {
    deriveEncoder[Unbuildable].apply(new Unbuildable(1, 2) {}).noSpaces shouldBe """{"low":1,"high":2}"""
  }
}
