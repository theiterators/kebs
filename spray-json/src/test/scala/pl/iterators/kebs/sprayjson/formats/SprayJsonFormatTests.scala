package pl.iterators.kebs.sprayjson.formats

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.valueclasses.CaseClass1ToValueClass
import pl.iterators.kebs.sprayjson.KebsSprayJson
import spray.json._

import java.util.UUID
import scala.annotation.nowarn

class SprayJsonFormatTests extends AnyFunSuite with Matchers {
  object KebsProtocol extends DefaultJsonProtocol with KebsSprayJson with CaseClass1ToValueClass
  import KebsProtocol._

  case class C(i: Int)
  case class D(i: Int, s: String)
  case class E(noFormat: UUID)
  case object F

  case class DTO1(c: C)
  case class DTO2(c: Option[C])
  case class Compound(c: C, d: D)

  case class Parametrized1[T](field: T)
  case class Parametrized2[T0, T1](field1: T0, field2: T1)

  test("a one-field case class is written as its field") {
    val jf = implicitly[JsonFormat[C]]
    jf.write(C(10)) shouldBe JsNumber(10)
    jf.read(JsNumber(10)) shouldBe C(10)
  }

  test("a one-field case class has no format when its field has none") {
    "implicitly[JsonFormat[E]]" shouldNot typeCheck
  }

  test("a generic one-field case class is written as its field") {
    val jf = implicitly[JsonFormat[Parametrized1[Double]]]
    jf.write(Parametrized1(15.0)) shouldBe JsNumber(15.0)
    jf.read(JsNumber(15.0)) shouldBe Parametrized1(15.0)
  }

  test("a case object is an empty object") {
    val jf = implicitly[RootJsonFormat[F.type]]
    jf.write(F) shouldBe JsObject()
    jf.read(JsObject()) shouldBe F
  }

  test("the root format of a one-field case class is an object") {
    val jf = implicitly[RootJsonFormat[C]]
    jf.write(C(10)) shouldBe JsObject("i" -> JsNumber(10))
    jf.read(JsObject("i" -> JsNumber(0))) shouldBe C(0)
  }

  test("a case class is an object of its fields") {
    val jf = implicitly[RootJsonFormat[D]]
    jf.write(D(10, "abcd")) shouldBe JsObject("i" -> JsNumber(10), "s" -> JsString("abcd"))
    jf.read(JsObject("i" -> JsNumber(5), "s" -> JsString("abcdef"))) shouldBe D(5, "abcdef")
  }

  test("a one-field case class has no root format when its field has none") {
    "implicitly[RootJsonFormat[E]]" shouldNot typeCheck
  }

  test("a generic case class is an object of its fields") {
    val jf = implicitly[RootJsonFormat[Parametrized2[Int, String]]]
    jf.write(Parametrized2(10, "abcd")) shouldBe JsObject("field1" -> JsNumber(10), "field2" -> JsString("abcd"))
    jf.read(JsObject("field1" -> JsNumber(5), "field2" -> JsString("abcdef"))) shouldBe Parametrized2(5, "abcdef")
  }

  test("a case class is an object of its fields as a JsonFormat too") {
    val jf = implicitly[JsonFormat[D]]
    jf.write(D(10, "abcd")) shouldBe JsObject("i" -> JsNumber(10), "s" -> JsString("abcd"))
    jf.read(JsObject("i" -> JsNumber(5), "s" -> JsString("abcdef"))) shouldBe D(5, "abcdef")
  }

  test("a field of a one-field case class type is flat") {
    val jf = implicitly[RootJsonFormat[DTO1]]
    jf.write(DTO1(C(10))) shouldBe JsObject("c" -> JsNumber(10))
    jf.read(JsObject("c" -> JsNumber(10))) shouldBe DTO1(C(10))
  }

  test("an optional field of a one-field case class type is flat, and None when it is missing") {
    val jf = implicitly[RootJsonFormat[DTO2]]
    jf.write(DTO2(Some(C(10)))) shouldBe JsObject("c" -> JsNumber(10))
    jf.read(JsObject()) shouldBe DTO2(None)
  }

