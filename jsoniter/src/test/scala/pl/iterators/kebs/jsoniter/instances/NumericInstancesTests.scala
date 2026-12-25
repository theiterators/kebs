package pl.iterators.kebs.jsoniter.instances

import com.github.plokhotnyuk.jsoniter_scala.core._
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.instances.InstanceConverter
import pl.iterators.kebs.instances.TimeInstances
import pl.iterators.kebs.instances.time.LocalDateString
import pl.iterators.kebs.instances.time.mixins.{DurationNanosLong, InstantEpochMilliLong}
import pl.iterators.kebs.jsoniter.KebsJsoniter

import java.time.{Duration, Instant, LocalDate}

object NumericInstancesTestDomain {
  final case class Meeting(start: Instant, length: Duration, day: LocalDate)

  object Composed extends KebsJsoniter with InstantEpochMilliLong with DurationNanosLong with LocalDateString
  object Defined  extends KebsJsoniter with TimeInstances {
    implicit val instantAsMillis: InstanceConverter[Instant, Long] =
      InstanceConverter[Instant, Long](_.toEpochMilli, Instant.ofEpochMilli)
  }
}

class NumericInstancesTests extends AnyFunSuite with Matchers {
  import NumericInstancesTestDomain._

  private val meeting = Meeting(Instant.ofEpochMilli(123456789), Duration.ofNanos(5), LocalDate.of(2007, 12, 3))

  test("numeric traits next to the String traits of other types") {
    import Composed._
    val json = """{"start":123456789,"length":5,"day":"2007-12-03"}"""
    writeToString(meeting) shouldBe json
    readFromString[Meeting](json) shouldBe meeting
  }

  test("a converter defined in the protocol wins over the one of TimeInstances") {
    import Defined._
    val json = """{"start":123456789,"length":"PT0.000000005S","day":"2007-12-03"}"""
    writeToString(meeting) shouldBe json
    readFromString[Meeting](json) shouldBe meeting
  }
}
