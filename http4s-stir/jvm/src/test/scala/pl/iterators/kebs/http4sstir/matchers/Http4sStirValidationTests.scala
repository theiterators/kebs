package pl.iterators.kebs.http4sstir.matchers

import org.http4s.{Status, UrlForm}
import pl.iterators.kebs.http4sstir.unmarshallers.KebsHttp4sStirUnmarshallers
import pl.iterators.stir.server.{Directives, MalformedFormFieldRejection, MalformedQueryParamRejection, Route}
import pl.iterators.stir.testkit.{RouteTestTimeout, ScalatestRouteTest}

import scala.concurrent.duration._
import org.scalatest.concurrent.ScalaFutures
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.instances.InstanceConverter
import pl.iterators.kebs.core.macros.{CaseClass1ToValueClass, ValueClassLike}

object Http4sStirValidationTestsDomain {
  final case class Code(value: String)
  object Code {
    implicit val valueClassLike: ValueClassLike[Code, String] =
      new ValueClassLike[Code, String](Code(_), _.value, s => if (s.length == 3) Right(Code(s)) else Left("not three letters"))
  }

  final class Ticks(val value: Int)
  object Ticks {
    implicit val converter: InstanceConverter[Ticks, Int] = new InstanceConverter[Ticks, Int] {
      def encode(ticks: Ticks): Int = ticks.value
      def decode(value: Int): Ticks = if (value < 0) throw new IllegalArgumentException("negative ticks") else new Ticks(value)
    }
  }

  final class Broken(val value: String)
  object Broken {
    implicit val valueClassLike: ValueClassLike[Broken, String] =
      new ValueClassLike[Broken, String](new Broken(_), _.value, _ => throw new IllegalStateException("broken from"))
  }

  final class BrokenConverted(val value: String)
  object BrokenConverted {
    implicit val converter: InstanceConverter[BrokenConverted, String] = new InstanceConverter[BrokenConverted, String] {
      def encode(broken: BrokenConverted): String                               = broken.value
      def decode(value: String): BrokenConverted                                = new BrokenConverted(value)
      override def decodeEither(value: String): Either[String, BrokenConverted] = throw new IllegalStateException("broken decodeEither")
    }
  }
}

// Code's own instance wins over CaseClass1ToValueClass
class Http4sStirValidationTests
    extends AnyFunSuite
    with Matchers
    with Directives
    with ScalatestRouteTest
    with ScalaFutures
    with KebsHttp4sStirUnmarshallers
    with CaseClass1ToValueClass {
  import Http4sStirValidationTestsDomain._
  implicit val routeTestTimeout: RouteTestTimeout    = RouteTestTimeout(5.seconds)
  implicit def runtime: cats.effect.unsafe.IORuntime = cats.effect.unsafe.IORuntime.global

  test("a value class's own from decides in paths") {
    val testRoute = path("test" / Segment.as[Code])(code => complete(code.value)) ~
      path("test" / Segment)(other => complete(s"other $other"))
    Get("/test/abc") ~> testRoute ~> check {
      responseAs[String] shouldEqual "abc"
    }
    Get("/test/abcd") ~> testRoute ~> check {
      responseAs[String] shouldEqual "other abcd"
    }
  }

  test("a value class's own from decides in parameters") {
    val testRoute = parameters(Symbol("code").as[Code])(code => complete(code.value))
    Get("/?code=abc") ~> testRoute ~> check {
      responseAs[String] shouldEqual "abc"
    }
    Get("/?code=abcd") ~> testRoute ~> check {
      rejection shouldEqual MalformedQueryParamRejection("code", "not three letters", None)
    }
  }

  test("a value class's own from decides in form fields") {
    val testRoute = formFields("code".as[Code])(code => complete(code.value))
    Post("/", UrlForm("code" -> "abc")) ~> testRoute ~> check {
      responseAs[String] shouldEqual "abc"
    }
    Post("/", UrlForm("code" -> "abcd")) ~> testRoute ~> check {
      rejection shouldEqual MalformedFormFieldRejection("code", "not three letters", None)
    }
  }

  test("a value that a converter rejects") {
    val testRoute = parameters("ticks".as[Ticks])(ticks => complete(ticks.value.toString))
    Get("/?ticks=1") ~> testRoute ~> check {
      responseAs[String] shouldEqual "1"
    }
    Get("/?ticks=-1") ~> testRoute ~> check {
      rejection shouldEqual MalformedQueryParamRejection("ticks", "negative ticks", None)
    }
  }

  test("a from or a decodeEither that throws") {
    Get("/?broken=x") ~> parameters("broken".as[Broken])(broken => complete(broken.value)) ~> check {
      rejection shouldEqual MalformedQueryParamRejection("broken", "broken from", None)
    }
    Get("/?broken=x") ~> parameters("broken".as[BrokenConverted])(broken => complete(broken.value)) ~> check {
      rejection shouldEqual MalformedQueryParamRejection("broken", "broken decodeEither", None)
    }
  }

  test("a path segment whose from throws does not match") {
    val testRoute = path("test" / Segment.as[Broken])(broken => complete(broken.value))
    Get("/test/x") ~> (testRoute ~ path("test" / Segment)(other => complete(s"other $other"))) ~> check {
      responseAs[String] shouldEqual "other x"
    }
    Get("/test/x") ~> Route.seal(testRoute) ~> check(status shouldEqual Status.NotFound)
  }

  test("a path segment whose decodeEither throws does not match") {
    val testRoute = path("test" / Segment.to[BrokenConverted])(broken => complete(broken.value))
    Get("/test/x") ~> (testRoute ~ path("test" / Segment)(other => complete(s"other $other"))) ~> check {
      responseAs[String] shouldEqual "other x"
    }
    Get("/test/x") ~> Route.seal(testRoute) ~> check(status shouldEqual Status.NotFound)
  }

  test("what the client gets for a rejected value") {
    Get("/?code=abcd") ~> Route.seal(parameters("code".as[Code])(code => complete(code.value))) ~> check {
      status shouldEqual Status.BadRequest
      responseAs[String] shouldEqual "The query parameter 'code' was malformed:\nnot three letters"
    }
    Get("/?ticks=-1") ~> Route.seal(parameters("ticks".as[Ticks])(ticks => complete(ticks.value.toString))) ~> check {
      status shouldEqual Status.BadRequest
      responseAs[String] shouldEqual "The query parameter 'ticks' was malformed:\nnegative ticks"
    }
  }
}
