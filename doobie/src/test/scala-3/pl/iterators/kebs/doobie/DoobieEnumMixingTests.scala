package pl.iterators.kebs.doobie

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.doobie.enums.{KebsDoobieEnums, KebsDoobieEnumsLowercase, KebsDoobieEnumsUppercase}

import scala.compiletime.testing.typeCheckErrors

// Scala 2 rejects these too, in a phase that ScalaTest's macros do not run
class DoobieEnumMixingTests extends AnyFunSuite with Matchers {
  test("mixing the base trait with a casing variant does not compile") {
    typeCheckErrors("object O extends KebsDoobieEnums with KebsDoobieEnumsUppercase").map(_.message).mkString should include(
      "kebsDoobieEnums"
    )
    typeCheckErrors("object O extends KebsDoobieEnums with KebsDoobieEnumsLowercase").map(_.message).mkString should include(
      "kebsDoobieEnums"
    )
  }

  test("mixing two casing variants does not compile") {
    typeCheckErrors("object O extends KebsDoobieEnumsUppercase with KebsDoobieEnumsLowercase").map(_.message).mkString should include(
      "inherits conflicting members"
    )
  }
}
