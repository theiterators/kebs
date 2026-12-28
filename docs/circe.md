---
sidebar_position: 11
title: Circe
---

# kebs-circe

```scala mdoc:invisible
import io.circe.Codec
import pl.iterators.kebs.circe.KebsCirce
import pl.iterators.kebs.core.valueclasses.CaseClass1ToValueClass

object ThingProtocol extends KebsCirce with CaseClass1ToValueClass

case class ThingId(value: String)
case class Thing(id: ThingId, tags: List[String], size: Option[Int])
```

Automatic `Encoder` / `Decoder` derivation for Circe, on JVM, [Scala.js and Scala Native](intro.md#install).

## Setup

```scala
libraryDependencies += "pl.iterators" %% "kebs-circe" % "@VERSION@"

// optional: add the ones you use
libraryDependencies ++= Seq(
  "pl.iterators" %% "kebs-enumeratum" % "@VERSION@", // Enumeratum enums
  "pl.iterators" %% "kebs-enum"       % "@VERSION@", // Scala 3 enums and scala.Enumeration
  "pl.iterators" %% "kebs-instances"  % "@VERSION@"  // java.time types, UUID, URI, Currency, Locale
)
```

kebs-circe does not depend on circe-generic. Add it yourself if you use `io.circe.generic.semiauto` or `@JsonCodec`.

## Basic usage

```scala mdoc:compile-only
import io.circe.syntax._
import pl.iterators.kebs.circe.KebsCirce
import pl.iterators.kebs.core.valueclasses.CaseClass1ToValueClass

object ThingProtocol extends KebsCirce with CaseClass1ToValueClass
import ThingProtocol._

case class ThingId(value: String)
case class Thing(id: ThingId, tags: List[String], size: Option[Int])

val json = Thing(ThingId("x"), List("a"), None).asJson // {"id":"x","tags":["a"],"size":null}
json.as[Thing]
```

```scala mdoc:invisible
object BasicChecks {
  import io.circe.syntax._
  val thing = Thing(ThingId("x"), List("a"), None)
  def protocol = { import ThingProtocol._; (thing.asJson.noSpaces, thing.asJson.as[Thing]) }
}
assert(BasicChecks.protocol == ("""{"id":"x","tags":["a"],"size":null}""", Right(BasicChecks.thing)))
```

Case classes, sealed hierarchies and value classes have codecs, and with the support below enums and `java.time` types too. What exactly is derived, the configuration and the annotations are the same in all JSON modules: see [JSON derivation](json.md).

## Explicit derivation

`deriveEncoder`, `deriveDecoder` and `deriveCodec` make a codec where you ask for it (see [explicit derivation](json.md#explicit-derivation)):

```scala mdoc:compile-only
object Thing {
  import ThingProtocol._ // brings deriveCodec, and makes ThingId a value class
  implicit val codec: Codec.AsObject[Thing] = deriveCodec[Thing]
}
```

```scala mdoc:invisible
object ExplicitChecks {
  import ThingProtocol._
  implicit val codec: Codec.AsObject[Thing] = deriveCodec[Thing]
}
assert(ExplicitChecks.codec(BasicChecks.thing).noSpaces == """{"id":"x","tags":["a"],"size":null}""")
```

`io.circe.generic.semiauto` has methods with the same names: see [below](#next-to-circe-generic).

## Field names

Fields are written as they are named. For snake case, set it in `kebsJsonConfig` of the protocol:

```scala mdoc:compile-only
import pl.iterators.kebs.core.json.JsonConfig
import pl.iterators.kebs.core.naming.Naming
import pl.iterators.kebs.circe.KebsCirce

object ThingProtocol extends KebsCirce {
  override def kebsJsonConfig: JsonConfig = super.kebsJsonConfig.withFieldNaming(Naming.snakeCase) // userId is written as "user_id"
}
```

The other styles and settings are in the [configuration](json.md#configuration).

## Enum support

```scala mdoc:compile-only
import pl.iterators.kebs.circe.KebsCirce
import pl.iterators.kebs.circe.enums.{KebsCirceEnums, KebsCirceValueEnums}
import pl.iterators.kebs.enumeratum.{KebsEnumeratum, KebsValueEnumeratum}

object ThingProtocol extends KebsCirce
    with KebsEnumeratum with KebsValueEnumeratum with KebsCirceEnums with KebsCirceValueEnums
```

`KebsEnum` and `KebsValueEnum` take the place of `KebsEnumeratum` and `KebsValueEnumeratum` for Scala 3 enums and `scala.Enumeration`.

The names are written and read as `kebsEnumNaming` of the protocol says: override it for [another naming style](enums.md#naming-styles). `kebsJsonEnumNaming` is the member for JSON alone, where the object has [other usages](enums.md#different-names-in-different-places) too.

```scala mdoc:invisible
enum Shade { case DarkBlue }
object EnumChecks {
  import io.circe.syntax._
  import pl.iterators.kebs.core.enums.EnumNaming
  import pl.iterators.kebs.circe.enums.KebsCirceEnums
  import pl.iterators.kebs.enums.KebsEnum
  object Names     extends KebsCirce with KebsEnum with KebsCirceEnums
  object Uppercase extends KebsCirce with KebsEnum with KebsCirceEnums {
    override def kebsEnumNaming: EnumNaming = EnumNaming.uppercase
  }
  def names     = { import Names._; (Shade.DarkBlue: Shade).asJson.noSpaces }
  def uppercase = { import Uppercase._; (Shade.DarkBlue: Shade).asJson.noSpaces }
}
assert(EnumChecks.names == "\"DarkBlue\"")
assert(EnumChecks.uppercase == "\"DARKBLUE\"")
```

## Instance support (java.time, UUID, etc.)

Mix in `kebs-instances` traits for `java.time` types, `UUID`, `URI`, `Currency` and `Locale`:

```scala mdoc:compile-only
import pl.iterators.kebs.circe.KebsCirce
import pl.iterators.kebs.instances.KebsInstances

object ThingProtocol extends KebsCirce with KebsInstances
```

For fewer types, or another encoding (e.g. `Instant` as epoch millis), see the [instances documentation](instances.md).

## Next to circe-generic

`deriveEncoder`, `deriveDecoder` and `deriveCodec` are also the names of the methods of `io.circe.generic.semiauto`. With wildcard imports of both in one scope, a call does not compile: it is ambiguous. Qualify it, or rename one on import:

```scala
import ThingProtocol._
import io.circe.generic.semiauto
import io.circe.generic.semiauto.{deriveEncoder => circeEncoder}

deriveEncoder[Thing]          // kebs', with ThingProtocol's configuration
semiauto.deriveEncoder[Thing] // circe's
circeEncoder[Thing]           // circe's
```

Inside an object that extends a kebs protocol, `deriveEncoder` is kebs' even with `import io.circe.generic.semiauto._` at the top of the file or of the object.
