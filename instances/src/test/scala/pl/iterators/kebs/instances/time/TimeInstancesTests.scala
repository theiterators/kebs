package pl.iterators.kebs.instances.time

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.instances.TimeInstances
import pl.iterators.kebs.core.instances.InstanceConverter
import InstanceConverter.DecodeErrorException

import java.time._

class TimeInstancesTests extends AnyFunSuite with Matchers with TimeInstances {
  private def isScalaJS     = System.getProperty("java.vm.name") == "Scala.js"
  private def isScalaNative = System.getProperty("java.vm.name") == "Scala Native"

  test("a DayOfWeek is encoded as an Int and decoded back") {
    val ico   = implicitly[InstanceConverter[DayOfWeek, Int]]
    val value = 1
    val obj   = DayOfWeek.of(value)

    ico.encode(obj) shouldBe value
    ico.decode(value) shouldBe obj
  }

  test("what is not a DayOfWeek is rejected") {
    val ico   = implicitly[InstanceConverter[DayOfWeek, Int]]
    val value = 8

    assertThrows[DecodeErrorException](ico.decode(value))
  }

  test("a Duration is encoded as a String and decoded back") {
    val ico   = implicitly[InstanceConverter[Duration, String]]
    val value = "PT1H"
    val obj   = Duration.parse(value)

    ico.encode(obj) shouldBe value
    ico.decode(value) shouldBe obj
  }

  test("what is not a Duration is rejected") {
    val ico   = implicitly[InstanceConverter[Duration, String]]
    val value = "NotADuration"

    assertThrows[DecodeErrorException](ico.decode(value))
  }

  test("an Instant is encoded as a String and decoded back") {
    val ico   = implicitly[InstanceConverter[Instant, String]]
    val value = "2007-12-03T10:15:30Z"
    val obj   = Instant.parse(value)

    ico.encode(obj) shouldBe value
    ico.decode(value) shouldBe obj
  }

  test("what is not an Instant is rejected") {
    val ico   = implicitly[InstanceConverter[Instant, String]]
    val value = "NotAnInstant"

    assertThrows[DecodeErrorException](ico.decode(value))
  }

  test("a LocalDate is encoded as a String and decoded back") {
    val ico   = implicitly[InstanceConverter[LocalDate, String]]
    val value = "2007-12-03"
    val obj   = LocalDate.parse(value)

    ico.encode(obj) shouldBe value
    ico.decode(value) shouldBe obj
  }

  test("what is not a LocalDate is rejected") {
    val ico   = implicitly[InstanceConverter[LocalDate, String]]
    val value = "NotALocalDate"

    assertThrows[DecodeErrorException](ico.decode(value))
  }

  test("a LocalDateTime is encoded as a String and decoded back") {
    val ico   = implicitly[InstanceConverter[LocalDateTime, String]]
    val value = "2007-12-03T10:15:30"
    val obj   = LocalDateTime.parse(value)

    ico.encode(obj) shouldBe value
    ico.decode(value) shouldBe obj
  }

  test("what is not a LocalDateTime is rejected") {
    val ico   = implicitly[InstanceConverter[LocalDateTime, String]]
    val value = "NotALocalDateTime"

    assertThrows[DecodeErrorException](ico.decode(value))
  }

  test("a LocalTime is encoded as a String and decoded back") {
    val ico   = implicitly[InstanceConverter[LocalTime, String]]
    val value = "10:15:30"
    val obj   = LocalTime.parse(value)

    ico.encode(obj) shouldBe value
    ico.decode(value) shouldBe obj
  }

  test("what is not a LocalTime is rejected") {
    val ico   = implicitly[InstanceConverter[LocalTime, String]]
    val value = "NotALocalTime"

    assertThrows[DecodeErrorException](ico.decode(value))
  }

  test("a Month is encoded as an Int and decoded back") {
    val ico   = implicitly[InstanceConverter[Month, Int]]
    val value = 12
    val obj   = Month.of(value)

    ico.encode(obj) shouldBe value
    ico.decode(value) shouldBe obj
  }

  test("what is not a Month is rejected") {
    val ico   = implicitly[InstanceConverter[Month, Int]]
    val value = 13

    assertThrows[DecodeErrorException](ico.decode(value))
  }

  test("a MonthDay is encoded as a String and decoded back") {
    val ico   = implicitly[InstanceConverter[MonthDay, String]]
    val value = "--12-03"
    val obj   = MonthDay.parse(value)

    ico.encode(obj) shouldBe value
    ico.decode(value) shouldBe obj
  }

