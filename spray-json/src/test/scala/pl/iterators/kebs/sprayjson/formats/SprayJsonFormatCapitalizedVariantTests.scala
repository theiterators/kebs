package pl.iterators.kebs.sprayjson.formats

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.valueclasses.CaseClass1ToValueClass
import pl.iterators.kebs.sprayjson.KebsSprayJsonCapitalized
import spray.json.{DefaultJsonProtocol, JsNumber, JsObject, JsString, JsonFormat, RootJsonFormat}

class SprayJsonFormatCapitalizedVariantTests extends AnyFunSuite with Matchers {
  object KebsProtocol extends DefaultJsonProtocol with KebsSprayJsonCapitalized with CaseClass1ToValueClass
  import KebsProtocol._

  case class C(anInteger: Int)
  case class D(intField: Int, stringField: String)
  case object F

  case class Compound(CField: C, DField: D)

  test("a one-field case class is written as its field, as without the variant") {
    val jf = implicitly[JsonFormat[C]]
    jf.write(C(10)) shouldBe JsNumber(10)
    jf.read(JsNumber(10)) shouldBe C(10)
  }

  test("a case object is an empty object, as without the variant") {
    val jf = implicitly[RootJsonFormat[F.type]]
    jf.write(F) shouldBe JsObject()
    jf.read(JsObject()) shouldBe F
  }

  test("the field name in the root format of a one-field case class is capitalized") {
    val jf = implicitly[RootJsonFormat[C]]
    jf.write(C(10)) shouldBe JsObject("AnInteger" -> JsNumber(10))
    jf.read(JsObject("AnInteger" -> JsNumber(0))) shouldBe C(0)
  }

  test("the field names of a case class are capitalized") {
    val jf = implicitly[RootJsonFormat[D]]
    jf.write(D(10, "abcd")) shouldBe JsObject("IntField" -> JsNumber(10), "StringField" -> JsString("abcd"))
    jf.read(JsObject("IntField" -> JsNumber(5), "StringField" -> JsString("abcdef"))) shouldBe D(5, "abcdef")
  }

  test("the field names of a case class are capitalized in a JsonFormat too") {
    val jf = implicitly[JsonFormat[D]]
    jf.write(D(10, "abcd")) shouldBe JsObject("IntField" -> JsNumber(10), "StringField" -> JsString("abcd"))
    jf.read(JsObject("IntField" -> JsNumber(5), "StringField" -> JsString("abcdef"))) shouldBe D(5, "abcdef")
  }

  test("the field names of nested case classes are capitalized") {
    val jf = implicitly[JsonFormat[Compound]]
    jf.write(Compound(C(5), D(10, "abcd"))) shouldBe JsObject(
      "CField" -> JsNumber(5),
      "DField" -> JsObject("IntField" -> JsNumber(10), "StringField" -> JsString("abcd"))
    )

    jf.read(
      JsObject("CField" -> JsNumber(10), "DField" -> JsObject("IntField" -> JsNumber(100), "StringField" -> JsString("abb")))
    ) shouldBe Compound(C(10), D(100, "abb"))
  }
}
