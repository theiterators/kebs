package pl.iterators.kebs.sprayjson.formats

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.valueclasses.CaseClass1ToValueClass
import pl.iterators.kebs.sprayjson.KebsSprayJsonSnakified
import spray.json.{DefaultJsonProtocol, JsArray, JsBoolean, JsNull, JsNumber, JsObject, JsString, JsonFormat, NullOptions, RootJsonFormat}

class SprayJsonFormatSnakifiedVariantTests extends AnyFunSuite with Matchers {
  object KebsProtocol extends DefaultJsonProtocol with KebsSprayJsonSnakified with CaseClass1ToValueClass

  case class C(anInteger: Int)
  case class D(intField: Int, stringField: String)
  case object F

  case class Compound(CField: C, DField: D)

  test("a one-field case class is written as its field, as without the variant") {
    import KebsProtocol._

    val jf = implicitly[JsonFormat[C]]
    jf.write(C(10)) shouldBe JsNumber(10)
    jf.read(JsNumber(10)) shouldBe C(10)
  }

  test("a case object is an empty object, as without the variant") {
    import KebsProtocol._

    val jf = implicitly[RootJsonFormat[F.type]]
    jf.write(F) shouldBe JsObject()
    jf.read(JsObject()) shouldBe F
  }

  test("the field name in the root format of a one-field case class is in snake case") {
    import KebsProtocol._

    val jf = implicitly[RootJsonFormat[C]]
    jf.write(C(10)) shouldBe JsObject("an_integer" -> JsNumber(10))
    jf.read(JsObject("an_integer" -> JsNumber(0))) shouldBe C(0)
  }

  test("the field names of a case class are in snake case") {
    import KebsProtocol._

    val jf = implicitly[RootJsonFormat[D]]
    jf.write(D(10, "abcd")) shouldBe JsObject("int_field" -> JsNumber(10), "string_field" -> JsString("abcd"))
    jf.read(JsObject("int_field" -> JsNumber(5), "string_field" -> JsString("abcdef"))) shouldBe D(5, "abcdef")
  }

  test("the field names of a case class are in snake case in a JsonFormat too") {
    import KebsProtocol._

    val jf = implicitly[JsonFormat[D]]
    jf.write(D(10, "abcd")) shouldBe JsObject("int_field" -> JsNumber(10), "string_field" -> JsString("abcd"))
    jf.read(JsObject("int_field" -> JsNumber(5), "string_field" -> JsString("abcdef"))) shouldBe D(5, "abcdef")
  }

  test("the field names of nested case classes are in snake case") {
    import KebsProtocol._

    val jf = implicitly[JsonFormat[Compound]]
    jf.write(Compound(C(5), D(10, "abcd"))) shouldBe JsObject(
      "c_field" -> JsNumber(5),
      "d_field" -> JsObject("int_field" -> JsNumber(10), "string_field" -> JsString("abcd"))
    )

    jf.read(
      JsObject("c_field" -> JsNumber(10), "d_field" -> JsObject("int_field" -> JsNumber(100), "string_field" -> JsString("abb")))
    ) shouldBe Compound(C(10), D(100, "abb"))
  }

  test("the field names of a case class with more than 22 fields are in snake case (issue #7)") {
    import pl.iterators.kebs.testkit.wide._
    import KebsProtocol._

    val jf   = implicitly[JsonFormat[ClassWith23Fields]]
    val obj  = ClassWith23Fields.Example
    val json = JsObject(
      Map(
        "f1"               -> JsString("f1 value"),
        "f2"               -> JsNumber(2),
        "f3"               -> JsNumber(3),
        "f5"               -> JsString("f5 value"),
        "field_number_six" -> JsString("six"),
        "f7"               -> JsArray(JsString("f7 value 1"), JsString("f7 value 2")),
        "f8"               -> JsString("f8 value"),
        "f9"               -> JsString("f9 value"),
        "f10"              -> JsString("f10 value"),
        "f11"              -> JsString("f11 value"),
        "f12"              -> JsString("f12 value"),
        "f13"              -> JsString("f13 value"),
        "f14"              -> JsString("f14 value"),
        "f15"              -> JsString("f15 value"),
        "f16"              -> JsString("f16 value"),
        "f17"              -> JsString("f17 value"),
        "f18"              -> JsString("f18 value"),
        "f19"              -> JsString("f19 value"),
        "f20"              -> JsString("f20 value"),
        "f21"              -> JsString("f21 value"),
        "f22"              -> JsString("f22 value"),
        "f23"              -> JsBoolean(true)
      )
    )

    jf.write(obj) shouldBe json
    jf.read(json) shouldBe obj
  }

  test("NullOptions writes None as null under a snake case name, with more than 22 fields (issue #73)") {
    object KebsProtocolNullOptions extends DefaultJsonProtocol with KebsSprayJsonSnakified with NullOptions with CaseClass1ToValueClass

    import KebsProtocolNullOptions._
    import pl.iterators.kebs.testkit.wide._

    val jf   = implicitly[JsonFormat[ClassWith23Fields]]
    val obj  = ClassWith23Fields.Example
    val json = JsObject(
      Map(
        "f1"               -> JsString("f1 value"),
        "f2"               -> JsNumber(2),
        "f3"               -> JsNumber(3),
        "f4"               -> JsNull,
        "f5"               -> JsString("f5 value"),
        "field_number_six" -> JsString("six"),
        "f7"               -> JsArray(JsString("f7 value 1"), JsString("f7 value 2")),
        "f8"               -> JsString("f8 value"),
        "f9"               -> JsString("f9 value"),
        "f10"              -> JsString("f10 value"),
        "f11"              -> JsString("f11 value"),
        "f12"              -> JsString("f12 value"),
        "f13"              -> JsString("f13 value"),
        "f14"              -> JsString("f14 value"),
        "f15"              -> JsString("f15 value"),
        "f16"              -> JsString("f16 value"),
        "f17"              -> JsString("f17 value"),
        "f18"              -> JsString("f18 value"),
        "f19"              -> JsString("f19 value"),
        "f20"              -> JsString("f20 value"),
        "f21"              -> JsString("f21 value"),
        "f22"              -> JsString("f22 value"),
        "f23"              -> JsBoolean(true)
      )
    )

    jf.write(obj) shouldBe json
    jf.read(json) shouldBe obj
  }
}
