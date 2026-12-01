package pl.iterators.kebs.scalacheck

import org.scalacheck.{Arbitrary, Gen}

import java.net.URL
import java.time._

private[scalacheck] trait PlatformArbitraries {
  implicit val arbInstant: Arbitrary[Instant] =
    Arbitrary(Gen.calendar.map(_.toInstant))

  implicit val arbLocalTime: Arbitrary[LocalTime] =
    Arbitrary(Gen.calendar.map(_.toInstant.atZone(ZoneId.systemDefault()).toLocalTime))

  implicit val arbLocalDate: Arbitrary[LocalDate] =
    Arbitrary(Gen.calendar.map(_.toInstant.atZone(ZoneId.systemDefault()).toLocalDate))

  implicit val arbLocalDateTime: Arbitrary[LocalDateTime] =
    Arbitrary(Gen.calendar.map(_.toInstant.atZone(ZoneId.systemDefault()).toLocalDateTime))

  implicit val arbZonedDataTime: Arbitrary[ZonedDateTime] =
    Arbitrary(Gen.calendar.map(_.toInstant.atZone(ZoneId.systemDefault())))

  implicit val arbUrl: Arbitrary[URL] = Arbitrary(UriGen.uris.map(_.toURL))
}
