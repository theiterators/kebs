package pl.iterators.kebs.scalacheck

import org.scalacheck.Arbitrary
import org.scalacheck.rng.Seed
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

import java.net.URL
import java.time._
import java.util.TimeZone

// Scala.js and Native have no java.net.URL, and no time zone to set
class JvmGeneratorsTests extends AnyFunSuite with Matchers {
  import KebsArbitrarySupport._

  test("a URL is generated") {
    noException should be thrownBy generate[URL]()
  }

  private def generated[T: Arbitrary]: List[T] = (1 to 300).toList.map(seed => generate[T](Seed(seed.toLong)))

  private def inTimeZone[A](id: String)(body: => A): A = {
    val host = TimeZone.getDefault
    TimeZone.setDefault(TimeZone.getTimeZone(id))
    try body
    finally TimeZone.setDefault(host)
  }

  private def isTheSameInEveryTimeZone[T: Arbitrary] =
    inTimeZone("Pacific/Kiritimati")(generated[T]).zip(inTimeZone("America/Los_Angeles")(generated[T])).filter { case (east, west) =>
      east != west
    } shouldBe Nil

  test("java.time values do not depend on the host's time zone") {
    isTheSameInEveryTimeZone[Instant]
    isTheSameInEveryTimeZone[ZonedDateTime]
    isTheSameInEveryTimeZone[LocalDateTime]
    isTheSameInEveryTimeZone[LocalDate]
    isTheSameInEveryTimeZone[LocalTime]
  }
}
