package pl.iterators.kebs.pekkohttp.unmarshallers

import org.apache.pekko.http.scaladsl.model.FormData
import org.apache.pekko.http.scaladsl.server.{Directives, MalformedQueryParamRejection}
import org.apache.pekko.http.scaladsl.testkit.{RouteTestTimeout, ScalatestRouteTest}
import org.apache.pekko.http.scaladsl.unmarshalling.Unmarshal
import org.scalatest.concurrent.ScalaFutures
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.circe.{KebsEnumForTests, KebsValueEnumForTests}
import pl.iterators.kebs.core.valueclasses.CaseClass1ToValueClass
import pl.iterators.kebs.http.HttpTags._
import pl.iterators.kebs.instances.net.URIString
import pl.iterators.kebs.instances.time.{DayOfWeekInt, YearMonthString}
import pl.iterators.kebs.testkit.enums._
import pl.iterators.kebs.testkit.http._

import java.time.{DayOfWeek, YearMonth}
import scala.concurrent.duration._

class PekkoHttpUnmarshallersTests
    extends AnyFunSuite
    with Matchers
    with ScalatestRouteTest
    with ScalaFutures
    with Directives
    with KebsPekkoHttpUnmarshallers
    with KebsPekkoHttpEnumUnmarshallers
    with KebsPekkoHttpValueEnumUnmarshallers
    with URIString
    with YearMonthString
    with DayOfWeekInt
    with KebsEnumForTests
    with KebsValueEnumForTests
    with CaseClass1ToValueClass {
  // the first request of a suite can take over the 1s default on a cold CI JVM
  implicit val routeTestTimeout: RouteTestTimeout = RouteTestTimeout(5.seconds)

  test("a type with an InstanceConverter has no ValueClassLike") {
    import pl.iterators.kebs.core.valueclasses.ValueClassLike
    import java.net.URI

    "implicitly[ValueClassLike[URI, String]]" shouldNot typeCheck
    "implicitly[ValueClassLike[String, URI]]" shouldNot typeCheck
    "implicitly[ValueClassLike[YearMonth, String]]" shouldNot typeCheck
    "implicitly[ValueClassLike[String, YearMonth]]" shouldNot typeCheck
    "implicitly[ValueClassLike[DayOfWeek, Int]]" shouldNot typeCheck
    "implicitly[ValueClassLike[Int, DayOfWeek]]" shouldNot typeCheck
  }

  test("a one-field case class is unmarshalled from the type of its field") {
    Unmarshal(42).to[I].futureValue shouldBe I(42)
    Unmarshal("42").to[S].futureValue shouldBe S("42")
  }

  test("a generic one-field case class is unmarshalled from the type of its field") {
    Unmarshal("42").to[P[String]].futureValue shouldBe P("42")
  }

  test("a case object has no unmarshaller") {
    """Unmarshal(42).to[O.type]""" shouldNot typeCheck
  }

  test("an enum is unmarshalled by name, and an unknown name fails") {
    Unmarshal("hello").to[Greeting].futureValue shouldBe Greeting.Hello
    Unmarshal("blah").to[Greeting].failed.futureValue shouldBe a[IllegalArgumentException]
  }

  test("a value enum is unmarshalled by value, and an unknown value fails") {
    Unmarshal(3).to[LibraryItem].futureValue shouldBe LibraryItem.Magazine
    Unmarshal(5).to[LibraryItem].failed.futureValue shouldBe a[IllegalArgumentException]
  }

  test("a case class with two fields has no unmarshaller") {
    """Unmarshal("42").to[CantUnmarshall]""" shouldNot typeCheck
  }

  test("a value enum of Int has no unmarshaller from a Long") {
    """Unmarshal(1L).to[LibraryItem]""" shouldNot typeCheck
  }

  test("a one-field case class of an Int is unmarshalled from a String") {
    Unmarshal("42").to[I].futureValue shouldBe I(42)
  }

  test("a query parameter becomes a value class") {
    val testRoute = parameters(Symbol("i").as[I]) { i =>
      complete(i.toString)
    }
    Get("/?i=42") ~> testRoute ~> check {
      responseAs[String] shouldEqual "I(42)"
    }
  }

  test("an optional query parameter becomes an optional value class") {
    val testRoute = parameters(Symbol("i").as[I].?) { i =>
      complete(i.toString)
    }
    Get("/?i=42") ~> testRoute ~> check {
      responseAs[String] shouldEqual "Some(I(42))"
    }
  }

  test("a query parameter becomes an enum entry, and an unknown name is rejected") {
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

  test("a query parameter becomes a value enum entry, and an unknown value is rejected") {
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

  test("query parameters become the value class fields of a case class") {
    val route =
      path("color") {
        parameters(Symbol("red").as[Red], Symbol("green").as[Green], Symbol("blue").as[Blue]).as(Color.apply _) { color =>
          complete(color.toString)
        }
      }
    Get("/color?red=1&green=2&blue=3") ~> route ~> check {
      responseAs[String] shouldEqual "Color(Red(1),Green(2),Blue(3))"
    }
  }

  test("a query parameter is read through an InstanceConverter") {
    val testRoute = path("instances") {
      parameters(Symbol("year").as[YearMonth]) { year =>
        complete(year.toString)
      }
    }
    Get("/instances?year=2021-05") ~> testRoute ~> check {
      responseAs[String] shouldEqual "2021-05"
    }
  }

  test("a query parameter becomes an entry of a value enum of String, and an unknown value is rejected") {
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

  test("a missing enum parameter has its default value") {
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

  test("a form field is read through an InstanceConverter of a String") {
    val route =
      path("test_form_fields") {
        formFields("yearMonth".as[YearMonth]) { yearMonth =>
          complete(yearMonth.toString)
        }
      }

    Post("/test_form_fields", FormData("yearMonth" -> "2021-05")) ~> route ~> check {
      responseAs[String] shouldEqual "2021-05"
    }
  }

  test("a form field is read through an InstanceConverter of an Int") {
    val route =
      path("test_form_fields") {
        formFields("dayOfWeek".as[DayOfWeek]) { dayOfWeek =>
          complete(dayOfWeek.getValue.toString)
        }
      }

    Post("/test_form_fields", FormData("dayOfWeek" -> "1")) ~> route ~> check {
      responseAs[String] shouldEqual "1"
    }
  }

  test("a query parameter becomes a tagged Long") {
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

  test("a query parameter becomes a tagged UUID") {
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

  test("a query parameter becomes a tagged URI") {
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
