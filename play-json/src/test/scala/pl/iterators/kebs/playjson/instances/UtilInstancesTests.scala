package pl.iterators.kebs.playjson.instances

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.valueclasses.ValueClassLike
import pl.iterators.kebs.instances.UtilInstances
import pl.iterators.kebs.testkit.samples
import play.api.libs.json.{Format, JsError, JsString, JsSuccess}

import java.util.{Currency, Locale, UUID}

class UtilInstancesTests extends AnyFunSuite with Matchers with UtilInstances {
  private def isScalaJS = System.getProperty("java.vm.name") == "Scala.js"
  import pl.iterators.kebs.playjson._
  test("a type with an InstanceConverter has no ValueClassLike") {

    "implicitly[ValueClassLike[Currency, String]]" shouldNot typeCheck
    "implicitly[ValueClassLike[String, Currency]]" shouldNot typeCheck
    "implicitly[ValueClassLike[Locale, String]]" shouldNot typeCheck
    "implicitly[ValueClassLike[String, Locale]]" shouldNot typeCheck
    "implicitly[ValueClassLike[UUID, String]]" shouldNot typeCheck
    "implicitly[ValueClassLike[String, UUID]]" shouldNot typeCheck
  }

  test("a Currency is written in its standard format and read back") {
    if (!isScalaJS) {
      val jf    = implicitly[Format[Currency]]
      val value = samples.currency
      val obj   = Currency.getInstance(value)

      jf.writes(obj) shouldBe JsString(value)
      jf.reads(JsString(value)) shouldBe JsSuccess(obj)
    }
  }

  test("what is not a Currency is rejected") {
    val jf    = implicitly[Format[Currency]]
    val value = samples.notACurrency

    jf.reads(JsString(value)) shouldBe a[JsError]
  }

  test("a Locale is written in its standard format and read back") {
    val jf    = implicitly[Format[Locale]]
    val value = samples.locale
    val obj   = Locale.forLanguageTag(value)

    jf.writes(obj) shouldBe JsString(value)
    jf.reads(JsString(value)) shouldBe JsSuccess(obj)
  }

  test("a UUID is written in its standard format and read back") {
    val jf    = implicitly[Format[UUID]]
    val value = samples.uuid
    val obj   = UUID.fromString(value)

    jf.writes(obj) shouldBe JsString(value)
    jf.reads(JsString(value)) shouldBe JsSuccess(obj)
  }

  test("what is not a UUID is rejected") {
    val jf    = implicitly[Format[UUID]]
    val value = samples.notAUuid

    jf.reads(JsString(value)) shouldBe a[JsError]
  }
}
