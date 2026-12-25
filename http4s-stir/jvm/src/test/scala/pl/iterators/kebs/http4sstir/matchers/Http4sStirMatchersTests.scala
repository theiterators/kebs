package pl.iterators.kebs.http4sstir.matchers

import org.http4s.Status
import pl.iterators.stir.server.{Directives, Route}
import pl.iterators.stir.testkit.{RouteTestTimeout, ScalatestRouteTest}
import org.scalatest.concurrent.ScalaFutures
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.circe.{KebsEnumForTests, KebsValueEnumForTests}
import pl.iterators.kebs.core.valueclasses.CaseClass1ToValueClass
import pl.iterators.kebs.http.HttpTags._
import pl.iterators.kebs.instances.net.URIString
import pl.iterators.kebs.instances.time.{DayOfWeekInt, ZonedDateTimeString}
import pl.iterators.kebs.instances.time.mixins.InstantEpochMilliLong
import pl.iterators.kebs.testkit.enums._
import pl.iterators.kebs.testkit.http._
import pl.iterators.kebs.testkit.validation.Positive

import scala.concurrent.duration._
import java.net.URI
import java.time.{DayOfWeek, Instant, ZonedDateTime}

class Http4sStirMatchersTests
    extends AnyFunSuite
    with Matchers
    with Directives
    with ScalatestRouteTest
    with ScalaFutures
    with ZonedDateTimeString
    with DayOfWeekInt
    with InstantEpochMilliLong
    with URIString
    with KebsEnumForTests
    with KebsValueEnumForTests
    with CaseClass1ToValueClass {
  // the first request of a suite can take over the 1s default on a cold CI JVM
  implicit val routeTestTimeout: RouteTestTimeout = RouteTestTimeout(5.seconds)

  implicit def runtime: cats.effect.unsafe.IORuntime = cats.effect.unsafe.IORuntime.global

  test("a type with an InstanceConverter has no ValueClassLike") {
    import pl.iterators.kebs.core.valueclasses.ValueClassLike

    "implicitly[ValueClassLike[DayOfWeek, Int]]" shouldNot typeCheck
    "implicitly[ValueClassLike[Int, DayOfWeek]]" shouldNot typeCheck
    "implicitly[ValueClassLike[Instant, Long]]" shouldNot typeCheck
    "implicitly[ValueClassLike[Long, Instant]]" shouldNot typeCheck
    "implicitly[ValueClassLike[URI, String]]" shouldNot typeCheck
    "implicitly[ValueClassLike[String, URI]]" shouldNot typeCheck
  }

  test("a path segment becomes a ZonedDateTime") {
    val testRoute = path("test" / Segment.to[ZonedDateTime]) { zdt =>
      complete(zdt.toString)
    }
    Get("/test/2011-12-03T10:15:30+01:00") ~> testRoute ~> check {
      responseAs[String] shouldEqual "2011-12-03T10:15:30+01:00"
    }
  }

  test("an Int in a path becomes a DayOfWeek") {
    val testRoute = path("test" / IntNumber.to[DayOfWeek]) { dayOfWeek =>
      complete(dayOfWeek.getValue.toString)
    }
    Get("/test/1") ~> testRoute ~> check {
      responseAs[String] shouldEqual "1"
    }
  }

  test("a Long in a path becomes an Instant") {
    val testRoute = path("test" / LongNumber.to[Instant]) { instant =>
      complete(instant.toEpochMilli.toString)
    }
    Get("/test/1621258399") ~> testRoute ~> check {
      responseAs[String] shouldEqual "1621258399"
    }
  }
  test("a Double in a path becomes a tagged Double") {
    val testRoute = path("test" / DoubleNumber.as[TestDouble]) { test =>
      complete(test.toString)
    }
    Get("/test/1.23") ~> testRoute ~> check {
      responseAs[String] shouldEqual "1.23"
    }
  }

  test("a Long in a path becomes a tagged Long") {
    val testRoute = path("test" / LongNumber.as[Id]) { id =>
      complete(id.toString)
    }
    Get("/test/123456") ~> testRoute ~> check {
      responseAs[String] shouldEqual "123456"
    }
  }

  test("a UUID in a path becomes a tagged UUID") {
    val testRoute = path("test" / JavaUUID.as[TestId]) { id =>
      complete(id.toString)
    }
    Get("/test/ce7a7cf1-8c00-49a9-a963-9fd119dd0642") ~> testRoute ~> check {
      responseAs[String] shouldEqual "ce7a7cf1-8c00-49a9-a963-9fd119dd0642"
    }
  }

  test("a path segment becomes an enum entry") {
    val testRoute = path("test" / Segment.asEnum[Greeting]) { greeting =>
      complete(greeting.toString)
    }
    Get("/test/hello") ~> testRoute ~> check {
      responseAs[String] shouldEqual "Hello"
    }
  }

  test("a path segment becomes a value class") {
    val testRoute = path("test" / Segment.as[S]) { item =>
      complete(item.toString)
    }
    Get("/test/check") ~> testRoute ~> check {
      responseAs[String] shouldEqual "S(check)"
    }
  }

  test("an Int in a path becomes a value enum entry") {
    val testRoute = path("test" / IntNumber.asValueEnum[LibraryItem]) { item =>
      complete(item.toString)
    }
    Get("/test/1") ~> testRoute ~> check {
      responseAs[String] shouldEqual "Book"
    }
  }

  test("a path segment becomes a URI, and that a tagged URI") {
    val testRoute = path("test" / Segment.to[URI].as[TestTaggedUri]) { id =>
      complete(id.toString)
    }
    Get("/test/ce7a7cf1-8c00-49a9-a963-9fd119dd0642") ~> testRoute ~> check {
      responseAs[String] shouldEqual "ce7a7cf1-8c00-49a9-a963-9fd119dd0642"
    }
  }

  test("a value that is not one of the enum does not match") {
    val testRoute = path("test" / Segment.asEnum[Greeting])(greeting => complete(greeting.toString)) ~
      path("test" / Segment)(other => complete(s"other $other"))
    Get("/test/nope") ~> testRoute ~> check {
      responseAs[String] shouldEqual "other nope"
    }
    Get("/test/nope") ~> Route.seal(path("test" / Segment.asEnum[Greeting])(greeting => complete(greeting.toString))) ~> check {
      status shouldEqual Status.NotFound
    }
  }

  test("a value that is not one of the value enum does not match") {
    val testRoute = path("test" / IntNumber.asValueEnum[LibraryItem])(item => complete(item.toString)) ~
      path("test" / Segment)(other => complete(s"other $other"))
    Get("/test/9") ~> testRoute ~> check {
      responseAs[String] shouldEqual "other 9"
    }
  }

  test("a value that a value class rejects does not match") {
    val testRoute = path("test" / IntNumber.as[Positive])(positive => complete(positive.toString)) ~
      path("test" / Segment)(other => complete(s"other $other"))
    Get("/test/1") ~> testRoute ~> check {
      responseAs[String] shouldEqual "Positive(1)"
    }
    Get("/test/0") ~> testRoute ~> check {
      responseAs[String] shouldEqual "other 0"
    }
  }

  test("a value that an InstanceConverter rejects does not match") {
    val testRoute = path("test" / IntNumber.to[DayOfWeek])(day => complete(day.toString)) ~
      path("test" / Segment)(other => complete(s"other $other"))
    Get("/test/1") ~> testRoute ~> check {
      responseAs[String] shouldEqual "MONDAY"
    }
    Get("/test/8") ~> testRoute ~> check {
      responseAs[String] shouldEqual "other 8"
    }
  }
}
