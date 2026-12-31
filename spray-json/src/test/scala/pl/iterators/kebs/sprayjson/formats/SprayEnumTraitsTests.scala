package pl.iterators.kebs.sprayjson.formats

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.testkit.model.{Rank, Size}
import pl.iterators.kebs.sprayjson.KebsSprayJson
import pl.iterators.kebs.sprayjson.enums.{KebsSprayJsonEnums, KebsSprayJsonValueEnums}
import spray.json._

class SprayEnumTraitsTests extends AnyFunSuite with Matchers {
  object Names extends DefaultJsonProtocol with KebsSprayJson with KebsSprayJsonEnums
  object Both  extends DefaultJsonProtocol with KebsSprayJson with KebsSprayJsonEnums with KebsSprayJsonValueEnums

  test("an entry with a name and a value is written by its value where both enum traits are mixed in") {
    import Both._
    implicitly[JsonFormat[Size]].write(Size.Small) shouldBe JsString("s")
    implicitly[JsonFormat[Size]].read(JsString("s")) shouldBe Size.Small
    implicitly[JsonFormat[Rank]].write(Rank.Second) shouldBe JsNumber(2)
    implicitly[JsonFormat[Rank]].read(JsNumber(2)) shouldBe Rank.Second
  }

  test("an entry with a name and a value is written by its name with the trait for enums only") {
    import Names._
    implicitly[JsonFormat[Size]].write(Size.Small) shouldBe JsString("Small")
    implicitly[JsonFormat[Rank]].read(JsString("Second")) shouldBe Rank.Second
  }
}
