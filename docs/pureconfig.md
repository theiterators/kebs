---
sidebar_position: 15
title: PureConfig
---

# kebs-pureconfig

```scala mdoc:invisible
import pl.iterators.kebs.core.valueclasses.{CaseClass1ToValueClass, ValueClass}
import pl.iterators.kebs.pureconfig.KebsPureConfig
import pl.iterators.kebs.pureconfig.enums.{KebsPureConfigEnums, KebsPureConfigValueEnums}
import pureconfig.{ConfigReader, ConfigSource}

enum Mode { case Fast, Safe }
```

PureConfig `ConfigReader` / `ConfigWriter` instances.

## Setup

```scala
libraryDependencies += "pl.iterators" %% "kebs-pureconfig" % "@VERSION@"

// optional: java.time types, UUID, URI, Currency, Locale
libraryDependencies += "pl.iterators" %% "kebs-instances" % "@VERSION@"
```

## Usage

Mix `KebsPureConfig` into an object of your own, with the traits for what your configuration has, and import it where the readers of your configuration classes are derived:

```scala mdoc:compile-only
// enum Mode { case Fast, Safe }
object Conf extends KebsPureConfig with KebsPureConfigEnums
import Conf._

final case class Port(number: Int) derives ValueClass
final case class Settings(mode: Mode, port: Port, retries: Int) derives ConfigReader

val settings = ConfigSource.string("mode = fast, port = 8080, retries = 3").load[Settings] // Right(Settings(Fast, Port(8080), 3))
```

```scala mdoc:invisible
object UsageChecks {
  object Conf extends KebsPureConfig with KebsPureConfigEnums
  import Conf._
  final case class Port(number: Int) derives ValueClass
  final case class Settings(mode: Mode, port: Port, retries: Int) derives ConfigReader
}
assert(
  ConfigSource.string("mode = fast, port = 8080, retries = 3").load[UsageChecks.Settings] ==
    Right(UsageChecks.Settings(Mode.Fast, UsageChecks.Port(8080), 3))
)
```

On Scala 2 the reader is derived with `deriveReader` or `pureconfig.generic.auto._` of pureconfig-generic, in the same scope.

There are readers and writers of:

