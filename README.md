## Kebs

##### Scala library to eliminate boilerplate

[![Maven Central](https://img.shields.io/maven-central/v/pl.iterators/kebs-core_2.13.svg)](https://central.sonatype.com/artifact/pl.iterators/kebs-core_2.13)
[![GitHub license](https://img.shields.io/badge/license-MIT-blue.svg)](https://raw.githubusercontent.com/theiterators/kebs/master/COPYING)
[![Build Status](https://github.com/theiterators/kebs/actions/workflows/ci.yml/badge.svg?branch=master)](https://github.com/theiterators/kebs/actions/workflows/ci.yml?query=branch%3Amaster)

![logo](https://raw.githubusercontent.com/theiterators/kebs/master/logo.png)

A library maintained by [Iterators](https://www.iteratorshq.com). Kebs 3 supports Scala 2.13 and Scala 3.9 or newer, on JDK 17 or newer. Kebs 2 is on the [`series/2.x`](https://github.com/theiterators/kebs/tree/series/2.x) branch.

Releases of 3.x are binary compatible with 3.0.0, checked by MiMa. That includes the code the macros generate in your classes: it calls kebs' own runtime, never [hearth](https://github.com/kubuszok/hearth), the library the macros are written with. Hearth is an ordinary dependency of kebs, so it is on your runtime classpath too, but only the compiler uses it.

### What is Kebs?

Kebs derives typeclass instances (JSON codecs, database column mappings, HTTP unmarshallers and so on) for your own types at compile time, so you don't have to write them by hand.

Take two types that wrap a `String`, and circe. By hand, each type needs an encoder:

```scala
import io.circe.Encoder
import io.circe.syntax._

case class UserId(value: String)
case class Email(value: String)
case class User(id: UserId, email: Email)

implicit val userIdEncoder: Encoder[UserId] = Encoder[String].contramap(_.value)
implicit val emailEncoder: Encoder[Email]   = Encoder[String].contramap(_.value)
implicit val userEncoder: Encoder[User]     = Encoder.forProduct2("id", "email")(user => (user.id, user.email))

val json = User(UserId("u1"), Email("ann@example.com")).asJson.noSpaces // {"id":"u1","email":"ann@example.com"}
```

With kebs, you mix two traits into an object and import it:

```scala
import io.circe.syntax._
import pl.iterators.kebs.circe.KebsCirce
import pl.iterators.kebs.core.valueclasses.CaseClass1ToValueClass

case class UserId(value: String)
case class Email(value: String)
case class User(id: UserId, email: Email)

object Protocol extends KebsCirce with CaseClass1ToValueClass
import Protocol._

val json = User(UserId("u1"), Email("ann@example.com")).asJson.noSpaces // {"id":"u1","email":"ann@example.com"}
```

`KebsCirce` derives the encoders and decoders. `CaseClass1ToValueClass` makes kebs treat every single-field case class as the value inside it. Without it, `id` is written as `{"value":"u1"}`. You can also [mark types one by one](docs/core-concepts.md#valueclasslikevc-f1).

The other modules read the same mark: `kebs-slick` maps a `UserId` to a `String` column, `kebs-pekko-http` reads one from a path or a query parameter, and so on.

### Documentation

**[https://www.iteratorshq.com/open-source/kebs/](https://www.iteratorshq.com/open-source/kebs/)**

### Quick start

```scala
// build.sbt
val kebsVersion = "3.0.0-RC1" // newer versions: see the badge above

// pick the modules you need
libraryDependencies ++= Seq(
  "pl.iterators" %% "kebs-circe"      % kebsVersion,
  "pl.iterators" %% "kebs-slick"      % kebsVersion,
  "pl.iterators" %% "kebs-pekko-http" % kebsVersion,
  "pl.iterators" %% "kebs-instances"  % kebsVersion
)
```

On Scala.js and Scala Native, write `%%%` instead of `%%`.

An integration module, such as `kebs-circe`, brings `kebs-core` but no other kebs module. Add `kebs-instances` for types such as those of `java.time`. Enums need no module of their own.

### Available modules

| Module | What you get | Platforms |
|---|---|---|
| `kebs-core` | What the other modules share: value classes, naming, JSON configuration. Every module brings it | JVM, JS, Native |
| `kebs-slick` | Slick column types, with Postgres arrays and hstore | JVM |
| `kebs-doobie` | Doobie `Meta` / `Get` / `Put` instances | JVM |
| `kebs-spray-json` | Spray `JsonFormat` derivation | JVM |
| `kebs-play-json` | Play JSON `Reads` / `OWrites` derivation | JVM, JS |
| `kebs-circe` | Circe `Encoder` / `Decoder` derivation | JVM, JS, Native |
| `kebs-jsoniter` | jsoniter-scala `JsonValueCodec` derivation (since 3.0) | JVM, JS, Native |
| `kebs-pekko-http` | Pekko HTTP unmarshallers and path matchers | JVM |
| `kebs-http4s` | http4s path and query parameter codecs | JVM, JS, Native |
| `kebs-http4s-stir` | http4s-stir unmarshallers and path matchers | JVM, JS, Native |
| `kebs-scalacheck` | `Arbitrary` instance generation | JVM, JS, Native |
| `kebs-pureconfig` | PureConfig `ConfigReader` / `ConfigWriter` | JVM |
| `kebs-jsonschema` | JSON Schema generation (Scala 2 only, deprecated) | JVM |
| `kebs-baklava` | Baklava schema and parameter support | JVM |
| `kebs-tagged` | Tagged types (`String @@ Tag`), with circe support and, on the JVM, Slick support | JVM, JS, Native |
| `kebs-tagged-meta` | `@tagged` code generation (Scala 2 only, deprecated) | JVM, JS, Native |
| `kebs-opaque` | Opaque types with validation (Scala 3 only) | JVM, JS, Native |
| `kebs-enum` | `KebsEnum` and `KebsValueEnum` of kebs 2, deprecated: kebs 3 finds enums without them | JVM, JS, Native |
| `kebs-enumeratum` | `KebsEnumeratum` and `KebsValueEnumeratum` of kebs 2, deprecated: kebs 3 finds enums without them | JVM, JS, Native |
| `kebs-instances` | Converters for `java.time` types, `UUID`, `URI`, `Currency` and `Locale` | JVM, JS, Native |

Unless the table says otherwise, a module is published for Scala 2.13 and 3.

### Migrating from kebs 2

Kebs 3 writes some types to JSON differently than kebs 2, and the compiler does not always tell. Read [what changes](docs/migration-3.0.md#json-that-changes) before you upgrade a service that stores JSON or exchanges it with others. The rest is in the [migration guide](docs/migration-3.0.md).

### IntelliJ support

The [Kebs for IntelliJ](https://plugins.jetbrains.com/plugin/16069-kebs) plugin adds support for code generated by `@tagged`. That annotation is in `kebs-tagged-meta`, which is deprecated in kebs 3: use value classes, or opaque types on Scala 3.
