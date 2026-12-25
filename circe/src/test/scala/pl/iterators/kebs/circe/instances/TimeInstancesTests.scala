package pl.iterators.kebs.circe.instances

import io.circe.{Decoder, Encoder, Json}
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.circe.KebsCirce
import pl.iterators.kebs.core.valueclasses.ValueClassLike
import pl.iterators.kebs.instances.TimeInstances
import pl.iterators.kebs.testkit.samples

import java.time._

class TimeInstancesTests extends AnyFunSuite with Matchers with KebsCirce with TimeInstances {
  private def isScalaJS     = System.getProperty("java.vm.name") == "Scala.js"
  private def isScalaNative = System.getProperty("java.vm.name") == "Scala Native"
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
    val encoder = implicitly[Encoder[DayOfWeek]]
    val decoder = implicitly[Decoder[DayOfWeek]]
    val value   = samples.dayOfWeek
    val obj     = DayOfWeek.of(value)

    encoder(obj) shouldBe Json.fromInt(value)
    decoder(Json.fromInt(value).hcursor) shouldBe Right(obj)
  }

  test("what is not a DayOfWeek is rejected") {
    val decoder = implicitly[Decoder[DayOfWeek]]
    val value   = samples.notADayOfWeek

    decoder(Json.fromInt(value).hcursor) shouldBe a[Left[_, _]]
  }

  test("a Duration is written in its standard format and read back") {
    val encoder = implicitly[Encoder[Duration]]
    val decoder = implicitly[Decoder[Duration]]
    val value   = samples.duration
    val obj     = Duration.parse(value)

    encoder(obj) shouldBe Json.fromString(value)
    decoder(Json.fromString(value).hcursor) shouldBe Right(obj)
  }

  test("what is not a Duration is rejected") {
    val decoder = implicitly[Decoder[Duration]]
    val value   = samples.notADuration

    decoder(Json.fromString(value).hcursor) shouldBe a[Left[_, _]]
  }

  test("an Instant is written in its standard format and read back") {
    val encoder = implicitly[Encoder[Instant]]
    val decoder = implicitly[Decoder[Instant]]
    val value   = samples.instant
    val obj     = Instant.parse(value)

    encoder(obj) shouldBe Json.fromString(value)
    decoder(Json.fromString(value).hcursor) shouldBe Right(obj)
  }

  test("what is not an Instant is rejected") {
    val decoder = implicitly[Decoder[Instant]]
    val value   = samples.notAnInstant

    decoder(Json.fromString(value).hcursor) shouldBe a[Left[_, _]]
  }

  test("a LocalDate is written in its standard format and read back") {
    val encoder = implicitly[Encoder[LocalDate]]
    val decoder = implicitly[Decoder[LocalDate]]
    val value   = samples.localDate
    val obj     = LocalDate.parse(value)

    encoder(obj) shouldBe Json.fromString(value)
    decoder(Json.fromString(value).hcursor) shouldBe Right(obj)
  }

  test("what is not a LocalDate is rejected") {
    val decoder = implicitly[Decoder[LocalDate]]
    val value   = samples.notALocalDate

    decoder(Json.fromString(value).hcursor) shouldBe a[Left[_, _]]
  }

  test("a LocalDateTime is written in its standard format and read back") {
    val encoder = implicitly[Encoder[LocalDateTime]]
    val decoder = implicitly[Decoder[LocalDateTime]]
    val value   = samples.localDateTime
    val obj     = LocalDateTime.parse(value)

    encoder(obj) shouldBe Json.fromString(value)
    decoder(Json.fromString(value).hcursor) shouldBe Right(obj)
  }

  test("what is not a LocalDateTime is rejected") {
    val decoder = implicitly[Decoder[LocalDateTime]]
    val value   = samples.notALocalDateTime

    decoder(Json.fromString(value).hcursor) shouldBe a[Left[_, _]]
  }

  test("a LocalTime is written in its standard format and read back") {
    val encoder = implicitly[Encoder[LocalTime]]
    val decoder = implicitly[Decoder[LocalTime]]
    val value   = samples.localTime
    val obj     = LocalTime.parse(value)

    encoder(obj) shouldBe Json.fromString(value)
    decoder(Json.fromString(value).hcursor) shouldBe Right(obj)
  }

  test("what is not a LocalTime is rejected") {
    val decoder = implicitly[Decoder[LocalTime]]
    val value   = samples.notALocalTime

    decoder(Json.fromString(value).hcursor) shouldBe a[Left[_, _]]
  }

  test("a Month is written in its standard format and read back") {
    val encoder = implicitly[Encoder[Month]]
    val decoder = implicitly[Decoder[Month]]
    val value   = samples.month
    val obj     = Month.of(value)

    encoder(obj) shouldBe Json.fromInt(value)
    decoder(Json.fromInt(value).hcursor) shouldBe Right(obj)
  }

  test("what is not a Month is rejected") {
    val decoder = implicitly[Decoder[Month]]
    val value   = samples.notAMonth

    decoder(Json.fromInt(value).hcursor) shouldBe a[Left[_, _]]
  }

  test("a MonthDay is written in its standard format and read back") {
    val encoder = implicitly[Encoder[MonthDay]]
    val decoder = implicitly[Decoder[MonthDay]]
    val value   = samples.monthDay
    val obj     = MonthDay.parse(value)

    encoder(obj) shouldBe Json.fromString(value)
    decoder(Json.fromString(value).hcursor) shouldBe Right(obj)
  }

  test("what is not a MonthDay is rejected") {
    val decoder = implicitly[Decoder[MonthDay]]
    val value   = samples.notAMonthDay

    decoder(Json.fromString(value).hcursor) shouldBe a[Left[_, _]]
  }

  test("an OffsetDateTime is written in its standard format and read back") {
    val encoder = implicitly[Encoder[OffsetDateTime]]
    val decoder = implicitly[Decoder[OffsetDateTime]]
    val value   = samples.offsetDateTime
    val obj     = OffsetDateTime.parse(value)

    encoder(obj) shouldBe Json.fromString(value)
    decoder(Json.fromString(value).hcursor) shouldBe Right(obj)
  }

  test("what is not an OffsetDateTime is rejected") {
    val decoder = implicitly[Decoder[OffsetDateTime]]
    val value   = samples.notAnOffsetDateTime

    decoder(Json.fromString(value).hcursor) shouldBe a[Left[_, _]]
  }

  test("an OffsetTime is written in its standard format and read back") {
    val encoder = implicitly[Encoder[OffsetTime]]
    val decoder = implicitly[Decoder[OffsetTime]]
    val value   = samples.offsetTime
    val obj     = OffsetTime.parse(value)

    encoder(obj) shouldBe Json.fromString(value)
    decoder(Json.fromString(value).hcursor) shouldBe Right(obj)
  }

  test("what is not an OffsetTime is rejected") {
    val decoder = implicitly[Decoder[OffsetTime]]
    val value   = samples.notAnOffsetTime

    decoder(Json.fromString(value).hcursor) shouldBe a[Left[_, _]]
  }

  test("a Period is written in its standard format and read back") {
    val encoder = implicitly[Encoder[Period]]
    val decoder = implicitly[Decoder[Period]]
    val value   = samples.period
    val obj     = Period.parse(value)

    encoder(obj) shouldBe Json.fromString(value)
    decoder(Json.fromString(value).hcursor) shouldBe Right(obj)
  }

  test("what is not a Period is rejected") {
    val decoder = implicitly[Decoder[Period]]
    val value   = samples.notAPeriod

    decoder(Json.fromString(value).hcursor) shouldBe a[Left[_, _]]
  }

  test("a Year is written in its standard format and read back") {
    val encoder = implicitly[Encoder[Year]]
    val decoder = implicitly[Decoder[Year]]
    val value   = samples.year
    val obj     = Year.of(value)

    encoder(obj) shouldBe Json.fromInt(value)
    decoder(Json.fromInt(value).hcursor) shouldBe Right(obj)
  }

  test("what is not a Year is rejected") {
    val decoder = implicitly[Decoder[Year]]
    val value   = "NotAYear"

    decoder(Json.fromString(value).hcursor) shouldBe a[Left[_, _]]
  }

  test("a YearMonth is written in its standard format and read back") {
    val encoder = implicitly[Encoder[YearMonth]]
    val decoder = implicitly[Decoder[YearMonth]]
    val value   = samples.yearMonth
    val obj     = YearMonth.parse(value)

    encoder(obj) shouldBe Json.fromString(value)
    decoder(Json.fromString(value).hcursor) shouldBe Right(obj)
  }

  test("what is not a YearMonth is rejected") {
    val decoder = implicitly[Decoder[YearMonth]]
    val value   = samples.notAYearMonth

    decoder(Json.fromString(value).hcursor) shouldBe a[Left[_, _]]
  }

  test("a ZoneId is written in its standard format and read back") {
    if (!isScalaJS && !isScalaNative) {
      val encoder = implicitly[Encoder[ZoneId]]
      val decoder = implicitly[Decoder[ZoneId]]
      val value   = samples.zoneId
      val obj     = ZoneId.of(value)

      encoder(obj) shouldBe Json.fromString(value)
      decoder(Json.fromString(value).hcursor) shouldBe Right(obj)
    }
  }

  test("what is not a ZoneId is rejected") {
    val decoder = implicitly[Decoder[ZoneId]]
    val value   = samples.notAZoneId

    decoder(Json.fromString(value).hcursor) shouldBe a[Left[_, _]]
  }

  test("a ZoneOffset is written in its standard format and read back") {
    val encoder = implicitly[Encoder[ZoneOffset]]
    val decoder = implicitly[Decoder[ZoneOffset]]
    val value   = samples.zoneOffset
    val obj     = ZoneOffset.of(value)

    encoder(obj) shouldBe Json.fromString(value)
    decoder(Json.fromString(value).hcursor) shouldBe Right(obj)
  }

  test("what is not a ZoneOffset is rejected") {
    val decoder = implicitly[Decoder[ZoneOffset]]
    val value   = samples.notAZoneOffset

    decoder(Json.fromString(value).hcursor) shouldBe a[Left[_, _]]
  }

  test("a ZonedDateTime is written in its standard format and read back") {
    if (!isScalaJS && !isScalaNative) {
      val encoder = implicitly[Encoder[ZonedDateTime]]
      val decoder = implicitly[Decoder[ZonedDateTime]]
      val value   = samples.zonedDateTime
      val obj     = ZonedDateTime.parse(value)

      encoder(obj) shouldBe Json.fromString(value)
      decoder(Json.fromString(value).hcursor) shouldBe Right(obj)
    }
  }

  test("what is not a ZonedDateTime is rejected") {
    val decoder = implicitly[Decoder[ZonedDateTime]]
    val value   = samples.notAZoneOffset

    decoder(Json.fromString(value).hcursor) shouldBe a[Left[_, _]]
  }

}
