---
sidebar_position: 1
title: Introduction to Kebs
description: Kebs derives JSON codecs, database mappings and HTTP parameter readers for your own Scala types at compile time.
---
## Kebs
##### Scala library to eliminate boilerplate
[![Maven Central](https://img.shields.io/maven-central/v/pl.iterators/kebs-core_2.13.svg)](https://central.sonatype.com/artifact/pl.iterators/kebs-core_2.13)
[![GitHub license](https://img.shields.io/badge/license-MIT-blue.svg)](https://raw.githubusercontent.com/theiterators/kebs/master/COPYING)
[![Build Status](https://github.com/theiterators/kebs/actions/workflows/ci.yml/badge.svg?branch=master)](https://github.com/theiterators/kebs/actions/workflows/ci.yml?query=branch%3Amaster)

![logo](https://raw.githubusercontent.com/theiterators/kebs/master/logo.png)

A library maintained by [Iterators](https://www.iteratorshq.com).

Kebs derives typeclass instances (JSON codecs, database column mappings, HTTP unmarshallers and so on) for your own types at compile time, so you don't have to write them by hand.

## An example

Take two types that wrap a `String`, and circe. By hand, each type needs an encoder:

```scala mdoc:compile-only
import io.circe.Encoder
import io.circe.syntax._

case class UserId(value: String)
case class Email(value: String)
case class User(id: UserId, email: Email)

implicit val userIdEncoder: Encoder[UserId] = Encoder[String].contramap(_.value)
implicit val emailEncoder: Encoder[Email]   = Encoder[String].contramap(_.value)
implicit val userEncoder: Encoder[User]     = Encoder.forProduct2("id", "email")(user => (user.id, user.email))

val json = User(UserId("u1"), Email("ann@example.com")).asJson.noSpaces // {"id":"u1","email":"ann@example.com"}
```

With kebs, you mix two traits into an object and import it:

```scala mdoc:silent
import io.circe.syntax._
import pl.iterators.kebs.circe.KebsCirce
import pl.iterators.kebs.core.valueclasses.CaseClass1ToValueClass

case class UserId(value: String)
case class Email(value: String)
case class User(id: UserId, email: Email)

object Protocol extends KebsCirce with CaseClass1ToValueClass
import Protocol._

val json = User(UserId("u1"), Email("ann@example.com")).asJson.noSpaces // {"id":"u1","email":"ann@example.com"}
```

```scala mdoc:invisible
assert(json == """{"id":"u1","email":"ann@example.com"}""")
assert(io.circe.parser.decode[User](json) == Right(User(UserId("u1"), Email("ann@example.com"))))
```

```scala mdoc:reset:invisible
import io.circe.syntax._
import pl.iterators.kebs.circe.KebsCirce

case class UserId(value: String)
case class User(id: UserId)

object Unmarked extends KebsCirce
import Unmarked._
assert(User(UserId("u1")).asJson.noSpaces == """{"id":{"value":"u1"}}""")
```

`KebsCirce` derives the encoders and decoders. `CaseClass1ToValueClass` makes kebs treat every single-field case class as the value inside it. Without it, `id` is written as `{"value":"u1"}`. You can also [mark types one by one](core-concepts.md#valueclasslikevc-f1).

The other modules read the same mark: [kebs-slick](slick.md) maps a `UserId` to a `String` column, [kebs-pekko-http](pekko-http.md) reads one from a path or a query parameter, and so on.

## Install

Add the modules you need. For the example above:

```scala
libraryDependencies += "pl.iterators" %% "kebs-circe" % "@VERSION@"
```

An integration module, such as kebs-circe, brings kebs-core but no other kebs module. The Setup section of each page lists the ones its examples use. On Scala.js and Scala Native, write `%%%` instead of `%%`; the [table of modules](https://github.com/theiterators/kebs#available-modules) says which ones are published for them.

Kebs 3 supports Scala 2.13 and Scala 3.9 or newer, on JDK 17 or newer. Kebs 2 is on the `series/2.x` branch.

Releases of 3.x are binary compatible with 3.0.0, checked by MiMa. That includes the code the macros generate in your classes: it calls kebs' own runtime, never [hearth](https://github.com/kubuszok/hearth), the library the macros are written with. Hearth is an ordinary dependency of kebs, so it is on your runtime classpath too, but only the compiler uses it.

## Next

- [Core concepts](core-concepts.md): the four typeclasses behind every module, and how to mark value classes
- [JSON derivation](json.md): what the four JSON modules derive, and how to configure it
- [Enums](enums.md), and [converters](instances.md) for `java.time` types, `UUID` and others
- the page of the library you use, such as [Slick](slick.md), [circe](circe.md), [Pekko HTTP](pekko-http.md) or [http4s](http4s.md)
- coming from kebs 2, the [migration guide](migration-3.0.md)
