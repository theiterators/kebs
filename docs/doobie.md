---
sidebar_position: 8
title: Doobie
---

# kebs-doobie

For doobie 1.0.0-RC14 (organization `org.typelevel`, package `org.typelevel.doobie`).

Automatic `Meta` / `Get` / `Put` instances for Doobie.

## Setup

```scala
libraryDependencies += "pl.iterators" %% "kebs-doobie" % "@VERSION@"

// optional: add the ones you use
libraryDependencies ++= Seq(
  "pl.iterators" %% "kebs-enumeratum" % "@VERSION@", // Enumeratum enums
  "pl.iterators" %% "kebs-enum"       % "@VERSION@", // Scala 3 enums and scala.Enumeration
  "pl.iterators" %% "kebs-instances"  % "@VERSION@"  // java.time types, UUID, URI, Currency, Locale
)
```

## Usage

Mix the traits you need into the class that holds your queries, or into an object that you import there:

```scala mdoc:compile-only
import pl.iterators.kebs.core.valueclasses.CaseClass1ToValueClass
import pl.iterators.kebs.doobie.KebsDoobie
import pl.iterators.kebs.doobie.enums.{KebsDoobieEnums, KebsDoobieValueEnums}
import pl.iterators.kebs.enumeratum.{KebsEnumeratum, KebsValueEnumeratum}
import pl.iterators.kebs.instances.KebsInstances

class MyRepo extends KebsDoobie with KebsDoobieEnums with KebsDoobieValueEnums
    with CaseClass1ToValueClass with KebsEnumeratum with KebsValueEnumeratum with KebsInstances
```

`KebsEnum` and `KebsValueEnum` take the place of `KebsEnumeratum` and `KebsValueEnumeratum` for Scala 3 enums and `scala.Enumeration`.

This provides Doobie `Meta` instances for:
- Types with a `ValueClassLike` (value classes, opaque types, tagged types declared with [`@tagged`](tagged.md#code-generation-with-tagged))
- Types with an `InstanceConverter` (e.g. `UUID`, `java.time` types via `kebs-instances`)
- Enumeratum enums (Scala 2 & 3)
- Scala 3 enums and `scala.Enumeration`

A value that a value class or a converter rejects, and an unknown enum name or value, is doobie's `InvalidValue`, with the reason.

### Array and collection support

In addition to scalar `Meta[A]`, kebs-doobie also derives:
- `Meta[Array[A]]` — for Postgres array columns
- `Meta[Array[Option[A]]]` — for arrays of nullable elements

Via Doobie's own machinery, this also enables `List[A]`, `Vector[A]`, etc.

### Enum names

`KebsDoobieEnums` stores an enum by the name of its entry. For another [naming style](enums.md#naming-styles), override `kebsEnumNaming`, or `kebsDatabaseEnumNaming` where the object names [other usages](enums.md#different-names-in-different-places) too:

```scala mdoc:compile-only
import pl.iterators.kebs.core.enums.EnumNaming
import pl.iterators.kebs.doobie.KebsDoobie
import pl.iterators.kebs.doobie.enums.{KebsDoobieEnums, KebsDoobieValueEnums}

class MyRepo extends KebsDoobie with KebsDoobieEnums with KebsDoobieValueEnums {
  override def kebsEnumNaming: EnumNaming = EnumNaming.snakeCase // DarkBlue <-> "dark_blue"
}
```

[One enum that is named differently](enums.md#one-enum-that-is-named-differently) gets a `Meta` of its own, made with `namedEnumMeta`; `namedEnumArrayMeta` and `namedEnumOptionArrayMeta` make those of its arrays.

### Value enums

With `KebsDoobieValueEnums`, a value enum (its entries have a typed `value`) is stored by that value.
