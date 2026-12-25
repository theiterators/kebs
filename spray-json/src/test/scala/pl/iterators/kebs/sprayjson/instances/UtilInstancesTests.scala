package pl.iterators.kebs.sprayjson.instances

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.instances.UtilInstances
import pl.iterators.kebs.sprayjson.KebsSprayJson
import pl.iterators.kebs.testkit.samples
import spray.json._

import java.util.{Currency, Locale, UUID}

class UtilInstancesTests extends AnyFunSuite with Matchers with DefaultJsonProtocol with KebsSprayJson with UtilInstances {

  test("a type with an InstanceConverter has no ValueClassLike") {
    import pl.iterators.kebs.core.valueclasses.ValueClassLike

    "implicitly[ValueClassLike[Currency, String]]" shouldNot typeCheck
    "implicitly[ValueClassLike[String, Currency]]" shouldNot typeCheck
    "implicitly[ValueClassLike[Locale, String]]" shouldNot typeCheck
    "implicitly[ValueClassLike[String, Locale]]" shouldNot typeCheck
    "implicitly[ValueClassLike[UUID, String]]" shouldNot typeCheck
    "implicitly[ValueClassLike[String, UUID]]" shouldNot typeCheck
  }

  test("a Currency is written in its standard format and read back") {
    val jf    = implicitly[JsonFormat[Currency]]
    val value = samples.currency
    val obj   = Currency.getInstance(value)

    jf.write(obj) shouldBe JsString(value)
    jf.read(JsString(value)) shouldBe obj
  }

  test("what is not a Currency is rejected") {
    val jf    = implicitly[JsonFormat[Currency]]
    val value = samples.notACurrency

    assertThrows[DeserializationException](jf.read(JsString(value)))
  }

  test("a Locale is written in its standard format and read back") {
    val jf    = implicitly[JsonFormat[Locale]]
    val value = samples.locale
    val obj   = Locale.forLanguageTag(value)

    jf.write(obj) shouldBe JsString(value)
    jf.read(JsString(value)) shouldBe obj
  }

  test("a UUID is written in its standard format and read back") {
    val jf    = implicitly[JsonFormat[UUID]]
    val value = samples.uuid
    val obj   = UUID.fromString(value)

    jf.write(obj) shouldBe JsString(value)
    jf.read(JsString(value)) shouldBe obj
  }

  test("what is not a UUID is rejected") {
    val jf    = implicitly[JsonFormat[UUID]]
    val value = samples.notAUuid

    assertThrows[DeserializationException](jf.read(JsString(value)))
  }
}