- value classes, the case classes with one field that are [marked](core-concepts.md#valueclasslikevc-f1), as the wrapped value
- types with an `InstanceConverter` (see [instances](instances.md))
- enums, with `KebsPureConfigEnums`, and value enums, with `KebsPureConfigValueEnums`, [as in every module](enums.md#enums-in-a-module); without its trait an enum [does not compile](#an-enum-without-the-enum-trait). [`kebsEnumNaming`](enums.md#naming-styles) of the object sets the names, or `kebsConfigEnumNaming` for configuration alone, and `namedEnumReader` and `namedEnumWriter` make those of [one enum that is named differently](enums.md#one-enum-that-is-named-differently)

```scala mdoc:compile-only
import pl.iterators.kebs.instances.UtilInstances

object Conf extends KebsPureConfig with KebsPureConfigEnums with KebsPureConfigValueEnums with UtilInstances
```

## Where the object goes

PureConfig derives the reader of a class where the class is declared (`derives`, `deriveReader`) or where it is loaded (`pureconfig.generic.auto._`). Kebs' instances have to be in scope there. Configuration classes have no base trait to take them from, as the routes of a server have, so one of these puts them in scope:

**An import** in every file with configuration classes, as above.

**The package.** With the configuration classes in a package of their own, its package object has the instances and no file needs an import:

```scala
package com.example

package object config extends KebsPureConfig with KebsPureConfigEnums
```

On Scala 3, an export in one file of the package does the same:

```scala
package com.example.config

export Conf.*
```

`export Conf.given` is not enough: kebs' instances are implicits, and it leaves them out.

**The companion.** The companion of a configuration class extends a trait with what you chose, wherever the class is:

```scala mdoc:compile-only
trait Conventions extends KebsPureConfig with KebsPureConfigEnums

final case class Settings(mode: Mode, retries: Int) derives ConfigReader
object Settings extends Conventions
```

```scala mdoc:invisible
object CompanionChecks {
  trait Conventions extends KebsPureConfig with KebsPureConfigEnums
  final case class Settings(mode: Mode, retries: Int) derives ConfigReader
  object Settings extends Conventions
}
assert(ConfigSource.string("mode = safe, retries = 1").load[CompanionChecks.Settings] == Right(CompanionChecks.Settings(Mode.Safe, 1)))
```

## What to watch for

### A class with one field

`CaseClass1ToValueClass` makes a value class of every case class with one field, wherever it is in scope. In a configuration, that is also a section with one key:

```scala mdoc:compile-only
object Conf extends KebsPureConfig with CaseClass1ToValueClass
import Conf._

final case class Disk(root: String) derives ConfigReader
final case class Storage(disk: Disk, replicas: Int) derives ConfigReader

val section = ConfigSource.string("disk { root = x }, replicas = 2").load[Storage] // Left: disk has to be a string
val bare    = ConfigSource.string("disk = x, replicas = 2").load[Storage]          // Right(Storage(Disk(x), 2))
```

```scala mdoc:invisible
object OneFieldChecks {
  object Conf extends KebsPureConfig with CaseClass1ToValueClass
  import Conf._
  final case class Disk(root: String) derives ConfigReader
  final case class Storage(disk: Disk, replicas: Int) derives ConfigReader
}
assert(ConfigSource.string("disk { root = x }, replicas = 2").load[OneFieldChecks.Storage].isLeft)
assert(
  ConfigSource.string("disk = x, replicas = 2").load[OneFieldChecks.Storage] ==
    Right(OneFieldChecks.Storage(OneFieldChecks.Disk("x"), 2))
)
```

The reader of `Disk` does not help: an imported instance is found before one in a companion. Leave `CaseClass1ToValueClass` out of the object for the configuration and mark the value classes one by one, with `derives ValueClass` on Scala 3 or an implicit `ValueClass.derived` in the companion, as `Port` is in the first example.

### An enum without the enum trait

PureConfig derives a reader for every sealed hierarchy, and an enum is one: left to PureConfig it is read from `mode { type = fast }` where you meant `mode = fast`. So where `KebsPureConfig` is in scope, an enum without `KebsPureConfigEnums` does not compile, and neither does a value enum without `KebsPureConfigValueEnums`:

```scala
object Conf extends KebsPureConfig
import Conf._

final case class Settings(mode: Mode) derives ConfigReader
```

```
No ConfigReader of the enum com.example.Mode in scope or in its companion: mix in KebsPureConfigEnums to read it by its name, or KebsPureConfigValueEnums if it is a value enum, or import from an object that does, or define or import an implicit ConfigReader of it
```

Of the enums of a class, the first without a reader is reported; the next shows once that one is dealt with.

A reader of your own is left alone: one in the companion of the enum, one in scope where the class is derived, and those of pureconfig-enumeratum (`import pureconfig.module.enumeratum._`). That is also how an enum stays PureConfig's sealed hierarchy. Give it a derived reader:

```scala mdoc:compile-only
object Conf extends KebsPureConfig
import Conf._

given ConfigReader[Mode] = ConfigReader.derived

final case class Settings(mode: Mode) derives ConfigReader

val name    = ConfigSource.string("mode = fast").load[Settings]          // Left
val section = ConfigSource.string("mode { type = fast }").load[Settings] // Right(Settings(Fast))
```

```scala mdoc:invisible
object OwnEnumReaderChecks {
  object Conf extends KebsPureConfig
  import Conf._
  given ConfigReader[Mode] = ConfigReader.derived
  final case class Settings(mode: Mode) derives ConfigReader
}
assert(ConfigSource.string("mode = fast").load[OwnEnumReaderChecks.Settings].isLeft)
assert(ConfigSource.string("mode { type = fast }").load[OwnEnumReaderChecks.Settings] == Right(OwnEnumReaderChecks.Settings(Mode.Fast)))
```

On Scala 2 that reader is `implicit val mode: ConfigReader[Mode] = deriveReader[Mode]`, with `pureconfig.generic.auto._` in scope for the readers of its cases.

Two things are different on Scala 2:

- For a field of a class whose reader is derived, the text does not name the enum: "No ConfigReader or ConfigWriter of an enum in scope or in its companion: mix in KebsPureConfigEnums to read and write it by its name, or KebsPureConfigValueEnums if it is a value enum, or import from an object that does, or define or import an implicit ConfigReader or ConfigWriter of it". shapeless types again the code it finds, as it does [in JSON](enums.md#enums-in-a-module).
- Two imported objects that both extend `KebsPureConfig` hide each other's implicits, this error among them: with `pureconfig.generic.auto._` the enum is PureConfig's sealed hierarchy then, and nothing is reported. Import one object.
