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

Instead of writing a `MappedColumnType.base` for every value class, mix `KebsSlickSupport` into your profile and its traits into the profile's `api`:

```scala mdoc:invisible
import com.github.tminglei.slickpg._
import pl.iterators.kebs.core.valueclasses.CaseClass1ToValueClass
import pl.iterators.kebs.slick.KebsSlickSupport
```

```scala mdoc:silent
import com.github.tminglei.slickpg._
import pl.iterators.kebs.core.valueclasses.CaseClass1ToValueClass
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

Columns of these types get the extension methods of the type inside:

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

Works automatically for value classes, enums, value enums, and instance types:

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

`Seq` columns (stored as Postgres arrays, like `List`) are also supported. For enums and value enums they work out of the box. For value classes and instance types, mix in `KebsSeqImplicits`. It is opt-in because in Scala 3 these instances confuse type inference of slick-pg array extension methods (such as `@>`) on `List` columns.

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

Value classes, instance types, enums, and value enums can all be used as hstore map keys and values. Custom types can participate by providing a `ToFromStringForHstore[T]` implicit.

## Enum support

Two traits switch enums on in the `API` trait, as in [every other module](enums.md#enums-in-a-module): `KebsSlickEnums` stores enums by name, and `KebsSlickValueEnums` stores value enums by value.

For Enumeratum (Scala 2 & 3):

```scala mdoc:compile-only
import pl.iterators.kebs.enumeratum.{KebsEnumeratum, KebsValueEnumeratum}

trait MyPostgresProfile extends ExPostgresProfile with KebsSlickSupport {
  override val api: API = new API {}
  trait API extends ExtPostgresAPI with KebsBasicImplicits with KebsSlickEnums with KebsSlickValueEnums
      with KebsEnumeratum with KebsValueEnumeratum
}
object MyPostgresProfile extends MyPostgresProfile
```

For Scala 3 enums and `scala.Enumeration`:

```scala mdoc:compile-only
import pl.iterators.kebs.enums.{KebsEnum, KebsValueEnum}

trait MyPostgresProfile extends ExPostgresProfile with KebsSlickSupport {
  override val api: API = new API {}
  trait API extends ExtPostgresAPI with KebsBasicImplicits with KebsSlickEnums with KebsSlickValueEnums
      with KebsEnum with KebsValueEnum
}
object MyPostgresProfile extends MyPostgresProfile
```

### Enum casing strategies

By default, enums are stored using their entry name. For [another naming style](enums.md#naming-styles), override `kebsEnumNaming` in the `API` trait, or `kebsDatabaseEnumNaming`, the member for the [database alone](enums.md#different-names-in-different-places):

```scala mdoc:compile-only
import pl.iterators.kebs.core.enums.EnumNaming
import pl.iterators.kebs.enums.KebsEnum

trait SnakeCaseProfile extends ExPostgresProfile with KebsSlickSupport {
  override val api: API = new API {}
  trait API extends ExtPostgresAPI with KebsBasicImplicits with KebsSlickEnums with KebsEnum {
    override def kebsEnumNaming: EnumNaming = EnumNaming.snakeCase // DarkBlue <-> "dark_blue"
  }
}
```

[One enum that is named differently](enums.md#one-enum-that-is-named-differently) gets a column type of its own in the `API` trait, made with `namedEnumColumn`. `namedEnumListColumn` and `namedEnumSeqColumn` make those of its arrays, and `namedEnumToFromStringForHstore` the one for hstore.

### Value enums

Value enums (entries with a typed `.value`) are stored by their value, so the naming does not affect them.

A Scala 3 enum with a value is also a plain enum where both `KebsEnum` and `KebsValueEnum` are in scope. With both traits of slick, its value is stored in every column: ordinary, `List`, `Seq` and hstore. With `KebsSlickEnums` alone, or without `KebsValueEnum`, its name is stored.

`KebsEnumImplicits`, the one trait of kebs 2, still works and is [deprecated](migration-3.0.md#slick-two-enum-traits): it stores the value of such an enum in ordinary and hstore columns, and its name in `List` and `Seq` columns. The deprecated `KebsLowercaseEnumImplicits` and `KebsUppercaseEnumImplicits` [store its name everywhere](migration-3.0.md#the-presets-are-deprecated).

Enums and value enums also work as Postgres array column types (`List[MyEnum]`, `Seq[MyEnum]`) and as hstore map keys/values. With `ArrayImplicits`, slick-pg's array operators work on these columns:

```scala mdoc:invisible
trait EnumArrayProfile extends ExPostgresProfile with PgArraySupport with KebsSlickSupport {
  override val api: API = new API {}
  trait API extends ExtPostgresAPI with ArrayImplicits with KebsBasicImplicits with KebsSlickEnums with KebsSlickValueEnums
      with pl.iterators.kebs.enums.KebsEnum with pl.iterators.kebs.enums.KebsValueEnum
}
object EnumArrayProfile extends EnumArrayProfile
object Weekday          extends Enumeration { val Monday, Tuesday = Value }
{
  import EnumArrayProfile.api._
  assert(implicitly[BaseColumnType[Weekday.Value]] ne null)
}
```

```scala mdoc:silent
enum Color { case Red, Green }

object Paints {
  import EnumArrayProfile.api._

  class Paints(tag: Tag) extends Table[List[Color]](tag, "paints") {
    def colors = column[List[Color]]("colors")
    def *      = colors
  }

  def having(colors: List[Color]) = TableQuery[Paints].filter(_.colors @> colors).result
}
```

```scala mdoc:invisible
assert(Paints.having(List(Color.Red)).statements.head.endsWith("""where "colors" @> '{Red}'"""))
```
