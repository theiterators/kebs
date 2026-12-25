package pl.iterators.kebs.sprayjson.formats

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.enums.{EnumLike, EnumNaming}
import pl.iterators.kebs.enumeratum.{KebsEnumeratum, KebsValueEnumeratum}
import pl.iterators.kebs.sprayjson.KebsSprayJson
import pl.iterators.kebs.sprayjson.enums.{KebsSprayJsonEnumsLowercase, KebsSprayJsonEnumsUppercase, KebsSprayJsonValueEnums}
import pl.iterators.kebs.testkit.model._
import spray.json._

class SprayEnumVariantTests extends AnyFunSuite with Matchers {
  object Enums extends KebsEnumeratum with KebsValueEnumeratum
  object Uppercase
      extends DefaultJsonProtocol
      with KebsSprayJson
      with KebsEnumeratum
      with KebsValueEnumeratum
      with KebsSprayJsonEnumsUppercase
      with KebsSprayJsonValueEnums
  object Lowercase
      extends DefaultJsonProtocol
      with KebsSprayJson
      with KebsEnumeratum
      with KebsValueEnumeratum
      with KebsSprayJsonEnumsLowercase
      with KebsSprayJsonValueEnums
  object Renaming extends KebsEnumeratum with KebsSprayJsonEnumsUppercase {
    override def namedJsonFormat[E](`enum`: EnumLike[E], naming: EnumNaming): JsonFormat[E] =
      super.namedJsonFormat(`enum`, EnumNaming.screamingSnakeCase)
  }

  private val paint = Paint(Color.DarkBlue, Level.High)

  private def json(color: String): JsValue = JsObject("color" -> JsString(color), "level" -> JsNumber(2))

  test("a variant mixed into a protocol") {
    locally {
      import Uppercase._
      paint.toJson shouldBe json("DARKBLUE")
      json("DARKBLUE").convertTo[Paint] shouldBe paint
    }
    locally {
      import Lowercase._
      paint.toJson shouldBe json("darkblue")
      json("darkblue").convertTo[Paint] shouldBe paint
    }
  }

  test("a variant imported from its package") {
    import DefaultJsonProtocol._
    import Enums._
    locally {
      import pl.iterators.kebs.sprayjson.enums.uppercase._
      (Color.DarkBlue: Color).toJson shouldBe JsString("DARKBLUE")
      (Level.High: Level).toJson shouldBe JsNumber(2)
    }
    locally {
      import pl.iterators.kebs.sprayjson.enums.lowercase._
      (Color.DarkBlue: Color).toJson shouldBe JsString("darkblue")
      (Level.High: Level).toJson shouldBe JsNumber(2)
    }
  }

  test("spray's jsonFormat can be called next to an imported variant") {
    import DefaultJsonProtocol._
    import Enums._
    import pl.iterators.kebs.sprayjson.enums.uppercase._
    implicit val paintFormat: RootJsonFormat[Paint] = jsonFormat(Paint.apply, "c", "l")
    paint.toJson shouldBe JsObject("c" -> JsString("DARKBLUE"), "l" -> JsNumber(2))
  }

  test("a variant uses the methods of the protocol it is mixed into") {
    import Renaming._
    (Color.DarkBlue: Color).toJson shouldBe JsString("DARK_BLUE")
    JsString("DARK_BLUE").convertTo[Color] shouldBe Color.DarkBlue
  }
}
