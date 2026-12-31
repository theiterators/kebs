---
sidebar_position: 5
title: Enums
---

# kebs-enum / kebs-enumeratum

```scala mdoc:invisible
import io.circe.{Decoder, Encoder}
import pl.iterators.kebs.baklava.params.enums.KebsBaklavaEnumsParams
import pl.iterators.kebs.baklava.schema.enums.KebsBaklavaEnumsSchema
import pl.iterators.kebs.circe.KebsCirce
import pl.iterators.kebs.circe.enums.KebsCirceEnums
import pl.iterators.kebs.core.enums.{EnumLike, EnumNaming, KebsEnumNaming}
import pl.iterators.kebs.enums.KebsEnum
import pl.iterators.kebs.pekkohttp.matchers.KebsPekkoHttpMatchers
import pl.iterators.kebs.pekkohttp.unmarshallers.KebsPekkoHttpUnmarshallers

enum Shade { case DarkBlue }
object EnumInstances extends KebsEnum
```

`EnumLike` and `ValueEnumLike` instances for your enums, on JVM, [Scala.js and Scala Native](intro.md#install).

## Setup

```scala
// Scala 3 enums and scala.Enumeration
libraryDependencies += "pl.iterators" %% "kebs-enum" % "@VERSION@"

// Enumeratum (Scala 2 & 3)
libraryDependencies += "pl.iterators" %% "kebs-enumeratum" % "@VERSION@"
```

These give kebs the entries of an enum. To write and read them, add the module of your library, such as [kebs-circe](circe.md).

kebs-enumeratum does not bring Enumeratum itself: add `"com.beachape" %% "enumeratum"` in the version you use.

## Packages

Three kinds of packages are called `enums`:

| Package | What it has | Artifact |
|---|---|---|
| `pl.iterators.kebs.core.enums` | the type classes the modules read: `EnumLike`, `ValueEnumLike` (with `ValueEnumLikeEntry`), and the [naming](#naming-styles): `EnumNaming`, `KebsEnumNaming` | `kebs-core`, comes with every module |
| `pl.iterators.kebs.enums` | their instances for Scala 3 enums and `scala.Enumeration` (`KebsEnum`) and for value enums (`KebsValueEnum`). Those for Enumeratum are in `pl.iterators.kebs.enumeratum`: `KebsEnumeratum`, `KebsValueEnumeratum` | `kebs-enum`, `kebs-enumeratum` |
| `pl.iterators.kebs.<module>.enums` | what the module makes of them (JSON codecs, `Meta`s, schemas): `circe.enums`, `sprayjson.enums`, `playjson.enums`, `jsoniter.enums`, `doobie.enums`, `baklava.params.enums`, `baklava.schema.enums` | the module's own, such as `kebs-circe` |

You need the instances and, where the module has such a package, its support too. The other modules (slick, pekko-http, http4s, http4s-stir, pureconfig, scalacheck) have it in their own traits.

```scala mdoc:invisible
object EnumPackages {
  import pl.iterators.kebs.core.enums.{EnumLike, EnumNaming, ValueEnumLike, ValueEnumLikeEntry}
  import pl.iterators.kebs.enums.{KebsEnum, KebsValueEnum}
  import pl.iterators.kebs.enumeratum.{KebsEnumeratum, KebsValueEnumeratum}
  import pl.iterators.kebs.{baklava, circe, doobie, jsoniter, playjson, sprayjson}
  val modules = List[Any](
    circe.enums.uppercase, sprayjson.enums.uppercase, playjson.enums.uppercase, jsoniter.enums.uppercase, doobie.enums.uppercase,
    baklava.params.enums.uppercase, baklava.schema.enums.uppercase
  )
}
```

## Usage

Mix the traits into a protocol of your own, as the pages of the modules show, or import their members:

```scala mdoc:compile-only
import pl.iterators.kebs.enums._      // those of KebsEnum and KebsValueEnum
import pl.iterators.kebs.enumeratum._ // those of KebsEnumeratum and KebsValueEnumeratum
```

- `KebsEnum`: Scala 3 enums, and `scala.Enumeration` on Scala 2 and 3
- `KebsValueEnum`: Scala 3 enums with a [value](#value-enums), and sealed hierarchies of case objects with one on Scala 2 and 3
- `KebsEnumeratum`, `KebsValueEnumeratum`: Enumeratum's `Enum`, and its value enums

The entries of an Enumeratum enum are those of its `values`.

## Naming styles

How enum entries are named is set in one place: `kebsEnumNaming`, a member of the object that the enum traits are mixed into. Every module that writes or reads enums by name takes it from there (circe, spray-json, play-json, jsoniter, doobie, slick, pekko-http, http4s, http4s-stir, baklava, pureconfig):

```scala mdoc:silent
object JsonProtocol extends KebsCirce with KebsEnum with KebsCirceEnums {
  override def kebsEnumNaming: EnumNaming = EnumNaming.screamingSnakeCase // DarkBlue <-> "DARK_BLUE"
}
```

There are `default` (names as they are), `uppercase`, `lowercase`, `snakeCase`, `screamingSnakeCase` and `kebabCase`. For another style, give a `Naming`:

```scala mdoc:silent
import pl.iterators.kebs.core.naming.Naming

object ReversedNames extends KebsCirce with KebsEnum with KebsCirceEnums {
  override def kebsEnumNaming: EnumNaming = EnumNaming(Naming.custom(_.reverse), caseInsensitive = false)
}
```

Reading is case-insensitive unless `caseInsensitive = false`; an exact match always wins.

An object has one naming, for every enum and every module mixed into it. There is no implicit `EnumNaming` to bring into scope.

### The same names in every module

`kebsEnumNaming` is declared once, in `KebsEnumNaming` of kebs-core, which every enum trait extends. A trait of your own can therefore carry the naming to each object of a service:

```scala mdoc:silent
trait ApiEnumNaming extends KebsEnumNaming {
  override def kebsEnumNaming: EnumNaming = EnumNaming.snakeCase
}

object ApiJson   extends KebsCirce with KebsEnum with KebsCirceEnums with ApiEnumNaming
object ApiRoutes extends KebsPekkoHttpUnmarshallers with KebsPekkoHttpMatchers with KebsEnum with ApiEnumNaming
object ApiDocs   extends KebsBaklavaEnumsParams with KebsBaklavaEnumsSchema with KebsEnum with ApiEnumNaming
```

What is stored in a database need not follow the API: the object with `KebsDoobieEnums`, or the `API` trait of a slick profile, has a `kebsEnumNaming` of its own.

### Presets

`KebsCirceEnumsUppercase` and `KebsCirceEnumsLowercase`, and their counterparts in spray-json, play-json, jsoniter, doobie and baklava, are the enum trait with `kebsEnumNaming` set to `EnumNaming.uppercase` or `EnumNaming.lowercase`. Where several are mixed into one object, the one mixed in last counts, and an `override` in the object counts before all of them. Those of slick also [store value enums differently](slick.md#value-enums) and do not mix with `KebsEnumImplicits`.

### One enum that is named differently

Give it an instance of its own in the object. Most modules have methods that take a naming, such as `namedEnumEncoder` and `namedEnumDecoder` of circe:

```scala mdoc:silent
object MixedNames extends KebsCirce with KebsEnum with KebsCirceEnums {
  implicit val shadeEncoder: Encoder[Shade] = namedEnumEncoder(implicitly[EnumLike[Shade]], EnumNaming.kebabCase)
  implicit val shadeDecoder: Decoder[Shade] = namedEnumDecoder(implicitly[EnumLike[Shade]], EnumNaming.kebabCase)
}
```

```scala mdoc:invisible
{
  import io.circe.Json
  import pl.iterators.baklava.{Schema, ToPathParam}
  def written(protocol: KebsCirceEnums & KebsEnum): Json = { import protocol.*; summon[Encoder[Shade]].apply(Shade.DarkBlue) }
  def read(protocol: KebsCirceEnums & KebsEnum, name: String) = { import protocol.*; summon[Decoder[Shade]].decodeJson(Json.fromString(name)) }
  assert(written(JsonProtocol) == Json.fromString("DARK_BLUE"))
  assert(read(JsonProtocol, "dark_blue") == Right(Shade.DarkBlue))
  assert(written(ReversedNames) == Json.fromString("eulBkraD"))
  assert(read(ReversedNames, "EULBKRAD").isLeft)
  assert(written(ApiJson) == Json.fromString("dark_blue"))
  assert({ import ApiDocs.*; summon[Schema[Shade]].`enum` } == Some(Set("dark_blue")))
  assert({ import ApiDocs.*; summon[ToPathParam[Shade]].apply(Shade.DarkBlue) } == "dark_blue")
  assert(ApiRoutes.kebsEnumNaming eq EnumNaming.snakeCase)
  assert({ import MixedNames.*; summon[Encoder[Shade]].apply(Shade.DarkBlue) } == Json.fromString("dark-blue"))
  assert({ import MixedNames.*; summon[Decoder[Shade]].decodeJson(Json.fromString("dark-blue")) } == Right(Shade.DarkBlue))
}
```

## Value enums

For value enums, extend entries with `ValueEnumLikeEntry`:

```scala mdoc:compile-only
import pl.iterators.kebs.core.enums.ValueEnumLikeEntry

// Scala 3
enum ColorRGB(val value: Int) extends ValueEnumLikeEntry[Int] {
  case Red extends ColorRGB(0xFF0000)
  case Green extends ColorRGB(0x00FF00)
  case Blue extends ColorRGB(0x0000FF)
}

// Enumeratum — supports Int, Long, Short, Byte, and String value types
import enumeratum.values._

sealed abstract class LibraryItem(val value: Int) extends IntEnumEntry with ValueEnumLikeEntry[Int]
object LibraryItem extends IntEnum[LibraryItem] {
  case object Book extends LibraryItem(1)
  case object Movie extends LibraryItem(2)
  val values = findValues
}
```

On Scala 3, Enumeratum's `findValues` for value enums needs `scalacOptions += "-Yretain-trees"` (an Enumeratum requirement).
