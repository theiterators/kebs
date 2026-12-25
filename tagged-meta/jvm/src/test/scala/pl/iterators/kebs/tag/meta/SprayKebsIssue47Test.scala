package pl.iterators.kebs.tag.meta

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.valueclasses.CaseClass1ToValueClass
import pl.iterators.kebs.sprayjson.KebsSprayJson
import pl.iterators.kebs.tagged._

import spray.json.{DefaultJsonProtocol, JsonFormat}

package object domain extends Domain {}

@tagged trait Domain {
  trait SomeTag
  type SomeTaggedValue = Int @@ SomeTag
}

object dto {
  import domain._
  case class SomeDto(opt: Option[SomeTaggedValue])
}

class SprayKebsIssue47Test extends AnyFunSuite with Matchers with DefaultJsonProtocol with KebsSprayJson with CaseClass1ToValueClass {
  import dto._

  test("an Option of a case class with an optional tagged field has a format (issue #47)") {
    "implicitly[JsonFormat[Option[SomeDto]]]" should compile
  }
}
