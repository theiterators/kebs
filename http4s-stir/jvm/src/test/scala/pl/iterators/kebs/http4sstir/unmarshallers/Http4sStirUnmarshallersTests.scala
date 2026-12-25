package pl.iterators.kebs.http4sstir.unmarshallers

import cats.effect.IO
import org.http4s.UrlForm
import pl.iterators.stir.server.{Directives, MalformedQueryParamRejection}
import pl.iterators.stir.testkit.{RouteTestTimeout, ScalatestRouteTest}
import pl.iterators.stir.unmarshalling.Unmarshaller
import org.scalatest.concurrent.ScalaFutures
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.circe.{KebsEnumForTests, KebsValueEnumForTests}
import pl.iterators.kebs.core.macros.CaseClass1ToValueClass
import pl.iterators.kebs.instances.net.URIString
import pl.iterators.kebs.instances.time.{DayOfWeekInt, YearMonthString}
import pl.iterators.kebs.http4sstir.domain.Domain._
import pl.iterators.kebs.http4sstir.unmarshallers.KebsHttp4sStirUnmarshallers

import scala.concurrent.duration._
import java.time.{DayOfWeek, YearMonth}

class Http4sStirUnmarshallersTests
    extends AnyFunSuite
    with Matchers
    with ScalatestRouteTest
    with ScalaFutures
    with Directives
    with KebsHttp4sStirUnmarshallers
    with URIString
    with YearMonthString
    with DayOfWeekInt
    with KebsEnumForTests
    with KebsValueEnumForTests
    with CaseClass1ToValueClass {
  // the first request of a suite can take over the 1s default on a cold CI JVM
  implicit val routeTestTimeout: RouteTestTimeout = RouteTestTimeout(5.seconds)

  implicit def runtime: cats.effect.unsafe.IORuntime = cats.effect.unsafe.IORuntime.global

  test("No ValueClassLike implicits derived") {
    import pl.iterators.kebs.core.macros.ValueClassLike
    import java.net.URI

    "implicitly[ValueClassLike[URI, String]]" shouldNot typeCheck
    "implicitly[ValueClassLike[String, URI]]" shouldNot typeCheck
    "implicitly[ValueClassLike[YearMonth, String]]" shouldNot typeCheck
    "implicitly[ValueClassLike[String, YearMonth]]" shouldNot typeCheck
    "implicitly[ValueClassLike[DayOfWeek, Int]]" shouldNot typeCheck
    "implicitly[ValueClassLike[Int, DayOfWeek]]" shouldNot typeCheck
  }

  private def unmarshal[A, B](value: A)(implicit unmarshaller: Unmarshaller[A, B]): IO[B] = unmarshaller(value)

  test("Unmarshal") {
    unmarshal[Int, I](42).unsafeRunSync() shouldBe I(42)
    unmarshal[String, S]("42").unsafeRunSync() shouldBe S("42")
  }

  test("Unmarshal parametrized") {
    unmarshal[String, P[String]]("42").unsafeRunSync() shouldBe P("42")
  }

  test("Unmarshal case object") {
    "unmarshal[Int, O.type](42)" shouldNot typeCheck
  }

  test("Unmarshal enum") {
    unmarshal[String, Greeting]("hello").unsafeRunSync() shouldBe Greeting.Hello
    an[IllegalArgumentException] should be thrownBy unmarshal[String, Greeting]("blah").unsafeRunSync()
  }

  test("Unmarshal value enum") {
    unmarshal[Int, LibraryItem](3).unsafeRunSync() shouldBe LibraryItem.Magazine
    an[IllegalArgumentException] should be thrownBy unmarshal[Int, LibraryItem](5).unsafeRunSync()
  }

  test("No unmarshaller for case-classes of arity > 1") {
    """unmarshal[String, CantUnmarshall]("42")""" shouldNot typeCheck
  }

  test("Unmarshalling value enums is type-safe") {
    "unmarshal[Long, LibraryItem](1L)" shouldNot typeCheck
  }

  test("Unmarshal from string") {
    unmarshal[String, I]("42").unsafeRunSync() shouldBe I(42)
  }

  test("Unmarshalling parameter") {
    val testRoute = parameters(Symbol("i").as[I]) { i =>
      complete(i.toString)
    }
    Get("/?i=42") ~> testRoute ~> check {
      responseAs[String] shouldEqual "I(42)"
    }
  }

  test("Unmarshalling optional parameter") {
    val testRoute = parameters(Symbol("i").as[I].?) { i =>
      complete(i.toString)
    }
    Get("/?i=42") ~> testRoute ~> check {
      responseAs[String] shouldEqual "Some(I(42))"
    }
  }

  test("Unmarshalling enum parameter") {
    val testRoute = parameters(Symbol("greeting").as[Greeting]) { greeting =>
      complete(greeting.toString)
    }
    Get("/?greeting=hi") ~> testRoute ~> check {
      responseAs[String] shouldEqual "Hi"
    }
    Get("/?greeting=blah") ~> testRoute ~> check {
      rejection shouldEqual MalformedQueryParamRejection(
        "greeting",
        "blah should be one of Hello, GoodBye, Hi, Bye",
        None
      )
    }
  }

  test("Unmarshalling value enum parameter") {
    val testRoute = parameters(Symbol("libraryItem").as[LibraryItem]) { item =>
      complete(item.toString)
    }
    Get("/?libraryItem=1") ~> testRoute ~> check {
      responseAs[String] shouldEqual "Book"
    }
    Get("/?libraryItem=10") ~> testRoute ~> check {
      rejection shouldEqual MalformedQueryParamRejection("libraryItem", "10 is not a member of 1, 2, 3, 4", None)
    }
  }

  test("Case class extraction") {
    val route =
      path("color") {
        parameters(Symbol("red").as[Red], Symbol("green").as[Green], Symbol("blue").as[Blue]).as(Color.apply _) { color =>
          complete(color.toString)
        }
      }
    Get("/color?red=1&green=2&blue=3") ~> route ~> check { responseAs[String] shouldEqual "Color(Red(1),Green(2),Blue(3))" }
  }

  test("Unmarshalling instances parameter") {
    val testRoute = path("instances") {
      parameters(Symbol("year").as[YearMonth]) { year =>
        complete(year.toString)
      }
    }
    Get("/instances?year=2021-05") ~> testRoute ~> check {
      responseAs[String] shouldEqual "2021-05"
    }
  }

  test("Unmarshalling string value enum parameter") {
    val testRoute = parameters(Symbol("shirtSize").as[ShirtSize]) { shirtSize =>
      complete(shirtSize.toString)
    }
    Get("/?shirtSize=M") ~> testRoute ~> check {
      responseAs[String] shouldEqual "Medium"
    }
    Get("/?shirtSize=XL") ~> testRoute ~> check {
      rejection shouldEqual MalformedQueryParamRejection("shirtSize", "XL is not a member of S, M, L", None)
    }
  }

  test("bug: work with default enum values") {
    val route =
      path("test_enum") {
        parameter(Symbol("sort").as[SortOrder] ? (SortOrder.Desc: SortOrder)) { sort =>
          complete {
            s"Sort was $sort"
          }
        }
      }

    Get("/test_enum?sort=Asc") ~> route ~> check {
      responseAs[String] shouldBe "Sort was Asc"
    }
    Get("/test_enum") ~> route ~> check {
      responseAs[String] shouldBe "Sort was Desc"
    }
  }

  test("Unmarshal form field from String") {
    val route =
      path("test_form_fields") {
        formFields("yearMonth".as[YearMonth]) { yearMonth =>
          complete(yearMonth.toString)
        }
      }

    Post("/test_form_fields", UrlForm("yearMonth" -> "2021-05")) ~> route ~> check {
      responseAs[String] shouldEqual "2021-05"
    }
  }

  test("Unmarshal form fields from Int") {
    val route =
      path("test_form_fields") {
        formFields("dayOfWeek".as[DayOfWeek]) { dayOfWeek =>
          complete(dayOfWeek.getValue.toString)
        }
      }

    Post("/test_form_fields", UrlForm("dayOfWeek" -> "1")) ~> route ~> check {
      responseAs[String] shouldEqual "1"
    }
  }

  test("Unmarshal tagged parameters from Long") {
    val route =
      path("test_tagged") {
        parameter("tagged".as[Id]) { id =>
          complete(id.toString)
        }
      }

    Get("/test_tagged?tagged=123456") ~> route ~> check {
      responseAs[String] shouldBe "123456"
    }
  }

  test("Unmarshal tagged parameters from UUID") {
    val route =
      path("test_tagged") {
        parameter("tagged".as[TestId]) { id =>
          complete(id.toString)
        }
      }

    Get("/test_tagged?tagged=ce7a7cf1-8c00-49a9-a963-9fd119dd0642") ~> route ~> check {
      responseAs[String] shouldBe "ce7a7cf1-8c00-49a9-a963-9fd119dd0642"
    }
  }

  test("Unmarshal tagged URI") {
    val route =
      path("test_tagged") {
        parameter("tagged".as[TestTaggedUri]) { id =>
          complete(id.toString)
        }
      }

    Get("/test_tagged?tagged=www.test.pl") ~> route ~> check {
      responseAs[String] shouldBe "www.test.pl"
    }
  }
}
