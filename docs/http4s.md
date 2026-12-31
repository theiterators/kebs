---
sidebar_position: 13
title: http4s
---

# kebs-http4s / kebs-http4s-stir

Path and query parameter codecs for http4s and http4s-stir, on JVM, [Scala.js and Scala Native](intro.md#install).

## Setup

```scala
// http4s
libraryDependencies += "pl.iterators" %% "kebs-http4s" % "@VERSION@"

// http4s-stir (Pekko HTTP-style directives for http4s)
libraryDependencies += "pl.iterators" %% "kebs-http4s-stir" % "@VERSION@"

// optional: add the ones you use
libraryDependencies ++= Seq(
  "pl.iterators" %% "kebs-instances" % "@VERSION@", // java.time types, UUID, URI, Currency, Locale
  "pl.iterators" %% "kebs-opaque"    % "@VERSION@"  // opaque types (Scala 3)
)
```

## kebs-http4s

### Usage (Scala 3)

```scala mdoc:invisible
import cats.effect.IO
import java.time.{DayOfWeek, Instant, Year}
import java.util.{Currency, UUID}
import org.http4s.HttpRoutes
import org.http4s.dsl.io._
import pl.iterators.kebs.core.valueclasses.ValueClass
```

```scala mdoc:silent
import pl.iterators.kebs.http4s.KebsHttp4s
import pl.iterators.kebs.http4s.enums.KebsHttp4sEnums
import pl.iterators.kebs.instances.KebsInstances
import pl.iterators.kebs.instances.time.mixins.InstantEpochMilliLong
import pl.iterators.kebs.opaque.Opaque

object Domain {
  opaque type Age = Int
  object Age extends Opaque[Age, Int]

  case class UserId(id: UUID) derives ValueClass

  enum Color { case Red, Blue, Green }
}
import Domain._

object Http extends KebsHttp4s with KebsHttp4sEnums
    with KebsInstances with InstantEpochMilliLong // Instant as epoch millis
import Http.{given, *}

val routes = HttpRoutes.of[IO] {
  case GET -> Root / "user" / WrappedUUID[UserId](userId)        => Ok(userId.id.toString)
  case GET -> Root / "age" / WrappedInt[Age](age)                => Ok(age.toString)
  case GET -> Root / "color" / EnumString[Color](color)          => Ok(color.toString)
  case GET -> Root / "currency" / InstanceString[Currency](curr) => Ok(curr.getCurrencyCode)
  case GET -> Root / "day" / InstanceInt[DayOfWeek](dow)         => Ok(dow.toString)
  case GET -> Root / "ts" / InstanceLong[Instant](ts)            => Ok(ts.toString)
}
```

### Path segment matchers

Each of these gives a `PathVar[T]`:

| Matcher | Extracts | Via |
|---|---|---|
| `WrappedInt[T]` | `Int` path segment → `T` | `ValueClassLike[T, Int]` |
| `WrappedLong[T]` | `Long` path segment → `T` | `ValueClassLike[T, Long]` |
| `WrappedString[T]` | `String` path segment → `T` | `ValueClassLike[T, String]` |
| `WrappedUUID[T]` | `UUID` path segment → `T` | `ValueClassLike[T, UUID]` |
| `InstanceString[T]` | `String` path segment → `T` | `InstanceConverter[T, String]` |
| `InstanceInt[T]` | `Int` path segment → `T` | `InstanceConverter[T, Int]` |
| `InstanceLong[T]` | `Long` path segment → `T` | `InstanceConverter[T, Long]` |
| `InstanceUUID[T]` | `UUID` path segment → `T` | `InstanceConverter[T, UUID]` |
| `EnumString[T]` | `String` path segment → `T` | `EnumLike[T]` |
| `NamedEnumString[T](naming)` | `String` path segment → `T`, with a naming of its own | `EnumLike[T]` |
| `ValueEnumString[T]`, `ValueEnumInt[T]`, `ValueEnumLong[T]`, `ValueEnumShort[T]`, `ValueEnumByte[T]` | path segment → `T` | `ValueEnumLike[_, T]` |

### QueryParamDecoder derivation

`KebsHttp4s` also provides automatic `QueryParamDecoder` instances for:
- Any type with a `ValueClassLike` (value classes, opaque types, tagged types declared with [`@tagged`](tagged.md#code-generation-with-tagged))
- Any type with an `InstanceConverter` (java.time types, UUID, etc.)

Two more traits add those for enums, [as in every module](enums.md#enums-in-a-module): `KebsHttp4sEnums` for a type with an `EnumLike`, read by name, and `KebsHttp4sValueEnums` for a type with a `ValueEnumLike`, read by value. The path variables need neither.

Enums are read by name as [`kebsEnumNaming`](enums.md#naming-styles) says: that of the object with `KebsHttp4sEnums` in a query, and that of the object with `KebsHttp4s` in `EnumString`. In one object they are the same, unless you override [`kebsPathEnumNaming` or `kebsQueryEnumNaming`](enums.md#different-names-in-different-places). [One enum that is named differently](enums.md#one-enum-that-is-named-differently) gets a decoder of its own, made with `namedEnumQueryParamDecoder`, and `NamedEnumString` in a path.

The path variables alone are `KebsHttp4sPathVars`. Mix it and `KebsHttp4sEnums` into objects of their own where the two are [named differently](enums.md#different-names-in-different-places).

```scala mdoc:compile-only
object AgeQueryParamMatcher extends QueryParamDecoderMatcher[Age]("age")
object ColorQueryParamMatcher extends ValidatingQueryParamDecoderMatcher[Color]("color")
object OptionalYearMatcher extends OptionalQueryParamDecoderMatcher[Year]("year")

val routes = HttpRoutes.of[IO] {
  case GET -> Root / "query" :? AgeQueryParamMatcher(age) +& ColorQueryParamMatcher(color) => Ok(s"$age $color")
}
```

### Scala 2

Scala 2 does not allow a type argument in a pattern. Define the matchers first:

```scala mdoc:compile-only
val UserIdVar = WrappedUUID[UserId]
val ColorVar  = EnumString[Color]

val routes = HttpRoutes.of[IO] {
  case GET -> Root / "user" / UserIdVar(userId) => Ok(userId.id.toString)
  case GET -> Root / "color" / ColorVar(color)  => Ok(color.toString)
}
```

Scala 2 has no `derives` and no opaque types either: use [value classes](core-concepts.md), marked with `CaseClass1ToValueClass`. Enums are those of Enumeratum, or `scala.Enumeration`. The [Scala 2 tests](https://github.com/theiterators/kebs/blob/master/http4s/jvm/src/test/scala-2/pl/iterators/kebs/http4s/Http4sDslTests.scala) are a full example.

## kebs-http4s-stir

http4s-stir provides Pekko HTTP-style directives for http4s. `KebsHttp4sStir` is the whole module, the unmarshallers and the path matchers below: `object Http extends KebsHttp4sStir with KebsHttp4sStirEnums with KebsHttp4sStirValueEnums`. Each half is a trait of its own too:

### Unmarshallers

Mix `KebsHttp4sStirUnmarshallers` into your routes, or into an object that you import there. `KebsHttp4sStirEnums` and `KebsHttp4sStirValueEnums` add enums and value enums, [as in every module](enums.md#enums-in-a-module):

```scala mdoc:compile-only
import pl.iterators.kebs.http4sstir.unmarshallers.KebsHttp4sStirUnmarshallers
import pl.iterators.kebs.http4sstir.enums.{KebsHttp4sStirEnums, KebsHttp4sStirValueEnums}

object Unmarshallers extends KebsHttp4sStirUnmarshallers with KebsHttp4sStirEnums with KebsHttp4sStirValueEnums
import Unmarshallers._
```

They provide `FromStringUnmarshaller` for value classes and instance types, for enums, and for value enums. Works with `parameters`, `formFields`, and `entity` directives.

Without the trait of its kind, an enum parameter does not compile: `KebsHttp4sStirUnmarshallers` reports it, and the error names the trait to mix in, so that the parameter is not read by whatever else fits. An unmarshaller of your own takes the place of the trait where it is in scope, defined there or imported. One in the companion of the enum has to be imported: the compiler looks at companions last, so the error comes before it, as the unmarshaller of kebs did in kebs 2.

```scala mdoc:invisible
import java.time.YearMonth
import pl.iterators.kebs.http4sstir.unmarshallers.KebsHttp4sStirUnmarshallers
import pl.iterators.kebs.http4sstir.enums.KebsHttp4sStirEnums
import pl.iterators.kebs.instances.time.YearMonthString
import pl.iterators.stir.server.Directives._

enum Column { case Name, Date }
enum SortOrder { case Asc, Desc }
case class Offset(value: Int) derives ValueClass

object StirUnmarshallers extends KebsHttp4sStirUnmarshallers with KebsHttp4sStirEnums with YearMonthString
import StirUnmarshallers._
```

```scala mdoc:compile-only
parameters("sortBy".as[Column], "order".as[SortOrder], "offset".as[Offset]) { (sortBy, order, offset) =>
  complete(s"$sortBy $order ${offset.value}")
}
formFields("yearMonth".as[YearMonth]) { yearMonth => complete(yearMonth.toString) }
```

### Path matchers

`KebsHttp4sStirMatchers` is mixed in the same way:

```scala mdoc:compile-only
import pl.iterators.kebs.http4sstir.matchers.KebsHttp4sStirMatchers

object Matchers extends KebsHttp4sStirMatchers
import Matchers._
```

Same extension methods as [Pekko HTTP matchers](pekko-http.md#path-matchers): `.as[T]`, `.to[T]`, `.asEnum[T]`, `.asNamedEnum[T]`, `.asValueEnum[T]`, and chaining (`.to[URI].as[Website]`). `Segment`, `IntNumber` and the others come from http4s-stir's `Directives`.
