---
sidebar_position: 10
title: Play JSON
---

# kebs-play-json

```scala mdoc:invisible
import pl.iterators.kebs.core.valueclasses.CaseClass1ToValueClass
import pl.iterators.kebs.playjson.KebsPlayJson
import play.api.libs.json._

object ThingProtocol extends KebsPlayJson with CaseClass1ToValueClass

case class ThingId(value: String)
case class Thing(id: ThingId, tags: List[String], size: Option[Int])
```

Automatic `Reads` / `OWrites` / `Format` derivation for Play JSON, on JVM and [Scala.js](intro.md#install).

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

## Basic usage

```scala mdoc:compile-only
import pl.iterators.kebs.core.valueclasses.CaseClass1ToValueClass
import pl.iterators.kebs.playjson.KebsPlayJson
import play.api.libs.json._

object ThingProtocol extends KebsPlayJson with CaseClass1ToValueClass
import ThingProtocol._

case class ThingId(value: String)
case class Thing(id: ThingId, tags: List[String], size: Option[Int])

val json = Json.toJson(Thing(ThingId("x"), List("a"), None)) // {"id":"x","tags":["a"]}
json.as[Thing]
```

```scala mdoc:invisible
object BasicChecks {
  val thing = Thing(ThingId("x"), List("a"), None)
  def protocol = { import ThingProtocol._; (Json.stringify(Json.toJson(thing)), Json.toJson(thing).as[Thing]) }
}
assert(BasicChecks.protocol == ("""{"id":"x","tags":["a"]}""", BasicChecks.thing))
```

Case classes, sealed hierarchies and value classes have formats, and with the support below enums and `java.time` types too. What exactly is derived, the configuration and the annotations are the same in all JSON modules: see [JSON derivation](json.md).

## JSON format

Case classes are written and read as by `Json.format` (`None` left out, the same paths and errors), but need no `Json.format` of their own. Formats you have, `Json.format` included, win.

Sealed hierarchies are written as `{"Circle":{...}}`, as in the other modules, not with play's `_type`. `withDiscriminator("_type")` in the [configuration](json.md#configuration) adds a discriminator.

## Explicit derivation

`deriveReads`, `deriveWrites` and `deriveFormat` make an instance where you ask for it (see [explicit derivation](json.md#explicit-derivation)):

```scala mdoc:compile-only
object Thing {
  import ThingProtocol._ // brings deriveFormat, and makes ThingId a value class
  implicit val format: OFormat[Thing] = deriveFormat[Thing]
}
```

```scala mdoc:invisible
object ExplicitChecks {
  import ThingProtocol._
  implicit val format: OFormat[Thing] = deriveFormat[Thing]
}
assert(Json.stringify(ExplicitChecks.format.writes(BasicChecks.thing)) == """{"id":"x","tags":["a"]}""")
```

They also tell why a type cannot be derived. Through an implicit search, play's own "No Json serializer found" hides the reason.

## Field names

Fields are written as they are named. For snake case, set it in `kebsJsonConfig` of the protocol:

```scala mdoc:compile-only
import pl.iterators.kebs.core.json.JsonConfig
import pl.iterators.kebs.core.naming.Naming
import pl.iterators.kebs.playjson.KebsPlayJson

object ThingProtocol extends KebsPlayJson {
  override def kebsJsonConfig: JsonConfig = super.kebsJsonConfig.withFieldNaming(Naming.snakeCase) // userId is written as "user_id"
}
```

The other styles and settings are in the [configuration](json.md#configuration).

## Enum support

```scala mdoc:compile-only
import pl.iterators.kebs.enumeratum.{KebsEnumeratum, KebsValueEnumeratum}
import pl.iterators.kebs.playjson.KebsPlayJson
import pl.iterators.kebs.playjson.enums.{KebsPlayJsonEnums, KebsPlayJsonValueEnums}

object ThingProtocol extends KebsPlayJson
    with KebsEnumeratum with KebsValueEnumeratum with KebsPlayJsonEnums with KebsPlayJsonValueEnums
```

`KebsEnum` and `KebsValueEnum` take the place of `KebsEnumeratum` and `KebsValueEnumeratum` for Scala 3 enums and `scala.Enumeration`.

The names are written and read as `kebsEnumNaming` of the protocol says: override it for [another naming style](enums.md#naming-styles). `kebsJsonEnumNaming` is the member for JSON alone, where the object has [other usages](enums.md#different-names-in-different-places) too.

```scala mdoc:invisible
enum Shade { case DarkBlue }
object EnumChecks {
  import pl.iterators.kebs.core.enums.EnumNaming
  import pl.iterators.kebs.playjson.enums.KebsPlayJsonEnums
  import pl.iterators.kebs.enums.KebsEnum
  object Names     extends KebsPlayJson with KebsEnum with KebsPlayJsonEnums
  object Uppercase extends KebsPlayJson with KebsEnum with KebsPlayJsonEnums {
    override def kebsEnumNaming: EnumNaming = EnumNaming.uppercase
  }
  def names     = { import Names._; Json.stringify(Json.toJson(Shade.DarkBlue: Shade)) }
  def uppercase = { import Uppercase._; Json.stringify(Json.toJson(Shade.DarkBlue: Shade)) }
}
assert(EnumChecks.names == "\"DarkBlue\"")
assert(EnumChecks.uppercase == "\"DARKBLUE\"")
```

## Instance support (java.time, UUID, etc.)

Mix in `kebs-instances` traits for `java.time` types, `UUID`, `URI`, `Currency` and `Locale`:

```scala mdoc:compile-only
import pl.iterators.kebs.instances.KebsInstances
import pl.iterators.kebs.playjson.KebsPlayJson

object ThingProtocol extends KebsPlayJson with KebsInstances
```

For fewer types, or another encoding (e.g. `Instant` as epoch millis), see the [instances documentation](instances.md).