  test("what is not a MonthDay is rejected") {
    val ico   = implicitly[InstanceConverter[MonthDay, String]]
    val value = "NotAMonthDay"

    assertThrows[DecodeErrorException](ico.decode(value))
  }

  test("an OffsetDateTime is encoded as a String and decoded back") {
    val ico   = implicitly[InstanceConverter[OffsetDateTime, String]]
    val value = "2011-12-03T10:15:30+01:00"
    val obj   = OffsetDateTime.parse(value)

    ico.encode(obj) shouldBe value
    ico.decode(value) shouldBe obj
  }

  test("what is not an OffsetDateTime is rejected") {
    val ico   = implicitly[InstanceConverter[OffsetDateTime, String]]
    val value = "NotAnOffsetDateTime"

    assertThrows[DecodeErrorException](ico.decode(value))
  }

  test("an OffsetTime is encoded as a String and decoded back") {
    val ico   = implicitly[InstanceConverter[OffsetTime, String]]
    val value = "10:15:30+01:00"
    val obj   = OffsetTime.parse(value)

    ico.encode(obj) shouldBe value
    ico.decode(value) shouldBe obj
  }

  test("what is not an OffsetTime is rejected") {
    val ico   = implicitly[InstanceConverter[OffsetTime, String]]
    val value = "NotAnOffsetTime"

    assertThrows[DecodeErrorException](ico.decode(value))
  }

  test("a Period is encoded as a String and decoded back") {
    val ico   = implicitly[InstanceConverter[Period, String]]
    val value = "P2Y"
    val obj   = Period.parse(value)

    ico.encode(obj) shouldBe value
    ico.decode(value) shouldBe obj
  }

  test("what is not a Period is rejected") {
    val ico   = implicitly[InstanceConverter[Period, String]]
    val value = "NotAPeriod"

    assertThrows[DecodeErrorException](ico.decode(value))
  }

  test("a Year is encoded as an Int and decoded back") {
    val ico   = implicitly[InstanceConverter[Year, Int]]
    val value = 2007
    val obj   = Year.of(value)

    ico.encode(obj) shouldBe value
    ico.decode(value) shouldBe obj
  }

  test("what is not a Year is rejected") {
    val ico   = implicitly[InstanceConverter[Year, Int]]
    val value = Int.MinValue

    assertThrows[DecodeErrorException](ico.decode(value))
  }

  test("a YearMonth is encoded as a String and decoded back") {
    val ico   = implicitly[InstanceConverter[YearMonth, String]]
    val value = "2011-12"
    val obj   = YearMonth.parse(value)

    ico.encode(obj) shouldBe value
    ico.decode(value) shouldBe obj
  }

  test("what is not a YearMonth is rejected") {
    val ico   = implicitly[InstanceConverter[YearMonth, String]]
    val value = "NotAYearMonth"

    assertThrows[DecodeErrorException](ico.decode(value))
  }

  test("a ZoneId is encoded as a String and decoded back") {
    if (!isScalaJS && !isScalaNative) {
      val ico   = implicitly[InstanceConverter[ZoneId, String]]
      val value = "Europe/Warsaw"
      val obj   = ZoneId.of(value)

      ico.encode(obj) shouldBe value
      ico.decode(value) shouldBe obj
    }
  }

  test("what is not a ZoneId is rejected") {
    val ico   = implicitly[InstanceConverter[ZoneId, String]]
    val value = "NotAZoneId"

    assertThrows[DecodeErrorException](ico.decode(value))
  }

  test("a ZoneOffset is encoded as a String and decoded back") {
    val ico   = implicitly[InstanceConverter[ZoneOffset, String]]
    val value = "+01:00"
    val obj   = ZoneOffset.of(value)

    ico.encode(obj) shouldBe value
    ico.decode(value) shouldBe obj
  }

  test("what is not a ZoneOffset is rejected") {
    val ico   = implicitly[InstanceConverter[ZoneOffset, String]]
    val value = "NotAZoneOffset"

    assertThrows[DecodeErrorException](ico.decode(value))
  }

  test("a ZonedDateTime is encoded as a String and decoded back") {
    if (!isScalaJS && !isScalaNative) {
      val ico   = implicitly[InstanceConverter[ZonedDateTime, String]]
      val value = "2011-12-03T10:15:30+01:00[Europe/Warsaw]"
      val obj   = ZonedDateTime.parse(value)

      ico.encode(obj) shouldBe value
      ico.decode(value) shouldBe obj
    }
  }

  test("what is not a ZonedDateTime is rejected") {
    val ico   = implicitly[InstanceConverter[ZonedDateTime, String]]
    val value = "NotAZoneOffset"

    assertThrows[DecodeErrorException](ico.decode(value))
  }
}
