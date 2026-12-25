---
sidebar_position: 17
title: Baklava
---

# kebs-baklava

Integration with [Baklava](https://github.com/theiterators/baklava) for schema and parameter support.

## Setup

```scala
libraryDependencies += "pl.iterators" %% "kebs-baklava" % "@VERSION@"

// optional: add the ones you use
libraryDependencies ++= Seq(
  "pl.iterators" %% "kebs-enumeratum" % "@VERSION@", // Enumeratum enums
  "pl.iterators" %% "kebs-enum"       % "@VERSION@", // Scala 3 enums and scala.Enumeration
  "pl.iterators" %% "kebs-instances"  % "@VERSION@"  // java.time types, UUID, URI, Currency, Locale
)
```

## Usage

Mix the traits you need into an object, and import it where you describe your endpoints:

```scala mdoc:compile-only
import pl.iterators.kebs.baklava.params.KebsBaklavaParams
import pl.iterators.kebs.baklava.params.enums.{KebsBaklavaEnumsParams, KebsBaklavaValueEnumsParams}
import pl.iterators.kebs.baklava.schema.KebsBaklavaSchema
import pl.iterators.kebs.baklava.schema.enums.{KebsBaklavaEnumsSchema, KebsBaklavaValueEnumsSchema}
import pl.iterators.kebs.core.valueclasses.CaseClass1ToValueClass
import pl.iterators.kebs.enumeratum.{KebsEnumeratum, KebsValueEnumeratum}
import pl.iterators.kebs.instances.KebsInstances

object BaklavaInstances extends KebsBaklavaParams with KebsBaklavaSchema with CaseClass1ToValueClass with KebsInstances
    with KebsBaklavaEnumsParams with KebsBaklavaEnumsSchema with KebsEnumeratum
    with KebsBaklavaValueEnumsParams with KebsBaklavaValueEnumsSchema with KebsValueEnumeratum
import BaklavaInstances._
```

`KebsBaklavaParams` gives `ToQueryParam`, `ToPathParam` and `ToHeader`, and `KebsBaklavaSchema` gives `Schema`, for value classes and types with an `InstanceConverter`. The `Enums` and `ValueEnums` traits give the same for enums and value enums. `KebsEnum` and `KebsValueEnum` take the place of `KebsEnumeratum` and `KebsValueEnumeratum` for Scala 3 enums and `scala.Enumeration`.

Or, without an object of your own, import:

```scala mdoc:compile-only
import pl.iterators.kebs.baklava.params._
import pl.iterators.kebs.baklava.params.enums._ // or: enums.uppercase._ or enums.lowercase._
import pl.iterators.kebs.baklava.schema._
import pl.iterators.kebs.baklava.schema.enums._ // or: enums.uppercase._ or enums.lowercase._
import pl.iterators.kebs.core.valueclasses.CaseClass1ToValueClass._
import pl.iterators.kebs.enumeratum._           // or: pl.iterators.kebs.enums._
```

A header value that the value class or the converter rejects, or that is not one of the enum's, is not read: `ToHeader.unapply` returns `None`.

The schema of an opaque type has the `className` of its underlying type.

The schemas of converted types have a `format`: `"date"` for `LocalDate`, `"date-time"` for `Instant` and `ZonedDateTime`, `"uri"` for `URI` and `"uuid"` for `UUID`.

### Enum casing

```scala mdoc:compile-only
import pl.iterators.kebs.baklava.params.enums.uppercase._   // UPPERCASE
import pl.iterators.kebs.baklava.params.enums.lowercase._   // lowercase
import pl.iterators.kebs.baklava.schema.enums.uppercase._
import pl.iterators.kebs.baklava.schema.enums.lowercase._
```

In a class or object of your own, mix in `KebsBaklavaEnumsUppercaseParams`, `KebsBaklavaEnumsUppercaseSchema` or their `Lowercase` counterparts instead of `KebsBaklavaEnumsParams` and `KebsBaklavaEnumsSchema`. For another [naming style](enums.md#naming-styles), override `kebsEnumNaming` there: the parameters and the schemas of one object have the same names.
