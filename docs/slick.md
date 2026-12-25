---
sidebar_position: 7
title: Slick
---

# kebs-slick

Automatic column type mappings for Slick.

## Setup

```scala
libraryDependencies += "pl.iterators" %% "kebs-slick" % "@VERSION@"

// optional: add the ones you use
libraryDependencies ++= Seq(
  "pl.iterators" %% "kebs-enumeratum" % "@VERSION@", // Enumeratum enums
  "pl.iterators" %% "kebs-enum"       % "@VERSION@", // Scala 3 enums and scala.Enumeration
  "pl.iterators" %% "kebs-instances"  % "@VERSION@"  // java.time types, UUID, URI, Currency, Locale
)
```

The examples use [slick-pg](https://github.com/tminglei/slick-pg). kebs-slick does not bring it: add it for Postgres arrays and hstore.

## Value class mappings

Instead of writing manual `MappedColumnType.base` for every wrapper type, mix `KebsSlickSupport` into your profile and its traits into the profile's `api`:

```scala mdoc:invisible
import com.github.tminglei.slickpg._
import pl.iterators.kebs.core.macros.CaseClass1ToValueClass
import pl.iterators.kebs.slick.KebsSlickSupport
```

```scala mdoc:silent
import com.github.tminglei.slickpg._
import pl.iterators.kebs.core.macros.CaseClass1ToValueClass
import pl.iterators.kebs.slick.KebsSlickSupport

// with a profile of slick-pg
trait MyPostgresProfile extends ExPostgresProfile with PgArraySupport with KebsSlickSupport {
  override val api: API = new API {}
  trait API extends ExtPostgresAPI with ArrayImplicits
      with KebsBasicImplicits with KebsValueClassLikeImplicits with CaseClass1ToValueClass
}
object MyPostgresProfile extends MyPostgresProfile
```

```scala mdoc:invisible
assert(MyPostgresProfile.api ne null)
```

The profile is a trait, and its object extends it: an object that overrides `api` itself fails when it is initialized, on Scala 2 and 3.

`KebsValueClassLikeImplicits` derives `BaseColumnType[CC]` for every type with a `ValueClassLike`: value classes (here all single-field case classes, through `CaseClass1ToValueClass`) and opaque types. With `ArrayImplicits`, there are `List[CC]` column types for Postgres arrays too. Tagged types have their [own support](tagged.md#slick-support).

### Column extension methods

Wrapped columns automatically get the extension methods of their underlying type:

- `Rep[CC]` where `CC` wraps `String` gets `StringColumnExtensionMethods` (`.toLowerCase`, `.like`, etc.)
- `Rep[CC]` where `CC` wraps a numeric type gets arithmetic and comparison methods
- `Rep[CC]` where `CC` wraps `Boolean` gets `&&`, `||`, etc.

You can also compare a `Rep[CC]` directly against its unwrapped base type without explicit conversion.

## Instance support (java.time, UUID, etc.)

When `kebs-instances` traits are mixed into the API, types with an `InstanceConverter` (e.g. `java.time.YearMonth`, `URI`, `UUID`) also get automatic column types and array support:

```scala mdoc:compile-only
import pl.iterators.kebs.instances.time.YearMonthString

trait MyPostgresProfile extends ExPostgresProfile with PgArraySupport with KebsSlickSupport {
  override val api: API = new API {}
  trait API extends ExtPostgresAPI with ArrayImplicits with KebsBasicImplicits with KebsValueClassLikeImplicits
      with KebsInstanceConverterImplicits with CaseClass1ToValueClass with YearMonthString
}
object MyPostgresProfile extends MyPostgresProfile
```

## Postgres array support

Works automatically for value classes, enums, and instance types:

```scala mdoc:invisible
trait ArrayProfile extends ExPostgresProfile with PgArraySupport with KebsSlickSupport {
  override val api: API = new API {}
  trait API extends ExtPostgresAPI with ArrayImplicits
      with KebsBasicImplicits with KebsValueClassLikeImplicits with CaseClass1ToValueClass
}
object ArrayProfile extends ArrayProfile
import ArrayProfile.api._

case class Institution(value: Long)
case class MarketFinancialProduct(value: String)
assert(implicitly[BaseColumnType[List[Institution]]] ne null)
```

```scala mdoc:compile-only
class ArrayTestTable(tag: Tag)
    extends Table[(Long, List[Institution], Option[List[MarketFinancialProduct]])](tag, "ArrayTest") {
  def id                   = column[Long]("id", O.AutoInc, O.PrimaryKey)
  def institutions         = column[List[Institution]]("institutions")
  def mktFinancialProducts = column[Option[List[MarketFinancialProduct]]]("mktFinancialProducts")
  def *                    = (id, institutions, mktFinancialProducts)
}
```

`Seq` columns (stored as Postgres arrays, like `List`) are also supported. For enums they work out of the box. For value classes and instance types, mix in `KebsSeqImplicits`. It is opt-in because in Scala 3 these instances confuse type inference of slick-pg array extension methods (such as `@>`) on `List` columns.

## Postgres hstore support

Mix in `HStoreImplicits` alongside `KebsSlickSupport` and the appropriate instance traits:

```scala mdoc:compile-only
import pl.iterators.kebs.instances.time.YearMonthString

trait MyPostgresProfile extends ExPostgresProfile with PgHStoreSupport with KebsSlickSupport {
  override val api: APIWithHstore = new APIWithHstore {}
  trait APIWithHstore extends ExtPostgresAPI with HStoreImplicits with KebsBasicImplicits with KebsValueClassLikeImplicits
      with KebsInstanceConverterImplicits with CaseClass1ToValueClass with YearMonthString
}
object MyPostgresProfile extends MyPostgresProfile
```

Hstore columns gain rich query operators: `+>` (get value), `??` (key exists), `?&` (all keys exist), `@>` (contains), `@+` (concatenate), `--` (delete keys), `slice`, and more.

Value classes, instance types, and enums can all be used as hstore map keys and values. Custom types can participate by providing a `ToFromStringForHstore[T]` implicit.

## Enum support

For Enumeratum (Scala 2 & 3):

```scala mdoc:compile-only
import pl.iterators.kebs.enumeratum.{KebsEnumeratum, KebsValueEnumeratum}

trait MyPostgresProfile extends ExPostgresProfile with KebsSlickSupport {
  override val api: API = new API {}
  trait API extends ExtPostgresAPI with KebsBasicImplicits with KebsEnumImplicits with KebsEnumeratum with KebsValueEnumeratum
}
object MyPostgresProfile extends MyPostgresProfile
```

For Scala 3 native enums:

```scala mdoc:compile-only
import pl.iterators.kebs.enums.{KebsEnum, KebsValueEnum}

trait MyPostgresProfile extends ExPostgresProfile with KebsSlickSupport {
  override val api: API = new API {}
  trait API extends ExtPostgresAPI with KebsBasicImplicits with KebsEnumImplicits with KebsEnum with KebsValueEnum
}
object MyPostgresProfile extends MyPostgresProfile
```

### Enum casing strategies

By default, enums are stored using their entry name. For lowercase or uppercase storage, use the casing variants of `KebsEnumImplicits`, also inner traits of `KebsSlickSupport`: `KebsLowercaseEnumImplicits` and `KebsUppercaseEnumImplicits`. Other naming styles: an implicit [`EnumNaming`](enums.md#naming-styles).

Enum types also work as Postgres array column types (`List[MyEnum]`, `Seq[MyEnum]`) and as hstore map keys/values.
