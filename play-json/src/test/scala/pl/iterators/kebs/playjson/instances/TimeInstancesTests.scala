package pl.iterators.kebs.playjson.instances

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.valueclasses.ValueClassLike
import pl.iterators.kebs.instances.TimeInstances
import pl.iterators.kebs.testkit.samples
import play.api.libs.json.{Format, JsError, JsNumber, JsString, JsSuccess}

import java.time._

class TimeInstancesTests extends AnyFunSuite with Matchers with TimeInstances {
  private def isScalaJS = System.getProperty("java.vm.name") == "Scala.js"
  import pl.iterators.kebs.playjson._
  test("a type with an InstanceConverter has no ValueClassLike") {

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
    val jf    = implicitly[Format[DayOfWeek]]
    val value = samples.dayOfWeek
    val obj   = DayOfWeek.of(value)

    jf.writes(obj) shouldBe JsNumber(value)
    jf.reads(JsNumber(value)) shouldBe JsSuccess(obj)
  }

  test("what is not a DayOfWeek is rejected") {
    val jf    = implicitly[Format[DayOfWeek]]
    val value = samples.notADayOfWeek

    jf.reads(JsNumber(value)) shouldBe a[JsError]
  }

  test("a Duration is written in its standard format and read back") {
    val jf    = implicitly[Format[Duration]]
    val value = samples.duration
    val obj   = Duration.parse(value)

    jf.writes(obj) shouldBe JsString(value)
    jf.reads(JsString(value)) shouldBe JsSuccess(obj)
  }

  test("what is not a Duration is rejected") {
    val jf    = implicitly[Format[Duration]]
    val value = samples.notADuration

    jf.reads(JsString(value)) shouldBe a[JsError]
  }

  test("an Instant is written in its standard format and read back") {
    val jf    = implicitly[Format[Instant]]
    val value = samples.instant
    val obj   = Instant.parse(value)

    jf.writes(obj) shouldBe JsString(value)
    jf.reads(JsString(value)) shouldBe JsSuccess(obj)
  }

  test("what is not an Instant is rejected") {
    val jf    = implicitly[Format[Instant]]
    val value = samples.notAnInstant

    jf.reads(JsString(value)) shouldBe a[JsError]
  }

  test("a LocalDate is written in its standard format and read back") {
    val jf    = implicitly[Format[LocalDate]]
    val value = samples.localDate
    val obj   = LocalDate.parse(value)

    jf.writes(obj) shouldBe JsString(value)
    jf.reads(JsString(value)) shouldBe JsSuccess(obj)
  }

  test("what is not a LocalDate is rejected") {
    val jf    = implicitly[Format[LocalDate]]
    val value = samples.notALocalDate

    jf.reads(JsString(value)) shouldBe a[JsError]
  }

  test("a LocalDateTime is written in its standard format and read back") {
    val jf    = implicitly[Format[LocalDateTime]]
    val value = samples.localDateTime
    val obj   = LocalDateTime.parse(value)

    jf.writes(obj) shouldBe JsString(value)
    jf.reads(JsString(value)) shouldBe JsSuccess(obj)
  }

  test("what is not a LocalDateTime is rejected") {
    val jf    = implicitly[Format[LocalDateTime]]
    val value = samples.notALocalDateTime

    jf.reads(JsString(value)) shouldBe a[JsError]
  }

  test("a LocalTime is written in its standard format and read back") {
    val jf    = implicitly[Format[LocalTime]]
    val value = samples.localTime
    val obj   = LocalTime.parse(value)

    jf.writes(obj) shouldBe JsString(value)
    jf.reads(JsString(value)) shouldBe JsSuccess(obj)
  }

  test("what is not a LocalTime is rejected") {
    val jf    = implicitly[Format[LocalTime]]
    val value = samples.notALocalTime

    jf.reads(JsString(value)) shouldBe a[JsError]
  }

  test("a Month is written in its standard format and read back") {
    val jf    = implicitly[Format[Month]]
    val value = samples.month
    val obj   = Month.of(value)

    jf.writes(obj) shouldBe JsNumber(value)
    jf.reads(JsNumber(value)) shouldBe JsSuccess(obj)
  }

  test("what is not a Month is rejected") {
    val jf    = implicitly[Format[Month]]
    val value = samples.notAMonth

    jf.reads(JsNumber(value)) shouldBe a[JsError]
  }

  test("a MonthDay is written in its standard format and read back") {
    val jf    = implicitly[Format[MonthDay]]
    val value = samples.monthDay
    val obj   = MonthDay.parse(value)

    jf.writes(obj) shouldBe JsString(value)
    jf.reads(JsString(value)) shouldBe JsSuccess(obj)
  }

