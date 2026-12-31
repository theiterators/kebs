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

```scala mdoc:compile-only
import pl.iterators.kebs.doobie._
import pl.iterators.kebs.doobie.enums._
import pl.iterators.kebs.core.valueclasses.CaseClass1ToValueClass._
import pl.iterators.kebs.enumeratum._ // or pl.iterators.kebs.enums._ for Scala 3 enums and scala.Enumeration
import pl.iterators.kebs.instances.KebsInstances._
```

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

### Enum casing strategies

The default `import pl.iterators.kebs.doobie.enums._` stores enums by their entry name. For case-normalized storage:

```scala mdoc:compile-only
import pl.iterators.kebs.doobie.enums.uppercase._  // stores as UPPERCASE
import pl.iterators.kebs.doobie.enums.lowercase._  // stores as lowercase
```

For other naming styles, mix the traits in and override [`kebsEnumNaming`](enums.md#naming-styles), as below.

### Value enums

Value enums (entries with a typed `.value`) are supported via `KebsDoobieValueEnums`, which is included in the `enums` package object.

### Mixin style

Instead of wildcard imports, you can mix traits directly:

```scala mdoc:compile-only
import pl.iterators.kebs.doobie.KebsDoobie
import pl.iterators.kebs.doobie.enums.{KebsDoobieEnums, KebsDoobieValueEnums}

class MyRepo extends KebsDoobie with KebsDoobieEnums with KebsDoobieValueEnums
```

`KebsDoobieEnumsUppercase` and `KebsDoobieEnumsLowercase` are `KebsDoobieEnums` with upper and lower case set. For another naming style, override `kebsEnumNaming`:

```scala mdoc:compile-only
import pl.iterators.kebs.core.enums.EnumNaming
import pl.iterators.kebs.doobie.KebsDoobie
import pl.iterators.kebs.doobie.enums.{KebsDoobieEnums, KebsDoobieValueEnums}

class MyRepo extends KebsDoobie with KebsDoobieEnums with KebsDoobieValueEnums {
  override def kebsEnumNaming: EnumNaming = EnumNaming.snakeCase // DarkBlue <-> "dark_blue"
}
```
