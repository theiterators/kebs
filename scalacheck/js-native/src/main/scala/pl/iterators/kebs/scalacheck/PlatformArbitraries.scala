package pl.iterators.kebs.scalacheck

import org.scalacheck.{Arbitrary, Gen}

import java.time._

// neither platform has java.util.Calendar (behind Gen.calendar) nor java.net.URL; UTC needs no time zone database
private[scalacheck] trait PlatformArbitraries {
  private val instants: Gen[Instant] = Gen.chooseNum(Long.MinValue, Long.MaxValue).map(Instant.ofEpochMilli)

  implicit val arbInstant: Arbitrary[Instant]             = Arbitrary(instants)
  implicit val arbLocalTime: Arbitrary[LocalTime]         = Arbitrary(instants.map(_.atZone(ZoneOffset.UTC).toLocalTime))
  implicit val arbLocalDate: Arbitrary[LocalDate]         = Arbitrary(instants.map(_.atZone(ZoneOffset.UTC).toLocalDate))
  implicit val arbLocalDateTime: Arbitrary[LocalDateTime] = Arbitrary(instants.map(_.atZone(ZoneOffset.UTC).toLocalDateTime))
  implicit val arbZonedDataTime: Arbitrary[ZonedDateTime] = Arbitrary(instants.map(_.atZone(ZoneOffset.UTC)))
}
