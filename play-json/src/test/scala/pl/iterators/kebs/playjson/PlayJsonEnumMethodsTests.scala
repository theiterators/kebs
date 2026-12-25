package pl.iterators.kebs.playjson

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.enums.{EnumLike, ValueEnumLike}
import pl.iterators.kebs.enumeratum.{KebsEnumeratum, KebsValueEnumeratum}
import pl.iterators.kebs.playjson.enums.{KebsPlayJsonEnums, KebsPlayJsonValueEnums}
import pl.iterators.kebs.testkit.model._
import play.api.libs.json._

import scala.annotation.nowarn

object PlayJsonEnumMethodsTests extends KebsEnumeratum with KebsValueEnumeratum {
  val colors: EnumLike[Color]           = implicitly
  val levels: ValueEnumLike[Int, Level] = implicitly

  @nowarn("cat=deprecation")
  object Kebs2 extends KebsPlayJsonEnums with KebsPlayJsonValueEnums {
    val named     = Format(enumDecoder(colors), enumEncoder(colors))
    val uppercase = Format(uppercaseEnumDecoder(colors), uppercaseEnumEncoder(colors))
    val lowercase = Format(lowercaseEnumDecoder(colors), lowercaseEnumEncoder(colors))
    val reversed  = Format(
      enumDecoder[Color](colors, (name: String) => colors.withNameOption(name.reverse)),
      enumEncoder[Color](colors, (color: Color) => colors.getName(color).reverse)
    )
    val valued = Format(valueEnumDecoder(levels), valueEnumEncoder(levels))
  }
}

class PlayJsonEnumMethodsTests extends AnyFunSuite with Matchers {
  import PlayJsonEnumMethodsTests._

  private def check[E](format: Format[E])(value: E, json: JsValue) = {
    format.writes(value) shouldBe json
    format.reads(json) shouldBe JsSuccess(value)
  }

  test("Reads and Writes made from an enum") {
    import pl.iterators.kebs.playjson.enums._
    check(Format(enumReads(colors), enumWrites(colors)))(Color.DarkBlue, JsString("DarkBlue"))
    check(Format(uppercaseEnumReads(colors), uppercaseEnumWrites(colors)))(Color.DarkBlue, JsString("DARKBLUE"))
    check(Format(lowercaseEnumReads(colors), lowercaseEnumWrites(colors)))(Color.DarkBlue, JsString("darkblue"))
    check(Format(valueEnumReads(levels), valueEnumWrites(levels)))(Level.High, JsNumber(2))
  }

  test("the same under the names of kebs 2") {
    check(Kebs2.named)(Color.DarkBlue, JsString("DarkBlue"))
    check(Kebs2.uppercase)(Color.DarkBlue, JsString("DARKBLUE"))
    check(Kebs2.lowercase)(Color.DarkBlue, JsString("darkblue"))
    check(Kebs2.reversed)(Color.DarkBlue, JsString("eulBkraD"))
    check(Kebs2.valued)(Level.High, JsNumber(2))
  }
}
