package pl.iterators.kebs.instances.time.mixins

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.instances.InstanceConverter

import java.time._

class NumericMixinsTests extends AnyFunSuite with Matchers {
  private def check[T, A](value: T, encoded: A)(implicit converter: InstanceConverter[T, A]) = {
    converter.encode(value) shouldBe encoded
    converter.decode(encoded) shouldBe value
  }

  test("Duration as a number") {
    object Nanos   extends DurationNanosLong
    object Millis  extends DurationMillisLong
    object Seconds extends DurationSecondsLong
    object Minutes extends DurationMinutesLong
    check(Duration.ofMinutes(2), 120000000000L)(Nanos.durationNanosFormatter)
    check(Duration.ofMinutes(2), 120000L)(Millis.durationMillisFormatter)
    check(Duration.ofMinutes(2), 120L)(Seconds.durationSecondsFormatter)
    check(Duration.ofMinutes(2), 2L)(Minutes.durationMinutesFormatter)
  }

  test("Instant as a number") {
    object Millis  extends InstantEpochMilliLong
    object Seconds extends InstantEpochSecondLong
    check(Instant.ofEpochSecond(5), 5000L)(Millis.instantEpochMilliFormatter)
    check(Instant.ofEpochSecond(5), 5L)(Seconds.instantEpochSecondFormatter)
  }

  test("Period as a number") {
    object Days   extends PeriodDaysInt
    object Months extends PeriodMonthsInt
    object Years  extends PeriodYearsInt
    check(Period.ofDays(3), 3)(Days.periodDaysFormatter)
    check(Period.ofMonths(3), 3)(Months.periodMonthsFormatter)
    check(Period.ofYears(3), 3)(Years.periodYearsFormatter)
  }
}
