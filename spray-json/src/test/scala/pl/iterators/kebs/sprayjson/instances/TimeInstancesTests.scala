package pl.iterators.kebs.sprayjson.instances

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.instances.TimeInstances
import pl.iterators.kebs.sprayjson.KebsSprayJson
import pl.iterators.kebs.testkit.samples
import spray.json._

import java.time._

class TimeInstancesTests extends AnyFunSuite with Matchers with DefaultJsonProtocol with KebsSprayJson with TimeInstances {

  test("No ValueClassLike implicits derived") {
    import pl.iterators.kebs.core.macros.ValueClassLike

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

  test("DayOfWeek standard format") {
    val jf    = implicitly[JsonFormat[DayOfWeek]]
    val value = samples.dayOfWeek
    val obj   = DayOfWeek.of(value)

    jf.write(obj) shouldBe JsNumber(value)
    jf.read(JsNumber(value)) shouldBe obj
  }

  test("DayOfWeek wrong format exception") {
    val jf    = implicitly[JsonFormat[DayOfWeek]]
    val value = samples.notADayOfWeek

    assertThrows[DeserializationException](jf.read(JsNumber(value)))
  }

  test("Duration standard format") {
    val jf    = implicitly[JsonFormat[Duration]]
    val value = samples.duration
    val obj   = Duration.parse(value)

    jf.write(obj) shouldBe JsString(value)
    jf.read(JsString(value)) shouldBe obj
  }

  test("Duration wrong format exception") {
    val jf    = implicitly[JsonFormat[Duration]]
    val value = samples.notADuration

    assertThrows[DeserializationException](jf.read(JsString(value)))
  }

  test("Instant standard format") {
    val jf    = implicitly[JsonFormat[Instant]]
    val value = samples.instant
    val obj   = Instant.parse(value)

    jf.write(obj) shouldBe JsString(value)
    jf.read(JsString(value)) shouldBe obj
  }

  test("Instant wrong format exception") {
    val jf    = implicitly[JsonFormat[Instant]]
    val value = samples.notAnInstant

    assertThrows[DeserializationException](jf.read(JsString(value)))
  }

  test("LocalDate standard format") {
    val jf    = implicitly[JsonFormat[LocalDate]]
    val value = samples.localDate
    val obj   = LocalDate.parse(value)

    jf.write(obj) shouldBe JsString(value)
    jf.read(JsString(value)) shouldBe obj
  }

  test("LocalDate wrong format exception") {
    val jf    = implicitly[JsonFormat[LocalDate]]
    val value = samples.notALocalDate

    assertThrows[DeserializationException](jf.read(JsString(value)))
  }

  test("LocalDateTime standard format") {
    val jf    = implicitly[JsonFormat[LocalDateTime]]
    val value = samples.localDateTime
    val obj   = LocalDateTime.parse(value)

    jf.write(obj) shouldBe JsString(value)
    jf.read(JsString(value)) shouldBe obj
  }

  test("LocalDateTime wrong format exception") {
    val jf    = implicitly[JsonFormat[LocalDateTime]]
    val value = samples.notALocalDateTime

    assertThrows[DeserializationException](jf.read(JsString(value)))
  }

  test("LocalTime standard format") {
    val jf    = implicitly[JsonFormat[LocalTime]]
    val value = samples.localTime
    val obj   = LocalTime.parse(value)

    jf.write(obj) shouldBe JsString(value)
    jf.read(JsString(value)) shouldBe obj
  }

  test("LocalTime wrong format exception") {
    val jf    = implicitly[JsonFormat[LocalTime]]
    val value = samples.notALocalTime

    assertThrows[DeserializationException](jf.read(JsString(value)))
  }

  test("Month standard format") {
    val jf    = implicitly[JsonFormat[Month]]
    val value = samples.month
    val obj   = Month.of(value)

    jf.write(obj) shouldBe JsNumber(value)
    jf.read(JsNumber(value)) shouldBe obj
  }

  test("Month wrong format exception") {
    val jf    = implicitly[JsonFormat[Month]]
    val value = samples.notAMonth

    assertThrows[DeserializationException](jf.read(JsNumber(value)))
  }

  test("MonthDay standard format") {
    val jf    = implicitly[JsonFormat[MonthDay]]
    val value = samples.monthDay
    val obj   = MonthDay.parse(value)

    jf.write(obj) shouldBe JsString(value)
    jf.read(JsString(value)) shouldBe obj
  }

  test("MonthDay wrong format exception") {
    val jf    = implicitly[JsonFormat[MonthDay]]
    val value = samples.notAMonthDay

    assertThrows[DeserializationException](jf.read(JsString(value)))
  }

  test("OffsetDateTime standard format") {
    val jf    = implicitly[JsonFormat[OffsetDateTime]]
    val value = samples.offsetDateTime
    val obj   = OffsetDateTime.parse(value)

    jf.write(obj) shouldBe JsString(value)
    jf.read(JsString(value)) shouldBe obj
  }

  test("OffsetDateTime wrong format exception") {
    val jf    = implicitly[JsonFormat[OffsetDateTime]]
    val value = samples.notAnOffsetDateTime

    assertThrows[DeserializationException](jf.read(JsString(value)))
  }

  test("OffsetTime standard format") {
    val jf    = implicitly[JsonFormat[OffsetTime]]
    val value = samples.offsetTime
    val obj   = OffsetTime.parse(value)

    jf.write(obj) shouldBe JsString(value)
    jf.read(JsString(value)) shouldBe obj
  }

  test("OffsetTime wrong format exception") {
    val jf    = implicitly[JsonFormat[OffsetTime]]
    val value = samples.notAnOffsetTime

    assertThrows[DeserializationException](jf.read(JsString(value)))
  }

  test("Period standard format") {
    val jf    = implicitly[JsonFormat[Period]]
    val value = samples.period
    val obj   = Period.parse(value)

    jf.write(obj) shouldBe JsString(value)
    jf.read(JsString(value)) shouldBe obj
  }

  test("Period wrong format exception") {
    val jf    = implicitly[JsonFormat[Period]]
    val value = samples.notAPeriod

    assertThrows[DeserializationException](jf.read(JsString(value)))
  }

  test("Year standard format") {
    val jf    = implicitly[JsonFormat[Year]]
    val value = samples.year
    val obj   = Year.of(value)

    jf.write(obj) shouldBe JsNumber(value)
    jf.read(JsNumber(value)) shouldBe obj
  }

  test("Year wrong format exception") {
    val jf    = implicitly[JsonFormat[Year]]
    val value = samples.notAYear

    assertThrows[DeserializationException](jf.read(JsNumber(value)))
  }

  test("YearMonth standard format") {
    val jf    = implicitly[JsonFormat[YearMonth]]
    val value = samples.yearMonth
    val obj   = YearMonth.parse(value)

    jf.write(obj) shouldBe JsString(value)
    jf.read(JsString(value)) shouldBe obj
  }

  test("YearMonth wrong format exception") {
    val jf    = implicitly[JsonFormat[YearMonth]]
    val value = samples.notAYearMonth

    assertThrows[DeserializationException](jf.read(JsString(value)))
  }

  test("ZoneId standard format") {
    val jf    = implicitly[JsonFormat[ZoneId]]
    val value = samples.zoneId
    val obj   = ZoneId.of(value)

    jf.write(obj) shouldBe JsString(value)
    jf.read(JsString(value)) shouldBe obj
  }

  test("ZoneId wrong format exception") {
    val jf    = implicitly[JsonFormat[ZoneId]]
    val value = samples.notAZoneId

    assertThrows[DeserializationException](jf.read(JsString(value)))
  }

  test("ZoneOffset standard format") {
    val jf    = implicitly[JsonFormat[ZoneOffset]]
    val value = samples.zoneOffset
    val obj   = ZoneOffset.of(value)

    jf.write(obj) shouldBe JsString(value)
    jf.read(JsString(value)) shouldBe obj
  }

  test("ZoneOffset wrong format exception") {
    val jf    = implicitly[JsonFormat[ZoneOffset]]
    val value = samples.notAZoneOffset

    assertThrows[DeserializationException](jf.read(JsString(value)))
  }

  test("ZonedDateTime standard format") {
    val jf    = implicitly[JsonFormat[ZonedDateTime]]
    val value = samples.zonedDateTime
    val obj   = ZonedDateTime.parse(value)

    jf.write(obj) shouldBe JsString(value)
    jf.read(JsString(value)) shouldBe obj
  }

  test("ZonedDateTime wrong format exception") {
    val jf    = implicitly[JsonFormat[ZonedDateTime]]
    val value = samples.notAZoneOffset

    assertThrows[DeserializationException](jf.read(JsString(value)))
  }

}
