package pl.iterators.kebs.http4sstir

import cats.effect.unsafe.implicits.global
import org.http4s.Uri.Path
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.enums.{EnumLike, ValueEnumLike}
import pl.iterators.kebs.http4sstir.matchers.KebsHttp4sStirMatchers
import pl.iterators.kebs.http4sstir.unmarshallers.{
  KebsHttp4sStirEnumUnmarshallers,
  KebsHttp4sStirUnmarshallers,
  KebsHttp4sStirValueEnumUnmarshallers
}
import pl.iterators.kebs.testkit.model.{Color, Grade, Level, Shipping}
import pl.iterators.stir.server.{PathMatcher, PathMatcher1, PathMatchers}
import pl.iterators.stir.unmarshalling.FromStringUnmarshaller

// kebs 2.x enum strings (verified against v2.3.0); a deliberate change goes to the migration guide, not into these expectations
class Http4sStirEnumGoldenTests extends AnyFunSuite with Matchers {
  // as kebs-enumeratum makes them: the entries' names and values
  implicit val colors: EnumLike[Color]              = EnumLike(Color.values, _.entryName)
  implicit val shippings: EnumLike[Shipping]        = EnumLike(Shipping.values, _.entryName)
  implicit val levels: ValueEnumLike[Int, Level]    = ValueEnumLike[Int, Level](Level.values)
  implicit val grades: ValueEnumLike[String, Grade] = ValueEnumLike[String, Grade](Grade.values)

  object Unmarshallers extends KebsHttp4sStirUnmarshallers with KebsHttp4sStirEnumUnmarshallers with KebsHttp4sStirValueEnumUnmarshallers
  object Paths         extends PathMatchers with KebsHttp4sStirMatchers

  private def unmarshalled[A](raw: String)(implicit unmarshaller: FromStringUnmarshaller[A]): Option[A] =
    unmarshaller(raw).attempt.unsafeRunSync().toOption

  private def matched[A](matcher: PathMatcher1[A], raw: String): Option[A] = matcher(Path.unsafeFromString(raw)) match {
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
