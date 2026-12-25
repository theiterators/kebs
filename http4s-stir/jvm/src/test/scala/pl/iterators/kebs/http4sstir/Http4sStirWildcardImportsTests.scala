package pl.iterators.kebs.http4sstir

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.http4sstir.matchers._
import pl.iterators.kebs.testkit.validation.Code
import pl.iterators.stir.server.Directives._
import pl.iterators.stir.testkit.{RouteTestTimeout, ScalatestRouteTest}

import scala.concurrent.duration._

// Directives is imported, not mixed in: an inherited Segment hides that the two imports are ambiguous
class Http4sStirWildcardImportsTests extends AnyFunSuite with Matchers with ScalatestRouteTest {
  implicit val routeTestTimeout: RouteTestTimeout    = RouteTestTimeout(5.seconds)
  implicit def runtime: cats.effect.unsafe.IORuntime = cats.effect.unsafe.IORuntime.global

  test("the wildcard imports of the directives and of kebs' matchers work together") {
    val route = path("code" / Segment.as[Code])(code => complete(code.value)) ~
      path("code" / Segment)(other => complete(s"other $other"))
    Get("/code/abc") ~> route ~> check(responseAs[String] shouldEqual "abc")
    Get("/code/abcd") ~> route ~> check(responseAs[String] shouldEqual "other abcd")
  }
}