  test("flat fields and object fields next to each other") {
    val jf = implicitly[JsonFormat[Compound]]
    jf.write(Compound(C(5), D(10, "abcd"))) shouldBe JsObject(
      "c" -> JsNumber(5),
      "d" -> JsObject("i" -> JsNumber(10), "s" -> JsString("abcd"))
    )
    jf.read(JsObject("c" -> JsNumber(10), "d" -> JsObject("i" -> JsNumber(100), "s" -> JsString("abb")))) shouldBe Compound(
      C(10),
      D(100, "abb")
    )
  }

  case class Inner(a: Int)
  case class Wrapper(a: Inner)
  case class Holder(a: Wrapper)

  test("a root format is found inside a pattern match (bug: value <none>)") {
    val anything = 0
    anything match {
      case 0 => implicitly[RootJsonFormat[Holder]]
      case _ => ()
    }
  }

  case class Thing(thingId: String, parent: Option[Thing])
  // the deprecated alias keeps working
  @nowarn("cat=deprecation")
  implicit val thingFormat: RootJsonFormat[Thing] = jsonFormatRec[Thing]

  test("the deprecated jsonFormatRec derives a recursive case class (bug: mutually recursive)") {
    val t  = Thing("child", Some(Thing("parent", None)))
    val jf = implicitly[JsonFormat[Thing]]
    jf.write(t) shouldBe JsObject("thingId" -> JsString("child"), "parent" -> JsObject("thingId" -> JsString("parent")))
    jf.read(
      JsObject(
        "thingId" -> JsString("child"),
        "parent"  -> JsObject("thingId" -> JsString("parent"), "parent" -> JsObject("thingId" -> JsString("grandparent")))
      )
    ) shouldBe Thing("child", Some(Thing("parent", Some(Thing("grandparent", None)))))
  }

  case class Book(name: String, chapters: List[Chapter])
  case class Chapter(name: String)

  implicit val chapterRootFormat: RootJsonFormat[Chapter] = deriveFormat[Chapter]

  test("a one-field case class with a root format of its own is an object inside a list") {
    val json =
      """
        | {
        |   "name": "Functional Programming in Scala",
        |   "chapters": [{"name":"first"}, {"name":"second"}]
        | }
      """.stripMargin

    json.parseJson.convertTo[Book] shouldBe Book(
      name = "Functional Programming in Scala",
      chapters = List(Chapter("first"), Chapter("second"))
    )
  }

  test("a case class with more than 22 fields (issue #7)") {
    import pl.iterators.kebs.testkit.wide._

    val jf   = implicitly[JsonFormat[ClassWith23Fields]]
    val obj  = ClassWith23Fields.Example
    val json = JsObject(
      Map(
        "f1"             -> JsString("f1 value"),
        "f2"             -> JsNumber(2),
        "f3"             -> JsNumber(3),
        "f5"             -> JsString("f5 value"),
        "fieldNumberSix" -> JsString("six"),
        "f7"             -> JsArray(JsString("f7 value 1"), JsString("f7 value 2")),
        "f8"             -> JsString("f8 value"),
        "f9"             -> JsString("f9 value"),
        "f10"            -> JsString("f10 value"),
        "f11"            -> JsString("f11 value"),
        "f12"            -> JsString("f12 value"),
        "f13"            -> JsString("f13 value"),
        "f14"            -> JsString("f14 value"),
        "f15"            -> JsString("f15 value"),
        "f16"            -> JsString("f16 value"),
        "f17"            -> JsString("f17 value"),
        "f18"            -> JsString("f18 value"),
        "f19"            -> JsString("f19 value"),
        "f20"            -> JsString("f20 value"),
        "f21"            -> JsString("f21 value"),
        "f22"            -> JsString("f22 value"),
        "f23"            -> JsBoolean(true)
      )
    )

    jf.write(obj) shouldBe json
    jf.read(json) shouldBe obj
  }

