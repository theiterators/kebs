---
sidebar_position: 1.5
title: Migrating to kebs 3
---

# Migrating to kebs 3

Kebs 3 derives everything with one implementation for Scala 2.13 and 3. Most code compiles unchanged, but **some JSON changes**, and some of those changes do not show at compile time. Read the next section before you upgrade a service that stores JSON or exchanges it with others.

## JSON that changes

**circe, Scala 3: `derives` on recursive types.** Kebs 2 ignored such an instance and derived the type with the protocol's naming. Kebs 3 uses it, and it knows nothing of the protocol: with `snakified`, `foo_bar` becomes `fooBar`. The kebs 2 docs advised to add `derives` there. Remove it; kebs 3 derives recursive types without it.

**circe, Scala 3: an implicit `io.circe.derivation.Configuration`** is not read any more. Where kebs derives next to one, in the protocol or nearer than it, the compiler warns: move its settings to [`kebsJsonConfig`](json.md#configuration). If you keep it for circe's own `ConfiguredCodec`, silence the warning with `-Wconf:msg=kebs-circe ignores:s`. With `withDefaults`, a `null` for a field that is not an `Option` took the default; it is now an error.

**Existing instances win over derived ones.** In kebs 2, derivation was in scope wherever a protocol was imported and won over them in these places: everywhere on Scala 3, and on Scala 2 in circe's `snakified` / `capitalized` protocols and in spray-json. JSON written by kebs 2 in these shapes is not read by kebs 3.

| | kebs 2 | kebs 3 |
|---|---|---|
| circe: tuple field | `{"_1":3,"_2":"a"}` | `[3,"a"]` |
| circe: cats `NonEmptyList` field | `{"head":1,"tail":[2]}` | `[1,2]` |
| circe: field of type `Some[A]` | `{"value":5}` | `5` |
| circe, spray-json: type with an instance in its companion (not a value class, a type with a converter or an enum, see [JSON derivation](json.md#your-own-instances)) | derived | the companion's instance |
| spray-json, circe's `snakified` / `capitalized`, Scala 2: case class with an `InstanceConverter` | derived object | the converted value |

To keep the old shape, define an instance that writes it.

**circe: `deriveEncoder`, `deriveDecoder` and `deriveCodec` called inside a kebs protocol** were those imported from `io.circe.generic.semiauto` and are now kebs' own, which use the protocol's configuration: in a `snakified` one, `fooBar` becomes `foo_bar`. To keep circe's, qualify the call (see [Modules](#modules)).

**circe, Scala 2: recursive types in containers.** For a recursive type in a generic type with a codec of its own (`List[Page[Rec]]`, `NonEmptyList[Rec]` and so on), kebs 2 used that codec outside and a derived object inside, in one document. Kebs 3 uses the codec at every level. JSON stored in the mixed shape is not read by kebs 3: convert it, or read it with a decoder of your own that accepts both.

**An enum that is no enum for the protocol** does not compile, in every JSON module: the [error](enums.md#enums-in-a-module) names the enum trait to mix in (`KebsCirceEnums`, `KebsCirceValueEnums`). In spray-json and play-json, and in circe on Scala 3, it did not compile before either. In circe on Scala 2, kebs 2 wrote it as `{"Red":{}}`: mixing in the trait changes that to `"Red"`. To keep the objects, derive the enum by name in the protocol: `implicit val color: Codec[Color] = deriveCodec[Color]`. Where the protocol also has a support trait of kebs 2, such as `KebsEnumeratum`, the enums are those that [the traits in scope cover](#enums-are-found-without-a-support-trait); any other is a sealed hierarchy, as it was.

**An enum that kebs 2 did not take for one**, because no support trait (`KebsEnum`, `KebsEnumeratum` and so on) was in scope. Kebs 3 [finds enums by itself](#enums-are-found-without-a-support-trait), so an object with a module's enum traits writes it by its name, or its value. Nothing shows at compile time, and what kebs 2 wrote is not read. It is so where kebs 2 derived the enum as a sealed hierarchy, and where the enum has an instance in its companion: a codec, a `Meta`, a column. For example:

```scala
// circe, Scala 2: Drink.Tea was {"Tea":{}} and is "Tea"
object Protocol extends KebsCirce with KebsCirceEnums

// slick, with KebsEnumImplicits in the API of the profile: Drink.Tea was stored as "T" and is stored as "Tea"
sealed abstract class Drink(val code: String) extends EnumEntry
object Drink extends Enum[Drink] {
  case object Tea extends Drink("T")
  val values = findValues
  implicit val column: BaseColumnType[Drink] = MappedColumnType.base[Drink, String](_.code, c => values.find(_.code == c).get)
}
```

To keep what was written, define the instance in the protocol object or in the API of the profile, where it wins over that of kebs. Or mix a support trait of kebs 2 into that object: kebs then finds only the enums that this trait covers.

**circe, Scala 3, snakified:** a dash in a field name becomes an underscore (`foo-bar` is `foo_bar`), as on Scala 2. To keep the dash, name the field: `@fieldName("foo-bar")`.

**spray-json, Scala 2, more than 22 fields:** kebs 2 left out every field written as `null`, kebs 3 only `None`s. If a reader does not accept the `null`, make the field an `Option`: `None` is left out.

**play-json without `CaseClass1ToValueClass`:** a single-field case class is now derived as an object (`{"value":"x"}`). It did not compile before, so this shows up as JSON, not as an error.

**A single-field case of a sealed hierarchy** is written as `{"Dot":2.0}` with `CaseClass1ToValueClass` mixed in. With a discriminator, writing it fails, because a bare value has no place for one. If you need `{"Dot":{"r":2.0}}`, or use a discriminator, do not mix in `CaseClass1ToValueClass`: [mark](core-concepts.md#valueclasslikevc-f1) your value classes one by one, and leave the cases of the hierarchy unmarked.

```scala mdoc:invisible
object MigrationChecks {
  import pl.iterators.kebs.circe.KebsCirce
  import pl.iterators.kebs.core.json.JsonConfig
  import pl.iterators.kebs.core.valueclasses.{CaseClass1ToValueClass, ValueClass}

  final case class Label(value: String) derives ValueClass
  sealed trait Shape
  final case class Dot(r: Double)     extends Shape
  final case class Text(label: Label) extends Shape

  object Wrapped extends KebsCirce
  object Typed   extends KebsCirce { override def kebsJsonConfig: JsonConfig = super.kebsJsonConfig.withDiscriminator("type") }
  object FlatTyped extends KebsCirce with CaseClass1ToValueClass {
    override def kebsJsonConfig: JsonConfig = super.kebsJsonConfig.withDiscriminator("type")
  }

  sealed trait Partial extends enumeratum.EnumEntry
  object Partial extends enumeratum.Enum[Partial] {
    case object Listed  extends Partial
    case object LeftOut extends Partial
    val values = IndexedSeq(Listed)
  }
  object Enums extends pl.iterators.kebs.circe.enums.KebsCirceEnums

  sealed abstract class Drink(val code: String) extends enumeratum.EnumEntry
  object Drink extends enumeratum.Enum[Drink] {
    case object Tea extends Drink("T")
    val values = findValues
    implicit val encoder: io.circe.Encoder[Drink] = io.circe.Encoder.encodeString.contramap(_.code)
  }
  object OwnDrink extends pl.iterators.kebs.circe.enums.KebsCirceEnums {
    implicit val drinkEncoder: io.circe.Encoder[Drink] = Drink.encoder
  }
  @scala.annotation.nowarn("cat=deprecation")
  object SupportTrait extends pl.iterators.kebs.circe.enums.KebsCirceEnums with pl.iterators.kebs.enums.KebsEnum

  enum Mode {
    case Fast
    def entryName: String = "f"
  }
  enum NamedMode {
    case Fast
    def entryName: String = "f"
  }
  object NamedMode {
    import pl.iterators.kebs.core.enums.EnumLike
    implicit val names: EnumLike[NamedMode] = EnumLike(NamedMode.values.toList, _.toString)
  }
}
```

```scala mdoc:invisible
{
  import MigrationChecks._
  def write[A](a: A)(implicit e: io.circe.Encoder[A]): String = e(a).noSpaces

  { import Wrapped._; assert(write[Shape](Dot(2)) == """{"Dot":{"r":2.0}}""") }
  { import Typed._; assert(write[Shape](Dot(2)) == """{"r":2.0,"type":"Dot"}""") }
  { import Typed._; assert(write[Shape](Text(Label("a"))) == """{"label":"a","type":"Text"}""") }
  { import FlatTyped._; assert(scala.util.Try(write[Shape](Dot(2))).isFailure) }
  { import Enums._; assert(write[Partial](Partial.LeftOut) == "\"LeftOut\"") }
  { import Enums._; assert(io.circe.parser.decode[Partial]("\"LeftOut\"").isLeft) }
  { import Enums._; assert(write[Drink](Drink.Tea) == "\"Tea\"") }
  { import OwnDrink._; assert(write[Drink](Drink.Tea) == "\"T\"") }
  { import SupportTrait._; assert(write[Drink](Drink.Tea) == "\"T\"") }
  { import Enums._; assert(write[Mode](Mode.Fast) == "\"f\"") }
  { import SupportTrait._; assert(write[Mode](Mode.Fast) == "\"Fast\"") }
  { import Enums._; assert(write[NamedMode](NamedMode.Fast) == "\"Fast\"") }
}
```

## Requirements

- Scala 2.13, or Scala **3.9** or newer
- **JDK 17** or newer

Kebs-core brings [hearth](https://github.com/kubuszok/hearth), the library its macros are written with. Only the macros use it, but it comes as an ordinary dependency, so it is on your runtime classpath as well. It does not bring `scala-compiler` with it.

Kebs 2 remains for older versions, on the `series/2.x` branch.

## Modules

- **kebs-akka-http is gone.** Use [kebs-pekko-http](pekko-http.md), or stay on kebs 2.
- **kebs-pekko-http** is built on pekko 2.1 and pekko-http 2.0. For pekko 1, stay on kebs 2.
- **kebs-baklava** is built on baklava 2.4, as kebs 2.3 was. Move all baklava modules and the baklava sbt plugin to 2.4 or newer: kebs-baklava brings baklava-core 2.4, which would otherwise be mixed with the older versions of the others.
- **kebs-doobie** needs doobie 1.0.0-RC14, whose organization is `org.typelevel` and package `org.typelevel.doobie`.
- **The integration modules bring only kebs-core.** If you import from `pl.iterators.kebs.enums`, `.enumeratum` or `.instances`, add `kebs-enum`, `kebs-enumeratum` or `kebs-instances` to your build. Enums need neither of the first two once the [support traits are taken out](#enums-are-found-without-a-support-trait). In kebs 2, slick, baklava and spray-json brought kebs-enumeratum; circe, play-json and scalacheck kebs-enum; pekko-http both; doobie all three; http4s and http4s-stir kebs-instances.
- **kebs-circe** no longer brings circe-generic and circe-generic-extras. Add them if you use `io.circe.generic.semiauto` or `@JsonCodec`.
- **kebs-circe has its own `deriveEncoder`, `deriveDecoder` and `deriveCodec`**, named as those of `io.circe.generic.semiauto`. Where both are imported with wildcards in one scope, a call fails to compile as ambiguous. In a class or object that extends a kebs protocol, a call compiles and is to kebs' method, even with `import io.circe.generic.semiauto._` at the top of the file or of the body. To pick one, qualify the call (`semiauto.deriveEncoder[Thing]`, `ThingProtocol.deriveEncoder[Thing]`) or rename on import (`import io.circe.generic.semiauto.{deriveEncoder => circeEncoder}`).
- **kebs-scalacheck** derives `Arbitrary` instances itself, and no longer brings magnolify (Scala 2) and scalacheck-derived (Scala 3). Add them if you use them directly. It is published for Scala.js and Scala Native too.
- **kebs-jsoniter** is [new](jsoniter.md).
- **kebs-jsonschema and kebs-tagged-meta are deprecated**, to be removed in a later release. scala-jsonschema is no longer maintained; instead of `@tagged`, use value classes, or opaque types on Scala 3.

## Behaviour

- **pekko-http, http4s-stir:** a path segment that cannot be converted (an unknown enum value, a rejected value class) does not match. It was a 500, it is now a 404 if no other route matches. If you handled the exception in an `ExceptionHandler`, use `handleNotFound` of a `RejectionHandler` instead.
- **pekko-http with spray-json, play-json, or circe on Scala 3:** your own sealed hierarchies now have an instance, so they are sent as JSON, also if their companion has a `Marshaller`. To keep your `Marshaller`, put it into the protocol object as an implicit too: `implicit val colorMarshaller: ToEntityMarshaller[Color] = Color.marshaller`.
- **Scala 3:** value classes and derived case classes are built with the companion `apply`, so one that validates is honoured when reading, as on Scala 2. Stored JSON that the `apply` rejects is not read any more, and an `apply` that normalizes does so when reading. See [how a class is built when it is read](json.md#how-a-class-is-built-when-it-is-read) for which `apply` counts.
- **A `ValueClassLike` in the type's companion wins over `CaseClass1ToValueClass`.** In kebs 2 the mixin's derived instance won where it was in scope.
- **A value that a value class, a converter or a case class rejects with an exception** is the module's own error, with the exception's message: a decoding failure in all JSON modules (spray-json threw the exception itself, and the other JSON modules did for case classes), `InvalidValue` in doobie, a failure in pureconfig, a 404 or 400 in pekko-http and http4s, and scalacheck does not generate it. `ValueClassLike` and `InstanceConverter` have an `Either`-returning `from` / `decodeEither` for validating without exceptions (see [core concepts](core-concepts.md#valueclasslikevc-f1)); an exception out of a hand-written one is that error as well. If you caught your own exception around spray-json's `convertTo`, catch `DeserializationException`.
- **doobie:** an unknown enum name or value is an `InvalidValue` too. It was a `NoSuchElementException`. If you catch that, catch `org.typelevel.doobie.util.invariant.InvalidValue`.
- **An unknown enum name or value is reported in the same words by every module but pureconfig** (which says "expected one of: A, B" in its own `CannotConvert`): "X should be one of A, B" for a name and "X is not a member of 1, 2" for a value, with the choices in the order they are declared. Clients can see these texts in 400 responses and in decoding errors. They were "Invalid value 'X'. Expected one of: A, B" in pekko-http and http4s-stir, "enum case not found: X" in http4s, and "3 should be one of 1, 2" for a value in doobie. In circe an unknown name was "\"X\" should be a string of value A, B", which is now only for JSON that is not a string, and an unknown string value had quotes. The exception of `ValueEnumLike.withValue` has the same text; it was "X is not a member of ValueEnum (1, 2)". If your code, tests or clients compare the old texts, update them.
- **baklava:** `ToHeader.unapply` returns `None` for a header that a value class or a converter rejects, and a schema leaves out a default that they reject. Both threw the exception.
- **baklava:** the schema of a value class, a converted type or a value enum whose underlying type is an `Option` is `nullable`, as that of the `Option` is. Nothing to change in your code; if you publish the generated schema or generate clients from it, do that again.
- **Enums are read case-insensitively** by doobie, slick, baklava's `ToHeader` and the `uppercase` / `lowercase` presets too. An exact match wins, now also in the modules that already read them so: with entries `Mb` and `MB`, `"MB"` was read as the first of them, `Mb`, and is read as `MB`. Of two entries with the very same name the first is read; doobie, slick and `ToHeader` read the last. To turn the case-insensitive reading off, override `kebsEnumNaming` with an `EnumNaming` that has `caseInsensitive = false` (see [naming styles](enums.md#naming-styles)).
- **`snakified`, `uppercase` and `lowercase` names** do not depend on the JVM's default locale. Under a Turkish one, `userId` could become `user_ıd`.
- **Enumeratum, Scala 3:** the entries are those of `values`, also when it leaves some out; kebs 2 took every case object. An entry that is not in `values` is still written but no longer read, so add it there (`val values = findValues` lists all) if it is stored or sent.
- **spray-json, Scala 3:** a missing field that is not an `Option` fails as "missing required member" (it was read as `null`). If the field can be missing, make it an `Option`, or give it a default value and turn on [`withDefaults`](json.md#configuration).
- **circe:** an unknown case of a sealed hierarchy is reported as "Unknown case 'X', expected one of: ...". The `snakified` / `capitalized` protocols on Scala 2 decode a case object from any object. On Scala 3 the messages are those of circe-generic, they were those of circe's own derivation. If your code or tests compare the messages of a `DecodingFailure`, or you return them to clients, update what expects the old ones.
- **scalacheck:** an enum is generated from its entries, which for an Enumeratum enum are those of its `values`. Kebs 2 generated every case object. Where a support trait of kebs 2 is in scope, this goes for the enums [it covers](#enums-are-found-without-a-support-trait).
- **scalacheck:** generated values differ from kebs 2's, also for the same seed. An `Arbitrary` in a type's companion wins over derivation. On Scala 3, standard library types (`Option`, `List`, …) are generated by ScalaCheck's own instances; they were derived as sealed hierarchies. A recursive type is generated at every size, and a sealed hierarchy without recursion at size 0 too. scalacheck-derived's `RecursionFallback` and magnolify's `Fallback` are not read: recursive types are finite without them (see [ScalaCheck](scalacheck.md#derived-instances)). Tests that pin a seed or a generated value need new values.
- **scalacheck:** the `java.time` values are in UTC. In kebs 2 they were in the system's time zone, so the same seed gave other values on another machine.
- **scalacheck:** `generate` tries up to 100 times more when a value is rejected. It gave up after the second one.
- **pureconfig:** a type with an `InstanceConverter`, and enums and value enums where `KebsPureConfigEnums` and `KebsPureConfigValueEnums` are mixed in, are read and written by kebs, also if PureConfig or the companion has an instance. To keep another instance, define it as an implicit `ConfigReader` and `ConfigWriter` in the object that extends `KebsPureConfig`.

## Source changes

Most of what follows is deprecation, and the steps can be taken one at a time, each of them compiling:

1. **Upgrade and compile.** Code of kebs 2 compiles with deprecation warnings, apart from what [Modules](#modules) and the sections of the modules below list. Keep the support traits (`KebsEnum`, `KebsEnumeratum` and so on) for now: with them the enums are those of kebs 2.
2. **Clear the deprecations of objects and presets:** [an object of your own](#the-objects-to-import-from-are-deprecated) instead of the imports, [its members](#the-presets-are-deprecated) instead of the presets, [the two enum traits](#slick-two-enum-traits) in slick.
3. **Take the support traits out** last, and on its own: it is [a change to check](#enums-are-found-without-a-support-trait), not a rename.

### The objects to import from are deprecated

Kebs 3 has one way to bring its implicits into scope: an object of your own that extends the traits you need, imported where they are used. It is also where `kebsJsonConfig` and `kebsEnumNaming` are set.

```scala
// before
import pl.iterators.kebs.circe._
import pl.iterators.kebs.circe.enums._
import pl.iterators.kebs.enumeratum._
import pl.iterators.kebs.instances.KebsInstances._

// after
object JsonProtocol extends KebsCirce with KebsCirceEnums with KebsCirceValueEnums
    with KebsEnumeratum with KebsValueEnumeratum with KebsInstances
import JsonProtocol._
```

`KebsEnumeratum` and `KebsValueEnumeratum` stand for `import pl.iterators.kebs.enumeratum._`, so that the enums are those of kebs 2. They are deprecated as well: [taking them out](#enums-are-found-without-a-support-trait) is a step of its own.

One object for a service is the simplest. Where you import several into one scope, give each trait to [one of them only](core-concepts.md#objects-of-your-own).

The objects that kebs offered for import still work. They are deprecated, and kebs 4 will not have them:

- the package objects of the modules: `pl.iterators.kebs.circe._`, `sprayjson._`, `playjson._` and `doobie._`, each with its `enums._`; `baklava.params.enums._` and `baklava.schema.enums._`; `enums._` and `enumeratum._`; `http4s._`, `pureconfig._`, `tagged.circe._`, `core.support._`; `matchers._` and `unmarshallers._` of `pekkohttp` and `http4sstir`
- their presets: `snakified` and `capitalized` of circe and spray-json, `enums.uppercase` and `enums.lowercase`
- the objects `KebsInstances`, `TimeInstances`, `UtilInstances`, `NetInstances`, `KebsArbitrarySupport` and `CaseClass1ToValueClass`. The traits of the same names are what to mix in; that of `KebsArbitrarySupport` is `KebsScalacheck` now.

The warning names the traits to extend. If you imported single instances of a JSON package (`import pl.iterators.kebs.circe.{flatEncoder, flatDecoder}`) so that nothing is derived implicitly, extend the semi-automatic trait (`KebsCirceSemiauto`, `KebsSprayJsonSemiauto`, `KebsPlayJsonSemiauto`): it has those instances and the `derive*` methods, and derives only where you ask. **The compilers do not report every use**, so search your code for these imports as well:

| Import | Scala 2.13 | Scala 3 |
|---|---|---|
| `circe._`, `sprayjson._`, `playjson._`, where an instance of a case class is derived | reported | reported |
| a preset or one of the named objects (`circe.snakified._`, `enums.uppercase._`, `KebsInstances._`) | reported where its implicits are used, except `CaseClass1ToValueClass._` and some types of `KebsArbitrarySupport._` | reported at the import |
| the other packages: `circe.enums._`, `doobie._`, `pureconfig._`, `core.support._`, `matchers._` and so on | reported where its implicits are used | not reported |
| `pl.iterators.kebs.enums._`, `pl.iterators.kebs.enumeratum._` | not reported | not reported |

Scala 2 reports a use only if the compiled code still refers to the object, and an instance that a macro builds often does not. Scala 3 reports an import from a deprecated object, but a wildcard import of a package is not one.

A class or a trait imported from one of these packages (`import pl.iterators.kebs.circe.KebsCirce`) is not deprecated.

These are the objects that kebs 2 had. kebs-jsoniter is new and has none. If you used a 3.0 snapshot: `jsoniter._` and `jsoniter.enums._`, the `semiauto` objects of the four JSON modules, `baklava.params._` and `baklava.schema._` are gone. Extend the trait of the same purpose (`KebsJsoniter`, `KebsCirceSemiauto`, `KebsBaklavaParams`) in an object of your own.

### The presets are deprecated

A trait adds instances; how they are written is a member of your object. A trait that only set such a member still works and is deprecated, and kebs 4 will not have it. The same goes for the methods that built an instance for one of two casings. Both compilers report every use.

kebs-jsoniter is new and has no presets, and play-json has those of its enums only, as in kebs 2. If you used a 3.0 snapshot: `KebsJsoniterSnakified`, `KebsJsoniterCapitalized`, `KebsJsoniterEnumsUppercase`, `KebsJsoniterEnumsLowercase`, `KebsPlayJsonSnakified` and `KebsPlayJsonCapitalized` are gone, with the objects made of them: override the member, as below. So are `uppercaseEnumCodec` and `lowercaseEnumCodec` of kebs-jsoniter, `uppercaseEnumReads`, `uppercaseEnumWrites` and their `lowercase` counterparts of play-json, for which there are `namedEnumCodec`, `namedEnumReads` and `namedEnumWrites`, and `KebsJsoniterEnumsBase`, which is `KebsJsoniterEnums` now.

| Deprecated | Instead |
|---|---|
| `KebsCirceEnumsUppercase` and `KebsCirceEnumsLowercase`; their counterparts in spray-json, play-json, doobie and baklava (`KebsBaklavaEnumsUppercaseParams`, `KebsBaklavaEnumsUppercaseSchema` and so on) | the trait without the casing (`KebsCirceEnums`), with the member of its usage overridden: `kebsJsonEnumNaming`, `kebsDatabaseEnumNaming`, `kebsSchemaEnumNaming`, and the three of baklava's parameters. In an object with that usage only, `kebsEnumNaming` does the same |
| slick: `KebsUppercaseEnumImplicits` and `KebsLowercaseEnumImplicits` | `KebsSlickEnums`, with `kebsDatabaseEnumNaming` or `kebsEnumNaming` overridden, and `KebsSlickValueEnums` for value enums |
| `KebsCirceSnakified` and `KebsCirceCapitalized`; `KebsSprayJsonSnakified` and `KebsSprayJsonCapitalized` | the protocol trait (`KebsCirce`), with `kebsJsonConfig` overridden |
| the methods for one enum: `lowercaseEnumDecoder`, `uppercaseEnumEncoder` (circe, play-json), `lowercaseJsonFormat` (spray-json), `lowercaseEnumColumn` (slick) and their `uppercase` counterparts | the method that takes a naming: `namedEnumDecoder[Color](EnumNaming.lowercase)`, `namedEnumJsonFormat`, `namedEnumReads` (play-json), `namedEnumColumn` |

```scala
// before
object JsonProtocol extends KebsCirceSnakified with KebsCirceEnumsUppercase with KebsEnumeratum

// after
object JsonProtocol extends KebsCirce with KebsCirceEnums with KebsEnumeratum {
  override def kebsJsonConfig: JsonConfig = super.kebsJsonConfig.withFieldNaming(Naming.snakeCase)
  override def kebsEnumNaming: EnumNaming = EnumNaming.uppercase
}
```

A deprecated trait names its own usage only, as in kebs 2: `KebsCirceEnumsUppercase with KebsDoobieEnumsLowercase` in one object writes JSON in upper case and stores lower case, and `kebsEnumNaming` of that object changes neither. Of two for one usage (`KebsCirceEnumsUppercase with KebsSprayJsonEnumsLowercase`), the one mixed in last counts for both; in kebs 2 each had its own.

**slick:** the deprecated traits store a Scala 3 enum with a value by its name, and so does `KebsSlickEnums` alone. With `KebsSlickValueEnums` next to it, such an enum is stored by its value: always in an `API` trait without the support traits of kebs 2, and in one that has them if `KebsValueEnum` is among them. To keep the name, leave `KebsSlickValueEnums` out, or give the enum a column type of its own there with `namedEnumColumn`.

### slick: two enum traits

`KebsEnumImplicits` still works and is deprecated, and kebs 4 will not have it. Mix in `KebsSlickEnums` for enums, stored by name, and `KebsSlickValueEnums` for value enums, stored by value, as in [every other module](enums.md#enums-in-a-module). Both compilers report every use.

```scala
// before
trait API extends ExtPostgresAPI with KebsBasicImplicits with KebsEnumImplicits with KebsEnumeratum with KebsValueEnumeratum

// after
trait API extends ExtPostgresAPI with KebsBasicImplicits with KebsSlickEnums with KebsSlickValueEnums
    with KebsEnumeratum with KebsValueEnumeratum
```

The two traits store what `KebsEnumImplicits` stores, with one exception: an entry that has a name and a value, which is a Scala 3 enum with a value (in an `API` trait with the support traits of kebs 2: where both `KebsEnum` and `KebsValueEnum` are among them). `KebsEnumImplicits` stores its value in ordinary and hstore columns and its name in `List` and `Seq` columns. The two traits store its value in all of them. Where such a `List` column holds names, define its column type in the `API` trait:

```scala
implicit lazy val sizeListColumn: BaseColumnType[List[Size]] =
  namedEnumListColumn[Size](kebsDatabaseEnumNaming)
```

On Scala 2, give it a name that none of your columns or parameters has: one of the same name hides the implicit.

`KebsEnumImplicits` and `KebsSlickEnums` in one `API` trait do not compile.

### Enums are found without a support trait

Kebs 3 finds the entries of an enum by itself: Scala 3 enums, `scala.Enumeration`, Enumeratum enums and value enums (see [what an enum is](enums.md#what-an-enum-is)). `KebsEnum`, `KebsValueEnum`, `KebsEnumeratum` and `KebsValueEnumeratum`, which gave them in kebs 2, are not needed any more, and neither are kebs-enum and kebs-enumeratum. The four traits still work and are deprecated, and kebs 4 will not have them. Both compilers report every object, class or trait that mixes one in; the imports `pl.iterators.kebs.enums._` and `pl.iterators.kebs.enumeratum._` are [not reported](#the-objects-to-import-from-are-deprecated).

**Code that has them is not affected.** While one of the four is in scope, the enums are those that the traits in scope cover, and no others, as in kebs 2. That holds for an object that mixes them in, for `import pl.iterators.kebs.enums._` and `import pl.iterators.kebs.enumeratum._`, and for the enums declared inside an object that mixes them in. On Scala 2, it also holds where a trait comes into one scope through two imports: there they hide each other's implicits, and its enums are no enums, as in kebs 2.

```scala
// kebs 2, and unchanged in kebs 3: Enumeratum enums by name, nothing else is an enum here
object JsonProtocol extends KebsCirce with KebsCirceEnums with KebsEnumeratum

// kebs 3: every kind of enum by name
object JsonProtocol extends KebsCirce with KebsCirceEnums
```

Taking the support traits out of an object is therefore a change to check, not a rename. All four go at once: one that stays keeps the others' enums out. Look for enums of the kinds they did not cover, in what the object writes and reads:

- **An enum that had no support** was no enum for kebs. In JSON it was an object for each case (`{"Red":{}}`) or had a codec in its companion; elsewhere it had an instance of its own or did not compile. With the module's enum trait it is now written by its name, and that instance wins over one in the companion, as for every enum. To keep what was written, define the instance in the object.
- **A Scala 3 enum with a value** (`extends ValueEnumLikeEntry[V]`) that had `KebsEnum` and no `KebsValueEnum` was written by its name. It is a value enum too: with the module's trait for value enums it is written by its value. To keep the name, leave that trait out, or give the enum an instance of its own with the module's [`namedEnum…` method](enums.md#one-enum-that-is-named-differently).
- **A Scala 3 enum whose entries have an `entryName: String`** was written by its `toString` with `KebsEnum`. It is now written by its `entryName`. To keep the name, define an `EnumLike` in its companion: `implicit val names: EnumLike[Mode] = EnumLike(Mode.values.toList, _.toString)`.
- **Any sealed type whose entries are all objects with an `entryName: String`** and whose companion has `values` is an enum, as those of Enumeratum are. On Scala 3, so is one whose companion has no usable `values`: its entries are its case objects.
- **An Enumeratum enum that has a case class among its entries,** or on Scala 2 is not sealed, stays an enum without `KebsEnumeratum`: kebs tells a type of Enumeratum by `EnumEntry` (and `ValueEnumEntry`), and its entries are the `values` of its companion, as they were. A type that only has the shape (an `entryName`, a companion with `values`) is no enum with a case class among its cases, or when it is not sealed.

The same goes for an object that has a module's enum trait and never had a support trait, because its enums had an `EnumLike` of their own: kebs now finds every other enum there as well.

### Traits with a new name

Every module names its traits the same way: `Kebs<Module>` for the module, and `Kebs<Module>Enums` and `Kebs<Module>ValueEnums`, in its `enums` package, for enums and value enums. Five traits of kebs 2 were named differently. The old names still work, are deprecated, and go in kebs 4:

| kebs 2 | kebs 3 |
|---|---|
| `pekkohttp.unmarshallers.KebsPekkoHttpEnumUnmarshallers` | `pekkohttp.enums.KebsPekkoHttpEnums` |
| `pekkohttp.unmarshallers.KebsPekkoHttpValueEnumUnmarshallers` | `pekkohttp.enums.KebsPekkoHttpValueEnums` |
| `http4sstir.unmarshallers.KebsHttp4sStirEnumUnmarshallers` | `http4sstir.enums.KebsHttp4sStirEnums` |
| `http4sstir.unmarshallers.KebsHttp4sStirValueEnumUnmarshallers` | `http4sstir.enums.KebsHttp4sStirValueEnums` |
| `scalacheck.KebsArbitrarySupport` | `scalacheck.KebsScalacheck` |

The other traits keep their names. New next to them are the traits that are several of them at once: `KebsPekkoHttp` and `KebsHttp4sStir` (the unmarshallers and the matchers), `KebsBaklava`, `KebsBaklavaEnums` and `KebsBaklavaValueEnums` (the parameters and the schemas), and `KebsSlick` in `KebsSlickSupport` (`KebsBasicImplicits`, `KebsValueClassLikeImplicits` and `KebsInstanceConverterImplicits`).

If you used a 3.0 snapshot: `KebsHttp4sEnums` and `KebsHttp4sValueEnums` are in `pl.iterators.kebs.http4s.enums`, `namedJsonFormat` of spray-json is `namedEnumJsonFormat`, and the `namedEnum…` methods take the naming first and the enum as a type argument: `namedEnumDecoder[Color](EnumNaming.lowercase)`, where it was `namedEnumDecoder(enum, EnumNaming.lowercase)`.

### Core

- `ValueClassLike` and `CaseClass1ToValueClass` moved from `pl.iterators.kebs.core.macros` to `pl.iterators.kebs.core.valueclasses`. The old paths are deprecated aliases: change the import. `ValueClass`, which is new, is there only: a 3.0 snapshot had it in `core.macros` too.
- `SnakifyVariant` and `CapitalizeVariant` are deprecated: use `Naming.snakeCase` and `Naming.capitalized`.
- Removed: `core.macros.MacroUtils` (Scala 2), a helper of kebs' own macros. If your macros use it, copy it from kebs 2.
- `InstanceConverter.DecodeErrorException` is final.
- If you used a 3.0 snapshot: `JsonConfig`, `Naming` and `EnumNaming` are no case classes any more. Start from `JsonConfig.default`, `Naming.custom(f)` and `EnumNaming(naming)`. What `Naming.pascalCase` did is now `Naming.capitalized`. `ValueClassLike.catching` is internal, and the third constructor parameter of `ValueClassLike` is named `validate`; `from` is still the member. An implicit `EnumNaming` is not read any more: override `kebsEnumNaming` in the object that mixes the enum traits in.

### circe

- **Scala 3:** replace `override implicit val configuration: Configuration` with [`kebsJsonConfig`](json.md#configuration). There is no `withStrictDecoding`. `Naming.kebabCase` also turns `_` into `-`, circe's does not.
- `derives` on recursive types is not needed any more. Remove it, see above.
- Removed with it: `exportEncoder`, `exportDecoder` and the implicit `configuration` (Scala 3), `genericSnakifiedEncoder` and its relatives (Scala 2). Where you called one, call `deriveEncoder` or `deriveDecoder`.
- **Scala 2:** "case-class-like" classes (`class X(val x: Int)`) are not derived. Make them case classes, or write their codecs.

### spray-json

- **`jsonFormatN` is not implicit any more.** A selective import of it must import `kebsAutoJsonFormat` (and `kebsAutoJsonFormatSealed` for sealed hierarchies).
- `jsonFormatN` and `jsonFormatRec` are deprecated: use `deriveFormat`, or nothing. On both Scala versions they accept only case classes. If you used a 3.0 snapshot: `jsonFormatSealed` is gone, and `deriveFormat` derives a sealed hierarchy.
- Removed: `FieldNamingStrategy`, `namingStrategy`, `nullOptions` (Scala 3), `snakifiedJsonFormatN`, `capitalizedJsonFormatN`, `_kebs_getField` (Scala 2). Override [`kebsJsonConfig`](json.md#configuration), or mix in `NullOptions`.
- To hide derivation, hide `kebsAutoJsonFormat` and `kebsAutoJsonFormatSealed`. Hiding `jsonFormatN` has no effect any more.
- `KebsSprayJsonEnums` and `KebsSprayJsonValueEnums` are in `pl.iterators.kebs.sprayjson.enums`, like their variants. The old imports still compile and are deprecated.
- The implicit `jsonConversionFormat2` is now `instanceConverterFormat`. This matters only where it is hidden, called or overridden.

### play-json

- The existing import now derives `Reads` and `OWrites`. Formats you have still win, so nothing has to change. `Json.format` of a case class with several fields can go, unless it uses a `JsonConfiguration` of its own.
- The methods that make `Reads` and `Writes` from an enum are named after them: `enumDecoder` is `enumReads`, `enumEncoder` is `enumWrites`, and likewise the `valueEnum…` ones. The old names are deprecated and final: override the new ones. The `lowercase…` and `uppercase…` ones are deprecated as [presets](#the-presets-are-deprecated) and have no new name: `namedEnumReads` and `namedEnumWrites` take the naming.

### scalacheck

- The implicit derivation is `kebsAutoArbitrary`; it was `arb`.
- `arbZonedDataTime` is `arbZonedDateTime`, `arbAlphaString` is `arbAlphaNumString` (the values are the same: letters and digits), and `valueClassLikeArbitraryPredef` is `valueClassLikeArbitrary`. This matters only where they are hidden, called or overridden.

### pekko-http, http4s, http4s-stir

- **Enums are switched on by traits of their own**, as in the JSON modules and doobie. `KebsPekkoHttpUnmarshallers`, `KebsHttp4sStirUnmarshallers` and `KebsHttp4s` have the instances for value classes and types with a converter only. For enums in parameters, add `KebsPekkoHttpEnums` and `KebsPekkoHttpValueEnums`, `KebsHttp4sStirEnums` and `KebsHttp4sStirValueEnums`, or `KebsHttp4sEnums` and `KebsHttp4sValueEnums`. Without them an enum parameter does not compile, so nothing is read differently: in pekko-http and http4s-stir the error is one of kebs and names the trait, in http4s the compiler reports the missing decoder. An unmarshaller of your own in the companion of an enum has to be imported, as before: that of kebs came before it in kebs 2, and the error does now. The path matchers and path variables (`.asEnum`, `EnumString`) are as they were, and so are the deprecated objects to import from.
- **pekko-http, http4s-stir:** `KebsPekkoHttpMatchers`, `KebsHttp4sStirMatchers` and the `matchers` packages do not bring `Segment`, `IntNumber` and the other matchers of the library any more. Take them from its `Directives` or `PathMatchers`. With both `import Directives._` and `import matchers._`, they were ambiguous.
- **pekko-http, http4s-stir:** the implicit class `SegmentEnumIsomorphism` has no type parameter. Remove the type argument if you wrote one.
- **http4s-stir:** `enumUnmarshaller` is public, as in pekko-http. A method of that name in your own `KebsHttp4sStirUnmarshallers` object clashes with it. It is final, so rename yours.
- **http4s:** the type of `WrappedInt[T]`, `EnumString[T]` and the others is the public class `pl.iterators.kebs.http4s.PathVar[T]`. It was a protected class in `KebsHttp4s`; it cannot be instantiated or extended any more.
- **http4s:** the implicit `vcLikeQueryParamDecoder` is `valueClassLikeQueryParamDecoder`. The old name is a deprecated method that is not implicit: where you hid or overrode it, use the new name.

### pureconfig

- **An enum that was left to PureConfig does not compile.** `KebsPureConfig` of kebs 2 had nothing for enums, so next to it an enum field without a reader of its own was derived by PureConfig, as a sealed hierarchy: `mode { type = fast }`. On Scala 2 that was so with `pureconfig.generic.auto._`. With `KebsPureConfig` in scope, the import of `pl.iterators.kebs.pureconfig._` included, that is now an [error](pureconfig.md#an-enum-without-the-enum-trait) that names the enum traits. There are two ways forward. Mix in `KebsPureConfigEnums`, and `KebsPureConfigValueEnums` for value enums: the enum is then read by its name, `mode = fast`, so the configuration files change with the code. Or keep the format with a reader of your own for the enum: `given ConfigReader[Mode] = ConfigReader.derived`, or on Scala 2 `implicit val mode: ConfigReader[Mode] = deriveReader[Mode]` next to the import of `auto`. An enum with a reader in its companion, in scope or from pureconfig-enumeratum compiles as before.

### instances

- `PeriodDays` is now `PeriodDaysInt`, like `PeriodMonthsInt` and `PeriodYearsInt`. The old name is deprecated.
- The implicit of `DurationSecondsLong` is `durationSecondsFormatter`. It was `durationMinutesFormatter`, the name of `DurationMinutesLong`'s.
- The kebs 2 docs advised `TimeInstances with InstantEpochMilliLong` for an `Instant` as epoch millis. That does not write a number, neither in kebs 2 nor in kebs 3: see [instances](instances.md#alternative-numeric-encodings-mixins) for what does.

### Enums

- **How enums are named is a member**, `kebsEnumNaming`, of the object that mixes the enum traits in, in every module (see [naming styles](enums.md#naming-styles)). Each usage has a member of its own that falls back to it: `kebsJsonEnumNaming`, `kebsPathEnumNaming`, `kebsQueryEnumNaming`, `kebsHeaderEnumNaming`, `kebsSchemaEnumNaming`, `kebsDatabaseEnumNaming`, `kebsConfigEnumNaming`. The `Uppercase` / `Lowercase` variants are the base trait with the member of its usage overridden, and [deprecated](#the-presets-are-deprecated): of several for one usage in one object, the one mixed in last counts. In slick, `KebsEnumImplicits` and a casing variant in one `API` trait do not compile.
- **The `Uppercase` / `Lowercase` enum traits and the `Snakified` / `Capitalized` protocols are top-level traits** in circe, spray-json, play-json, doobie and baklava. They were members of the base trait (`KebsCirceEnums`, `KebsCirce` and so on). Imports from the package are the same. Where you used one as a member of your own protocol (`MyProtocol.KebsCirceSnakified`), import it: `import pl.iterators.kebs.circe.KebsCirceSnakified`.
- **doobie:** the implicit methods also have a `TypeName` parameter, for `InvalidValue`. This matters only where they are called or overridden explicitly.
- **doobie:** the implicits of `KebsDoobieEnumsUppercase` and `KebsDoobieEnumsLowercase` have the names of those of `KebsDoobieEnums`: `enumMeta`, `enumArrayMeta` and `enumOptionArrayMeta` (they were `enumUppercaseMeta`, `enumLowercaseMeta` and so on). This matters only where they are hidden, called or overridden.
- **slick:** in `KebsLowercaseEnumImplicits` and `KebsUppercaseEnumImplicits`, `toFromStringForHstoreEnum` is now `enumToFromStringForHstore`, as in `KebsEnumImplicits`.
- **The implicits of `KebsEnum`, `KebsEnumeratum` and their value enum traits** have the same names on both Scala versions. This matters only where they are hidden, called or overridden: `enumeratumScala2` is `enumLikeFromEnumeratum`; `valueEnumeratumScala2`, `valueIntEnumeratumScala2` and its relatives, and `valueEnumeratumScala3` are `valueEnumLikeFromEnumeratum`. `scala.Enumeration` has `enumScala` on Scala 3 too, and value enums have `kebsValueEnumScala` on Scala 2 too.
- **An `EnumLike` of your own** defines `values` and `getName` instead of `valuesToNamesMap`, which is derived from them: replace `new EnumLike[T] { def valuesToNamesMap = Map(A -> "a", B -> "b") }` with `EnumLike(List(A, B), name)`, where `name` is a `T => String`. The entries keep that order; a `Map` of more than four does not.

### slick

- `+>` on hstore columns has one type parameter; the second was never used. Remove the second type argument if you wrote it.
- Some implicits have new names, which matters only where they are hidden, called or overridden: `listValueColumnType` is `listValueClassLikeColumnType`, `seqValueColumnType` is `seqValueClassLikeColumnType`, and `enumValueColumn` is `enumEntryColumn`.
- **Scala 2:** with `KebsEnumImplicits`, a type with an `EnumLike` and a `ValueEnumLike` of your own is ambiguous in `List` and `Seq` columns, and with `KebsLowercaseEnumImplicits` and `KebsUppercaseEnumImplicits` in every column. They stored its name. Define its column yourself, for example with `namedEnumColumn`, or mix in `KebsSlickEnums with KebsSlickValueEnums`, which store its value.

### baklava

- The implicit `instanceConverter` of `KebsBaklavaSchema` is `instanceConverterSchema`. This matters only where it is hidden, called or overridden.

### Scala 3: case classes with a private constructor

On Scala 3, kebs 2 built case classes through `Mirror.fromProduct`, also when neither their constructor nor their `apply` was accessible. Kebs 3 does not: the Scala core team [concluded](https://contributors.scala-lang.org/t/smart-constructors-bypassed-by-fromproduct-method-when-combined-with-mirrors/7586/32) that a synthetic `Mirror` should only be generated for public constructors, and that types with special validation needs should not use Mirror derivation ([scala/scala3#27649](https://github.com/scala/scala3/issues/27649)). On Scala 3 the synthetic `apply` is as private as the constructor, so such a type is not read by the JSON modules and has no derived `ValueClassLike`. Where it is marked as a value class (`derives ValueClass`, `CaseClass1ToValueClass`), the JSON modules report an error instead of writing it as an object.

Give the type a public `apply` (it may validate), or an instance of its own: a `ValueClassLike` in its companion for a value class (see [core concepts](core-concepts.md#valueclasslikevc-f1)). On Scala 2 the synthetic `apply` stays public (unless `-Xsource-features:case-apply-copy-access` makes it private), so there this only concerns a type whose own `apply` is private.

Kebs-scalacheck does not generate such a type either: give it an `Arbitrary` of its own. On Scala 3, kebs 2 generated it through `Mirror.fromProduct`, skipping its checks.

### All JSON modules, Scala 2: one protocol per scope

Import one protocol per scope. Two of them cancel each other's implicits, and the compiler reports only a missing instance. On Scala 3 the last one imported is used (see [JSON derivation](json.md)).

### All JSON modules: rare compile errors

- a generic codec of your own that needs an instance a type does not have, such as a `RootJsonFormat` or an `Encoder.AsObject` of a type with only a `JsonFormat` or `Encoder` (kebs 2 ignored the codec). Ask for a `JsonFormat` or `Encoder` in your codec instead, or give the type the instance it asks for.
- in circe, spray-json and play-json, a value class that contains itself; in all of them, types that contain ever larger applications of themselves. Give the type an instance of its own.
- on Scala 2, a case class with an implicit parameter list. Write its instance by hand.

## New in kebs 3

- [JSON derivation](json.md) on both Scala versions in all four modules: sealed hierarchies, recursive types, naming, discriminators, default values, `@fieldName`, `@transientField`
- [naming styles](enums.md#naming-styles) for enums, set in one place for every module: `kebsEnumNaming`. Each usage has a member of its own, the same in every module, so one object can [name it differently](enums.md#different-names-in-different-places): `kebsPathEnumNaming` for path segments, `kebsDatabaseEnumNaming` for what is stored, and so on
- [one enum that is named differently](enums.md#one-enum-that-is-named-differently): every module has a method that takes the naming, with the enum as its type argument, for every place it puts a name in (`namedEnumDecoder`, `namedEnumMeta`, `.asNamedEnum`, `NamedEnumString` and so on)
- `AnyVal` case classes on Scala 3 (kebs 2 did not compile them), written as the wrapped value with `CaseClass1ToValueClass`
- [explicit derivation](json.md#explicit-derivation) with the same names in all JSON modules (`derive*`), and semi-automatic protocols (`KebsCirceSemiauto` and so on) that derive nothing implicitly
- [value classes per type](core-concepts.md#valueclasslikevc-f1): `derives ValueClass` (Scala 3) or an implicit `ValueClass.derived` in the companion, instead of `CaseClass1ToValueClass` for a whole scope
- enums [without a support trait](enums.md#what-an-enum-is): kebs finds Scala 3 enums, `scala.Enumeration`, Enumeratum enums and value enums by itself. `scala.Enumeration` on Scala 3, and value enums of case objects on Scala 2
- value enums in http4s, enums in scalacheck, and in pureconfig converters and enums (`KebsPureConfigEnums`, `KebsPureConfigValueEnums`)
- enums are [switched on the same way in every module](enums.md#enums-in-a-module): a trait for enums and a trait for value enums. In JSON, in pureconfig, and as a parameter in pekko-http and http4s-stir, an enum without its trait does not compile, and the error names the trait
- slick columns for value enums also in `KebsLowercaseEnumImplicits` and `KebsUppercaseEnumImplicits`, and for a `List` or `Seq` of them
- kebs-tagged: circe encoders and decoders for a tagged value of any type that has them (`Long`, `Instant`, …). Kebs 2 had them for `String`, `UUID`, `BigDecimal`, `Int` and `Json` only. An instance of your own wins over the new ones.
