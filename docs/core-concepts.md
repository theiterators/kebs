---
sidebar_position: 2
title: Core Concepts
---

# Core Concepts

```scala mdoc:invisible
import java.util.UUID
import pl.iterators.kebs.core.enums.{EnumLike, ValueEnumLike, ValueEnumLikeEntry}
import pl.iterators.kebs.core.instances.InstanceConverter
import pl.iterators.kebs.core.valueclasses.ValueClassLike
```

In Scala, a "value class" is a class that extends `AnyVal`. In these pages it is something else: a case class with exactly one field that is [marked](#valueclasslikevc-f1) for kebs, which treats it as the value inside. It may extend `AnyVal` but does not have to, and extending `AnyVal` does not mark it. Marked or not, a case class with exactly one field is called a single-field case class.

Kebs is built on four typeclasses. Each integration module (circe, slick, pekko-http, etc.) provides implicit derivation rules that delegate to these.

## ValueClassLike[VC, F1]

Connects a type `VC` that wraps one value with `F1`, the type of that value.

```scala
final class ValueClassLike[VC, F1](val apply: F1 => VC, val unapply: VC => F1, validate: F1 => Either[String, VC]) {
  val from: F1 => Either[String, VC]
}
```

Instances are derived for:
- Value classes: the single-field case classes that you mark (below)
- Tagged types (`String @@ MyTag`) declared with kebs-tagged-meta's `@tagged` (Scala 2)
- Opaque types (Scala 3)

Values are built with the companion `apply` or the constructor, whichever is accessible where the instance is derived, `apply` first, so one that validates or normalizes is honoured. Kebs does not get around a private constructor with `Mirror.fromProduct` ([scala/scala3#27649](https://github.com/scala/scala3/issues/27649)): a type with one, which on Scala 3 makes the synthetic `apply` private too, needs a public `apply` or an instance in its companion. So does an abstract case class (`sealed abstract case class Id private (value: Int)`), which has no synthetic `apply` on either version.

An `apply` is used only if it takes the types of the fields, in their order, and returns the type; what its parameters are called does not matter (see [how a class is built when it is read](json.md#how-a-class-is-built-when-it-is-read)). One with an additional implicit or `using` parameter list, or with another result type, such as `Either[String, T]`, is not: kebs calls the constructor, so nothing is validated and nothing warns about it. Where the constructor is not accessible, nothing is derived and the code does not compile, so make it private if every value has to be validated. (On Scala 2, the synthetic `apply` that remains next to one with an implicit parameter list stays public, and is used then.) For a value class whose `apply` returns an `Either`, define the instance yourself:

```scala mdoc:compile-only
final case class Percent private (value: Int)
object Percent {
  def apply(value: Int): Either[String, Percent] =
    if (value >= 0 && value <= 100) Right(new Percent(value)) else Left("not between 0 and 100")

  implicit val valueClassLike: ValueClassLike[Percent, Int] =
    new ValueClassLike[Percent, Int](Percent(_).fold(message => throw new IllegalArgumentException(message), identity), _.value, Percent(_))
}
```

A case class with more fields and such an `apply` needs a codec of your own, in its companion.

Modules read values through `from`: a value that `apply` rejects with an exception is the module's own error (a decoding failure, a 404 for a path segment, a 400 for a parameter, doobie's `InvalidValue`), with the exception's message. Derived instances build `from` that way. To validate without exceptions, define the instance in the companion, with the validating function as its third argument; it wins over a derived one. `from` never throws: an exception out of that function is a rejection as well.

```scala mdoc:compile-only
final case class Code(value: String)
object Code {
  implicit val valueClassLike: ValueClassLike[Code, String] =
    new ValueClassLike[Code, String](Code(_), _.value, s => if (s.length == 3) Right(Code(s)) else Left("three letters expected"))
}
```

kebs-slick and the `support` typeclasses have no way to report an error: they use `apply`.

To have the instance derived, mark the type:

```scala mdoc:silent
import pl.iterators.kebs.core.valueclasses.ValueClass

final case class Email(value: String) derives ValueClass // Scala 3

final case class Phone(value: String) // Scala 2 and 3
object Phone { implicit val valueClass: ValueClass[Phone] = ValueClass.derived }
```

```scala mdoc:invisible
assert(implicitly[ValueClassLike[Email, String]].apply("a@b.c") == Email("a@b.c"))
assert(implicitly[ValueClassLike[Phone, String]].unapply(Phone("123")) == "123")
```

Only a single-field case class can be marked. To mark every one of them, mix in `CaseClass1ToValueClass` instead:

```scala mdoc:compile-only
import pl.iterators.kebs.core.valueclasses.CaseClass1ToValueClass

class MyService extends CaseClass1ToValueClass
```

The derivation lives in `ValueClassLike`'s companion, so an instance in the type's own companion always wins over it.

Integration modules use `ValueClassLike` to treat a `VC` as its `F1` — e.g. a `BaseColumnType[VC]` is derived from `BaseColumnType[F1]` + `ValueClassLike[VC, F1]`.

## EnumLike[T]

Unified interface for enumeration types.

```scala
trait EnumLike[T] {
  def values: immutable.Seq[T]
  def valuesToNamesMap: Map[T, String]
  def withName(name: String): T
  def withNameOption(name: String): Option[T]
  def withNameIgnoreCase(name: String): T
  def withNameIgnoreCaseOption(name: String): Option[T]
  def withNameUppercaseOnly(name: String): T
  def withNameLowercaseOnly(name: String): T
  def valueOf(name: String): T
  def valueOfIgnoreCase(name: String): T
  def fromOrdinal(ordinal: Int): T
  def indexOf(member: T): Int
  def names: immutable.Seq[String]
  def getName(e: T): String
  def getNamesToValuesMap: Map[String, T]
  // ... and Option-returning variants
}
```

```scala mdoc:invisible
def enumLikeMembers[T](e: EnumLike[T], t: T): Unit = {
  e.values; e.valuesToNamesMap; e.withName(""); e.withNameOption(""); e.withNameIgnoreCase(""); e.withNameIgnoreCaseOption("")
  e.withNameUppercaseOnly(""); e.withNameLowercaseOnly(""); e.valueOf(""); e.valueOfIgnoreCase(""); e.fromOrdinal(0)
  e.indexOf(t); e.names; e.getName(t); e.getNamesToValuesMap; e.withNameUppercaseOnlyOption(""); e.withNameLowercaseOnlyOption("")
}
```

kebs finds the instances of Scala 3 `enum` types, `scala.Enumeration` and Enumeratum enums by itself (see [enums](enums.md#what-an-enum-is)).

An entry's name comes from `getName`: `entryName` for Enumeratum enums (including custom `entryName` overrides and casing mixins such as `EnumEntry.Uppercase`), and `toString` for Scala 3 `enum`s and `scala.Enumeration`. All integration modules serialize and look up enums by this name, in the style of the `kebsEnumNaming` of the object that the enum traits are mixed into (see [naming styles](enums.md#naming-styles)). `values` keeps the order of declaration, of the ids for `scala.Enumeration`, and of the companion's `values` for Enumeratum.

## ValueEnumLikeEntry[V] / ValueEnumLike[V, E]

For enumerations where each entry maps to a specific value (e.g. an `Int` or `String`) rather than its name.

```scala
trait ValueEnumLikeEntry[ValueType] {
  def value: ValueType
}

trait ValueEnumLike[ValueType, EntryType <: ValueEnumLikeEntry[ValueType]] {
  def values: immutable.Seq[EntryType]
  def withValue(value: ValueType): EntryType
  def withValueOption(value: ValueType): Option[EntryType]
  def valueOf(value: ValueType): EntryType
  def valueOfOption(value: ValueType): Option[EntryType]
  def fromOrdinal(ordinal: Int): EntryType
  def indexOf(member: EntryType): Int
  def getValuesToEntriesMap: Map[ValueType, EntryType]
}
```

```scala mdoc:invisible
def valueEnumLikeMembers[V, E <: ValueEnumLikeEntry[V]](e: ValueEnumLike[V, E], v: V, entry: E): Unit = {
  entry.value; e.values; e.withValue(v); e.withValueOption(v); e.valueOf(v); e.valueOfOption(v); e.fromOrdinal(0); e.indexOf(entry)
  e.getValuesToEntriesMap
}
```

Useful when you need to store/serialize enums as numeric codes or other non-string values.

## InstanceConverter[Obj, Val]

Bidirectional conversion between a complex type and a simpler representation, with error handling.

```scala
trait InstanceConverter[Obj, Val] {
  def encode(obj: Obj): Val
  def decode(value: Val): Obj
  def decodeEither(value: Val): Either[String, Obj]
}
```

```scala mdoc:invisible
def instanceConverterMembers[O, V](c: InstanceConverter[O, V], o: O, v: V): Unit = { c.encode(o); c.decode(v); c.decodeEither(v) }
```

Factory method:

```scala mdoc:compile-only
InstanceConverter[UUID, String](_.toString, UUID.fromString, Some("xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx"))
```

The optional `format` string is used in error messages when `decode` fails (throws `DecodeErrorException`). Modules read through `decodeEither`, which returns that message; override it to validate without exceptions. One that throws all the same is a rejection in every module but kebs-slick.

Unlike `ValueClassLike`, `InstanceConverter` is for types that do not wrap one value: they have a structure of their own, which has to be parsed.

The `kebs-instances` module provides pre-built converters for `java.time` types, `UUID`, `URI`, `Currency`, `Locale`, etc.

## JsonConfig

Field and constructor naming, `None` handling, discriminator and default values of the JSON modules. See [JSON derivation](json.md#configuration).

## Stdlib typeclass derivation

The traits of the `kebs-core` `support` package derive standard Scala typeclasses for every type with a `ValueClassLike`. Mix them into an object, and import it:

```scala mdoc:silent
import pl.iterators.kebs.core.support.{EquivSupport, FractionalSupport, IntegralSupport, NumericSupport, PartialOrderingSupport}

object Support extends NumericSupport with IntegralSupport with FractionalSupport with PartialOrderingSupport with EquivSupport
import Support._
```

They provide:
- `Numeric[A]` — when `A` wraps a number (enables `.sum`, `.min`, `.max`, arithmetic)
- `Integral[A]` — integer division, when `A` wraps an `Int`, a `Long` or the like
- `Fractional[A]` — real division, when `A` wraps a `BigDecimal`, a `Double` or the like
- `Ordering[A]` — sorting and comparison (via `Numeric`)
- `PartialOrdering[A]` — partial order derivation
- `Equiv[A]` — equivalence derivation

```scala mdoc:silent
case class Price(amount: BigDecimal) derives ValueClass
// with Support._ in scope:
List(Price(3), Price(1), Price(2)).sorted  // works
List(Price(10), Price(20)).sum             // works
```

```scala mdoc:invisible
assert(List(Price(3), Price(1), Price(2)).sorted == List(Price(1), Price(2), Price(3)))
assert(List(Price(10), Price(20)).sum == Price(30))
```

## How they fit together

Each integration module defines implicit derivation rules like:

```
ValueClassLike[VC, F1]  + Encoder[F1]         → Encoder[VC]
EnumLike[T]                                    → Encoder[T]  (via name)
ValueEnumLike[V, E]                            → Encoder[E]  (via value)
InstanceConverter[Obj, Val] + Encoder[Val]     → Encoder[Obj]
```

The same pattern applies to decoders, column types, unmarshallers, etc. You define your domain types, and Kebs provides the glue.

## Objects of your own

The traits of kebs are mixed into an object of your own, which you import where its implicits are needed. What can be set is a member of that object: [`kebsJsonConfig`](json.md#configuration) and [`kebsEnumNaming`](enums.md#naming-styles), which has a member for [each usage](enums.md#different-names-in-different-places) (JSON, path, query, header, schema, database, configuration). What follows other rules altogether, such as the API of another service, goes into another object.

One object for a service is the simplest. Where you import several into one scope, give each trait to one of them only. The implicits of a trait that two of them have are used from neither on Scala 2, which reports a missing instance, and from the object imported last on Scala 3.
