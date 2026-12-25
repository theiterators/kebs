package pl.iterators.kebs.sprayjson.instances

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.instances.TimeInstances
import pl.iterators.kebs.sprayjson.KebsSprayJson
import pl.iterators.kebs.testkit.samples
import spray.json._

import java.time._

class TimeInstancesTests extends AnyFunSuite with Matchers with DefaultJsonProtocol with KebsSprayJson with TimeInstances {

  test("a type with an InstanceConverter has no ValueClassLike") {
    import pl.iterators.kebs.core.valueclasses.ValueClassLike

    "implicitly[ValueClassLike[DayOfWeek, Int]]" shouldNot typeCheck
    "implicitly[ValueClassLike[Int, DayOfWeek]]" shouldNot typeCheck
    "implicitly[ValueClassLike[Duration, String]]" shouldNot typeCheck
    "implicitly[ValueClassLike[String, Duration]]" shouldNot typeCheck
    "implicitly[ValueClassLike[Instant, String]]" shouldNot typeCheck
    "implicitly[ValueClassLike[String, Instant]]" shouldNot typeCheck
    "implicitly[ValueClassLike[LocalDate, String]]" shouldNot typeCheck
    "implicitly[ValueClassLike[String, LocalDate]]" shouldNot typeCheck
    "implicitly[ValueClassLike[LocalDateTime, String]]" shouldNot typeCheck
    "implicitly[ValueClassLike[String, LocalDateTime]]" shouldNot typeCheck
    "implicitly[ValueClassLike[LocalTime, String]]" shouldNot typeCheck
    "implicitly[ValueClassLike[String, LocalTime]]" shouldNot typeCheck
    "implicitly[ValueClassLike[Month, Int]]" shouldNot typeCheck
    "implicitly[ValueClassLike[Int, Month]]" shouldNot typeCheck
    "implicitly[ValueClassLike[MonthDay, String]]" shouldNot typeCheck
    "implicitly[ValueClassLike[String, MonthDay]]" shouldNot typeCheck
    "implicitly[ValueClassLike[OffsetDateTime, String]]" shouldNot typeCheck
    "implicitly[ValueClassLike[String, OffsetDateTime]]" shouldNot typeCheck
    "implicitly[ValueClassLike[OffsetTime, String]]" shouldNot typeCheck
    "implicitly[ValueClassLike[String, OffsetTime]]" shouldNot typeCheck
    "implicitly[ValueClassLike[Period, String]]" shouldNot typeCheck
    "implicitly[ValueClassLike[String, Period]]" shouldNot typeCheck
    "implicitly[ValueClassLike[Year, Int]]" shouldNot typeCheck
    "implicitly[ValueClassLike[Int, Year]]" shouldNot typeCheck
    "implicitly[ValueClassLike[YearMonth, String]]" shouldNot typeCheck
    "implicitly[ValueClassLike[String, YearMonth]]" shouldNot typeCheck
    "implicitly[ValueClassLike[ZoneId, String]]" shouldNot typeCheck
    "implicitly[ValueClassLike[String, ZoneId]]" shouldNot typeCheck
    "implicitly[ValueClassLike[ZoneOffset, String]]" shouldNot typeCheck
    "implicitly[ValueClassLike[String, ZoneOffset]]" shouldNot typeCheck
    "implicitly[ValueClassLike[ZonedDateTime, String]]" shouldNot typeCheck
    "implicitly[ValueClassLike[String, ZonedDateTime]]" shouldNot typeCheck
  }

  test("a DayOfWeek is written in its standard format and read back") {
    val jf    = implicitly[JsonFormat[DayOfWeek]]
    val value = samples.dayOfWeek
    val obj   = DayOfWeek.of(value)

    jf.write(obj) shouldBe JsNumber(value)
    jf.read(JsNumber(value)) shouldBe obj
  }

  test("what is not a DayOfWeek is rejected") {
    val jf    = implicitly[JsonFormat[DayOfWeek]]
    val value = samples.notADayOfWeek

    assertThrows[DeserializationException](jf.read(JsNumber(value)))
  }

