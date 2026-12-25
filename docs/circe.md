---
sidebar_position: 11
title: Circe
---

# kebs-circe

```scala mdoc:invisible
import io.circe.Codec
import pl.iterators.kebs.circe.KebsCirce
import pl.iterators.kebs.core.macros.CaseClass1ToValueClass

object ThingProtocol extends KebsCirce with CaseClass1ToValueClass

case class ThingId(value: String)
case class Thing(id: ThingId, tags: List[String], size: Option[Int])
```

Automatic `Encoder` / `Decoder` derivation for Circe, on JVM, Scala.js and Scala Native.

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

kebs-circe does not depend on circe-generic. Add it yourself if you use `semiauto` or `@JsonCodec`.

## Basic usage

```scala mdoc:compile-only
import io.circe.syntax._
import pl.iterators.kebs.circe.KebsCirce
import pl.iterators.kebs.core.macros.CaseClass1ToValueClass

object ThingProtocol extends KebsCirce with CaseClass1ToValueClass
import ThingProtocol._

case class ThingId(value: String)
case class Thing(id: ThingId, tags: List[String], size: Option[Int])

Thing(ThingId("x"), List("a"), None).asJson // {"id":"x","tags":["a"],"size":null}
```

Or use the package object directly:

```scala mdoc:compile-only
import pl.iterators.kebs.circe._
```

There are codecs of case classes, sealed hierarchies, value classes (with `CaseClass1ToValueClass`) and types with an `InstanceConverter`. What exactly is derived, the configuration and the annotations are the same in all JSON modules: see [JSON derivation](json.md).

Import one protocol per scope: on Scala 2, two of them cancel each other's implicits.

## Explicit derivation

`deriveEncoder`, `deriveDecoder` and `deriveCodec` always derive the type itself, as an object (see [explicit derivation](json.md#explicit-derivation)):

```scala mdoc:compile-only
object Thing {
  implicit val codec: Codec.AsObject[Thing] = ThingProtocol.deriveCodec[Thing]
}
```

`ThingProtocol.deriveCodec[Thing]` uses `ThingProtocol`'s `kebsJsonConfig`, but takes value classes and converters from the scope of the call, so `import ThingProtocol._` there too. Without the import, a value class inside `Thing` is written as an object: `{"value":"x"}`.

```scala mdoc:invisible
{
  val thing = Thing(ThingId("x"), Nil, None)
  assert(ThingProtocol.deriveCodec[Thing].apply(thing).noSpaces == """{"id":{"value":"x"},"tags":[],"size":null}""")
  import ThingProtocol._
  assert(ThingProtocol.deriveCodec[Thing].apply(thing).noSpaces == """{"id":"x","tags":[],"size":null}""")
}
```

`io.circe.generic.semiauto` has methods with the same names: see [below](#next-to-circe-generic).

## Snakified / capitalized field names

```scala mdoc:compile-only
import pl.iterators.kebs.circe.KebsCirceSnakified

object ThingProtocol extends KebsCirceSnakified

// or via package object:
import pl.iterators.kebs.circe.snakified._
```

Capitalized variant:

```scala mdoc:compile-only
import pl.iterators.kebs.circe.KebsCirceCapitalized // or: import pl.iterators.kebs.circe.capitalized._
```

## Enum support

```scala mdoc:compile-only
import pl.iterators.kebs.circe.KebsCirce
import pl.iterators.kebs.circe.enums.{KebsCirceEnums, KebsCirceValueEnums}
import pl.iterators.kebs.enumeratum.{KebsEnumeratum, KebsValueEnumeratum}

object ThingProtocol extends KebsCirce
    with KebsEnumeratum with KebsValueEnumeratum with KebsCirceEnums with KebsCirceValueEnums
```

`KebsEnum` and `KebsValueEnum` take the place of `KebsEnumeratum` and `KebsValueEnumeratum` for Scala 3 enums and `scala.Enumeration`. Or via the enums package object, which needs them too:

```scala mdoc:compile-only
import pl.iterators.kebs.circe.enums._            // names as they are + value enums
import pl.iterators.kebs.circe.enums.uppercase._  // UPPERCASE + value enums
import pl.iterators.kebs.circe.enums.lowercase._  // lowercase + value enums
```

In a protocol of your own, `KebsCirceEnumsUppercase` and `KebsCirceEnumsLowercase` take the place of `KebsCirceEnums`. Other naming styles: an implicit [`EnumNaming`](enums.md#naming-styles).

## Instance support (java.time, UUID, etc.)

Mix in `kebs-instances` traits to get automatic codecs for common types:

```scala mdoc:compile-only
import pl.iterators.kebs.instances.TimeInstances
import pl.iterators.kebs.instances.UtilInstances
import pl.iterators.kebs.instances.net.URIString

object ThingProtocol extends KebsCirce with TimeInstances with UtilInstances with URIString
```

Or use the aggregate:

```scala mdoc:compile-only
import pl.iterators.kebs.instances.KebsInstances

object ThingProtocol extends KebsCirce with KebsInstances
```

For alternative encodings (e.g. `Instant` as epoch millis), see the [instances documentation](instances.md).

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
