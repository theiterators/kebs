---
sidebar_position: 5
title: Enums
---

# Enums

```scala mdoc:invisible
import io.circe.{Decoder, Encoder}
import pl.iterators.kebs.baklava.params.enums.KebsBaklavaEnumsParams
import pl.iterators.kebs.baklava.schema.enums.KebsBaklavaEnumsSchema
import pl.iterators.kebs.circe.KebsCirce
import pl.iterators.kebs.circe.enums.KebsCirceEnums
import pl.iterators.kebs.core.enums.{EnumLike, EnumNaming, KebsEnumNaming}
import pl.iterators.kebs.pekkohttp.matchers.KebsPekkoHttpMatchers
import pl.iterators.kebs.pekkohttp.unmarshallers.{KebsPekkoHttpEnumUnmarshallers, KebsPekkoHttpUnmarshallers}

enum Shade { case DarkBlue }
```

kebs writes and reads enums by name and value enums by value, on JVM, [Scala.js and Scala Native](intro.md#install). It finds their entries by itself: there is no module to add and no trait to mix in for that. What to mix in is [the enum traits of the module](#enums-in-a-module) that writes and reads them, such as [kebs-circe](circe.md).

## What an enum is

| Kind | Entries | Name |
|---|---|---|
| a Scala 3 `enum` whose cases have no parameters | its cases, in the order they are declared | `toString`, or `entryName` where the entries have one |
| `scala.Enumeration` (`Weekday.Value`) | `Weekday.values`, in the order of the ids | `toString` |
| an Enumeratum enum, or a type shaped like one: a sealed type whose entries are all objects with an `entryName`, and whose companion has `values` | the companion's `values` | `entryName` |
| a [value enum](#value-enums): a sealed type whose entries are all objects and extend `ValueEnumLikeEntry[V]`. That is a Scala 3 `enum` with a value, case objects with one, or a value enum of Enumeratum | the companion's `values` where it has them, its cases otherwise | none: it is written by `value` |

kebs does not bring Enumeratum: add `"com.beachape" %% "enumeratum"` in the version you use.

A type with an `entryName` whose companion has no usable `values` (none, or none that is a sequence of the type) has its case objects as entries on Scala 3, and is no enum on Scala 2. With `values`, a type that is declared inside a class, or that has an overloaded `entryName`, is an enum on Scala 2 only.

A sealed type or a Scala 3 `enum` with a case that has parameters is no enum for kebs: it is a sealed hierarchy like any other. Neither is a type that is not sealed, such as a case class with an `entryName` and a companion with `values`.

A type of Enumeratum itself (it extends `EnumEntry`, or `ValueEnumEntry` for a value enum) is the exception, as it was with the support traits of kebs 2: it is an enum whatever its cases are, and its entries are the `values` of its companion. An entry that is a case class, and so not one of them, is written by its `entryName` or `value`, and reading that back fails.

For another type, or other entries, define an `EnumLike` or a `ValueEnumLike` in the companion of the type or in your object: yours is used.

```scala mdoc:compile-only
import pl.iterators.kebs.core.enums.EnumLike

sealed trait Planet
object Planet {
  case object Mercury extends Planet
  case object Venus   extends Planet
  implicit val planets: EnumLike[Planet] = EnumLike(List(Mercury, Venus), _.toString)
}
```

## Packages

Two kinds of packages are called `enums`:

| Package | What it has | Artifact |
|---|---|---|
| `pl.iterators.kebs.core.enums` | the type classes the modules read, and the instances kebs finds: `EnumLike`, `ValueEnumLike` (with `ValueEnumLikeEntry`), and the [naming](#naming-styles): `EnumNaming`, `KebsEnumNaming` | `kebs-core`, comes with every module |
| `pl.iterators.kebs.<module>.enums` | what the module makes of them (JSON codecs, `Meta`s, schemas, readers): `circe.enums`, `sprayjson.enums`, `playjson.enums`, `jsoniter.enums`, `doobie.enums`, `pureconfig.enums`, `baklava.params.enums`, `baklava.schema.enums` | the module's own, such as `kebs-circe` |

```scala mdoc:invisible
object EnumPackages {
  import pl.iterators.kebs.core.enums.{EnumLike, EnumNaming, ValueEnumLike, ValueEnumLikeEntry}
  import pl.iterators.kebs.{baklava, circe, doobie, http4s, http4sstir, jsoniter, pekkohttp, playjson, pureconfig, sprayjson}
  val modules = List[Class[?]](
    classOf[circe.enums.KebsCirceEnums], classOf[circe.enums.KebsCirceValueEnums],
    classOf[sprayjson.enums.KebsSprayJsonEnums], classOf[sprayjson.enums.KebsSprayJsonValueEnums],
    classOf[playjson.enums.KebsPlayJsonEnums], classOf[playjson.enums.KebsPlayJsonValueEnums],
    classOf[jsoniter.enums.KebsJsoniterEnums], classOf[jsoniter.enums.KebsJsoniterValueEnums],
    classOf[doobie.enums.KebsDoobieEnums], classOf[doobie.enums.KebsDoobieValueEnums],
    classOf[pureconfig.enums.KebsPureConfigEnums], classOf[pureconfig.enums.KebsPureConfigValueEnums],
    classOf[baklava.params.enums.KebsBaklavaEnumsParams], classOf[baklava.params.enums.KebsBaklavaValueEnumsParams],
    classOf[baklava.schema.enums.KebsBaklavaEnumsSchema], classOf[baklava.schema.enums.KebsBaklavaValueEnumsSchema],
    classOf[pekkohttp.unmarshallers.KebsPekkoHttpEnumUnmarshallers], classOf[pekkohttp.unmarshallers.KebsPekkoHttpValueEnumUnmarshallers],
    classOf[http4sstir.unmarshallers.KebsHttp4sStirEnumUnmarshallers], classOf[http4sstir.unmarshallers.KebsHttp4sStirValueEnumUnmarshallers],
    classOf[http4s.KebsHttp4sEnumQueryParamDecoders], classOf[http4s.KebsHttp4sValueEnumQueryParamDecoders]
  )
}
```

## Enums in a module

The trait of a module (`KebsCirce`, `KebsDoobie`, `KebsPekkoHttpUnmarshallers`, `KebsHttp4s`, `KebsPureConfig`) has the instances for value classes and for types with a converter. Enums are switched on by two more traits, the same way in every module: one for enums, written by name, and one for value enums, written by value.

| Module | Enums | Value enums |
|---|---|---|
| circe | `circe.enums.KebsCirceEnums` | `circe.enums.KebsCirceValueEnums` |
| spray-json | `sprayjson.enums.KebsSprayJsonEnums` | `sprayjson.enums.KebsSprayJsonValueEnums` |
| play-json | `playjson.enums.KebsPlayJsonEnums` | `playjson.enums.KebsPlayJsonValueEnums` |
| jsoniter | `jsoniter.enums.KebsJsoniterEnums` | `jsoniter.enums.KebsJsoniterValueEnums` |
| doobie | `doobie.enums.KebsDoobieEnums` | `doobie.enums.KebsDoobieValueEnums` |
| slick | `KebsSlickEnums` | `KebsSlickValueEnums` |
| pureconfig | `pureconfig.enums.KebsPureConfigEnums` | `pureconfig.enums.KebsPureConfigValueEnums` |
| baklava | `baklava.params.enums.KebsBaklavaEnumsParams`, `baklava.schema.enums.KebsBaklavaEnumsSchema` | `baklava.params.enums.KebsBaklavaValueEnumsParams`, `baklava.schema.enums.KebsBaklavaValueEnumsSchema` |
| pekko-http | `pekkohttp.unmarshallers.KebsPekkoHttpEnumUnmarshallers` | `pekkohttp.unmarshallers.KebsPekkoHttpValueEnumUnmarshallers` |
| http4s-stir | `http4sstir.unmarshallers.KebsHttp4sStirEnumUnmarshallers` | `http4sstir.unmarshallers.KebsHttp4sStirValueEnumUnmarshallers` |
| http4s | `http4s.KebsHttp4sEnumQueryParamDecoders` | `http4s.KebsHttp4sValueEnumQueryParamDecoders` |

All are in `pl.iterators.kebs`, except those of slick: they are members of `KebsSlickSupport`, for the `API` trait of the [profile](slick.md#enum-support).

```scala mdoc:compile-only
import pl.iterators.kebs.doobie.KebsDoobie
import pl.iterators.kebs.doobie.enums.{KebsDoobieEnums, KebsDoobieValueEnums}

object Database extends KebsDoobie with KebsDoobieEnums with KebsDoobieValueEnums
```

An entry that has a name and a value, such as a Scala 3 `enum` with a value, is written by its value with both traits, and by its name with the trait for enums alone.

Without the trait for enums, an enum is no enum for that module. In JSON it has no instance then, and the error names the trait to mix in:

```
No io.circe.Encoder[Color] in scope. Color is an enum: mix in KebsCirceEnums to have its name or import from an object that does, or define or import an implicit io.circe.Encoder[Color]. Derived by name, Color is a sealed hierarchy, with a JSON object for every case.
```

The import is for a protocol that derives [by name](json.md#explicit-derivation) where it is not imported: the instances of a type's parts are looked for where the method is called.

An enum is a sealed hierarchy too, and derived as one it is an object for each case: `{"Red":{}}`. If that is what you want, derive the enum by name in the protocol: `implicit val color: Codec[Color] = deriveCodec[Color]`. By name it is derived that way with the trait in scope as well, so there take the instance of the trait instead of deriving one.

Of the enums of a class, the first without an instance is reported; the next shows once that one is dealt with.

On Scala 2 the compiler drops the error of an implicit it tries, so automatic derivation reports this one after the types are checked. Two things follow:

- It shows once the rest of the code has no type errors.
- A macro of another library that takes the code kebs derived and types it again, as `deriveEncoder` of circe-generic and `Lazy` of shapeless do, shows a shorter text that does not name the enum: "Kebs has no instance for an enum here. Mix in the enum traits of the JSON module, or import from an object that does, or define an implicit instance".

A `scala.Enumeration` is no sealed hierarchy, so it cannot be derived by name either: that error says its instance comes from the trait. As a part of a class it is reported like any other enum. Asked for by itself, without the trait, it fails with the compiler's own "No given instance" or "could not find implicit value".

A parameter in [pekko-http](pekko-http.md#unmarshallers) and [http4s-stir](http4s.md#unmarshallers) is the same: an enum without its trait does not compile, and the error names the trait. In http4s, doobie and slick the compiler reports the missing instance itself.

Two things are different:

- What you call by name needs no trait: the path matchers `.asEnum` and `.asValueEnum` of pekko-http and http4s-stir, and the path variables `EnumString` and `ValueEnumInt` of http4s.
- **kebs-scalacheck** generates enums from their entries with `KebsArbitrarySupport` alone.

## Naming styles

How enum entries are named is set in one place: `kebsEnumNaming`, a member of the object that the enum traits are mixed into. Every module that writes or reads enums by name takes it from there (circe, spray-json, play-json, jsoniter, doobie, slick, pekko-http, http4s, http4s-stir, baklava, pureconfig):

```scala mdoc:silent
object JsonProtocol extends KebsCirce with KebsCirceEnums {
  override def kebsEnumNaming: EnumNaming = EnumNaming.screamingSnakeCase // DarkBlue <-> "DARK_BLUE"
}
```

There are `default` (names as they are), `uppercase`, `lowercase`, `snakeCase`, `screamingSnakeCase` and `kebabCase`. For another style, give a `Naming`:

```scala mdoc:silent
import pl.iterators.kebs.core.naming.Naming

object ReversedNames extends KebsCirce with KebsCirceEnums {
  override def kebsEnumNaming: EnumNaming = EnumNaming(Naming.custom(_.reverse), caseInsensitive = false)
}
```

Reading is case-insensitive unless `caseInsensitive = false`; an exact match always wins. Where a naming gives two entries the same name, the one declared first is read.

`kebsEnumNaming` is for every enum and every module mixed into the object; each usage also has a [member of its own](#different-names-in-different-places). There is no implicit `EnumNaming` to bring into scope.

Override these members with a `def` or a `lazy val`: a `val` is still `null` for what the object creates before it.

### The same names in every module

`kebsEnumNaming` is declared once, in `KebsEnumNaming` of kebs-core, which every enum trait extends. A trait of your own can therefore carry the naming to each object of a service:

```scala mdoc:silent
trait ApiEnumNaming extends KebsEnumNaming {
  override def kebsEnumNaming: EnumNaming = EnumNaming.snakeCase
}

object ApiJson   extends KebsCirce with KebsCirceEnums with ApiEnumNaming
object ApiRoutes extends KebsPekkoHttpUnmarshallers with KebsPekkoHttpEnumUnmarshallers with KebsPekkoHttpMatchers with ApiEnumNaming
object ApiDocs   extends KebsBaklavaEnumsParams with KebsBaklavaEnumsSchema with ApiEnumNaming
```

### Different names in different places

Each usage has a member of its own, with the same name in every module. It is `kebsEnumNaming` until you override it:

| The name is in | Member | Read by |
|---|---|---|
| JSON | `kebsJsonEnumNaming` | `KebsCirceEnums`, `KebsSprayJsonEnums`, `KebsPlayJsonEnums`, `KebsJsoniterEnums` |
| a path segment | `kebsPathEnumNaming` | `KebsPekkoHttpMatchers`, `KebsHttp4sStirMatchers`, `KebsHttp4sPathVars`, `KebsBaklavaEnumsPathParams` |
| a query parameter or a form field | `kebsQueryEnumNaming` | `KebsPekkoHttpEnumUnmarshallers`, `KebsHttp4sStirEnumUnmarshallers`, `KebsHttp4sEnumQueryParamDecoders`, `KebsBaklavaEnumsQueryParams` |
| a header | `kebsHeaderEnumNaming` | `KebsBaklavaEnumsHeaders` |
| a schema | `kebsSchemaEnumNaming` | `KebsBaklavaEnumsSchema` |
| a database column | `kebsDatabaseEnumNaming` | `KebsDoobieEnums`, `KebsSlickEnums` |
| configuration | `kebsConfigEnumNaming` | `KebsPureConfigEnums` |

One object can therefore name each of them. Where an API is in snake case and its paths in kebab case:

```scala mdoc:silent
object Api extends KebsCirce with KebsCirceEnums
    with KebsPekkoHttpUnmarshallers with KebsPekkoHttpEnumUnmarshallers with KebsPekkoHttpMatchers
    with KebsBaklavaEnumsParams with KebsBaklavaEnumsSchema {
  override def kebsEnumNaming: EnumNaming     = EnumNaming.snakeCase // JSON, ?shade=dark_blue, headers, the schema
  override def kebsPathEnumNaming: EnumNaming = EnumNaming.kebabCase // /shades/dark-blue
}
```

The value of a parameter is named by the same member in the routes and in their documentation: `kebsPathEnumNaming` is that of `KebsPekkoHttpMatchers` and of `KebsBaklavaEnumsPathParams`. `KebsBaklavaEnumsParams` is the three of baklava's parameters.

The schema is not: a type has one, for a body and for a parameter, and `kebsSchemaEnumNaming` names what it lists. In `Api` the schema of the path parameter therefore lists `dark_blue`, while the path has `dark-blue`. Give such a parameter a schema of its own:

```scala mdoc:silent
import pl.iterators.baklava.{BaklavaPathParams, PathParam, Schema}

object ShadeRoutes extends BaklavaPathParams {
  import Api._

  val shadeInPath: PathParam[Shade] = {
    implicit val schema: Schema[Shade] = namedEnumSchema(implicitly[EnumLike[Shade]], kebsPathEnumNaming)
    p[Shade]("shade")
  }
}
```

What is stored in a database need not follow the API either: override `kebsDatabaseEnumNaming` where `KebsDoobieEnums` is mixed in, or in the `API` trait of a slick profile.

The members are declared in kebs-core, one trait each: `KebsJsonEnumNaming`, `KebsPathEnumNaming`, `KebsQueryEnumNaming`, `KebsHeaderEnumNaming`, `KebsSchemaEnumNaming`, `KebsDatabaseEnumNaming` and `KebsConfigEnumNaming`.

### One enum that is named differently

Give it an instance of its own in the object. Every place has a method that takes the enum and its naming:

| The name is in | Method |
|---|---|
| JSON | `namedEnumEncoder`, `namedEnumDecoder` (circe), `namedJsonFormat` (spray-json), `namedEnumReads`, `namedEnumWrites` (play-json), `namedEnumCodec` (jsoniter) |
| a path segment | `.asNamedEnum[T](naming)` (pekko-http, http4s-stir), `NamedEnumString[T](naming)` (http4s), `namedEnumPathParam` (baklava) |
| a query parameter or a form field | `namedEnumUnmarshaller` (pekko-http, http4s-stir), `namedEnumQueryParamDecoder` (http4s), `namedEnumQueryParam` (baklava) |
| a header | `namedEnumHeader` (baklava) |
| a schema | `namedEnumSchema` (baklava) |
| a database column | `namedEnumMeta`, `namedEnumArrayMeta`, `namedEnumOptionArrayMeta` (doobie), `namedEnumColumn`, `namedEnumListColumn`, `namedEnumSeqColumn`, `namedEnumToFromStringForHstore` (slick) |
| configuration | `namedEnumReader`, `namedEnumWriter` (pureconfig) |

They are public members of the [trait that reads the name](#different-names-in-different-places). With circe:

```scala mdoc:silent
object MixedNames extends KebsCirce with KebsCirceEnums {
  implicit val shadeEncoder: Encoder[Shade] = namedEnumEncoder(implicitly[EnumLike[Shade]], EnumNaming.kebabCase)
  implicit val shadeDecoder: Decoder[Shade] = namedEnumDecoder(implicitly[EnumLike[Shade]], EnumNaming.kebabCase)
}
```

```scala mdoc:invisible
{
  import io.circe.Json
  import pl.iterators.baklava.{Schema, ToPathParam, ToQueryParam}
  def written(protocol: KebsCirceEnums): Json = { import protocol.*; summon[Encoder[Shade]].apply(Shade.DarkBlue) }
  def read(protocol: KebsCirceEnums, name: String) = { import protocol.*; summon[Decoder[Shade]].decodeJson(Json.fromString(name)) }
  assert(written(JsonProtocol) == Json.fromString("DARK_BLUE"))
  assert(read(JsonProtocol, "dark_blue") == Right(Shade.DarkBlue))
  assert(written(ReversedNames) == Json.fromString("eulBkraD"))
  assert(read(ReversedNames, "EULBKRAD").isLeft)
  assert(written(ApiJson) == Json.fromString("dark_blue"))
  assert({ import ApiJson.*; import ApiDocs.*; summon[Schema[Shade]].`enum` } == Some(Set("dark_blue")))
  assert({ import ApiJson.*; import ApiDocs.*; summon[ToPathParam[Shade]].apply(Shade.DarkBlue) } == "dark_blue")
  assert({ import Api.*; summon[ToQueryParam[Shade]].apply(Shade.DarkBlue) } == Seq("dark_blue"))
  assert({ import Api.*; summon[ToPathParam[Shade]].apply(Shade.DarkBlue) } == "dark-blue")
  assert({ import Api.*; summon[Schema[Shade]].`enum` } == Some(Set("dark_blue")))
  assert({ import Api.*; summon[Encoder[Shade]].apply(Shade.DarkBlue) } == Json.fromString("dark_blue"))
  assert(ShadeRoutes.shadeInPath.schema.`enum` == Some(Set("dark-blue")))
  assert(ShadeRoutes.shadeInPath.tsm(Shade.DarkBlue) == "dark-blue")
  assert({ import Api.*; ShadeRoutes.p[Shade]("shade").schema.`enum` } == Some(Set("dark_blue")))
  assert(Api.kebsPathEnumNaming eq EnumNaming.kebabCase)
  assert(Api.kebsQueryEnumNaming eq EnumNaming.snakeCase)
  assert(ApiRoutes.kebsPathEnumNaming eq EnumNaming.snakeCase)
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

## The support traits of kebs 2

In kebs 2 the entries of an enum came from a trait: `KebsEnum` and `KebsValueEnum` of kebs-enum, `KebsEnumeratum` and `KebsValueEnumeratum` of kebs-enumeratum. Kebs 3 does not need them, nor these two modules.

They still work and are deprecated: kebs 4 will not have them. Code that has them finds the enums it found in kebs 2: **while one of them is in scope, the enums are those that the traits in scope cover, and no others.** With `KebsEnumeratum` alone, a Scala 3 `enum` is no enum; with `KebsEnum` and without `KebsValueEnum`, a Scala 3 `enum` with a value is an enum only. That is so for an object that mixes them in, for `import pl.iterators.kebs.enums._` and `import pl.iterators.kebs.enumeratum._`, and for the enums declared inside an object that mixes them in. As in kebs 2, the import of `pl.iterators.kebs.enums._` has `KebsValueEnum` on Scala 3 only.

Take all of them out of an object to let kebs find every kind there. The [migration guide](migration-3.0.md#enums-are-found-without-a-support-trait) says what to look at first.
