package pl.iterators.kebs.http4s

import org.http4s.{QueryParamDecoder, QueryParameterValue}
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.enums.EnumLike
import pl.iterators.kebs.testkit.model.{Color, Shipping}

// kebs 2.x enum strings (verified against v2.3.0); a deliberate change goes to the migration guide, not into these expectations
class Http4sEnumGoldenTests extends AnyFunSuite with Matchers {
  // as kebs-enumeratum makes them: the entries' names
  implicit val colors: EnumLike[Color]       = EnumLike(Color.values, _.entryName)
  implicit val shippings: EnumLike[Shipping] = EnumLike(Shipping.values, _.entryName)

  private def queried[A: QueryParamDecoder](raw: String): Option[A] = QueryParamDecoder[A].decode(QueryParameterValue(raw)).toOption

  test("path segments read names in any case") {
    EnumString[Color].unapply("DarkBlue") shouldBe Some(Color.DarkBlue)
    EnumString[Color].unapply("darkblue") shouldBe Some(Color.DarkBlue)
    EnumString[Color].unapply("DARKBLUE") shouldBe Some(Color.DarkBlue)
    EnumString[Shipping].unapply("EXPRESS-DELIVERY") shouldBe Some(Shipping.Express)
    EnumString[Shipping].unapply("Express") shouldBe None
    EnumString[Color].unapply("Purple") shouldBe None
    EnumString[Color].unapply("") shouldBe None
  }

  test("query parameters read names in any case") {
    queried[Color]("DarkBlue") shouldBe Some(Color.DarkBlue)
    queried[Color]("darkblue") shouldBe Some(Color.DarkBlue)
    queried[Shipping]("express-delivery") shouldBe Some(Shipping.Express)
    queried[Shipping]("Express") shouldBe None
    queried[Color]("Purple") shouldBe None
  }
}
