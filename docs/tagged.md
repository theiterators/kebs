---
sidebar_position: 4
title: Tagged Types
---

# kebs-tagged

Compile-time type distinctions without runtime overhead, on Scala 2.13 and Scala 3. Only the [`@tagged` annotation](#code-generation-with-tagged) of kebs-tagged-meta is for Scala 2.13 alone; on Scala 3, use [opaque types](opaque.md) for what it generates.

## Setup

```scala
libraryDependencies += "pl.iterators" %% "kebs-tagged" % "@VERSION@"

// for @tagged code generation (Scala 2 only, deprecated)
libraryDependencies += "pl.iterators" %% "kebs-tagged-meta" % "@VERSION@"
scalacOptions += "-Ymacro-annotations"
```

kebs-tagged does not bring Slick or circe: add the one whose support you use.

## Basic tagging

```scala mdoc:silent
import pl.iterators.kebs.tagged._

trait UserIdTag
trait PurchaseIdTag

val userId: Int @@ UserIdTag = 10.taggedWith[UserIdTag]
val purchaseId: Int @@ PurchaseIdTag = 10.@@[PurchaseIdTag]

// Tag all elements in a collection
val userIds: List[Int @@ UserIdTag] = List(10, 15, 20).@@@[UserIdTag]
```

## Stacking tags

You can add additional tags to already-tagged values:

```scala mdoc:invisible
trait ActiveTag
```

```scala mdoc:compile-only
val both: Int @@ (UserIdTag with ActiveTag) = userId.andTaggedWith[ActiveTag]
// or: userId.+@[ActiveTag]

// Inside containers:
val bothList: List[Int @@ (UserIdTag with ActiveTag)] = userIds.andTaggedWithF[ActiveTag] // or: userIds.+@@[ActiveTag]
```

## Mapping tagged values

Transform the underlying value while preserving the tag:

```scala mdoc:compile-only
val doubled: Int @@ UserIdTag = userId.map(_ * 2)
```

## Code generation with @tagged

**kebs-tagged-meta is deprecated in kebs 3.0**, to be removed in a later release. Use value classes, or [opaque types](opaque.md) on Scala 3.

The `@tagged` annotation generates companion objects with constructors, validators, and `ValueClassLike` instances. It is a macro annotation: it works on Scala 2.13 only, and needs a compiler flag there:

```scala
scalacOptions += "-Ymacro-annotations"
```

It can be put on both objects and traits:

```scala
import pl.iterators.kebs.tagged._
import pl.iterators.kebs.tag.meta.tagged

@tagged object Tags {
  trait NameTag
  trait IdTag[+A]
  trait PositiveIntTag

  type Name = String @@ NameTag
  type Id[A] = Int @@ IdTag[A]

  type PositiveInt = Int @@ PositiveIntTag
  object PositiveInt {
    sealed trait Error
    case object Negative extends Error
    case object Zero extends Error
    def validate(i: Int) = if (i == 0) Left(Zero) else if (i < 0) Left(Negative) else Right(i)
  }
}

// Also works on traits (for sharing tag definitions as mixins):
@tagged trait SharedTags {
  trait EmailTag
  type Email = String @@ EmailTag
}
object MyDomain extends SharedTags
```

This generates `apply`, `from` methods, and `ValueClassLike` instances for each tagged type. Types with a `validate` method get validated constructors.

```scala
import Tags._

val name = Name("Someone")             // String @@ NameTag
val right = PositiveInt.from(10)       // Right(10)
val notRight = PositiveInt.from(-10)   // Left(Negative)
val value = PositiveInt(10)            // 10 (throws on invalid input)
```

### Conventions

- Tags must be empty traits (possibly generic)
- Tagged types must be aliases: `type X = SomeType @@ Tag`
- Validation methods must be named `validate`, take a single argument, and return `Either`

## Slick support

```scala mdoc:compile-only
import com.github.tminglei.slickpg.ExPostgresProfile
import pl.iterators.kebs.tagged.slick.KebsTaggedSlickSupport

trait MyProfile extends ExPostgresProfile with KebsTaggedSlickSupport {
  override val api: API = new API {}
  trait API extends ExtPostgresAPI with KebsTaggedImplicits  // inner trait of KebsTaggedSlickSupport
}
object MyProfile extends MyProfile
```

## Circe support

```scala mdoc:compile-only
import pl.iterators.kebs.tagged.circe.KebsTaggedCirce // or: import pl.iterators.kebs.tagged.circe._
```

Provides automatic `Codec` instances for common tagged base types: `String`, `UUID`, `BigDecimal`, `Int`, and `Json`.
