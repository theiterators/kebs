package pl.iterators.kebs.pekkohttp

import org.apache.pekko.http.scaladsl.model.Uri.Path
import org.apache.pekko.http.scaladsl.server.{PathMatcher, PathMatcher1, PathMatchers}
import org.apache.pekko.http.scaladsl.testkit.ScalatestRouteTest
import org.apache.pekko.http.scaladsl.unmarshalling.FromStringUnmarshaller
import org.scalatest.concurrent.ScalaFutures
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.enumeratum.{KebsEnumeratum, KebsValueEnumeratum}
import pl.iterators.kebs.pekkohttp.matchers.KebsPekkoHttpMatchers
import pl.iterators.kebs.pekkohttp.unmarshallers.{
  KebsPekkoHttpEnumUnmarshallers,
  KebsPekkoHttpUnmarshallers,
  KebsPekkoHttpValueEnumUnmarshallers
}
import pl.iterators.kebs.testkit.model.{Color, Grade, Level, Shipping}

import scala.util.Try

// kebs 2.x enum strings (verified against v2.3.0); a deliberate change goes to the migration guide, not into these expectations
class PekkoHttpEnumGoldenTests
    extends AnyFunSuite
    with Matchers
    with ScalatestRouteTest
    with ScalaFutures
    with KebsEnumeratum
    with KebsValueEnumeratum {
  object Unmarshallers extends KebsPekkoHttpUnmarshallers with KebsPekkoHttpEnumUnmarshallers with KebsPekkoHttpValueEnumUnmarshallers
  object Paths         extends PathMatchers with KebsPekkoHttpMatchers

  private def unmarshalled[A](raw: String)(implicit unmarshaller: FromStringUnmarshaller[A]): Option[A] =
    Try(unmarshaller(raw).futureValue).toOption

  private def matched[A](matcher: PathMatcher1[A], raw: String): Option[A] = matcher(Path(raw)) match {
    case PathMatcher.Matched(_, Tuple1(value)) => Some(value)
    case _                                     => None
  }

  test("unmarshallers read names in any case") {
    import Unmarshallers._
    unmarshalled[Color]("DarkBlue") shouldBe Some(Color.DarkBlue)
    unmarshalled[Color]("darkblue") shouldBe Some(Color.DarkBlue)
    unmarshalled[Color]("DARKBLUE") shouldBe Some(Color.DarkBlue)
    unmarshalled[Shipping]("express-delivery") shouldBe Some(Shipping.Express)
    unmarshalled[Shipping]("EXPRESS-DELIVERY") shouldBe Some(Shipping.Express)
    unmarshalled[Shipping]("Express") shouldBe None
    unmarshalled[Color]("Purple") shouldBe None
    unmarshalled[Color]("") shouldBe None
  }

  test("unmarshallers read values") {
    import Unmarshallers._
    unmarshalled[Level]("2") shouldBe Some(Level.High)
    unmarshalled[Level]("3") shouldBe None
    unmarshalled[Grade]("b") shouldBe Some(Grade.B)
    unmarshalled[Grade]("B") shouldBe None
  }

  test("path matchers read names in any case, and values") {
    import Paths._
    matched(Segment.asEnum[Color], "DarkBlue") shouldBe Some(Color.DarkBlue)
    matched(Segment.asEnum[Color], "darkblue") shouldBe Some(Color.DarkBlue)
    matched(Segment.asEnum[Shipping], "EXPRESS-DELIVERY") shouldBe Some(Shipping.Express)
    matched(IntNumber.asValueEnum[Level], "2") shouldBe Some(Level.High)
    matched(Segment.asValueEnum[Grade], "b") shouldBe Some(Grade.B)
  }

  // kebs 2 threw, which answered 500
  test("a path segment that is no entry does not match (kebs 3, see the migration guide)") {
    import Paths._
    matched(Segment.asEnum[Color], "Purple") shouldBe None
    matched(Segment.asEnum[Shipping], "Express") shouldBe None
    matched(IntNumber.asValueEnum[Level], "3") shouldBe None
    matched(Segment.asValueEnum[Grade], "B") shouldBe None
  }
}
