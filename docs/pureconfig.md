---
sidebar_position: 15
title: PureConfig
---

# kebs-pureconfig

```scala mdoc:invisible
import pl.iterators.kebs.core.valueclasses.CaseClass1ToValueClass
import pl.iterators.kebs.pureconfig.KebsPureConfig
```

PureConfig `ConfigReader` / `ConfigWriter` instances.

## Setup

```scala
libraryDependencies += "pl.iterators" %% "kebs-pureconfig" % "@VERSION@"

// optional: add the ones you use
libraryDependencies ++= Seq(
  "pl.iterators" %% "kebs-enumeratum" % "@VERSION@", // Enumeratum enums
  "pl.iterators" %% "kebs-enum"       % "@VERSION@", // Scala 3 enums and scala.Enumeration
  "pl.iterators" %% "kebs-instances"  % "@VERSION@"  // java.time types, UUID, URI, Currency, Locale
)
```

## Usage

```scala mdoc:compile-only
import pl.iterators.kebs.pureconfig._
import pl.iterators.kebs.core.valueclasses.CaseClass1ToValueClass._
```

Or as a mixin:

```scala mdoc:compile-only
import pl.iterators.kebs.pureconfig.KebsPureConfig

object MyConf extends KebsPureConfig with CaseClass1ToValueClass {
  // ConfigReader[MyValueClass] and ConfigWriter[MyValueClass] are now available
}
```

Besides value classes, there are readers and writers of:

- types with an `InstanceConverter` (see [instances](instances.md))
- enums and value enums (see [enums](enums.md)); [`kebsEnumNaming`](enums.md#naming-styles) of the object with `KebsPureConfig` sets the names

```scala mdoc:compile-only
import pl.iterators.kebs.enumeratum.{KebsEnumeratum, KebsValueEnumeratum}
import pl.iterators.kebs.instances.UtilInstances

object MyConf extends KebsPureConfig with KebsEnumeratum with KebsValueEnumeratum with UtilInstances
```