  test("what is not a MonthDay is rejected") {
    val jf    = implicitly[Format[MonthDay]]
    val value = samples.notAMonthDay

    jf.reads(JsString(value)) shouldBe a[JsError]
  }

  test("an OffsetDateTime is written in its standard format and read back") {
    val jf    = implicitly[Format[OffsetDateTime]]
    val value = samples.offsetDateTime
    val obj   = OffsetDateTime.parse(value)

    jf.writes(obj) shouldBe JsString(value)
    jf.reads(JsString(value)) shouldBe JsSuccess(obj)
  }

  test("what is not an OffsetDateTime is rejected") {
    val jf    = implicitly[Format[OffsetDateTime]]
    val value = samples.notAnOffsetDateTime

    jf.reads(JsString(value)) shouldBe a[JsError]
  }

  test("an OffsetTime is written in its standard format and read back") {
    val jf    = implicitly[Format[OffsetTime]]
    val value = samples.offsetTime
    val obj   = OffsetTime.parse(value)

    jf.writes(obj) shouldBe JsString(value)
    jf.reads(JsString(value)) shouldBe JsSuccess(obj)
  }

  test("what is not an OffsetTime is rejected") {
    val jf    = implicitly[Format[OffsetTime]]
    val value = samples.notAnOffsetTime

    jf.reads(JsString(value)) shouldBe a[JsError]
  }

  test("a Period is written in its standard format and read back") {
    val jf    = implicitly[Format[Period]]
    val value = samples.period
    val obj   = Period.parse(value)

    jf.writes(obj) shouldBe JsString(value)
    jf.reads(JsString(value)) shouldBe JsSuccess(obj)
  }

  test("what is not a Period is rejected") {
    val jf    = implicitly[Format[Period]]
    val value = samples.notAPeriod

    jf.reads(JsString(value)) shouldBe a[JsError]
  }

  test("a Year is written in its standard format and read back") {
    val jf    = implicitly[Format[Year]]
    val value = samples.year
    val obj   = Year.of(value)

    jf.writes(obj) shouldBe JsNumber(value)
    jf.reads(JsNumber(value)) shouldBe JsSuccess(obj)
  }

  test("what is not a Year is rejected") {
    val jf    = implicitly[Format[Year]]
    val value = samples.notAYear

    jf.reads(JsNumber(value)) shouldBe a[JsError]
  }

  test("a YearMonth is written in its standard format and read back") {
    val jf    = implicitly[Format[YearMonth]]
    val value = samples.yearMonth
    val obj   = YearMonth.parse(value)

    jf.writes(obj) shouldBe JsString(value)
    jf.reads(JsString(value)) shouldBe JsSuccess(obj)
  }

  test("what is not a YearMonth is rejected") {
    val jf    = implicitly[Format[YearMonth]]
    val value = samples.notAYearMonth

    jf.reads(JsString(value)) shouldBe a[JsError]
  }

  test("a ZoneId is written in its standard format and read back") {
    if (!isScalaJS) {
      val jf    = implicitly[Format[ZoneId]]
      val value = samples.zoneId
      val obj   = ZoneId.of(value)

      jf.writes(obj) shouldBe JsString(value)
      jf.reads(JsString(value)) shouldBe JsSuccess(obj)
    }
  }

  test("what is not a ZoneId is rejected") {
    val jf    = implicitly[Format[ZoneId]]
    val value = samples.notAZoneId

    jf.reads(JsString(value)) shouldBe a[JsError]
  }

  test("a ZoneOffset is written in its standard format and read back") {
    val jf    = implicitly[Format[ZoneOffset]]
    val value = samples.zoneOffset
    val obj   = ZoneOffset.of(value)

    jf.writes(obj) shouldBe JsString(value)
    jf.reads(JsString(value)) shouldBe JsSuccess(obj)
  }

  test("what is not a ZoneOffset is rejected") {
    val jf    = implicitly[Format[ZoneOffset]]
    val value = samples.notAZoneOffset

    jf.reads(JsString(value)) shouldBe a[JsError]
  }

  test("a ZonedDateTime is written in its standard format and read back") {
    if (!isScalaJS) {
      val jf    = implicitly[Format[ZonedDateTime]]
      val value = samples.zonedDateTime
      val obj   = ZonedDateTime.parse(value)

      jf.writes(obj) shouldBe JsString(value)
      jf.reads(JsString(value)) shouldBe JsSuccess(obj)
    }
  }

  test("what is not a ZonedDateTime is rejected") {
    val jf    = implicitly[Format[ZonedDateTime]]
    val value = samples.notAZoneOffset

    jf.reads(JsString(value)) shouldBe a[JsError]
  }

}
