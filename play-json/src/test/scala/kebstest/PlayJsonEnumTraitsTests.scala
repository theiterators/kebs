package kebstest

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.testkit.model.{Rank, Size}
import pl.iterators.kebs.playjson.KebsPlayJson
import pl.iterators.kebs.playjson.enums.{KebsPlayJsonEnums, KebsPlayJsonValueEnums}
import play.api.libs.json._

class PlayJsonEnumTraitsTests extends AnyFunSuite with Matchers {
  object Names extends KebsPlayJson with KebsPlayJsonEnums
  object Both  extends KebsPlayJson with KebsPlayJsonEnums with KebsPlayJsonValueEnums

  test("an entry with a name and a value is written by its value where both enum traits are mixed in") {
    import Both._
    implicitly[Writes[Size]].writes(Size.Small) shouldBe JsString("s")
    implicitly[Reads[Size]].reads(JsString("s")) shouldBe JsSuccess(Size.Small)
    implicitly[Writes[Rank]].writes(Rank.Second) shouldBe JsNumber(2)
    implicitly[Reads[Rank]].reads(JsNumber(2)) shouldBe JsSuccess(Rank.Second)
  }

  test("an entry with a name and a value is written by its name with the trait for enums only") {
    import Names._
    implicitly[Writes[Size]].writes(Size.Small) shouldBe JsString("Small")
    implicitly[Reads[Rank]].reads(JsString("Second")) shouldBe JsSuccess(Rank.Second)
  }
}