  test("a Duration is written in its standard format and read back") {
    val jf    = implicitly[JsonFormat[Duration]]
    val value = samples.duration
    val obj   = Duration.parse(value)

    jf.write(obj) shouldBe JsString(value)
    jf.read(JsString(value)) shouldBe obj
  }

  test("what is not a Duration is rejected") {
    val jf    = implicitly[JsonFormat[Duration]]
    val value = samples.notADuration

    assertThrows[DeserializationException](jf.read(JsString(value)))
  }

  test("an Instant is written in its standard format and read back") {
    val jf    = implicitly[JsonFormat[Instant]]
    val value = samples.instant
    val obj   = Instant.parse(value)

    jf.write(obj) shouldBe JsString(value)
    jf.read(JsString(value)) shouldBe obj
  }

  test("what is not an Instant is rejected") {
    val jf    = implicitly[JsonFormat[Instant]]
    val value = samples.notAnInstant

    assertThrows[DeserializationException](jf.read(JsString(value)))
  }

  test("a LocalDate is written in its standard format and read back") {
    val jf    = implicitly[JsonFormat[LocalDate]]
    val value = samples.localDate
    val obj   = LocalDate.parse(value)

    jf.write(obj) shouldBe JsString(value)
    jf.read(JsString(value)) shouldBe obj
  }

  test("what is not a LocalDate is rejected") {
    val jf    = implicitly[JsonFormat[LocalDate]]
    val value = samples.notALocalDate

    assertThrows[DeserializationException](jf.read(JsString(value)))
  }

  test("a LocalDateTime is written in its standard format and read back") {
    val jf    = implicitly[JsonFormat[LocalDateTime]]
    val value = samples.localDateTime
    val obj   = LocalDateTime.parse(value)

    jf.write(obj) shouldBe JsString(value)
    jf.read(JsString(value)) shouldBe obj
  }

  test("what is not a LocalDateTime is rejected") {
    val jf    = implicitly[JsonFormat[LocalDateTime]]
    val value = samples.notALocalDateTime

    assertThrows[DeserializationException](jf.read(JsString(value)))
  }

  test("a LocalTime is written in its standard format and read back") {
    val jf    = implicitly[JsonFormat[LocalTime]]
    val value = samples.localTime
    val obj   = LocalTime.parse(value)

    jf.write(obj) shouldBe JsString(value)
    jf.read(JsString(value)) shouldBe obj
  }

  test("what is not a LocalTime is rejected") {
    val jf    = implicitly[JsonFormat[LocalTime]]
    val value = samples.notALocalTime

    assertThrows[DeserializationException](jf.read(JsString(value)))
  }

  test("a Month is written in its standard format and read back") {
    val jf    = implicitly[JsonFormat[Month]]
    val value = samples.month
    val obj   = Month.of(value)

    jf.write(obj) shouldBe JsNumber(value)
    jf.read(JsNumber(value)) shouldBe obj
  }

  test("what is not a Month is rejected") {
    val jf    = implicitly[JsonFormat[Month]]
    val value = samples.notAMonth

    assertThrows[DeserializationException](jf.read(JsNumber(value)))
  }

  test("a MonthDay is written in its standard format and read back") {
    val jf    = implicitly[JsonFormat[MonthDay]]
    val value = samples.monthDay
    val obj   = MonthDay.parse(value)

    jf.write(obj) shouldBe JsString(value)
    jf.read(JsString(value)) shouldBe obj
  }

  test("what is not a MonthDay is rejected") {
    val jf    = implicitly[JsonFormat[MonthDay]]
    val value = samples.notAMonthDay

    assertThrows[DeserializationException](jf.read(JsString(value)))
  }

  test("an OffsetDateTime is written in its standard format and read back") {
    val jf    = implicitly[JsonFormat[OffsetDateTime]]
    val value = samples.offsetDateTime
    val obj   = OffsetDateTime.parse(value)

    jf.write(obj) shouldBe JsString(value)
    jf.read(JsString(value)) shouldBe obj
  }

