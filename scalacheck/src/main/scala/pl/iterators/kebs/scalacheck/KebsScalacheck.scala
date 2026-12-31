package pl.iterators.kebs.scalacheck

import org.scalacheck.{Arbitrary, Gen}
import pl.iterators.kebs.core.enums.{EnumLike, ValueEnumLike, ValueEnumLikeEntry}
import pl.iterators.kebs.core.valueclasses.ValueClassLike

import java.net.URI
import java.time.temporal.{ChronoUnit, TemporalAdjusters}
import java.time._
import java.util.concurrent.TimeUnit

trait KebsScalacheck extends ScalacheckInstancesSupport with PlatformArbitraries {
  implicit def valueClassLikeArbitrary[T, A](implicit
      rep: ValueClassLike[T, A],
      arbitrary: Arbitrary[A]
  ): Arbitrary[T] =
    Arbitrary(arbitrary.arbitrary.flatMap(rep.from(_).fold(_ => Gen.fail, Gen.const)))

  implicit def enumArbitrary[E](implicit e: EnumLike[E]): Arbitrary[E] = Arbitrary(Gen.oneOf(e.values))

  implicit def valueEnumArbitrary[V, E <: ValueEnumLikeEntry[V]](implicit e: ValueEnumLike[V, E]): Arbitrary[E] =
    Arbitrary(Gen.oneOf(e.values))

  implicit val arbUnit: Arbitrary[Unit] = Arbitrary(Gen.const(()))

  implicit val arbAlphaNumString: Arbitrary[String] =
    Arbitrary(Gen.alphaNumStr)

  implicit val arbInstant: Arbitrary[Instant]             = Arbitrary(TimeGen.zonedDateTimes.map(_.toInstant))
  implicit val arbLocalTime: Arbitrary[LocalTime]         = Arbitrary(TimeGen.zonedDateTimes.map(_.toLocalTime))
  implicit val arbLocalDate: Arbitrary[LocalDate]         = Arbitrary(TimeGen.zonedDateTimes.map(_.toLocalDate))
  implicit val arbLocalDateTime: Arbitrary[LocalDateTime] = Arbitrary(TimeGen.zonedDateTimes.map(_.toLocalDateTime))
  implicit val arbZonedDateTime: Arbitrary[ZonedDateTime] = Arbitrary(TimeGen.zonedDateTimes)

  implicit val arbDuration: Arbitrary[Duration] = Arbitrary(Gen.duration.map { duration =>
    if (!duration.isFinite) ChronoUnit.FOREVER.getDuration
    else if (duration.length == 0) Duration.ZERO
    else
      duration.unit match {
        case TimeUnit.NANOSECONDS  => Duration.ofNanos(duration.length)
        case TimeUnit.MICROSECONDS => Duration.of(duration.length, ChronoUnit.MICROS)
        case TimeUnit.MILLISECONDS => Duration.ofMillis(duration.length)
        case TimeUnit.SECONDS      => Duration.ofSeconds(duration.length)
        case TimeUnit.MINUTES      => Duration.ofMinutes(duration.length)
        case TimeUnit.HOURS        => Duration.ofHours(duration.length)
        case TimeUnit.DAYS         => Duration.ofDays(duration.length)
      }
  })

  implicit val arbUri: Arbitrary[URI] = Arbitrary(UriGen.uris)

  implicit def arbSeq[T: Arbitrary]: Arbitrary[Seq[T]] = Arbitrary {
    Gen.listOf(Arbitrary.arbitrary[T]).map(_.toSeq)
  }
}

@deprecated("use KebsScalacheck: the old names are removed in kebs 4", "3.0.0")
trait KebsArbitrarySupport extends KebsScalacheck

@deprecated(
  "extend the trait KebsScalacheck in an object of your own and import that: the ready-made objects are removed in kebs 4",
  "3.0.0"
)
object KebsArbitrarySupport extends KebsScalacheck

// not in the companion: the traits' instances are made before the companion's own vals
private[scalacheck] object UriGen {
  val uris: Gen[URI] = for {
    protocol  <- Gen.oneOf("http", "https", "ftp", "file")
    domain    <- Gen.alphaNumStr
    subdomain <- Gen.alphaNumStr
    path      <- Gen.alphaNumStr
  } yield new URI(s"$protocol://$subdomain.$domain.test/$path")
}

// the values of Gen.calendar in UTC: its own depend on the host's time zone, and it exists on the JVM only
private[scalacheck] object TimeGen {
  private val untilYear4000: Gen[ZonedDateTime] =
    Gen.chooseNum(-62135751600000L, 64087186649116L).map(Instant.ofEpochMilli(_).atZone(ZoneOffset.UTC))

  private def inAnyYear(adjust: ZonedDateTime => ZonedDateTime): Gen[ZonedDateTime] =
    for {
      dateTime <- untilYear4000
      year     <- Gen.chooseNum(1, 292269054)
    } yield adjust(dateTime.withYear(year))

  private def toLeapYear(dateTime: ZonedDateTime): ZonedDateTime =
    if (Year.isLeap(dateTime.getYear.toLong)) dateTime else toLeapYear(dateTime.plusYears(1))

  val zonedDateTimes: Gen[ZonedDateTime] = Gen.frequency(
    1 -> inAnyYear(_.`with`(TemporalAdjusters.firstDayOfYear)),
    1 -> inAnyYear(_.`with`(TemporalAdjusters.lastDayOfYear)),
    1 -> inAnyYear(toLeapYear),
    1 -> untilYear4000.map(_.truncatedTo(ChronoUnit.DAYS)),
    1 -> untilYear4000.map(_.`with`(LocalTime.of(23, 59, 59, 999000000))),
    1 -> untilYear4000.map(_.`with`(TemporalAdjusters.firstDayOfMonth)),
    1 -> untilYear4000.map(_.`with`(TemporalAdjusters.lastDayOfMonth)),
    7 -> untilYear4000
  )
}
