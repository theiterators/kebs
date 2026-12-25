package pl.iterators.kebs.sprayjson.formats

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.sprayjson.KebsSprayJson
import pl.iterators.kebs.testkit.semiauto.*
import spray.json.*

import scala.annotation.nowarn
import scala.compiletime.testing.typeCheckErrors

object SprayDeprecatedFormatsTestDomain {
  object Protocol extends DefaultJsonProtocol with KebsSprayJson

  enum Color { case Red; case Mixed(r: Int, g: Int) }
}

@nowarn("cat=deprecation")
class SprayDeprecatedFormatsTests extends AnyFunSuite with Matchers {
  import SprayDeprecatedFormatsTestDomain.*
  import Protocol.*

  test("a type of the wrong shape is reported as on Scala 2") {
    val shape = "pl.iterators.kebs.testkit.semiauto.Shape"
    val inner = "pl.iterators.kebs.testkit.semiauto.Inner"
    typeCheckErrors("jsonFormatN[Shape]").map(_.message) shouldBe List(s"$shape is not a case class")
    typeCheckErrors("jsonFormatRec[Shape]").map(_.message) shouldBe List(s"$shape is not a case class")
    typeCheckErrors("jsonFormatN[String]").map(_.message).mkString should endWith("String is not a case class")
    typeCheckErrors("jsonFormatSealed[Inner]").map(_.message) shouldBe List(s"$inner is not a sealed hierarchy")
    typeCheckErrors("jsonFormatSealed[Empty.type]").map(_.message).mkString should include("is not a sealed hierarchy")
  }

  test("the cases of an enum are case classes, the enum is a sealed hierarchy") {
    jsonFormatN[Color.Red.type].write(Color.Red).compactPrint shouldBe "{}"
    jsonFormatN[Color.Mixed].write(Color.Mixed(1, 2)).compactPrint shouldBe """{"g":2,"r":1}"""
    jsonFormatSealed[Color].write(Color.Red).compactPrint shouldBe """{"Red":{}}"""
    typeCheckErrors("jsonFormatN[Color]").map(_.message).mkString should include("Color is not a case class")
  }
}
