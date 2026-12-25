package pl.iterators.kebs.baklava

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.baklava._
import pl.iterators.kebs.baklava.params.enums.{
  KebsBaklavaEnumsLowercaseParams,
  KebsBaklavaEnumsUppercaseParams,
  KebsBaklavaValueEnumsParams
}
import pl.iterators.kebs.baklava.schema.enums.{
  KebsBaklavaEnumsLowercaseSchema,
  KebsBaklavaEnumsUppercaseSchema,
  KebsBaklavaValueEnumsSchema
}
import pl.iterators.kebs.enumeratum.{KebsEnumeratum, KebsValueEnumeratum}
import pl.iterators.kebs.testkit.model.{Color, Level}

object BaklavaEnumVariantsTests {
  trait ValueEnums extends KebsBaklavaValueEnumsParams with KebsBaklavaValueEnumsSchema

  object Uppercase extends KebsBaklavaEnumsUppercaseParams with KebsBaklavaEnumsUppercaseSchema with ValueEnums
  object Lowercase extends KebsBaklavaEnumsLowercaseParams with KebsBaklavaEnumsLowercaseSchema with ValueEnums
}

class BaklavaEnumVariantsTests extends AnyFunSuite with Matchers with KebsEnumeratum with KebsValueEnumeratum {
  import BaklavaEnumVariantsTests._

  test("casing variants mixed into an object of one's own - uppercase") {
    import Uppercase._
    implicitly[Schema[Color]].`enum` shouldBe Some(Set("RED", "DARKBLUE"))
    implicitly[ToQueryParam[Color]].apply(Color.DarkBlue) shouldBe Seq("DARKBLUE")
    implicitly[ToPathParam[Color]].apply(Color.DarkBlue) shouldBe "DARKBLUE"
    implicitly[ToHeader[Color]].apply(Color.DarkBlue) shouldBe Some("DARKBLUE")
    implicitly[ToHeader[Color]].unapply("DARKBLUE") shouldBe Some(Color.DarkBlue)
    implicitly[Schema[Level]].`enum` shouldBe Some(Set("1", "2"))
  }

  test("casing variants mixed into an object of one's own - lowercase") {
    import Lowercase._
    implicitly[Schema[Color]].`enum` shouldBe Some(Set("red", "darkblue"))
    implicitly[ToQueryParam[Color]].apply(Color.DarkBlue) shouldBe Seq("darkblue")
    implicitly[ToPathParam[Color]].apply(Color.DarkBlue) shouldBe "darkblue"
    implicitly[ToHeader[Color]].apply(Color.DarkBlue) shouldBe Some("darkblue")
    implicitly[ToHeader[Color]].unapply("darkblue") shouldBe Some(Color.DarkBlue)
    implicitly[Schema[Level]].`enum` shouldBe Some(Set("1", "2"))
  }
}
