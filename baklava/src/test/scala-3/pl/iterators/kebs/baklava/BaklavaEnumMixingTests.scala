package pl.iterators.kebs.baklava

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.baklava.params.enums._
import pl.iterators.kebs.baklava.schema.enums._

import scala.compiletime.testing.typeCheckErrors

// Scala 2 rejects these too, in a phase that ScalaTest's macros do not run
class BaklavaEnumMixingTests extends AnyFunSuite with Matchers {
  test("mixing the base params trait with a casing variant does not compile") {
    typeCheckErrors("object O extends KebsBaklavaEnumsParams with KebsBaklavaEnumsUppercaseParams").map(_.message).mkString should include(
      "kebsBaklavaEnumsParams"
    )
    typeCheckErrors("object O extends KebsBaklavaEnumsParams with KebsBaklavaEnumsLowercaseParams").map(_.message).mkString should include(
      "kebsBaklavaEnumsParams"
    )
  }

  test("mixing the base schema trait with a casing variant does not compile") {
    typeCheckErrors("object O extends KebsBaklavaEnumsSchema with KebsBaklavaEnumsUppercaseSchema").map(_.message).mkString should include(
      "kebsBaklavaEnumsSchema"
    )
    typeCheckErrors("object O extends KebsBaklavaEnumsSchema with KebsBaklavaEnumsLowercaseSchema").map(_.message).mkString should include(
      "kebsBaklavaEnumsSchema"
    )
  }
}
