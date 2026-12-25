package pl.iterators.kebs.baklava

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.baklava._
import pl.iterators.kebs.enumeratum.{KebsEnumeratum, KebsValueEnumeratum}
import pl.iterators.kebs.testkit.model.{Color, Grade, Level, Shipping}

// kebs 2.x enum strings (verified against v2.3.0); a deliberate change goes to the migration guide, not into these expectations
class BaklavaEnumGoldenTests extends AnyFunSuite with Matchers with KebsEnumeratum with KebsValueEnumeratum {
  test("params, headers and schemas have the enum names as they are") {
    import pl.iterators.kebs.baklava.params.enums._
    import pl.iterators.kebs.baklava.schema.enums._
    implicitly[Schema[Color]].`enum` shouldBe Some(Set("Red", "DarkBlue"))
    implicitly[Schema[Shipping]].`enum` shouldBe Some(Set("express-delivery", "Standard"))
    implicitly[ToQueryParam[Color]].apply(Color.DarkBlue) shouldBe Seq("DarkBlue")
    implicitly[ToPathParam[Color]].apply(Color.DarkBlue) shouldBe "DarkBlue"
    implicitly[ToHeader[Color]].apply(Color.DarkBlue) shouldBe Some("DarkBlue")
    implicitly[ToHeader[Shipping]].apply(Shipping.Express) shouldBe Some("express-delivery")
    implicitly[ToHeader[Color]].unapply("DarkBlue") shouldBe Some(Color.DarkBlue)
    implicitly[ToHeader[Shipping]].unapply("express-delivery") shouldBe Some(Shipping.Express)
    implicitly[ToHeader[Shipping]].unapply("Express") shouldBe None
    implicitly[ToHeader[Color]].unapply("Purple") shouldBe None
  }

  test("params, headers and schemas have upper case enum names with the uppercase variants") {
    import pl.iterators.kebs.baklava.params.enums.uppercase._
    import pl.iterators.kebs.baklava.schema.enums.uppercase._
    implicitly[Schema[Color]].`enum` shouldBe Some(Set("RED", "DARKBLUE"))
    implicitly[Schema[Shipping]].`enum` shouldBe Some(Set("EXPRESS-DELIVERY", "STANDARD"))
    implicitly[ToQueryParam[Color]].apply(Color.DarkBlue) shouldBe Seq("DARKBLUE")
    implicitly[ToPathParam[Color]].apply(Color.DarkBlue) shouldBe "DARKBLUE"
    implicitly[ToHeader[Shipping]].apply(Shipping.Express) shouldBe Some("EXPRESS-DELIVERY")
    implicitly[ToHeader[Color]].unapply("DARKBLUE") shouldBe Some(Color.DarkBlue)
    implicitly[ToHeader[Color]].unapply("PURPLE") shouldBe None
  }

  test("params, headers and schemas have lower case enum names with the lowercase variants") {
    import pl.iterators.kebs.baklava.params.enums.lowercase._
    import pl.iterators.kebs.baklava.schema.enums.lowercase._
    implicitly[Schema[Color]].`enum` shouldBe Some(Set("red", "darkblue"))
    implicitly[Schema[Shipping]].`enum` shouldBe Some(Set("express-delivery", "standard"))
    implicitly[ToQueryParam[Color]].apply(Color.DarkBlue) shouldBe Seq("darkblue")
    implicitly[ToPathParam[Color]].apply(Color.DarkBlue) shouldBe "darkblue"
    implicitly[ToHeader[Shipping]].apply(Shipping.Express) shouldBe Some("express-delivery")
    implicitly[ToHeader[Color]].unapply("darkblue") shouldBe Some(Color.DarkBlue)
    implicitly[ToHeader[Color]].unapply("purple") shouldBe None
  }

  test("params and schemas have the values of value enums") {
    import BaklavaFixtures.Primitives._
    import pl.iterators.kebs.baklava.params.enums._
    import pl.iterators.kebs.baklava.schema.enums._
    implicitly[Schema[Level]].`enum` shouldBe Some(Set("1", "2"))
    implicitly[Schema[Grade]].`enum` shouldBe Some(Set("a", "b"))
    implicitly[ToQueryParam[Level]].apply(Level.High) shouldBe Seq("2")
    implicitly[ToPathParam[Level]].apply(Level.High) shouldBe "2"
    implicitly[ToQueryParam[Grade]].apply(Grade.B) shouldBe Seq("b")
    implicitly[ToPathParam[Grade]].apply(Grade.B) shouldBe "b"
  }

  test("headers are read in any case (kebs 3, see the migration guide)") {
    {
      import pl.iterators.kebs.baklava.params.enums._
      implicitly[ToHeader[Color]].unapply("darkblue") shouldBe Some(Color.DarkBlue)
      implicitly[ToHeader[Shipping]].unapply("EXPRESS-DELIVERY") shouldBe Some(Shipping.Express)
    }
    {
      import pl.iterators.kebs.baklava.params.enums.uppercase._
      implicitly[ToHeader[Color]].unapply("DarkBlue") shouldBe Some(Color.DarkBlue)
    }
    {
      import pl.iterators.kebs.baklava.params.enums.lowercase._
      implicitly[ToHeader[Color]].unapply("DARKBLUE") shouldBe Some(Color.DarkBlue)
    }
  }
}
