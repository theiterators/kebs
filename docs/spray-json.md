---
sidebar_position: 9
title: Spray JSON
---

# kebs-spray-json

```scala mdoc:invisible
import pl.iterators.kebs.core.valueclasses.CaseClass1ToValueClass
import pl.iterators.kebs.sprayjson.KebsSprayJson
import spray.json._

object ThingProtocol extends DefaultJsonProtocol with KebsSprayJson with CaseClass1ToValueClass

case class ThingId(value: String)
case class Thing(id: ThingId, tags: List[String], size: Option[Int])
```

Automatic `JsonFormat` derivation for spray-json.

## Setup

```scala
libraryDependencies += "pl.iterators" %% "kebs-spray-json" % "@VERSION@"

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
import pl.iterators.kebs.sprayjson.KebsSprayJson
import spray.json._

object ThingProtocol extends DefaultJsonProtocol with KebsSprayJson with CaseClass1ToValueClass
import ThingProtocol._

case class ThingId(value: String)
case class Thing(id: ThingId, tags: List[String], size: Option[Int])

val json = Thing(ThingId("x"), List("a"), None).toJson // {"id":"x","tags":["a"]}
json.convertTo[Thing]
```

```scala mdoc:invisible
object BasicChecks {
  val thing = Thing(ThingId("x"), List("a"), None)
  def protocol = { import ThingProtocol._; (thing.toJson.compactPrint, thing.toJson.convertTo[Thing]) }
}
assert(BasicChecks.protocol == ("""{"id":"x","tags":["a"]}""", BasicChecks.thing))
```

Case classes, sealed hierarchies and value classes have formats, and with the support below enums and `java.time` types too. What exactly is derived, the configuration and the annotations are the same in all JSON modules: see [JSON derivation](json.md).

## JSON format

`None` is left out. To write it as `null`, mix in spray-json's `NullOptions`:

```scala mdoc:compile-only
import pl.iterators.kebs.sprayjson.KebsSprayJson
import spray.json._

object ThingProtocol extends DefaultJsonProtocol with KebsSprayJson with NullOptions
```

```scala mdoc:invisible
object NullChecks {
  object WithNulls extends DefaultJsonProtocol with KebsSprayJson with CaseClass1ToValueClass with NullOptions
  import WithNulls._
  val json = BasicChecks.thing.toJson.compactPrint
}
assert(NullChecks.json == """{"id":"x","size":null,"tags":["a"]}""")
```

## Explicit derivation

`deriveFormat` makes a format where you ask for it (see [explicit derivation](json.md#explicit-derivation)):

```scala mdoc:compile-only
object Thing {
  import ThingProtocol._ // brings deriveFormat, and makes ThingId a value class; DefaultJsonProtocol does not
  implicit val format: RootJsonFormat[Thing] = deriveFormat[Thing]
}
```

```scala mdoc:invisible
object ExplicitChecks {
  import ThingProtocol._
  implicit val format: RootJsonFormat[Thing] = deriveFormat[Thing]
}
assert(ExplicitChecks.format.write(BasicChecks.thing).compactPrint == """{"id":"x","tags":["a"]}""")
```

`jsonFormatN`, `jsonFormatRec` and `jsonFormatSealed` are deprecated. They are `deriveFormat` restricted to one kind of type: the first two compile only for a case class, `jsonFormatSealed` only for a sealed hierarchy. Recursive types need nothing extra.

## Field names

Fields are written as they are named. For snake case, set it in `kebsJsonConfig` of the protocol:

```scala mdoc:compile-only
import pl.iterators.kebs.core.json.JsonConfig
import pl.iterators.kebs.core.naming.Naming
import pl.iterators.kebs.sprayjson.KebsSprayJson
import spray.json._

object ThingProtocol extends DefaultJsonProtocol with KebsSprayJson {
  override def kebsJsonConfig: JsonConfig = super.kebsJsonConfig.withFieldNaming(Naming.snakeCase) // userId is written as "user_id"
}
```

The other styles and settings are in the [configuration](json.md#configuration).

## Enum support

```scala mdoc:compile-only
import pl.iterators.kebs.enumeratum.{KebsEnumeratum, KebsValueEnumeratum}
import pl.iterators.kebs.sprayjson.KebsSprayJson
import pl.iterators.kebs.sprayjson.enums.{KebsSprayJsonEnums, KebsSprayJsonValueEnums}
import spray.json._

object ThingProtocol extends DefaultJsonProtocol with KebsSprayJson
    with KebsEnumeratum with KebsValueEnumeratum with KebsSprayJsonEnums with KebsSprayJsonValueEnums
```

`KebsEnum` and `KebsValueEnum` take the place of `KebsEnumeratum` and `KebsValueEnumeratum` for Scala 3 enums and `scala.Enumeration`.

The names are written and read as `kebsEnumNaming` of the protocol says: override it for [another naming style](enums.md#naming-styles). `kebsJsonEnumNaming` is the member for JSON alone, where the object has [other usages](enums.md#different-names-in-different-places) too.

```scala mdoc:invisible
enum Shade { case DarkBlue }
object EnumChecks {
  import pl.iterators.kebs.core.enums.EnumNaming
  import pl.iterators.kebs.sprayjson.enums.KebsSprayJsonEnums
  import pl.iterators.kebs.enums.KebsEnum
  object Names     extends DefaultJsonProtocol with KebsSprayJson with KebsEnum with KebsSprayJsonEnums
  object Uppercase extends DefaultJsonProtocol with KebsSprayJson with KebsEnum with KebsSprayJsonEnums {
    override def kebsEnumNaming: EnumNaming = EnumNaming.uppercase
  }
  def names     = { import Names._; (Shade.DarkBlue: Shade).toJson.compactPrint }
  def uppercase = { import Uppercase._; (Shade.DarkBlue: Shade).toJson.compactPrint }
}
assert(EnumChecks.names == "\"DarkBlue\"")
assert(EnumChecks.uppercase == "\"DARKBLUE\"")
```

## Instance support (java.time, UUID, etc.)

Mix in `kebs-instances` traits for `java.time` types, `UUID`, `URI`, `Currency` and `Locale`:

```scala mdoc:compile-only
import pl.iterators.kebs.instances.KebsInstances
import pl.iterators.kebs.sprayjson.KebsSprayJson
import spray.json._

object ThingProtocol extends DefaultJsonProtocol with KebsSprayJson with KebsInstances
```

For fewer types, or another encoding (e.g. `Instant` as epoch millis), see the [instances documentation](instances.md).
