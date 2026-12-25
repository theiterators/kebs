package pl.iterators.kebs.pekkohttp

import org.apache.pekko.http.scaladsl.server.Directives._
import org.apache.pekko.http.scaladsl.testkit.{RouteTestTimeout, ScalatestRouteTest}
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.pekkohttp.matchers._
import pl.iterators.kebs.testkit.validation.Code

import scala.concurrent.duration._

// Directives is imported, not mixed in: an inherited Segment hides that the two imports are ambiguous
class PekkoHttpWildcardImportsTests extends AnyFunSuite with Matchers with ScalatestRouteTest {
  implicit val routeTestTimeout: RouteTestTimeout = RouteTestTimeout(5.seconds)

  test("the wildcard imports of the directives and of kebs' matchers work together") {
    val route = path("code" / Segment.as[Code])(code => complete(code.value)) ~
      path("code" / Segment)(other => complete(s"other $other"))
    Get("/code/abc") ~> route ~> check(responseAs[String] shouldEqual "abc")
    Get("/code/abcd") ~> route ~> check(responseAs[String] shouldEqual "other abcd")
  }
}
