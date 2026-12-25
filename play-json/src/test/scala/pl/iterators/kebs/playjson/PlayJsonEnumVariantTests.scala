package pl.iterators.kebs.playjson

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.enums.{EnumLike, EnumNaming}
import pl.iterators.kebs.enumeratum.{KebsEnumeratum, KebsValueEnumeratum}
import pl.iterators.kebs.playjson.enums.{KebsPlayJsonEnumsLowercase, KebsPlayJsonEnumsUppercase, KebsPlayJsonValueEnums}
import pl.iterators.kebs.testkit.model._
import play.api.libs.json._

class PlayJsonEnumVariantTests extends AnyFunSuite with Matchers {
  object Enums extends KebsEnumeratum with KebsValueEnumeratum
  object Uppercase
      extends KebsPlayJson
      with KebsEnumeratum
      with KebsValueEnumeratum
      with KebsPlayJsonEnumsUppercase
      with KebsPlayJsonValueEnums
  object Lowercase
      extends KebsPlayJson
      with KebsEnumeratum
      with KebsValueEnumeratum
      with KebsPlayJsonEnumsLowercase
      with KebsPlayJsonValueEnums
  object Renaming extends KebsEnumeratum with KebsPlayJsonEnumsUppercase {
    override def namedEnumDecoder[E](`enum`: EnumLike[E], naming: EnumNaming): Reads[E] =
      super.namedEnumDecoder(`enum`, EnumNaming.screamingSnakeCase)
    override def namedEnumEncoder[E](`enum`: EnumLike[E], naming: EnumNaming): Writes[E] =
      super.namedEnumEncoder(`enum`, EnumNaming.screamingSnakeCase)
  }

  private val paint = Paint(Color.DarkBlue, Level.High)

  test("a variant mixed into a protocol") {
    locally {
      import Uppercase._
      Json.toJson(paint) shouldBe Json.obj("color" -> "DARKBLUE", "level" -> 2)
      Json.obj("color" -> "DARKBLUE", "level" -> 2).as[Paint] shouldBe paint
    }
    locally {
      import Lowercase._
      Json.toJson(paint) shouldBe Json.obj("color" -> "darkblue", "level" -> 2)
      Json.obj("color" -> "darkblue", "level" -> 2).as[Paint] shouldBe paint
    }
  }

  test("a variant imported from its package") {
    import Enums._
    locally {
      import pl.iterators.kebs.playjson.enums.uppercase._
      Json.toJson[Color](Color.DarkBlue) shouldBe JsString("DARKBLUE")
      Json.toJson[Level](Level.High) shouldBe JsNumber(2)
    }
    locally {
      import pl.iterators.kebs.playjson.enums.lowercase._
      Json.toJson[Color](Color.DarkBlue) shouldBe JsString("darkblue")
      Json.toJson[Level](Level.High) shouldBe JsNumber(2)
    }
  }

  test("a variant uses the methods of the protocol it is mixed into") {
    import Renaming._
    Json.toJson[Color](Color.DarkBlue) shouldBe JsString("DARK_BLUE")
    JsString("DARK_BLUE").as[Color] shouldBe Color.DarkBlue
  }
}
