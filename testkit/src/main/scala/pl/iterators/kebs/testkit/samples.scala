package pl.iterators.kebs.testkit

import java.time.{Duration, Instant, LocalDate}

// how the types of kebs-instances are written, and what is not one of their values
object samples {
  val dayOfWeek                = 1
  val notADayOfWeek            = 8
  val duration                 = "PT1H"
  val notADuration             = "NotADuration"
  val instant                  = "2007-12-03T10:15:30Z"
  val notAnInstant             = "NotAnInstant"
  val localDate                = "2007-12-03"
  val notALocalDate            = "NotALocalDate"
  val localDateTime            = "2007-12-03T10:15:30"
  val notALocalDateTime        = "NotALocalDateTime"
  val localTime                = "10:15:30"
  val notALocalTime            = "NotALocalTime"
  val month                    = 12
  val notAMonth                = 13
  val monthDay                 = "--12-03"
  val notAMonthDay             = "NotAMonthDay"
  val offsetDateTime           = "2011-12-03T10:15:30+01:00"
  val notAnOffsetDateTime      = "NotAnOffsetDateTime"
  val offsetTime               = "10:15:30+01:00"
  val notAnOffsetTime          = "NotAnOffsetTime"
  val period                   = "P2Y"
  val notAPeriod               = "NotAPeriod"
  val year                     = 2007
  val notAYear                 = Int.MinValue
  val yearMonth                = "2011-12"
  val notAYearMonth            = "NotAYearMonth"
  val zoneId                   = "Europe/Warsaw"
  val notAZoneId               = "NotAZoneId"
  val zoneOffset               = "+01:00"
  val notAZoneOffset           = "NotAZoneOffset"
  val zonedDateTime            = "2011-12-03T10:15:30+01:00[Europe/Warsaw]"
  val customLocalDateTime      = "2007/12/03 10:30"
  val customLocalDateTimeError = "class java.time.LocalDateTime cannot be parsed from 2007-12-03 – should be in format yyyy/MM/dd HH:mm"

  val currency     = "PLN"
  val notACurrency = "not a Currency"
  val locale       = "pl-PL"
  val uuid         = "123e4567-e89b-12d3-a456-426614174000"
  val notAUuid     = "not an UUID"

  val uri     = "iteratorshq.com"
  val notAUri = "not a URI"

  final case class Meeting(start: Instant, length: Duration, day: LocalDate)
  lazy val meeting: Meeting          = Meeting(Instant.ofEpochMilli(123456789), Duration.ofNanos(5), LocalDate.of(2007, 12, 3))
  val meetingInNumbers: String       = """{"start":123456789,"length":5,"day":"2007-12-03"}"""
  val meetingWithMillisStart: String = """{"start":123456789,"length":"PT0.000000005S","day":"2007-12-03"}"""
}
