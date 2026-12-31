---
sidebar_position: 8.5
title: JSON derivation
---

# JSON derivation

```scala mdoc:invisible
import io.circe.{Codec, Encoder}
import pl.iterators.kebs.circe.{KebsCirce, KebsCirceSemiauto}
import pl.iterators.kebs.core.valueclasses.CaseClass1ToValueClass

final case class Thing(name: String, size: Option[Int])

object JsonChecks {
  import pl.iterators.kebs.core.json.JsonConfig
  import pl.iterators.kebs.core.valueclasses.CaseClass1ToValueClass

  sealed trait Shape
  final case class Rect(w: Double, h: Double) extends Shape
  case object Empty                           extends Shape
  final case class Dot(r: Double)             extends Shape
  enum Color { case Red }
  final case class Holder(b: Int, a: Option[Int])
  final case class HasEither(e: Either[String, Int], n: Int)

  object Circe              extends pl.iterators.kebs.circe.KebsCirce with CaseClass1ToValueClass
  object CirceNotFlat       extends pl.iterators.kebs.circe.KebsCirce
  object CirceDiscriminated extends pl.iterators.kebs.circe.KebsCirce {
    override def kebsJsonConfig: JsonConfig = super.kebsJsonConfig.withDiscriminator("type")
  }
  object Spray              extends spray.json.DefaultJsonProtocol with pl.iterators.kebs.sprayjson.KebsSprayJson
  object SprayFlat          extends spray.json.DefaultJsonProtocol with pl.iterators.kebs.sprayjson.KebsSprayJson with CaseClass1ToValueClass
  object SprayDiscriminated extends spray.json.DefaultJsonProtocol with pl.iterators.kebs.sprayjson.KebsSprayJson {
    override def kebsJsonConfig: JsonConfig = super.kebsJsonConfig.withDiscriminator("type")
  }
  object Play               extends pl.iterators.kebs.playjson.KebsPlayJson
  object PlayFlat           extends pl.iterators.kebs.playjson.KebsPlayJson with CaseClass1ToValueClass
  object PlayDiscriminated  extends pl.iterators.kebs.playjson.KebsPlayJson {
    override def kebsJsonConfig: JsonConfig = super.kebsJsonConfig.withDiscriminator("type")
  }
  object CirceCapitalized extends pl.iterators.kebs.circe.KebsCirce {
    override def kebsJsonConfig: JsonConfig = super.kebsJsonConfig.withFieldNaming(pl.iterators.kebs.core.naming.Naming.capitalized)
  }
  object SprayCapitalized extends spray.json.DefaultJsonProtocol with pl.iterators.kebs.sprayjson.KebsSprayJson {
    override def kebsJsonConfig: JsonConfig = super.kebsJsonConfig.withFieldNaming(pl.iterators.kebs.core.naming.Naming.capitalized)
  }
  object PlayCapitalized extends pl.iterators.kebs.playjson.KebsPlayJson {
    override def kebsJsonConfig: JsonConfig = super.kebsJsonConfig.withFieldNaming(pl.iterators.kebs.core.naming.Naming.capitalized)
  }
  object JsoniterCapitalized extends pl.iterators.kebs.jsoniter.KebsJsoniter {
    override def kebsJsonConfig: JsonConfig = super.kebsJsonConfig.withFieldNaming(pl.iterators.kebs.core.naming.Naming.capitalized)
  }
  object Jsoniter              extends pl.iterators.kebs.jsoniter.KebsJsoniter
  object JsoniterFlat          extends pl.iterators.kebs.jsoniter.KebsJsoniter with CaseClass1ToValueClass
  object JsoniterDiscriminated extends pl.iterators.kebs.jsoniter.KebsJsoniter {
    override def kebsJsonConfig: JsonConfig = super.kebsJsonConfig.withDiscriminator("type")
  }
}
```

