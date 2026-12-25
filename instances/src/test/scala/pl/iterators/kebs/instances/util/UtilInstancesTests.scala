package pl.iterators.kebs.instances.util

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.instances.UtilInstances
import pl.iterators.kebs.core.instances.InstanceConverter
import InstanceConverter.DecodeErrorException

import java.util.{Currency, Locale, UUID}

class UtilInstancesTests extends AnyFunSuite with Matchers with UtilInstances {
  private def isScalaJS     = System.getProperty("java.vm.name") == "Scala.js"
  private def isScalaNative = System.getProperty("java.vm.name") == "Scala Native"

  test("a Currency is encoded as a String and decoded back") {
    if (!isScalaJS && !isScalaNative) {
      val ico   = implicitly[InstanceConverter[Currency, String]]
      val value = "PLN"
      val obj   = Currency.getInstance(value)

      ico.encode(obj) shouldBe value
      ico.decode(value) shouldBe obj
    }
  }

  test("what is not a Currency is rejected") {
    val ico   = implicitly[InstanceConverter[Currency, String]]
    val value = "not a Currency"

    assertThrows[DecodeErrorException](ico.decode(value))
  }

  test("a Locale is encoded as a String and decoded back") {
    val ico   = implicitly[InstanceConverter[Locale, String]]
    val value = "pl-PL"
    val obj   = Locale.forLanguageTag(value)

    ico.encode(obj) shouldBe value
    ico.decode(value) shouldBe obj
  }

  test("a UUID is encoded as a String and decoded back") {
    val ico   = implicitly[InstanceConverter[UUID, String]]
    val value = "123e4567-e89b-12d3-a456-426614174000"
    val obj   = UUID.fromString(value)

    ico.encode(obj) shouldBe value
    ico.decode(value) shouldBe obj
  }

  test("what is not a UUID is rejected") {
    val ico   = implicitly[InstanceConverter[UUID, String]]
    val value = "not an UUID"

    assertThrows[DecodeErrorException](ico.decode(value))
  }
}
