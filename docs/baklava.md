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

```scala mdoc:compile-only
import pl.iterators.kebs.baklava.params.KebsBaklavaParams
import pl.iterators.kebs.baklava.schema.KebsBaklavaSchema
import pl.iterators.kebs.baklava.params.enums.KebsBaklavaEnumsParams
import pl.iterators.kebs.baklava.schema.enums.KebsBaklavaEnumsSchema
```

Supports value classes, instance converter types, enums, and value enums. For value enum params/schema, use `KebsBaklavaValueEnumsParams` / `KebsBaklavaValueEnumsSchema`.

A header value that the value class or the converter rejects, or that is not one of the enum's, is not read: `ToHeader.unapply` returns `None`.

The schema of an opaque type has the `className` of its underlying type.

### Enum casing

```scala mdoc:compile-only
import pl.iterators.kebs.baklava.params.enums.uppercase._   // UPPERCASE
import pl.iterators.kebs.baklava.params.enums.lowercase._   // lowercase
import pl.iterators.kebs.baklava.schema.enums.uppercase._
import pl.iterators.kebs.baklava.schema.enums.lowercase._
```

In a class or object of your own, mix in `KebsBaklavaEnumsUppercaseParams`, `KebsBaklavaEnumsUppercaseSchema` or their `Lowercase` counterparts instead of `KebsBaklavaEnumsParams` and `KebsBaklavaEnumsSchema`.

Types with an `InstanceConverter` also get format-aware schema derivation (e.g. `"date"`, `"date-time"`, `"uri"`, `"uuid"` JSON Schema formats).