  test("NullOptions writes None as null in a case class with more than 22 fields (issue #73)") {
    object KebsProtocolNullOptions extends DefaultJsonProtocol with KebsSprayJson with NullOptions

    import KebsProtocolNullOptions._
    import pl.iterators.kebs.testkit.wide._

    val jf   = implicitly[JsonFormat[ClassWith23Fields]]
    val obj  = ClassWith23Fields.Example
    val json = JsObject(
      Map(
        "f1"             -> JsString("f1 value"),
        "f2"             -> JsNumber(2),
        "f3"             -> JsNumber(3),
        "f4"             -> JsNull,
        "f5"             -> JsString("f5 value"),
        "fieldNumberSix" -> JsString("six"),
        "f7"             -> JsArray(JsString("f7 value 1"), JsString("f7 value 2")),
        "f8"             -> JsString("f8 value"),
        "f9"             -> JsString("f9 value"),
        "f10"            -> JsString("f10 value"),
        "f11"            -> JsString("f11 value"),
        "f12"            -> JsString("f12 value"),
        "f13"            -> JsString("f13 value"),
        "f14"            -> JsString("f14 value"),
        "f15"            -> JsString("f15 value"),
        "f16"            -> JsString("f16 value"),
        "f17"            -> JsString("f17 value"),
        "f18"            -> JsString("f18 value"),
        "f19"            -> JsString("f19 value"),
        "f20"            -> JsString("f20 value"),
        "f21"            -> JsString("f21 value"),
        "f22"            -> JsString("f22 value"),
        "f23"            -> JsBoolean(true)
      )
    )

    jf.write(obj) shouldBe json
    jf.read(json) shouldBe obj
  }

  case class Request(region: String, currency: String, date: String, code: String, items: List[RequestItem])
  case class RequestItem(itemCode: String, language: String, answers: Option[List[Answer]], requirements: String, travellers: String)
  case class Answer(answer: String)

  test("a case class with a list of case classes with optional lists has a format (issue #11)") {
    "implicitly[JsonFormat[Request]]" should compile
  }

  test("a case class with more than 22 fields inside another one (issue #78)") {
    import pl.iterators.kebs.testkit.wide._

    val jf = implicitly[JsonFormat[ClassWith23FieldsNested]]

    val obj  = ClassWith23FieldsNested.Example
    val json = JsObject(
      Map(
        "f1" -> JsString("f1 value"),
        "f2" -> JsObject(
          "f1"             -> JsString("f1 value"),
          "f2"             -> JsNumber(2),
          "f3"             -> JsNumber(3),
          "f5"             -> JsString("f5 value"),
          "fieldNumberSix" -> JsString("six"),
          "f7"             -> JsArray(JsString("f7 value 1"), JsString("f7 value 2")),
          "f8"             -> JsString("f8 value"),
          "f9"             -> JsString("f9 value"),
          "f10"            -> JsString("f10 value"),
          "f11"            -> JsString("f11 value"),
          "f12"            -> JsString("f12 value"),
          "f13"            -> JsString("f13 value"),
          "f14"            -> JsString("f14 value"),
          "f15"            -> JsString("f15 value"),
          "f16"            -> JsString("f16 value"),
          "f17"            -> JsString("f17 value"),
          "f18"            -> JsString("f18 value"),
          "f19"            -> JsString("f19 value"),
          "f20"            -> JsString("f20 value"),
          "f21"            -> JsString("f21 value"),
          "f22"            -> JsString("f22 value"),
          "f23"            -> JsBoolean(true)
        ),
        "f3"             -> JsNumber(3),
        "f5"             -> JsString("f5 value"),
        "fieldNumberSix" -> JsString("six"),
        "f7"             -> JsArray(JsString("f7 value 1"), JsString("f7 value 2")),
        "f8"             -> JsString("f8 value"),
        "f9"             -> JsString("f9 value"),
        "f10"            -> JsString("f10 value"),
        "f11"            -> JsString("f11 value"),
        "f12"            -> JsString("f12 value"),
        "f13"            -> JsString("f13 value"),
        "f14"            -> JsString("f14 value"),
        "f15"            -> JsString("f15 value"),
        "f16"            -> JsString("f16 value"),
        "f17"            -> JsString("f17 value"),
        "f18"            -> JsString("f18 value"),
        "f19"            -> JsString("f19 value"),
        "f20"            -> JsString("f20 value"),
        "f21"            -> JsString("f21 value"),
        "f22"            -> JsString("f22 value"),
        "f23"            -> JsBoolean(true)
      )
    )

    jf.write(obj) shouldBe json
    jf.read(json) shouldBe obj
  }

}
