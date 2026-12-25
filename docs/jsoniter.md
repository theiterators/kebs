---
sidebar_position: 11.5
title: Jsoniter
---

# kebs-jsoniter

Automatic `JsonValueCodec` derivation for [jsoniter-scala](https://github.com/plokhotnyuk/jsoniter-scala), on JVM, Scala.js and Scala Native. Since kebs 3.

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

## Basic usage

```scala mdoc:invisible
import com.github.plokhotnyuk.jsoniter_scala.core._
import com.github.plokhotnyuk.jsoniter_scala.macros.JsonCodecMaker
import pl.iterators.kebs.core.macros.{CaseClass1ToValueClass, ValueClass}
import pl.iterators.kebs.jsoniter.KebsJsoniter

object ThingProtocol extends KebsJsoniter with CaseClass1ToValueClass
object ObjectProtocol extends KebsJsoniter
object ThingIds {
  import ObjectProtocol._
  implicit val codec: JsonValueCodec[ThingId] = deriveCodec[ThingId]
}
import ThingProtocol._

final case class ThingId(value: String)
final case class Thing(id: ThingId, tags: List[String], size: Option[Int])
final case class Holder(thing: Thing, n: Int)
enum Color { case Red, Green }

val thing = Thing(ThingId("x"), List("a"), None)
val json  = """[{"id":"x","tags":["a"],"size":null}]"""
```

```scala mdoc:compile-only
import com.github.plokhotnyuk.jsoniter_scala.core._
import pl.iterators.kebs.core.macros.CaseClass1ToValueClass
import pl.iterators.kebs.jsoniter.KebsJsoniter

object ThingProtocol extends KebsJsoniter with CaseClass1ToValueClass
import ThingProtocol._

final case class ThingId(value: String)
final case class Thing(id: ThingId, tags: List[String], size: Option[Int])

writeToString(Thing(ThingId("x"), List("a"), None)) // {"id":"x","tags":["a"],"size":null}
readFromString[List[Thing]](json)
```

```scala mdoc:invisible
assert(writeToString(thing) == """{"id":"x","tags":["a"],"size":null}""")
assert(readFromString[List[Thing]](json) == List(thing))
assert(writeToString[Color](Color.Red) == """{"Red":{}}""")
```

Or use the package object directly:

```scala mdoc:compile-only
import pl.iterators.kebs.jsoniter._
```

There is an implicit codec of:

- case classes and sealed hierarchies, recursive ones too
- value classes, when `CaseClass1ToValueClass` is mixed in, and [opaque types](opaque.md)
- types with an `InstanceConverter` (see [instances](instances.md))
- collections, arrays and maps

A codec of your own (in scope, or in a companion object) wins, for fields and elements too. Only the codec of an enum, which is in scope, wins over one in its companion.

An implicit codec is created where it is used. Keep the ones you use often as values:

```scala mdoc:compile-only
object Thing {
  implicit val codec: JsonValueCodec[Thing] = ThingProtocol.deriveCodec[Thing]
}
```

`ThingProtocol.deriveCodec[Thing]` uses `ThingProtocol`'s `kebsJsonConfig`, but takes value classes and converters from the scope of the call, so `import ThingProtocol._` there too. Without the import, a value class inside `Thing` is written as an object: `{"value":"x"}`.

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
assert(writeToString(ThingId("x"))(ThingIds.codec) == """{"value":"x"}""")
assert(writeToString(ThingId("x"))(ThingProtocol.deriveCodec[ThingId]) == "\"x\"")
final case class Marked(value: String) derives ValueClass
assert(writeToString(Marked("x"))(ObjectProtocol.deriveCodec[Marked]) == "\"x\"")
assert(writeToString(Marked("x"))(JsonCodecMaker.make[Marked]) == """{"value":"x"}""")
```

### Standard types

There is no implicit codec of a `String`, a number, an `Option` or a tuple on its own, so that other libraries keep handling them in their own
way. Derive these explicitly:

```scala mdoc:compile-only
implicit val codec: JsonValueCodec[Option[Thing]] = deriveCodec[Option[Thing]]
```

## JSON format

The JSON is that of [kebs-circe](circe.md):

- `None` is written as `null`; a missing key or a `null` is read as `None`.
- Tuples are arrays.
- The cases of a sealed hierarchy are wrapped: `{"Rect":{"w":1.0,"h":2.0}}`, `{"Empty":{}}`.
- `java.time` types and `UUID` are written as jsoniter-scala writes them, unless there is an `InstanceConverter`.

Reading is stricter than with jsoniter-scala's own macro: a missing collection, a `null` that is not an `Option`'s, and a duplicate key are
errors. Unknown keys are skipped. Maps may have any number of entries.

Case objects and enum values are derived only as cases of their sealed hierarchy, so `writeToString(Color.Red)` needs a type:
`writeToString[Color](Color.Red)`.

`Either` and `BitSet` are not supported.

## Configuration

The settings and annotations are those of all JSON modules, see [JSON derivation](json.md):

```scala mdoc:compile-only
import pl.iterators.kebs.core.json.{JsonConfig, NoneHandling}
import pl.iterators.kebs.core.naming.Naming

object ThingProtocol extends KebsJsoniter {
  override def kebsJsonConfig: JsonConfig =
    super.kebsJsonConfig
      .withFieldNaming(Naming.kebabCase)
      .withConstructorNaming(Naming.snakeCase)
      .withNoneHandling(NoneHandling.Omit)
      .withDiscriminator("type") // {"type":"circle","r":1.0}; read from any position
      .withDefaults              // a missing key takes the field's default value
}
```

Snakified and capitalized field names have presets:

```scala mdoc:compile-only
import pl.iterators.kebs.jsoniter.snakified._
import pl.iterators.kebs.jsoniter.capitalized._
```

Or mix `KebsJsoniterSnakified` or `KebsJsoniterCapitalized` into a protocol of your own.

Single fields can be renamed or left out:

```scala mdoc:compile-only
import pl.iterators.kebs.jsoniter.annotations._

final case class User(@fieldName("user_name") name: String, @transientField cache: List[String] = Nil)
```

## Enum support

```scala mdoc:compile-only
import pl.iterators.kebs.enumeratum.{KebsEnumeratum, KebsValueEnumeratum}
import pl.iterators.kebs.jsoniter.KebsJsoniter
import pl.iterators.kebs.jsoniter.enums.{KebsJsoniterEnums, KebsJsoniterValueEnums}

object ThingProtocol extends KebsJsoniter with KebsEnumeratum with KebsValueEnumeratum with KebsJsoniterEnums with KebsJsoniterValueEnums
```

`KebsJsoniterEnumsUppercase` and `KebsJsoniterEnumsLowercase` take the place of `KebsJsoniterEnums` to change the case of the names. Or import from the packages `enums`, `enums.uppercase` and `enums.lowercase`, which need the enum's support too. Other naming styles: an implicit [`EnumNaming`](enums.md#naming-styles).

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
implicit val thing: JsonValueCodec[Thing]   = deriveCodec[Thing]
implicit val holder: JsonValueCodec[Holder] = JsonCodecMaker.make
```
