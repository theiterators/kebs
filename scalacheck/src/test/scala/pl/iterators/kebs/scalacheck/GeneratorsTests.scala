package pl.iterators.kebs.scalacheck

import org.scalacheck.rng.Seed
import org.scalacheck.{Arbitrary, Gen}
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

import java.net.URI
import java.time._

case class CollectionsSample(
    listOfNumbers: List[Int],
    arrayOfNumbers: Array[Int],
    setOfNumbers: Set[Int],
    vectorOfNumbers: Vector[Int],
    optionOfNumber: Option[Int],
    mapOfNumberString: Map[Int, String]
)

case class NonStandardTypesSample(
    instant: Instant,
    zonedDateTime: ZonedDateTime,
    localDateTime: LocalDateTime,
    localDate: LocalDate,
    localTime: LocalTime,
    duration: Duration,
    uri: URI
)

class GeneratorsTests extends AnyFunSuite with Matchers {
  import KebsArbitrarySupport._

  test("Collections sample test") {
    noException should be thrownBy generate[CollectionsSample]()
  }
  test("Non standard types sample test") {
    noException should be thrownBy generate[NonStandardTypesSample]()
  }

  test("java.time values are in UTC, and at the edges of days and years too") {
    val dateTimes = (1 to 300).map(seed => generate[ZonedDateTime](Seed(seed.toLong)))
    dateTimes.map(_.getZone).toSet shouldBe Set(ZoneOffset.UTC)
    dateTimes.map(_.toLocalTime) should contain(LocalTime.MIDNIGHT)
    dateTimes.map(_.getDayOfYear) should contain allOf (1, 366)
  }

  test("generate retries a generator that fails sometimes") {
    implicit val rarelyOne: Arbitrary[Int] = Arbitrary(Gen.choose(1, 10).suchThat(_ == 1))
    (1 to 100).map(seed => generate[Int](Seed(seed.toLong))).toSet shouldBe Set(1)
  }

  test("generate gives up on a generator that always fails") {
    implicit val never: Arbitrary[Int] = Arbitrary(Gen.fail)
    a[Gen.RetrievalError] should be thrownBy generate[Int]()
  }
}