[kebs-circe](circe.md), [kebs-spray-json](spray-json.md), [kebs-play-json](play-json.md) and [kebs-jsoniter](jsoniter.md) share one derivation. It works the same on Scala 2.13 and 3, and the four modules write the same JSON, up to the conventions of each library (listed [below](#differences-between-the-modules)).

Each module has a trait (`KebsCirce`, `KebsSprayJson`, `KebsPlayJson`, `KebsJsoniter`). An object that extends it is called a protocol here: mix in what you need, and import its members where you write or read JSON. The page of your module shows how. Import one protocol per scope: on Scala 2, two of them cancel each other's implicits, and on Scala 3 only the last one imported is used.

## What is derived

- **Case classes**, generic ones, recursive ones and those with more than 22 fields included.
- **Sealed hierarchies**, as an object with the name of the case: `{"Rect":{"w":1.0,"h":2.0}}`, `{"Empty":{}}`. Nested hierarchies are flattened to their leaves.
- **Value classes**, as the wrapped value: `"x"`, not `{"value":"x"}`. These are the single-field case classes that are [marked](core-concepts.md#valueclasslikevc-f1), one by one with `derives ValueClass` or all of them with `CaseClass1ToValueClass` in the protocol; without a mark, they are objects like other case classes. [Opaque](opaque.md) types are written as the wrapped value too, and on Scala 2 [tagged](tagged.md) types declared with `@tagged`. A case of a sealed hierarchy can be a value class as well: `{"Dot":2.0}`. With a discriminator, writing such a case fails.
- **Types with an `InstanceConverter`**, as the converted value (see [instances](instances.md)).
- **[Enums and value enums](enums.md)**, as their name or value, when the module's [enum traits](enums.md#enums-in-a-module) are mixed in. Without them an enum is a sealed hierarchy, `{"Red":{}}`, and the compiler [warns](enums.md#enums-in-a-module).

```scala mdoc:invisible
{
  import io.circe.syntax._
  import JsonChecks._
  import Circe._
  assert((Rect(1, 2): Shape).asJson.noSpaces == """{"Rect":{"w":1.0,"h":2.0}}""")
  assert((Empty: Shape).asJson.noSpaces == """{"Empty":{}}""")
  assert((Dot(2): Shape).asJson.noSpaces == """{"Dot":2.0}""")
  assert(((Color.Red: Color).asJson.noSpaces: @annotation.nowarn("msg=derived as for a sealed hierarchy")) == """{"Red":{}}""")
}
```

Recursive types need nothing extra:

```scala mdoc:compile-only
case class Node(value: Int, children: List[Node])
```

## How a class is built when it is read

A derived decoder builds a case class the way your code does when it says `Interval(1, 5)`: through the companion's `apply` if you wrote one that takes the fields, and through the constructor otherwise. A rule that the `apply` checks therefore holds for JSON too.

```scala mdoc:compile-only
final case class Interval(from: Int, to: Int)
object Interval {
  def apply(lo: Int, hi: Int): Interval = {
    require(lo <= hi, "from after to")
    new Interval(lo, hi)
  }
}
// {"from":1,"to":5} is read as Interval(1, 5)
// {"from":5,"to":1} is not read: "requirement failed: from after to"
```

```scala mdoc:invisible
object ApplyChecks {
  final case class Interval(from: Int, to: Int)
  object Interval {
    def apply(lo: Int, hi: Int): Interval = {
      require(lo <= hi, "from after to")
      new Interval(lo, hi)
    }
  }
}
{
  import ApplyChecks._
  import JsonChecks._
  val good = """{"from":1,"to":5}"""
  val bad  = """{"from":5,"to":1}"""
  def rejected(read: => Any): Boolean = scala.util.Try(read).fold(_.getMessage, _.toString).contains("from after to")
  {
    import Circe._
    assert(io.circe.parser.decode[Interval](good) == Right(Interval(1, 5)))
    assert(io.circe.parser.decode[Interval](bad).isLeft && rejected(io.circe.parser.decode[Interval](bad)))
  }
  {
    import Spray._
    import spray.json._
    assert(good.parseJson.convertTo[Interval] == Interval(1, 5))
    assert(scala.util.Try(bad.parseJson.convertTo[Interval]).isFailure && rejected(bad.parseJson.convertTo[Interval]))
  }
  {
    import Play._
    import _root_.play.api.libs.json.Json
    assert(Json.parse(good).as[Interval] == Interval(1, 5))
    assert(Json.parse(bad).validate[Interval].isError && rejected(Json.parse(bad).validate[Interval]))
  }
  {
    import Jsoniter._
    import com.github.plokhotnyuk.jsoniter_scala.core.readFromString
    assert(readFromString[Interval](good) == Interval(1, 5))
    assert(scala.util.Try(readFromString[Interval](bad)).isFailure && rejected(readFromString[Interval](bad)))
  }
}
```

This follows the language: an `apply` with the types of the fields takes the place of the one the compiler generates, whatever its parameters are called, so `Interval(5, 1)` fails in your code as well. It is the same on Scala 2.13 and 3 and in all four modules, and [value classes](core-concepts.md#valueclasslikevc-f1) are built the same way wherever kebs reads one. Writing does not involve `apply`: it reads the fields.

Which `apply` is used:

- One that **takes the types of the fields, in their order, and returns the class**. What its parameters are called does not matter, and the JSON keys are always the names of the fields. (A parameter that does have the name of a field gets that field.)
- **Not** one that returns another type, such as `Either[String, Interval]`, or that has a further implicit or `using` parameter list. The constructor is called then: nothing is validated, and nothing warns about it. If every value has to pass the check, make the constructor private: kebs does not get around it, so the class is no longer derived, the code stops compiling, and you write the codec in the companion. (On Scala 2, next to an `apply` with an implicit parameter list the compiler still generates its own public `apply`, and that one is used.)
- An exception out of `apply` is a decoding failure of the module with the exception's message. It does not escape the decoder.

What follows from it:

- JSON that was stored before a rule existed is not read any more once the `apply` checks it.
- An `apply` that normalizes, such as one that trims a string, does so when reading too.
- `copy` and `new` get around an `apply`, as they do everywhere in Scala.
- It costs nothing when the program runs. A class without an `apply` of its own is built with `new`, as it would be without this rule, and a class with one gets a single call to it.

The derivations that the libraries bring themselves differ here, also between Scala versions. For the `Interval` above and `{"from":5,"to":1}` (circe 0.14.17, play-json 3.0.6, jsoniter-scala 2.43.0):

| | Scala 2.13 | Scala 3 |
|---|---|---|
| kebs, all four modules | a decoding failure | a decoding failure |
| `io.circe.generic.semiauto` | calls `apply`; the exception escapes the decoder | `Interval(5, 1)`: `apply` is not called |
| play-json's `Json.reads` | calls `apply` and expects the keys `lo` and `hi` | `Interval(5, 1)`: `apply` is not called |
| jsoniter-scala's `JsonCodecMaker.make` | `Interval(5, 1)`: `apply` is not called | `Interval(5, 1)`: `apply` is not called |

## Your own instances

An instance that exists is used instead of a derived one. One in scope (imported, mixed in or defined by you) always wins, also a generic one of your own over derived types. One in a companion object, or of the library, wins over a derived object. In circe, spray-json and play-json it does not win over the protocol's codec of a value class, of a type with an `InstanceConverter` or of an enum (in jsoniter: of an enum); put it in scope to use it there.

```scala mdoc:compile-only
case class Page[A](items: List[A], next: Option[String])
object Page {
  // used for Page[Thing], also where Thing itself is derived or recursive
  implicit def encoder[A: Encoder]: Encoder[Page[A]] = Encoder.forProduct2("items", "next")(page => (page.items, page.next))
}
```

## Explicit derivation

Every protocol can also derive an instance where you ask for it: `deriveEncoder`, `deriveDecoder` and `deriveCodec` in circe, `deriveFormat` in spray-json, `deriveReads`, `deriveWrites` and `deriveFormat` in play-json, `deriveCodec` in jsoniter. They always derive the type itself, with the configuration of their protocol, also when it has an instance; types inside it that have none are derived within the same instance. A value class that you derive this way is written as an object, except in jsoniter ([see there](jsoniter.md#value-classes-as-objects)).

```scala mdoc:compile-only
object ThingProtocol extends KebsCirce with CaseClass1ToValueClass

case class ThingId(value: String)
case class Thing(id: ThingId, size: Option[Int])
object Thing {
  import ThingProtocol._
  implicit val codec: Codec.AsObject[Thing] = deriveCodec[Thing]
}
```

Import the protocol there, as above. `ThingProtocol.deriveCodec[Thing]` without the import uses `ThingProtocol`'s configuration, but takes value classes and converters from the scope of the call: it finds none, and writes `id` as an object, `{"value":"x"}`.

An implicit instance is made anew in each place that needs it. Keep the ones you use often as values, like `codec` above.

To derive nothing implicitly, use the semi-automatic protocol of the module: `KebsCirceSemiauto`, `KebsSprayJsonSemiauto`, `KebsPlayJsonSemiauto`, `KebsJsoniterSemiauto`. It has everything of the full protocol (value classes, converters, configuration, the methods above) except the implicit derivation, so every instance is made once, where you define it:

```scala mdoc:compile-only
object Protocol extends KebsCirceSemiauto
import Protocol._

implicit val thingCodec: Codec.AsObject[Thing] = deriveCodec[Thing]
```

On Scala 3 each of them is expanded where it is written, so keep them in the companions of their types: a few hundred in one object exceed the size the JVM allows a class.

## Configuration

Override `kebsJsonConfig` in the protocol object:

```scala mdoc:compile-only
import pl.iterators.kebs.circe.KebsCirce
import pl.iterators.kebs.core.json.{JsonConfig, NoneHandling}
import pl.iterators.kebs.core.naming.Naming

object ThingProtocol extends KebsCirce {
  override def kebsJsonConfig: JsonConfig =
    super.kebsJsonConfig
      .withFieldNaming(Naming.kebabCase)
      .withConstructorNaming(Naming.snakeCase)
      .withNoneHandling(NoneHandling.Omit)
      .withDiscriminator("type")
      .withDefaults
}
```

| Setting | Default | Effect |
|---|---|---|
| `withFieldNaming` | names as they are | renames fields |
| `withConstructorNaming` | names as they are | renames the cases of sealed hierarchies |
| `withNoneHandling` | `WriteNull` (circe, jsoniter), `Omit` (spray-json, play-json) | `None` is written as `null`, or left out. Both are read as `None` |
| `withDiscriminator` | none | a member `"type":"Rect"` instead of the wrapper object, read from any position |
| `withDefaults` | off | a missing key takes the default value of the field |

Start from `super.kebsJsonConfig`: `JsonConfig.default` writes `null`s, in spray-json and play-json too. `withoutDiscriminator` and `withoutDefaults` take back what the protocol you extend has set.

`Naming` has `identity`, `snakeCase`, `screamingSnakeCase`, `kebabCase`, `camelCase`, `pascalCase` (`httpURL` becomes `HttpUrl`), `capitalized` (only the first letter changes: `HttpURL`), `lowercase`, `uppercase` and `custom(f)`. None of the built-in ones depends on the JVM's default locale.

How enum entries are named is not part of `JsonConfig`: it is `kebsEnumNaming` of the same object, which the HTTP, database and other modules read too, or `kebsJsonEnumNaming` for JSON alone (see [naming styles](enums.md#naming-styles)).

## Annotations

Each module has `fieldName` and `transientField` in its `annotations` package:

```scala mdoc:compile-only
import pl.iterators.kebs.circe.annotations._

case class User(@fieldName("user_name") name: String, @transientField cache: List[String] = Nil)
```

A `@transientField` is neither written nor read, and needs a default value.

## Differences between the modules

| | circe | spray-json | play-json | jsoniter |
|---|---|---|---|---|
| `None` by default | `null` | left out | left out | `null` |
| order of members | declaration | by name | declaration | declaration |
| a discriminator is written | last | by name | last | first |
| `Either` | `{"Right":{"value":1}}` (`{"Right":1}` with `CaseClass1ToValueClass`) | the bare value | not supported | not supported |
| a case object at its own type | `{}` | `{}` | not derived | not derived |
| explicit derivation | `deriveEncoder`, `deriveDecoder`, `deriveCodec` | `deriveFormat` | `deriveReads`, `deriveWrites`, `deriveFormat` | `deriveCodec` |
| explicit derivation of a value class | an object: `{"r":2.5}` | an object | an object | its field: `2.5` ([how to get an object](jsoniter.md#value-classes-as-objects)) |

```scala mdoc:invisible
{
  import com.github.plokhotnyuk.jsoniter_scala.core.{readFromString, writeToString}
  import io.circe.syntax._
  import spray.json._
  import JsonChecks._
  def circe[A](a: A)(implicit e: io.circe.Encoder[A]): String          = e(a).noSpaces
  def sprayJson[A](a: A)(implicit w: JsonWriter[A]): String            = w.write(a).compactPrint
  def playJson[A](a: A)(implicit w: _root_.play.api.libs.json.Writes[A]): String = _root_.play.api.libs.json.Json.stringify(w.writes(a))
  def same(actual: String, expected: String): Unit = assert(actual == expected, s"wrote $actual, the page says $expected")
  def jsoniter[A](a: A)(implicit c: com.github.plokhotnyuk.jsoniter_scala.core.JsonValueCodec[A]): String = writeToString(a)

  // None, order of members
  { import Circe._; same(circe(Holder(2, None)), """{"b":2,"a":null}""") }
  { import Spray._; same(sprayJson(Holder(2, None)), """{"b":2}""") }
  { import Play._; same(playJson(Holder(2, None)), """{"b":2}""") }
  { import Jsoniter._; same(jsoniter(Holder(2, None)), """{"b":2,"a":null}""") }
  { import Spray._; same(sprayJson(Holder(2, Some(1))), """{"a":1,"b":2}""") }
  { import Play._; same(playJson(Holder(2, Some(1))), """{"b":2,"a":1}""") }

  // where the discriminator is written
  val rect: Shape = Rect(1.5, 2.5)
  { import CirceDiscriminated._; same(circe(rect), """{"w":1.5,"h":2.5,"type":"Rect"}""") }
  { import SprayDiscriminated._; same(sprayJson(rect), """{"h":2.5,"type":"Rect","w":1.5}""") }
  { import PlayDiscriminated._; same(playJson(rect), """{"w":1.5,"h":2.5,"type":"Rect"}""") }
  { import JsoniterDiscriminated._; same(jsoniter(rect), """{"type":"Rect","w":1.5,"h":2.5}""") }

  // None is read from null and from a missing key, the discriminator from any position
  val holders = List("""{"b":2}""", """{"a":null,"b":2}""")
  { import Circe._; assert(holders.forall(io.circe.parser.decode[Holder](_) == Right(Holder(2, None)))) }
  { import Spray._; assert(holders.forall(_.parseJson.convertTo[Holder] == Holder(2, None))) }
  { import Play._; assert(holders.forall(_root_.play.api.libs.json.Json.parse(_).as[Holder] == Holder(2, None))) }
  { import Jsoniter._; assert(holders.forall(readFromString[Holder](_) == Holder(2, None))) }
  val rects = List("""{"type":"Rect","w":1.5,"h":2.5}""", """{"w":1.5,"type":"Rect","h":2.5}""", """{"w":1.5,"h":2.5,"type":"Rect"}""")
  { import CirceDiscriminated._; assert(rects.forall(io.circe.parser.decode[Shape](_) == Right(rect))) }
  { import SprayDiscriminated._; assert(rects.forall(_.parseJson.convertTo[Shape] == rect)) }
  { import PlayDiscriminated._; assert(rects.forall(_root_.play.api.libs.json.Json.parse(_).as[Shape] == rect)) }
  { import JsoniterDiscriminated._; assert(rects.forall(readFromString[Shape](_) == rect)) }

  // two protocols in one scope
  { import CirceNotFlat._; import CirceCapitalized._; same(circe(Holder(2, Some(1))), """{"B":2,"A":1}""") }
  { import CirceCapitalized._; import CirceNotFlat._; same(circe(Holder(2, Some(1))), """{"b":2,"a":1}""") }
  { import Spray._; import SprayCapitalized._; same(sprayJson(Holder(2, Some(1))), """{"A":1,"B":2}""") }
  { import SprayCapitalized._; import Spray._; same(sprayJson(Holder(2, Some(1))), """{"a":1,"b":2}""") }
  { import Play._; import PlayCapitalized._; same(playJson(Holder(2, Some(1))), """{"B":2,"A":1}""") }
  { import PlayCapitalized._; import Play._; same(playJson(Holder(2, Some(1))), """{"b":2,"a":1}""") }
  { import Jsoniter._; import JsoniterCapitalized._; same(jsoniter(Holder(2, Some(1))), """{"B":2,"A":1}""") }
  { import JsoniterCapitalized._; import Jsoniter._; same(jsoniter(Holder(2, Some(1))), """{"b":2,"a":1}""") }

  // Either, a case object at its own type
  { import CirceNotFlat._; same(circe(HasEither(Right(1), 2)), """{"e":{"Right":{"value":1}},"n":2}""") }
  { import Circe._; same(circe(HasEither(Right(1), 2)), """{"e":{"Right":1},"n":2}""") }
  { import Spray._; same(sprayJson(HasEither(Right(1), 2)), """{"e":1,"n":2}""") }
  { import Circe._; same(circe(Empty), "{}") }
  { import Spray._; same(sprayJson(Empty), "{}") }

  // explicit derivation of a value class
  { import Circe._; same(circe(Dot(2.5))(deriveEncoder[Dot]), """{"r":2.5}""") }
  { import SprayFlat._; same(sprayJson(Dot(2.5))(deriveFormat[Dot]), """{"r":2.5}""") }
  { import PlayFlat._; same(playJson(Dot(2.5))(deriveWrites[Dot]), """{"r":2.5}""") }
  { import JsoniterFlat._; same(jsoniter(Dot(2.5))(deriveCodec[Dot]), "2.5") }

  // converters are taken from the scope of the call too
  final case class Point(x: Int, y: Int)
  final case class Located(at: Point)
  object Converting extends KebsCirce {
    implicit val point: pl.iterators.kebs.core.instances.InstanceConverter[Point, String] =
      pl.iterators.kebs.core.instances.InstanceConverter[Point, String](p => s"${p.x},${p.y}", s => Point(s.takeWhile(_ != ',').toInt, s.dropWhile(_ != ',').drop(1).toInt))
  }
  same(circe(Located(Point(1, 2)))(using Converting.deriveEncoder[Located]), """{"at":{"x":1,"y":2}}""")
  { import Converting._; same(circe(Located(Point(1, 2)))(using Converting.deriveEncoder[Located]), """{"at":"1,2"}""") }

  // without an import of the protocol, value classes inside a type are objects
  final case class Dots(dot: Dot, n: Int)
  val dots = Dots(Dot(2.5), 1)
  same(circe(dots)(Circe.deriveEncoder[Dots]), """{"dot":{"r":2.5},"n":1}""")
  { import spray.json.DefaultJsonProtocol._; same(sprayJson(dots)(SprayFlat.deriveFormat[Dots]), """{"dot":{"r":2.5},"n":1}""") }
  same(playJson(dots)(PlayFlat.deriveWrites[Dots]), """{"dot":{"r":2.5},"n":1}""")
  same(jsoniter(dots)(JsoniterFlat.deriveCodec[Dots]), """{"dot":{"r":2.5},"n":1}""")
  { import Circe._; same(circe(dots)(Circe.deriveEncoder[Dots]), """{"dot":2.5,"n":1}""") }
  { import SprayFlat._; same(sprayJson(dots)(SprayFlat.deriveFormat[Dots]), """{"dot":2.5,"n":1}""") }
  { import PlayFlat._; same(playJson(dots)(PlayFlat.deriveWrites[Dots]), """{"dot":2.5,"n":1}""") }
  { import JsoniterFlat._; same(jsoniter(dots)(JsoniterFlat.deriveCodec[Dots]), """{"dot":2.5,"n":1}""") }
}
```
