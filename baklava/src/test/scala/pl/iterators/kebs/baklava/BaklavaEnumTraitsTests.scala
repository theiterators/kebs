package pl.iterators.kebs.baklava

import pl.iterators.baklava._
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.testkit.model.{Rank, Size}
import pl.iterators.kebs.baklava.enums.{KebsBaklavaEnums, KebsBaklavaValueEnums}
import pl.iterators.kebs.baklava.params.enums.{KebsBaklavaEnumsParams, KebsBaklavaValueEnumsParams}
import pl.iterators.kebs.baklava.schema.enums.{KebsBaklavaEnumsSchema, KebsBaklavaValueEnumsSchema}

// baklava's own instances for String and Int, as a specification of an API has them
class BaklavaEnumTraitsTests extends AnyFunSuite with Matchers with BaklavaPathParams with BaklavaQueryParams with BaklavaHeaders {
  object Names extends KebsBaklavaEnumsParams with KebsBaklavaEnumsSchema
  object Both  extends KebsBaklavaEnumsParams with KebsBaklavaValueEnumsParams with KebsBaklavaEnumsSchema with KebsBaklavaValueEnumsSchema

  test("an entry with a name and a value is written by its value where both enum traits are mixed in") {
    import Both._
    implicitly[ToPathParam[Size]].apply(Size.Small) shouldBe "s"
    implicitly[ToQueryParam[Rank]].apply(Rank.Second) shouldBe Seq("2")
    implicitly[ToHeader[Size]].unapply("s") shouldBe Some(Size.Small)
    implicitly[Schema[Size]].`enum` shouldBe Some(Set("s", "l"))
    implicitly[Schema[Rank]].`enum` shouldBe Some(Set("1", "2"))
  }

  test("an entry with a name and a value is written by its name with the trait for enums only") {
    import Names._
    implicitly[ToPathParam[Size]].apply(Size.Small) shouldBe "Small"
    implicitly[Schema[Rank]].`enum` shouldBe Some(Set("First", "Second"))
  }

  test("KebsBaklava, KebsBaklavaEnums and KebsBaklavaValueEnums are the parameters and the schemas at once") {
    object All extends KebsBaklava with KebsBaklavaEnums with KebsBaklavaValueEnums
    import All._
    implicitly[ToPathParam[Size]].apply(Size.Small) shouldBe "s"
    implicitly[Schema[Rank]].`enum` shouldBe Some(Set("1", "2"))

    object Named extends KebsBaklava with KebsBaklavaEnums
    implicitly[ToQueryParam[Rank]](Named.toQueryParamEnum[Rank]).apply(Rank.Second) shouldBe Seq("Second")
    Named.enumLikeSchema[Size].`enum` shouldBe Some(Set("Small", "Large"))
  }
}
