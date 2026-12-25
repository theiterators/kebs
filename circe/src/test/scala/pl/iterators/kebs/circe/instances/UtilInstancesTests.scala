package pl.iterators.kebs.circe.instances

import io.circe.{Decoder, Encoder, Json}
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.circe.KebsCirce
import pl.iterators.kebs.core.valueclasses.ValueClassLike
import pl.iterators.kebs.instances.UtilInstances
import pl.iterators.kebs.testkit.samples

import java.util.{Currency, Locale, UUID}

class UtilInstancesTests extends AnyFunSuite with Matchers with KebsCirce with UtilInstances {
  private def isScalaJS = System.getProperty("java.vm.name") == "Scala.js"
  private def isNative  = System.getProperty("java.vm.name") == "Scala Native"
  test("a type with an InstanceConverter has no ValueClassLike") {

    "implicitly[ValueClassLike[Currency, String]]" shouldNot typeCheck
    "implicitly[ValueClassLike[String, Currency]]" shouldNot typeCheck
    "implicitly[ValueClassLike[Locale, String]]" shouldNot typeCheck
    "implicitly[ValueClassLike[String, Locale]]" shouldNot typeCheck
    "implicitly[ValueClassLike[UUID, String]]" shouldNot typeCheck
    "implicitly[ValueClassLike[String, UUID]]" shouldNot typeCheck
  }

  test("a Currency is written in its standard format and read back") {
    if (!isScalaJS && !isNative) {
      val encoder = implicitly[Encoder[Currency]]
      val decoder = implicitly[Decoder[Currency]]
      val value   = samples.currency
      val obj     = Currency.getInstance(value)

      encoder(obj) shouldBe Json.fromString(value)
      decoder(Json.fromString(value).hcursor) shouldBe Right(obj)
    }
  }

  test("what is not a Currency is rejected") {
    val decoder = implicitly[Decoder[Currency]]
    val value   = samples.notACurrency

    decoder(Json.fromString(value).hcursor) shouldBe a[Left[_, _]]
  }

  test("a Locale is written in its standard format and read back") {
    val encoder = implicitly[Encoder[Locale]]
    val decoder = implicitly[Decoder[Locale]]
    val value   = samples.locale
    val obj     = Locale.forLanguageTag(value)

    encoder(obj) shouldBe Json.fromString(value)
    decoder(Json.fromString(value).hcursor) shouldBe Right(obj)
  }

  test("a UUID is written in its standard format and read back") {
    val encoder = implicitly[Encoder[UUID]]
    val decoder = implicitly[Decoder[UUID]]
    val value   = samples.uuid
    val obj     = UUID.fromString(value)

    encoder(obj) shouldBe Json.fromString(value)
    decoder(Json.fromString(value).hcursor) shouldBe Right(obj)
  }

  test("what is not a UUID is rejected") {
    val decoder = implicitly[Decoder[UUID]]
    val value   = samples.notAUuid

    decoder(Json.fromString(value).hcursor) shouldBe a[Left[_, _]]
  }
}
