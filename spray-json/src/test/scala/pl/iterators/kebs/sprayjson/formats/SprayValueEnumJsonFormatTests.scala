package pl.iterators.kebs.sprayjson.formats

import enumeratum.values.{LongEnum, LongEnumEntry}
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.enums.{ValueEnumLike, ValueEnumLikeEntry}
import pl.iterators.kebs.enumeratum.KebsValueEnumeratum
import pl.iterators.kebs.sprayjson.KebsSprayJson
import pl.iterators.kebs.sprayjson.enums.{KebsSprayJsonEnums, KebsSprayJsonValueEnums}
import spray.json._

class SprayValueEnumJsonFormatTests extends AnyFunSuite with Matchers with KebsValueEnumeratum {
  sealed abstract class LongGreeting(val value: Long) extends LongEnumEntry with ValueEnumLikeEntry[Long]

  object LongGreeting extends LongEnum[LongGreeting] {
    val values = findValues

    case object Hello   extends LongGreeting(0L)
    case object GoodBye extends LongGreeting(1L)
    case object Hi      extends LongGreeting(2L)
    case object Bye     extends LongGreeting(3L)
  }

  import LongGreeting._

  object KebsProtocol extends DefaultJsonProtocol with KebsSprayJson with KebsSprayJsonEnums with KebsSprayJsonValueEnums

  test("a value enum is written and read by value") {
    import KebsProtocol._
    val jf = implicitly[JsonFormat[LongGreeting]]
    jf.read(JsNumber(0)) shouldBe Hello
    jf.read(JsNumber(1)) shouldBe GoodBye
    jf.write(Hello) shouldBe JsNumber(0)
    jf.write(GoodBye) shouldBe JsNumber(1)
  }

  test("a value that no entry has is reported with the values there are") {
    import KebsProtocol._
    val jf = implicitly[JsonFormat[LongGreeting]]
    the[DeserializationException] thrownBy jf.read(JsNumber(4)) should have message "4 is not a member of 0, 1, 2, 3"
  }

  test("an unknown value is reported with the known ones in declaration order") {
    final case class Letter(value: String) extends ValueEnumLikeEntry[String]
    import KebsProtocol._
    val letters = jsonFormatValue(ValueEnumLike[String, Letter](List("f", "e", "d", "c", "b", "a").map(Letter(_))))
    the[DeserializationException] thrownBy letters.read(JsString("x")) should have message "x is not a member of f, e, d, c, b, a"
  }
}
