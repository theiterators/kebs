package pl.iterators.kebs.pekkohttp

import org.apache.pekko.http.scaladsl.server.{Directives, MalformedQueryParamRejection, Route}
import org.apache.pekko.http.scaladsl.unmarshalling.FromStringUnmarshaller
import org.apache.pekko.http.scaladsl.testkit.{RouteTestTimeout, ScalatestRouteTest}
import pl.iterators.kebs.core.enums.{EnumLike, EnumNaming}
import pl.iterators.kebs.pekkohttp.matchers.KebsPekkoHttpMatchers
import pl.iterators.kebs.pekkohttp.unmarshallers.{KebsPekkoHttpEnumUnmarshallers, KebsPekkoHttpUnmarshallers}
import pl.iterators.kebs.testkit.EnumNamingSpec
import pl.iterators.kebs.testkit.EnumNamingSpec.Shade

import scala.concurrent.duration._

// a query parameter
class PekkoHttpEnumNamingTests extends EnumNamingSpec with Directives with ScalatestRouteTest {
  implicit val routeTestTimeout: RouteTestTimeout = RouteTestTimeout(5.seconds)

  private def wire(protocol: KebsPekkoHttpEnumUnmarshallers): Wire = {
    import protocol._
    wireOf(parameter("shade".as[Shade])(shade => complete(shade.name)))
  }
  private def wireOf(route: Route): Wire = new Wire {
    override def read(name: String): Either[String, Shade] = Get("/?shade=" + name) ~> route ~> check {
      if (handled) Shade.values.find(_.name == responseAs[String]).toRight("no such entry")
      else
        rejection match {
          case MalformedQueryParamRejection(_, message, _) => Left(message)
          case other                                       => Left(other.toString)
        }
    }
  }

  override protected def writes: Boolean             = false
  protected def default: Wire                        = wire(new KebsPekkoHttpEnumUnmarshallers {})
  protected def configured(naming: EnumNaming): Wire = wire(new KebsPekkoHttpEnumUnmarshallers {
    override def kebsEnumNaming: EnumNaming = naming
  })
  protected def usage(naming: EnumNaming): Wire = wire(new KebsPekkoHttpEnumUnmarshallers {
    override def kebsEnumNaming: EnumNaming      = elsewhere
    override def kebsQueryEnumNaming: EnumNaming = naming
  })

  protected def own(naming: EnumNaming): Wire = {
    object Own extends KebsPekkoHttpEnumUnmarshallers {
      override def kebsEnumNaming: EnumNaming                       = elsewhere
      implicit val shadeUnmarshaller: FromStringUnmarshaller[Shade] = namedEnumUnmarshaller(Shade.enumLike, naming)
    }
    import Own._
    wireOf(parameter("shade".as[Shade])(shade => complete(shade.name)))
  }

  test("one object names path segments and parameters differently") {
    object Api extends KebsPekkoHttpUnmarshallers with KebsPekkoHttpEnumUnmarshallers with KebsPekkoHttpMatchers {
      override def kebsPathEnumNaming: EnumNaming  = EnumNaming.kebabCase
      override def kebsQueryEnumNaming: EnumNaming = EnumNaming.snakeCase
    }
    import Api._
    val route =
      path("shades" / Segment.asEnum[Shade])(inPath => parameter("other".as[Shade])(inQuery => complete(inPath.name + " " + inQuery.name)))
    Get("/shades/dark-blue?other=dark_blue") ~> route ~> check(responseAs[String] shouldEqual "DarkBlue DarkBlue")
    Get("/shades/dark_blue?other=dark_blue") ~> route ~> check(handled shouldBe false)
    Get("/shades/dark-blue?other=dark-blue") ~> route ~> check(handled shouldBe false)
  }

  test("parameters and path segments of one object share its kebsEnumNaming") {
    object Api extends KebsPekkoHttpUnmarshallers with KebsPekkoHttpEnumUnmarshallers with KebsPekkoHttpMatchers {
      override def kebsEnumNaming: EnumNaming = EnumNaming.screamingSnakeCase
    }
    import Api._
    val route =
      path("shades" / Segment.asEnum[Shade])(inPath => parameter("other".as[Shade])(inQuery => complete(inPath.name + " " + inQuery.name)))
    Get("/shades/DARK_BLUE?other=dark_blue") ~> route ~> check(responseAs[String] shouldEqual "DarkBlue DarkBlue")
  }

  test("enumUnmarshaller does not use the object's kebsEnumNaming") {
    object Api extends KebsPekkoHttpUnmarshallers with KebsPekkoHttpEnumUnmarshallers {
      override def kebsEnumNaming: EnumNaming = EnumNaming.screamingSnakeCase
    }
    import Api._
    val route = parameter("shade".as(enumUnmarshaller(implicitly[EnumLike[Shade]])))(shade => complete(shade.name))
    Get("/?shade=darkblue") ~> route ~> check(responseAs[String] shouldEqual "DarkBlue")
    Get("/?shade=DARK_BLUE") ~> route ~> check {
      rejection shouldEqual MalformedQueryParamRejection("shade", "DARK_BLUE should be one of Red, DarkBlue, Mb, MB", None)
    }
  }
}

// a path segment: a name that no entry has does not match, and there is no message
class PekkoHttpEnumSegmentNamingTests extends EnumNamingSpec with Directives with ScalatestRouteTest {
  implicit val routeTestTimeout: RouteTestTimeout = RouteTestTimeout(5.seconds)

  private def wire(protocol: KebsPekkoHttpMatchers): Wire = {
    import protocol._
    wireOf(path("shades" / Segment.asEnum[Shade])(shade => complete(shade.name)))
  }
  private def wireOf(route: Route): Wire = new Wire {
    override def read(name: String): Either[String, Shade] = Get("/shades/" + name) ~> route ~> check {
      if (handled) Shade.values.find(_.name == responseAs[String]).toRight("no such entry") else Left("")
    }
  }

  override protected def writes: Boolean             = false
  override protected def explains: Boolean           = false
  protected def default: Wire                        = wire(new KebsPekkoHttpMatchers {})
  protected def configured(naming: EnumNaming): Wire = wire(new KebsPekkoHttpMatchers { override def kebsEnumNaming: EnumNaming = naming })
  protected def usage(naming: EnumNaming): Wire      = wire(new KebsPekkoHttpMatchers {
    override def kebsEnumNaming: EnumNaming     = elsewhere
    override def kebsPathEnumNaming: EnumNaming = naming
  })
  protected def own(naming: EnumNaming): Wire = {
    val protocol = new KebsPekkoHttpMatchers { override def kebsEnumNaming: EnumNaming = elsewhere }
    import protocol._
    wireOf(path("shades" / Segment.asNamedEnum[Shade](naming))(shade => complete(shade.name)))
  }
}
