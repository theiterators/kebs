---
sidebar_position: 11.5
title: Jsoniter
---

# kebs-jsoniter

```scala mdoc:invisible
import com.github.plokhotnyuk.jsoniter_scala.core._
import com.github.plokhotnyuk.jsoniter_scala.macros.JsonCodecMaker
import pl.iterators.kebs.core.valueclasses.{CaseClass1ToValueClass, ValueClass}
import pl.iterators.kebs.jsoniter.KebsJsoniter

object ThingProtocol extends KebsJsoniter with CaseClass1ToValueClass
object ObjectProtocol extends KebsJsoniter
object ThingIds {
  import ObjectProtocol._
  implicit val codec: JsonValueCodec[ThingId] = deriveCodec[ThingId]
}

final case class ThingId(value: String)
final case class Thing(id: ThingId, tags: List[String], size: Option[Int])
final case class Holder(thing: Thing, n: Int)
enum Color { case Red, Green }
```

Automatic `JsonValueCodec` derivation for [jsoniter-scala](https://github.com/plokhotnyuk/jsoniter-scala), on JVM, [Scala.js and Scala Native](intro.md#install). Since kebs 3.

## Setup

```scala
libraryDependencies += "pl.iterators" %% "kebs-jsoniter" % "@VERSION@"

// optional: add the ones you use
libraryDependencies ++= Seq(
  "pl.iterators" %% "kebs-enumeratum" % "@VERSION@", // Enumeratum enums
  "pl.iterators" %% "kebs-enum"       % "@VERSION@", // Scala 3 enums and scala.Enumeration
  "pl.iterators" %% "kebs-instances"  % "@VERSION@"  // java.time types, UUID, URI, Currency, Locale
)
```

kebs-jsoniter does not depend on jsoniter-scala-macros. Add it yourself if you use `JsonCodecMaker`.

## Basic usage

```scala mdoc:compile-only
import com.github.plokhotnyuk.jsoniter_scala.core._
import pl.iterators.kebs.core.valueclasses.CaseClass1ToValueClass
import pl.iterators.kebs.jsoniter.KebsJsoniter

object ThingProtocol extends KebsJsoniter with CaseClass1ToValueClass
import ThingProtocol._

final case class ThingId(value: String)
final case class Thing(id: ThingId, tags: List[String], size: Option[Int])

val json = writeToString(Thing(ThingId("x"), List("a"), None)) // {"id":"x","tags":["a"],"size":null}
readFromString[Thing](json)
```

Or, without a protocol of your own, import:

```scala mdoc:compile-only
import pl.iterators.kebs.jsoniter._
import pl.iterators.kebs.core.valueclasses.CaseClass1ToValueClass._
```

```scala mdoc:invisible
object BasicChecks {
  val thing = Thing(ThingId("x"), List("a"), None)
  def protocol = { import ThingProtocol._; (writeToString(thing), readFromString[Thing](writeToString(thing))) }
  def packages = {
    import pl.iterators.kebs.jsoniter._
    import pl.iterators.kebs.core.valueclasses.CaseClass1ToValueClass._
    (writeToString(thing), readFromString[Thing](writeToString(thing)))
  }
  def things = { import ThingProtocol._; readFromString[List[Thing]](writeToString(List(thing))) }
  def color = { import ThingProtocol._; writeToString[Color](Color.Red) }
}
assert(BasicChecks.protocol == ("""{"id":"x","tags":["a"],"size":null}""", BasicChecks.thing))
assert(BasicChecks.packages == BasicChecks.protocol)
assert(BasicChecks.things == List(BasicChecks.thing))
assert(BasicChecks.color == """{"Red":{}}""")
```

Case classes, sealed hierarchies and value classes have codecs, so do collections, arrays and maps, and with the support below enums and `java.time` types too. What exactly is derived, the configuration and the annotations are the same in all JSON modules: see [JSON derivation](json.md).

## JSON format

The JSON is that of [kebs-circe](circe.md), but for the [differences](json.md#differences-between-the-modules) listed. Tuples are arrays.

Reading is stricter than with jsoniter-scala's own macro: a missing collection, a `null` that is not an `Option`'s, and a duplicate key are
errors. Unknown keys are skipped. Maps may have any number of entries.

Case objects and enum values are derived only as cases of their sealed hierarchy, so `writeToString(Color.Red)` needs a type:
`writeToString[Color](Color.Red)`.

`Either` and `BitSet` are not supported.

## Explicit derivation

`deriveCodec` makes a codec where you ask for it (see [explicit derivation](json.md#explicit-derivation)):

```scala mdoc:compile-only
object Thing {
  import ThingProtocol._ // brings deriveCodec, and makes ThingId a value class
  implicit val codec: JsonValueCodec[Thing] = deriveCodec[Thing]
}
```

```scala mdoc:invisible
object ExplicitChecks {
  import ThingProtocol._
  implicit val codec: JsonValueCodec[Thing] = deriveCodec[Thing]
}
assert(writeToString(BasicChecks.thing)(using ExplicitChecks.codec) == """{"id":"x","tags":["a"],"size":null}""")
```

### Value classes as objects

`deriveCodec` writes a value class as its field too, unlike the other JSON modules. To get an object, derive it where it is not a value class, with a protocol without `CaseClass1ToValueClass`:

```scala mdoc:compile-only
object ObjectProtocol extends KebsJsoniter

object ThingIds {
  import ObjectProtocol._ // and not ThingProtocol._
  implicit val codec: JsonValueCodec[ThingId] = deriveCodec[ThingId] // {"value":"x"}
}
```

A type that is itself marked with `derives ValueClass` is a value class everywhere. Use jsoniter-scala's `JsonCodecMaker.make` for it.

```scala mdoc:invisible
final case class Marked(value: String) derives ValueClass
assert(writeToString(ThingId("x"))(using ThingIds.codec) == """{"value":"x"}""")
assert(writeToString(Marked("x"))(using ObjectProtocol.deriveCodec[Marked]) == "\"x\"")
{
  import ThingProtocol._
  assert(writeToString(ThingId("x"))(using deriveCodec[ThingId]) == "\"x\"")
  assert(writeToString(Marked("x"))(using JsonCodecMaker.make[Marked]) == """{"value":"x"}""")
}
```

### Standard types

There is no implicit codec of a `String`, a number, an `Option` or a tuple on its own, so that other libraries keep handling them in their own
way. Derive these explicitly:

```scala mdoc:compile-only
import ThingProtocol._

implicit val codec: JsonValueCodec[Option[Thing]] = deriveCodec[Option[Thing]]
```

## Snakified / capitalized field names

```scala mdoc:compile-only
import pl.iterators.kebs.jsoniter.KebsJsoniterSnakified // or KebsJsoniterCapitalized

object ThingProtocol extends KebsJsoniterSnakified // userId is written as "user_id", or as "UserId"
```

Or, without a protocol of your own, import:

```scala mdoc:compile-only
import pl.iterators.kebs.jsoniter.snakified._ // or: import pl.iterators.kebs.jsoniter.capitalized._
```

Other styles are set in the [configuration](json.md#configuration).

## Enum support

```scala mdoc:compile-only
import pl.iterators.kebs.enumeratum.{KebsEnumeratum, KebsValueEnumeratum}
import pl.iterators.kebs.jsoniter.KebsJsoniter
import pl.iterators.kebs.jsoniter.enums.{KebsJsoniterEnums, KebsJsoniterValueEnums}

object ThingProtocol extends KebsJsoniter
    with KebsEnumeratum with KebsValueEnumeratum with KebsJsoniterEnums with KebsJsoniterValueEnums
```

`KebsEnum` and `KebsValueEnum` take the place of `KebsEnumeratum` and `KebsValueEnumeratum` for Scala 3 enums and `scala.Enumeration`.

The names are written and read as `kebsEnumNaming` of the protocol says: override it for [another naming style](enums.md#naming-styles). `KebsJsoniterEnumsUppercase` and `KebsJsoniterEnumsLowercase` are `KebsJsoniterEnums` with upper and lower case set.

Or, without a protocol of your own, import:

```scala mdoc:compile-only
import pl.iterators.kebs.jsoniter._
import pl.iterators.kebs.jsoniter.enums._ // or: enums.uppercase._ or enums.lowercase._
import pl.iterators.kebs.enumeratum._     // or: pl.iterators.kebs.enums._
```

```scala mdoc:invisible
object EnumChecks {
  def names = {
    import pl.iterators.kebs.jsoniter._
    import pl.iterators.kebs.jsoniter.enums._
    import pl.iterators.kebs.enums._
    writeToString[Color](Color.Red)
  }
  def uppercase = {
    import pl.iterators.kebs.jsoniter._
    import pl.iterators.kebs.jsoniter.enums.uppercase._
    import pl.iterators.kebs.enums._
    writeToString[Color](Color.Red)
  }
}
assert(EnumChecks.names == "\"Red\"")
assert(EnumChecks.uppercase == "\"RED\"")
```

## Instance support (java.time, UUID, etc.)

Mix in `kebs-instances` traits for `java.time` types, `UUID`, `URI`, `Currency` and `Locale`:

```scala mdoc:compile-only
import pl.iterators.kebs.instances.KebsInstances
import pl.iterators.kebs.jsoniter.KebsJsoniter

object ThingProtocol extends KebsJsoniter with KebsInstances
```

Without a converter, `java.time` types and `UUID` are written as jsoniter-scala writes them. For fewer types, or another encoding (e.g. `Instant` as epoch millis), see the [instances documentation](instances.md).

## pekko-http

With [pekko-http-json](https://github.com/pjfanning/pekko-http-json), the same on Scala 2 and 3:

```scala mdoc:invisible
import org.apache.pekko.http.scaladsl.model.StatusCodes
import org.apache.pekko.http.scaladsl.server.Directives._
```

```scala mdoc:compile-only
import com.github.pjfanning.pekkohttpjsoniterscala.JsoniterScalaSupport
import pl.iterators.kebs.jsoniter.KebsJsoniter

object ThingProtocol extends JsoniterScalaSupport with KebsJsoniter
import ThingProtocol._

val thing = Thing(ThingId("x"), List("a"), None)
complete(thing)
complete(StatusCodes.Created -> List(thing))
entity(as[Thing]) { thing => complete(thing) }
```

Strings, `Done`, entities, form data, status codes and empty options are still sent as pekko-http sends them.

## Next to jsoniter-scala's macro

A codec made by `JsonCodecMaker` is used like any other of your own. Where `JsonCodecMaker` itself runs with a kebs protocol in scope, it uses
kebs' codecs of the nested types, with kebs' configuration. Define them as values: Scala 2 needs that, and Scala 3 would create them anew on each
use.

```scala mdoc:compile-only
import ThingProtocol._

implicit val thing: JsonValueCodec[Thing]   = deriveCodec[Thing]
implicit val holder: JsonValueCodec[Holder] = JsonCodecMaker.make
```
