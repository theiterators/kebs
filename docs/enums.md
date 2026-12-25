---
sidebar_position: 5
title: Enums
---

# kebs-enum / kebs-enumeratum

```scala mdoc:invisible
import pl.iterators.kebs.core.enums.{EnumLike, EnumNaming}
import pl.iterators.kebs.enums.KebsEnum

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
| `pl.iterators.kebs.core.enums` | the type classes the modules read: `EnumLike`, `ValueEnumLike` (with `ValueEnumLikeEntry`), and `EnumNaming` | `kebs-core`, comes with every module |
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

Every module that writes enums by name (circe, spray-json, play-json, jsoniter, doobie, slick, pekko-http, http4s, http4s-stir, baklava, pureconfig) takes an implicit `EnumNaming`:

```scala mdoc:compile-only
import pl.iterators.kebs.core.enums.EnumNaming

implicit val enumNaming: EnumNaming = EnumNaming.screamingSnakeCase // DarkBlue <-> "DARK_BLUE"
```

```scala mdoc:invisible
{
  import EnumInstances._
  val named = EnumNaming.screamingSnakeCase.applyTo(implicitly[EnumLike[Shade]])
  assert(named.getName(Shade.DarkBlue) == "DARK_BLUE")
  assert(EnumNaming.screamingSnakeCase.lookup(named, "DARK_BLUE") == Some(Shade.DarkBlue))
}
```

There are `default` (names as they are), `uppercase`, `lowercase`, `snakeCase`, `screamingSnakeCase` and `kebabCase`. For another style, give a `Naming`:

```scala mdoc:compile-only
import pl.iterators.kebs.core.naming.Naming

implicit val enumNaming: EnumNaming = EnumNaming(Naming.custom(_.reverse), caseInsensitive = false)
```

Reading is case-insensitive unless `caseInsensitive = false`; an exact match always wins. Have one `EnumNaming` per scope, or shadow it under the same name.

The `uppercase` and `lowercase` presets of the modules keep their naming: they do not read an implicit `EnumNaming`. Mix in one enum trait per module, such as `KebsCirceEnums` or `KebsCirceEnumsUppercase`: two of them do not compile together.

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
