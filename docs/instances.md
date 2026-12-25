---
sidebar_position: 6
title: Instances
---

# kebs-instances

```scala mdoc:invisible
import pl.iterators.kebs.circe.KebsCirce
```

Pre-built `InstanceConverter` instances for common types, on JVM, [Scala.js and Scala Native](intro.md#install). Used by other modules to support `java.time`, `java.util`, and `java.net` types.

## Setup

```scala
libraryDependencies += "pl.iterators" %% "kebs-instances" % "@VERSION@"
```

The converters do nothing on their own: a module such as kebs-circe uses them. The examples on this page need it:

```scala
libraryDependencies += "pl.iterators" %% "kebs-circe" % "@VERSION@"
```

## Import everything

```scala mdoc:compile-only
import pl.iterators.kebs.instances.KebsInstances._
```

Or use the aggregate trait as a mixin:

```scala mdoc:compile-only
import pl.iterators.kebs.instances.KebsInstances

object MyProtocol extends KebsCirce with KebsInstances
```

## Import by category

```scala mdoc:compile-only
import pl.iterators.kebs.instances.TimeInstances._ // all java.time types
import pl.iterators.kebs.instances.UtilInstances._ // UUID, Currency, Locale
import pl.iterators.kebs.instances.NetInstances._  // URI
```

```scala mdoc:invisible
object CategoryChecks {
  import pl.iterators.kebs.core.instances.InstanceConverter
  import pl.iterators.kebs.instances.TimeInstances._
  import pl.iterators.kebs.instances.UtilInstances._
  import pl.iterators.kebs.instances.NetInstances._
  val instant  = implicitly[InstanceConverter[java.time.Instant, String]]
  val currency = implicitly[InstanceConverter[java.util.Currency, String]]
  val uri      = implicitly[InstanceConverter[java.net.URI, String]]
}
assert(CategoryChecks.instant.encode(java.time.Instant.ofEpochMilli(0)) == "1970-01-01T00:00:00Z")
```

`TimeInstances`, `UtilInstances` and `NetInstances` are traits as well, to be mixed in like `KebsInstances`.

## Individual types

Each type has a trait of its own. Mix the ones you need into your protocol. Unlike the aggregates above they cannot be imported from: `import InstantString._` brings no instance.

```scala mdoc:compile-only
// java.time (default: String representation)
import pl.iterators.kebs.instances.time.InstantString
import pl.iterators.kebs.instances.time.LocalDateString
import pl.iterators.kebs.instances.time.LocalDateTimeString
import pl.iterators.kebs.instances.time.LocalTimeString
import pl.iterators.kebs.instances.time.ZonedDateTimeString
import pl.iterators.kebs.instances.time.OffsetDateTimeString
import pl.iterators.kebs.instances.time.OffsetTimeString
import pl.iterators.kebs.instances.time.DurationString
import pl.iterators.kebs.instances.time.PeriodString
import pl.iterators.kebs.instances.time.YearMonthString
import pl.iterators.kebs.instances.time.MonthDayString
import pl.iterators.kebs.instances.time.ZoneIdString
import pl.iterators.kebs.instances.time.ZoneOffsetString

// java.time (numeric representation)
import pl.iterators.kebs.instances.time.DayOfWeekInt   // 1-7 (ISO-8601)
import pl.iterators.kebs.instances.time.MonthInt        // 1-12
import pl.iterators.kebs.instances.time.YearInt

// java.util
import pl.iterators.kebs.instances.util.UUIDString
import pl.iterators.kebs.instances.util.CurrencyString
import pl.iterators.kebs.instances.util.LocaleString

// java.net
import pl.iterators.kebs.instances.net.URIString
```

## Alternative numeric encodings (mixins)

These traits write a type as a number. Mix one in **instead of** the type's String trait:

**Duration:**
```scala mdoc:compile-only
import pl.iterators.kebs.instances.time.mixins.DurationNanosLong    // Duration as nanoseconds
import pl.iterators.kebs.instances.time.mixins.DurationMillisLong   // Duration as milliseconds
import pl.iterators.kebs.instances.time.mixins.DurationSecondsLong  // Duration as seconds
import pl.iterators.kebs.instances.time.mixins.DurationMinutesLong  // Duration as minutes
```

**Instant:**
```scala mdoc:compile-only
import pl.iterators.kebs.instances.time.mixins.InstantEpochMilliLong   // Instant as epoch millis
import pl.iterators.kebs.instances.time.mixins.InstantEpochSecondLong  // Instant as epoch seconds
```

**Period:**
```scala mdoc:compile-only
import pl.iterators.kebs.instances.time.mixins.PeriodDaysInt     // Period as days (Int)
import pl.iterators.kebs.instances.time.mixins.PeriodMonthsInt   // Period as months (Int)
import pl.iterators.kebs.instances.time.mixins.PeriodYearsInt    // Period as years (Int)
```

Mix them in next to the traits of the other types you need:

```scala mdoc:silent
import pl.iterators.kebs.instances.UtilInstances
import pl.iterators.kebs.instances.time.{LocalDateString, LocalDateTimeString}
import pl.iterators.kebs.instances.time.mixins.{DurationNanosLong, InstantEpochMilliLong}

// Instant as epoch millis, Duration as nanoseconds, the others as Strings
object MyProtocol extends KebsCirce with InstantEpochMilliLong with DurationNanosLong
    with LocalDateString with LocalDateTimeString with UtilInstances
```

**Do not add a numeric trait to `TimeInstances` or `KebsInstances`.** They contain the String trait of the type, a numeric trait does not override it, and neither of the two converters is chosen. `extends KebsCirce with TimeInstances with InstantEpochMilliLong` gives:

- on Scala 3, and with spray-json and kebs-jsoniter on Scala 2 too, a compile error where an `Instant` is read or written
- with circe and play-json on Scala 2, **no error: `Instant` is written as an ISO String**, by the library's own instance

To keep `TimeInstances` and change one type, define its converter in the protocol itself. There it wins over the inherited one:

```scala mdoc:silent
import java.time.Instant
import pl.iterators.kebs.core.instances.InstanceConverter
import pl.iterators.kebs.instances.TimeInstances

object MillisProtocol extends KebsCirce with TimeInstances {
  implicit val instantAsMillis: InstanceConverter[Instant, Long] =
    InstanceConverter[Instant, Long](_.toEpochMilli, Instant.ofEpochMilli)
}
```

```scala mdoc:invisible
import io.circe.syntax._
import java.time.{Duration, LocalDate}

object NumericChecks {
  val composed: String = {
    import MyProtocol.{given, *}
    (Instant.ofEpochMilli(5), Duration.ofNanos(6), LocalDate.of(2007, 12, 3)).asJson.noSpaces
  }
  val defined: String = {
    import MillisProtocol.{given, *}
    (Instant.ofEpochMilli(5), Duration.ofNanos(6)).asJson.noSpaces
  }
}
assert(NumericChecks.composed == """[5,6,"2007-12-03"]""", NumericChecks.composed)
assert(NumericChecks.defined == """[5,"PT0.000000006S"]""", NumericChecks.defined)
```

Where both types are named, as in the path matchers of [kebs-pekko-http](pekko-http.md) and [kebs-http4s](http4s.md) (`LongNumber.to[Instant]`), the two traits can be used together.
