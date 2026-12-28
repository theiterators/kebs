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

Mix `KebsPureConfig` into the object that loads your configuration, or into one that you import there:

```scala mdoc:compile-only
import pl.iterators.kebs.pureconfig.KebsPureConfig

object MyConf extends KebsPureConfig with CaseClass1ToValueClass {
  // ConfigReader[MyValueClass] and ConfigWriter[MyValueClass] are now available
}
```

Besides value classes, there are readers and writers of:

- types with an `InstanceConverter` (see [instances](instances.md))
- enums, with `KebsPureConfigEnums`, and value enums, with `KebsPureConfigValueEnums`, [as in every module](enums.md#enums-in-a-module). [`kebsEnumNaming`](enums.md#naming-styles) of the object sets the names, or `kebsConfigEnumNaming` for configuration alone, and `namedEnumReader` and `namedEnumWriter` make those of [one enum that is named differently](enums.md#one-enum-that-is-named-differently)

```scala mdoc:compile-only
import pl.iterators.kebs.enumeratum.{KebsEnumeratum, KebsValueEnumeratum}
import pl.iterators.kebs.instances.UtilInstances
import pl.iterators.kebs.pureconfig.enums.{KebsPureConfigEnums, KebsPureConfigValueEnums}

object MyConf extends KebsPureConfig with KebsPureConfigEnums with KebsPureConfigValueEnums
    with KebsEnumeratum with KebsValueEnumeratum with UtilInstances
```
