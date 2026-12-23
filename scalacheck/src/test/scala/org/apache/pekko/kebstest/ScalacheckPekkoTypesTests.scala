package org.apache.pekko.kebstest

import org.scalacheck.rng.Seed
import org.scalacheck.{Arbitrary, Gen}
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.scalacheck.KebsArbitrarySupport

// the JSON modules leave pekko's sealed types to pekko-http; in this package, these are pekko's to kebs
object PekkoTypesDomain {
  sealed abstract class OfferResult
  sealed abstract class CompletionResult extends OfferResult
  object OfferResult {
    case object Enqueued                    extends OfferResult
    final case class Failure(cause: String) extends CompletionResult
    case object Closed                      extends CompletionResult
  }
  final case class Response(result: OfferResult, id: Long)
}

class ScalacheckPekkoTypesTests extends AnyFunSuite with Matchers {
  import KebsArbitrarySupport._
  import PekkoTypesDomain._

  test("a sealed hierarchy of pekko's, as in pekko's QueueOfferResult") {
    val arbitrary = implicitly[Arbitrary[Response]]
    val results   = (1 to 300).map(seed => arbitrary.arbitrary.pureApply(Gen.Parameters.default, Seed(seed.toLong)).result)
    results.map(_.getClass).toSet shouldBe Set(OfferResult.Enqueued.getClass, classOf[OfferResult.Failure], OfferResult.Closed.getClass)
  }
}
