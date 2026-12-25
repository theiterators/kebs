package pl.iterators.kebs.sprayjson.formats

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.enumeratum.{KebsEnumeratum, KebsValueEnumeratum}
import pl.iterators.kebs.testkit.model._
import spray.json._

import scala.annotation.nowarn

// kebs 2 had the enum traits in pl.iterators.kebs.sprayjson
@nowarn("cat=deprecation")
object SprayEnumImportTests {
  trait Support extends DefaultJsonProtocol with KebsEnumeratum with KebsValueEnumeratum

  object Kebs2 {
    import pl.iterators.kebs.sprayjson.{KebsSprayJson, KebsSprayJsonEnums, KebsSprayJsonValueEnums}
    object Protocol extends Support with KebsSprayJson with KebsSprayJsonEnums with KebsSprayJsonValueEnums
  }
  object Kebs2Wildcard {
    import pl.iterators.kebs.sprayjson._
    object Protocol extends Support with KebsSprayJson with KebsSprayJsonEnums with KebsSprayJsonValueEnums
  }
  object BothWildcards {
    import pl.iterators.kebs.sprayjson._
    import pl.iterators.kebs.sprayjson.enums._
    object Protocol extends Support with KebsSprayJson with KebsSprayJsonEnums with KebsSprayJsonValueEnums
  }
  object BothWildcardsReversed {
    import pl.iterators.kebs.sprayjson.enums._
    import pl.iterators.kebs.sprayjson._
    object Protocol extends Support with KebsSprayJson with KebsSprayJsonEnums with KebsSprayJsonValueEnums
  }
  object Kebs2AndWildcard {
    import pl.iterators.kebs.sprayjson.{KebsSprayJson, KebsSprayJsonEnums, KebsSprayJsonValueEnums}
    object Inner {
      import pl.iterators.kebs.sprayjson.enums._
      object Protocol extends Support with KebsSprayJson with KebsSprayJsonEnums with KebsSprayJsonValueEnums
    }
  }
}

class SprayEnumImportTests extends AnyFunSuite with Matchers {
  import SprayEnumImportTests._

  private def check(color: JsonFormat[Color], level: JsonFormat[Level]) = {
    color.write(Color.DarkBlue) shouldBe JsString("DarkBlue")
    level.write(Level.High) shouldBe JsNumber(2)
  }

  test("the imports of kebs 2") {
    import Kebs2.Protocol._
    check(implicitly, implicitly)
  }

  test("a wildcard import of the module's package") {
    import Kebs2Wildcard.Protocol._
    check(implicitly, implicitly)
  }

  test("the enums package next to it") {
    locally {
      import BothWildcards.Protocol._
      check(implicitly, implicitly)
    }
    locally {
      import BothWildcardsReversed.Protocol._
      check(implicitly, implicitly)
    }
    locally {
      import Kebs2AndWildcard.Inner.Protocol._
      check(implicitly, implicitly)
    }
  }
}
