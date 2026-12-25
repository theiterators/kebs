---
sidebar_position: 10
title: Play JSON
---

# kebs-play-json

Automatic `Reads` / `OWrites` / `Format` derivation for Play JSON.

## Setup

```scala
libraryDependencies += "pl.iterators" %% "kebs-play-json" % "@VERSION@"

// optional: add the ones you use
libraryDependencies ++= Seq(
  "pl.iterators" %% "kebs-enumeratum" % "@VERSION@", // Enumeratum enums
  "pl.iterators" %% "kebs-enum"       % "@VERSION@", // Scala 3 enums and scala.Enumeration
  "pl.iterators" %% "kebs-instances"  % "@VERSION@"  // java.time types, UUID, URI, Currency, Locale
)
```

## Usage

```scala mdoc:invisible
import pl.iterators.kebs.core.macros.CaseClass1ToValueClass
import pl.iterators.kebs.playjson.KebsPlayJson
import play.api.libs.json._

object ThingProtocol extends KebsPlayJson with CaseClass1ToValueClass

case class ThingId(value: String)
case class Thing(id: ThingId, tags: List[String], size: Option[Int])

val thing = Thing(ThingId("x"), List("a"), None)
val json  = """{"id":"x","tags":["a"]}"""
```

```scala mdoc:compile-only
import pl.iterators.kebs.playjson.KebsPlayJson
import pl.iterators.kebs.core.macros.CaseClass1ToValueClass
import play.api.libs.json._

object ThingProtocol extends KebsPlayJson with CaseClass1ToValueClass
import ThingProtocol._

case class ThingId(value: String)
case class Thing(id: ThingId, tags: List[String], size: Option[Int])

Json.toJson(Thing(ThingId("x"), List("a"), None)) // {"id":"x","tags":["a"]}
Json.parse(json).as[Thing]
```

```scala mdoc:invisible
{
  import ThingProtocol._
  assert(Json.stringify(Json.toJson(thing)) == """{"id":"x","tags":["a"]}""")
  assert(Json.parse(json).as[Thing] == thing)
}
```

Or use the package object directly:

```scala mdoc:compile-only
import pl.iterators.kebs.playjson._
```

Case classes are written and read as by `Json.format` (`None` left out, the same paths and errors), but need no `Json.format` of their own. Formats you have, `Json.format` included, win. What exactly is derived, the configuration and the annotations are the same in all JSON modules: see [JSON derivation](json.md).

Sealed hierarchies are written as `{"Circle":{...}}`, as in the other modules, not with play's `_type`. `withDiscriminator("_type")` in the configuration adds a discriminator.

Import one protocol per scope: on Scala 2, two of them cancel each other's implicits.

## Explicit derivation

`deriveReads`, `deriveWrites` and `deriveFormat` always derive, with the configuration of their protocol:

```scala mdoc:compile-only
object Thing {
  implicit val format: OFormat[Thing] = ThingProtocol.deriveFormat[Thing]
}
```

```scala mdoc:invisible
assert(Json.stringify(ThingProtocol.deriveFormat[Thing].writes(thing)) == """{"id":{"value":"x"},"tags":["a"]}""")
```

`ThingProtocol.deriveFormat[Thing]` uses `ThingProtocol`'s `kebsJsonConfig`, but takes value classes and converters from the scope of the call, so `import ThingProtocol._` there too. Without the import, a value class inside `Thing` is written as an object: `{"value":"x"}`.

They also tell why a type cannot be derived. Through an implicit search, play's own "No Json serializer found" hides the reason.

## Snakified / capitalized field names

```scala mdoc:compile-only
import pl.iterators.kebs.playjson.snakified._
import pl.iterators.kebs.playjson.capitalized._
```

Or mix `KebsPlayJsonSnakified` or `KebsPlayJsonCapitalized` into a protocol of your own.

## Enum support

```scala mdoc:compile-only
import pl.iterators.kebs.enumeratum.{KebsEnumeratum, KebsValueEnumeratum}
import pl.iterators.kebs.playjson.KebsPlayJson
import pl.iterators.kebs.playjson.enums.{KebsPlayJsonEnums, KebsPlayJsonValueEnums}

object ThingProtocol extends KebsPlayJson
    with KebsEnumeratum with KebsValueEnumeratum with KebsPlayJsonEnums with KebsPlayJsonValueEnums
```

`KebsEnum` and `KebsValueEnum` take the place of `KebsEnumeratum` and `KebsValueEnumeratum` for Scala 3 enums and `scala.Enumeration`.

Naming styles: an implicit [`EnumNaming`](enums.md#naming-styles), or the presets in `enums.uppercase` and `enums.lowercase`. In a protocol of your own, `KebsPlayJsonEnumsUppercase` and `KebsPlayJsonEnumsLowercase` take the place of `KebsPlayJsonEnums`.
