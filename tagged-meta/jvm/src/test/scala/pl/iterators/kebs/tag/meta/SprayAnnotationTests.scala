package pl.iterators.kebs.tag.meta

import _root_.spray.json._
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.sprayjson.KebsSprayJson
import pl.iterators.kebs.tagged._

@tagged object SprayTestTags {
  trait NameTag
  trait IdTag[+A]
  trait PositiveIntTag

  type Name  = String @@ NameTag
  type Id[A] = Int @@ IdTag[A]

  type PositiveInt = Int @@ PositiveIntTag
  object PositiveInt {
    sealed trait Error
    case object Negative extends Error
    case object Zero     extends Error

    def validate(i: Int): Either[Error, Int] = if (i == 0) Left(Zero) else if (i < 0) Left(Negative) else Right(i)
  }
}

@tagged trait SprayTestTagsTrait {
  trait OrdinaryTag
  trait NegativeIntTag

  type Ordinary = String @@ OrdinaryTag

  type NegativeInt = Int @@ NegativeIntTag
  object NegativeInt {
    sealed trait Error
    case object Positive extends Error
    case object Zero     extends Error

    def validate(i: Int) = if (i == 0) Left(Zero) else if (i > 0) Left(Positive) else Right(i)
  }
}

object SprayTestTagsFromTrait extends SprayTestTagsTrait

class SprayAnnotationTests extends AnyFunSuite with Matchers with KebsSprayJson with DefaultJsonProtocol {
  test("a spray-json format generated in an object") {
    import SprayTestTags._
    implicitly[JsonReader[Name]].read(JsString("Joe")) shouldEqual "Joe"
  }

  test("a spray-json format generated in a trait") {
    import SprayTestTagsFromTrait._
    implicitly[JsonReader[Ordinary]].read(JsString("Joe")) shouldEqual "Joe"
  }

  test("a spray-json format generated for a generic tag") {
    import SprayTestTags._
    trait Marker
    implicitly[JsonReader[Id[Marker]]].read(JsNumber(10)) shouldEqual 10
  }

  test("a spray-json format generated in an object validates") {
    import SprayTestTags._
    val reader = implicitly[JsonReader[PositiveInt]]
    a[DeserializationException] shouldBe thrownBy(reader.read(JsNumber(-10)))
    reader.read(JsNumber(10)) shouldEqual 10
  }

  test("a spray-json format generated in a trait validates") {
    import SprayTestTagsFromTrait._
    val reader = implicitly[JsonReader[NegativeInt]]
    a[DeserializationException] shouldBe thrownBy(reader.read(JsNumber(10)))
    reader.read(JsNumber(-10)) shouldEqual -10
  }

  case class C(i: Int, j: SprayTestTags.PositiveInt)
  test("a spray-json format of a tagged field is found in the tag's companion") {
    val format: JsonFormat[C] = jsonFormat2(C.apply)
    format.read(JsObject("i" -> JsNumber(1), "j" -> JsNumber(2))).j shouldEqual 2
  }
}
