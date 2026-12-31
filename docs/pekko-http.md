---
sidebar_position: 12
title: Pekko HTTP
---

# kebs-pekko-http

Automatic unmarshallers and path matchers for Pekko HTTP.

## Setup

```scala
libraryDependencies += "pl.iterators" %% "kebs-pekko-http" % "@VERSION@"

// optional: java.time types, UUID, URI, Currency, Locale
libraryDependencies += "pl.iterators" %% "kebs-instances" % "@VERSION@"
```

It is built on pekko 2.1 and pekko-http 2.0.

`KebsPekkoHttp` is the whole module: the unmarshallers and the path matchers below. `KebsPekkoHttpEnums` and `KebsPekkoHttpValueEnums` add enums and value enums in parameters.

```scala mdoc:compile-only
import pl.iterators.kebs.pekkohttp.KebsPekkoHttp
import pl.iterators.kebs.pekkohttp.enums.{KebsPekkoHttpEnums, KebsPekkoHttpValueEnums}

object Http extends KebsPekkoHttp with KebsPekkoHttpEnums with KebsPekkoHttpValueEnums
```

## Unmarshallers

```scala mdoc:invisible
import enumeratum.{Enum, EnumEntry}
import java.time.YearMonth
import org.apache.pekko.http.scaladsl.server.Directives._

sealed trait Column extends EnumEntry
object Column extends Enum[Column] {
  case object Name extends Column
  case object Date extends Column
  val values = findValues
}
sealed trait SortOrder extends EnumEntry
object SortOrder extends Enum[SortOrder] {
  case object Asc  extends SortOrder
  case object Desc extends SortOrder
  val values = findValues
}
```

