---
sidebar_position: 17
title: Baklava
---

# kebs-baklava

Integration with [Baklava](https://github.com/theiterators/baklava) for schema and parameter support.

## Setup

```scala
libraryDependencies += "pl.iterators" %% "kebs-baklava" % "@VERSION@"

// optional: java.time types, UUID, URI, Currency, Locale
libraryDependencies += "pl.iterators" %% "kebs-instances" % "@VERSION@"
```

## Usage

Mix the traits you need into an object, and import it where you describe your endpoints:

```scala mdoc:compile-only
import pl.iterators.kebs.baklava.KebsBaklava
import pl.iterators.kebs.baklava.enums.{KebsBaklavaEnums, KebsBaklavaValueEnums}
import pl.iterators.kebs.core.valueclasses.CaseClass1ToValueClass
import pl.iterators.kebs.instances.KebsInstances

object BaklavaInstances extends KebsBaklava with KebsBaklavaEnums with KebsBaklavaValueEnums
    with CaseClass1ToValueClass with KebsInstances
import BaklavaInstances._
```

`KebsBaklava` gives `ToQueryParam`, `ToPathParam`, `ToHeader` and `Schema` for value classes and types with an `InstanceConverter`. `KebsBaklavaEnums` and `KebsBaklavaValueEnums` give the same for enums and value enums, [as in every module](enums.md#enums-in-a-module).

Each of the three is two traits, one for parameters and one for schemas, for where you want one without the other: `params.KebsBaklavaParams` and `schema.KebsBaklavaSchema`, `params.enums.KebsBaklavaEnumsParams` and `schema.enums.KebsBaklavaEnumsSchema`, `params.enums.KebsBaklavaValueEnumsParams` and `schema.enums.KebsBaklavaValueEnumsSchema`.

A header value that the value class or the converter rejects, or that is not one of the enum's, is not read: `ToHeader.unapply` returns `None`.

The schema of an opaque type has the `className` of its underlying type.

The schemas of converted types have a `format`: `"date"` for `LocalDate`, `"date-time"` for `Instant` and `ZonedDateTime`, `"uri"` for `URI` and `"uuid"` for `UUID`.

### Enum casing

For another [naming style](enums.md#naming-styles), override `kebsEnumNaming` in the object: its parameters and its schemas have the same names. Path parameters, query parameters, headers and the schema each have a [member of their own](enums.md#different-names-in-different-places) too (`kebsPathEnumNaming`, `kebsQueryEnumNaming`, `kebsHeaderEnumNaming`, `kebsSchemaEnumNaming`). Those for path and query parameters are the ones that the traits of the routes read, too. A type has one schema: a parameter that is named differently needs [one of its own](enums.md#different-names-in-different-places).

[One enum that is named differently](enums.md#one-enum-that-is-named-differently) gets instances of its own, made with `namedEnumQueryParam`, `namedEnumPathParam`, `namedEnumHeader` and `namedEnumSchema`.

`KebsBaklavaEnumsParams` is three traits: `KebsBaklavaEnumsPathParams`, `KebsBaklavaEnumsQueryParams` and `KebsBaklavaEnumsHeaders`. Mix them into objects of their own where one of the three is [named differently](enums.md#different-names-in-different-places).
