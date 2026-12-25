## Kebs

##### Scala library to eliminate boilerplate

[![Maven Central](https://img.shields.io/maven-central/v/pl.iterators/kebs-slick_2.13.svg)](https://central.sonatype.com/artifact/pl.iterators/kebs-core_2.13)
[![GitHub license](https://img.shields.io/badge/license-MIT-blue.svg)](https://raw.githubusercontent.com/theiterators/kebs/master/COPYING)
[![Build Status](https://github.com/theiterators/kebs/actions/workflows/ci.yml/badge.svg?branch=master)](https://github.com/theiterators/kebs/actions/workflows/ci.yml?query=branch%3Amaster)

![logo](https://raw.githubusercontent.com/theiterators/kebs/master/logo.png)

A library maintained by [Iterators](https://www.iteratorshq.com). Kebs 3 supports Scala 2.13 and Scala 3.9 or newer, on JDK 17 or newer. Releases of 3.x are binary compatible with 3.0.0, checked by MiMa. That includes the code the macros generate in your classes: it calls kebs' own runtime, never [hearth](https://github.com/kubuszok/hearth), which is needed at compile time only. Kebs 2 is on the [`series/2.x`](https://github.com/theiterators/kebs/tree/series/2.x) branch.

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

### Documentation

With kebs, you mix two traits into an object and import it:

```scala
import io.circe.syntax._
import pl.iterators.kebs.circe.KebsCirce
import pl.iterators.kebs.core.macros.CaseClass1ToValueClass

case class UserId(value: String)
case class Email(value: String)
case class User(id: UserId, email: Email)

object Protocol extends KebsCirce with CaseClass1ToValueClass
import Protocol._

val json = User(UserId("u1"), Email("ann@example.com")).asJson.noSpaces // {"id":"u1","email":"ann@example.com"}
```

`KebsCirce` derives the encoders and decoders. `CaseClass1ToValueClass` makes kebs treat every single-field case class as the value inside it. Without it, `id` is written as `{"value":"u1"}`. You can also [mark types one by one](docs/core-concepts.md#valueclasslikevc-f1).

The other modules read the same mark: `kebs-slick` maps a `UserId` to a `String` column, `kebs-pekko-http` reads one from a path or a query parameter, and so on.

**[https://www.iteratorshq.com/open-source/kebs/](https://www.iteratorshq.com/open-source/kebs/)**

### Quick start

```scala
// build.sbt — pick the modules you need; the latest version is in the badge above
libraryDependencies ++= Seq(
  "pl.iterators" %% "kebs-slick"      % kebsVersion,
  "pl.iterators" %% "kebs-circe"      % kebsVersion,
  "pl.iterators" %% "kebs-pekko-http" % kebsVersion,
  "pl.iterators" %% "kebs-instances"  % kebsVersion
)
```

### Available modules

| Module | What you get |
|---|---|
| `kebs-slick` | Automatic Slick column type mappings, Postgres array & hstore support |
| `kebs-doobie` | Doobie `Meta` / `Get` / `Put` instances |
| `kebs-spray-json` | Spray `JsonFormat` derivation |
| `kebs-play-json` | Play JSON `Reads` / `OWrites` derivation |
| `kebs-circe` | Circe `Encoder` / `Decoder` derivation |
| `kebs-jsoniter` | jsoniter-scala `JsonValueCodec` derivation (since 3.0) |
| `kebs-pekko-http` | Pekko HTTP unmarshallers + path matchers |
| `kebs-http4s` | http4s path/query parameter codecs |
| `kebs-http4s-stir` | http4s-stir directives + path matchers |
| `kebs-scalacheck` | `Arbitrary` instance generation |
| `kebs-pureconfig` | PureConfig `ConfigReader` / `ConfigWriter` |
| `kebs-jsonschema` | JSON Schema generation (Scala 2 only, deprecated) |
| `kebs-baklava` | Baklava schema + parameter support |
| `kebs-tagged` | Tagged types for Scala 2 |
| `kebs-tagged-meta` | `@tagged` code generation (Scala 2 only, deprecated) |
| `kebs-opaque` | Opaque type support for Scala 3 |
| `kebs-enum` | Scala 3 native enums + `scala.Enumeration` |
| `kebs-enumeratum` | Enumeratum support (Scala 2 & 3) |
| `kebs-instances` | Pre-built converters for `java.time`, `UUID`, `URI`, etc. |

### Migrating from kebs 2

See the [migration guide](docs/migration-3.0.md). Some JSON changes, so read it before you upgrade a service that has stored JSON.

### IntelliJ support

[Kebs for IntelliJ](https://plugins.jetbrains.com/plugin/16069-kebs) plugin adds support for `@tagged` generated code.