`KebsPekkoHttpUnmarshallers`, of the `unmarshallers` package, provides automatic `FromStringUnmarshaller` for value classes and instance types in `parameters`, `formFields`, and `entity` directives. `KebsPekkoHttpEnums` adds those for enums, read by name, and `KebsPekkoHttpValueEnums` those for value enums, read by value, [as in every module](enums.md#enums-in-a-module):

```scala mdoc:compile-only
import pl.iterators.kebs.pekkohttp.unmarshallers.KebsPekkoHttpUnmarshallers
import pl.iterators.kebs.pekkohttp.enums.{KebsPekkoHttpEnums, KebsPekkoHttpValueEnums}
import pl.iterators.kebs.core.valueclasses.CaseClass1ToValueClass
import pl.iterators.kebs.instances.time.YearMonthString

object Unmarshallers extends KebsPekkoHttpUnmarshallers
    with KebsPekkoHttpEnums with KebsPekkoHttpValueEnums
    with CaseClass1ToValueClass with YearMonthString
import Unmarshallers._

case class Offset(value: Int)
case class Limit(value: Int)

val route = get {
  parameters("sortBy".as[Column], "order".as[SortOrder], "offset".as[Offset], "limit".as[Limit]) {
    (sortBy, order, offset, limit) => complete(s"$sortBy $order ${offset.value} ${limit.value}")
  }
}

// Also works with formFields:
val formRoute = post {
  formFields("yearMonth".as[YearMonth]) { yearMonth => complete(yearMonth.toString) }
}
```

Without the trait of its kind, an enum parameter does not compile: `KebsPekkoHttpUnmarshallers` reports it, and the error names the trait to mix in. It would be read by whatever else fits otherwise, and pekko-http makes an unmarshaller of a `String` from one of bytes, which a JSON support supplies: the parameter would be parsed as JSON.

An unmarshaller of your own takes the place of the trait where it is in scope, defined there or imported. One in the companion of the enum has to be imported: the compiler looks at companions last, so the error comes before it, as the unmarshaller of kebs did in kebs 2.

## Path matchers

`KebsPekkoHttpMatchers`, of the `matchers` package, provides typed path segment extraction via extension methods on `PathMatcher1`. Mix it into your routes, or into an object that you import there:

```scala mdoc:compile-only
import pl.iterators.kebs.pekkohttp.matchers.KebsPekkoHttpMatchers

object Matchers extends KebsPekkoHttpMatchers
import Matchers._
```

`Segment`, `IntNumber` and the others come from Pekko HTTP's `Directives`.

A segment that cannot be converted (an unknown enum value, a value a class rejects) does not match, so other routes are tried and the answer is 404 if none matches.

```scala mdoc:reset:invisible
import enumeratum.values.{IntEnum, IntEnumEntry}
import java.net.URI
import java.time.{DayOfWeek, Instant, ZonedDateTime}
import java.util.UUID
import pl.iterators.kebs.core.enums.ValueEnumLikeEntry
import pl.iterators.kebs.core.valueclasses.CaseClass1ToValueClass
import pl.iterators.kebs.instances.net.URIString
import pl.iterators.kebs.instances.time.{DayOfWeekInt, ZonedDateTimeString}
import pl.iterators.kebs.instances.time.mixins.InstantEpochMilliLong
import pl.iterators.kebs.pekkohttp.matchers.KebsPekkoHttpMatchers

case class UserId(value: Long)
case class ItemId(value: UUID)
case class Name(value: String)
case class Website(uri: URI)
enum Greeting { case Hello, Bye }
sealed abstract class LibraryItem(val value: Int) extends IntEnumEntry with ValueEnumLikeEntry[Int]
object LibraryItem extends IntEnum[LibraryItem] {
  case object Book  extends LibraryItem(1)
  case object Movie extends LibraryItem(2)
  val values = findValues
}

object Matchers extends org.apache.pekko.http.scaladsl.server.Directives with KebsPekkoHttpMatchers with CaseClass1ToValueClass
    with URIString with DayOfWeekInt with ZonedDateTimeString with InstantEpochMilliLong
import Matchers._
```

### `.as[T]` — value class wrapping

Converts a path segment via `ValueClassLike`:

```scala mdoc:compile-only
path("user" / LongNumber.as[UserId])          // Long → UserId
path("item" / JavaUUID.as[ItemId])             // UUID → ItemId
path("name" / Segment.as[Name])               // String → Name
```

### `.to[T]` — instance conversion

Converts a path segment via `InstanceConverter`:

```scala mdoc:compile-only
path("date" / Segment.to[ZonedDateTime])       // String → ZonedDateTime
path("day" / IntNumber.to[DayOfWeek])          // Int → DayOfWeek
path("ts" / LongNumber.to[Instant])            // Long → Instant (with InstantEpochMilliLong)
```

### `.asEnum[T]` — enum by name

Converts a string segment via `EnumLike` (case-insensitive):

```scala mdoc:compile-only
path("greeting" / Segment.asEnum[Greeting])    // "hello" → Greeting.Hello
```

The names are those of [`kebsEnumNaming`](enums.md#naming-styles) of the object with `KebsPekkoHttpMatchers`, and enum parameters take those of the object with `KebsPekkoHttpEnums`: in one object they are the same. To name them differently, override [`kebsPathEnumNaming` or `kebsQueryEnumNaming`](enums.md#different-names-in-different-places).

A segment that is named differently takes its naming:

```scala mdoc:compile-only
import pl.iterators.kebs.core.enums.EnumNaming

path("greeting" / Segment.asNamedEnum[Greeting](EnumNaming.kebabCase))
```

For a parameter, there is `namedEnumUnmarshaller`: see [one enum that is named differently](enums.md#one-enum-that-is-named-differently).

### `.asValueEnum[T]` — value enum by value

Converts a segment via `ValueEnumLike`:

```scala mdoc:compile-only
path("item" / IntNumber.asValueEnum[LibraryItem])  // 1 → LibraryItem.Book
```

### Chaining

Matchers can be chained — first convert, then wrap:

```scala mdoc:compile-only
path("site" / Segment.to[URI].as[Website])    // String → URI → Website
```