  test("what is not an OffsetDateTime is rejected") {
    val jf    = implicitly[JsonFormat[OffsetDateTime]]
    val value = samples.notAnOffsetDateTime

    assertThrows[DeserializationException](jf.read(JsString(value)))
  }

  test("an OffsetTime is written in its standard format and read back") {
    val jf    = implicitly[JsonFormat[OffsetTime]]
    val value = samples.offsetTime
    val obj   = OffsetTime.parse(value)

    jf.write(obj) shouldBe JsString(value)
    jf.read(JsString(value)) shouldBe obj
  }

  test("what is not an OffsetTime is rejected") {
    val jf    = implicitly[JsonFormat[OffsetTime]]
    val value = samples.notAnOffsetTime

    assertThrows[DeserializationException](jf.read(JsString(value)))
  }

  test("a Period is written in its standard format and read back") {
    val jf    = implicitly[JsonFormat[Period]]
    val value = samples.period
    val obj   = Period.parse(value)

    jf.write(obj) shouldBe JsString(value)
    jf.read(JsString(value)) shouldBe obj
  }

  test("what is not a Period is rejected") {
    val jf    = implicitly[JsonFormat[Period]]
    val value = samples.notAPeriod

    assertThrows[DeserializationException](jf.read(JsString(value)))
  }

  test("a Year is written in its standard format and read back") {
    val jf    = implicitly[JsonFormat[Year]]
    val value = samples.year
    val obj   = Year.of(value)

    jf.write(obj) shouldBe JsNumber(value)
    jf.read(JsNumber(value)) shouldBe obj
  }

  test("what is not a Year is rejected") {
    val jf    = implicitly[JsonFormat[Year]]
    val value = samples.notAYear

    assertThrows[DeserializationException](jf.read(JsNumber(value)))
  }

  test("a YearMonth is written in its standard format and read back") {
    val jf    = implicitly[JsonFormat[YearMonth]]
    val value = samples.yearMonth
    val obj   = YearMonth.parse(value)

    jf.write(obj) shouldBe JsString(value)
    jf.read(JsString(value)) shouldBe obj
  }

  test("what is not a YearMonth is rejected") {
    val jf    = implicitly[JsonFormat[YearMonth]]
    val value = samples.notAYearMonth

    assertThrows[DeserializationException](jf.read(JsString(value)))
  }

  test("a ZoneId is written in its standard format and read back") {
    val jf    = implicitly[JsonFormat[ZoneId]]
    val value = samples.zoneId
    val obj   = ZoneId.of(value)

    jf.write(obj) shouldBe JsString(value)
    jf.read(JsString(value)) shouldBe obj
  }

  test("what is not a ZoneId is rejected") {
    val jf    = implicitly[JsonFormat[ZoneId]]
    val value = samples.notAZoneId

    assertThrows[DeserializationException](jf.read(JsString(value)))
  }

  test("a ZoneOffset is written in its standard format and read back") {
    val jf    = implicitly[JsonFormat[ZoneOffset]]
    val value = samples.zoneOffset
    val obj   = ZoneOffset.of(value)

    jf.write(obj) shouldBe JsString(value)
    jf.read(JsString(value)) shouldBe obj
  }

  test("what is not a ZoneOffset is rejected") {
    val jf    = implicitly[JsonFormat[ZoneOffset]]
    val value = samples.notAZoneOffset

    assertThrows[DeserializationException](jf.read(JsString(value)))
  }

  test("a ZonedDateTime is written in its standard format and read back") {
    val jf    = implicitly[JsonFormat[ZonedDateTime]]
    val value = samples.zonedDateTime
    val obj   = ZonedDateTime.parse(value)

    jf.write(obj) shouldBe JsString(value)
    jf.read(JsString(value)) shouldBe obj
  }

  test("what is not a ZonedDateTime is rejected") {
    val jf    = implicitly[JsonFormat[ZonedDateTime]]
    val value = samples.notAZoneOffset

    assertThrows[DeserializationException](jf.read(JsString(value)))
  }

}
