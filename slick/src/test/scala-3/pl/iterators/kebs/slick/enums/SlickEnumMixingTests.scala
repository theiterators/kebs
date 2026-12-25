package pl.iterators.kebs.slick.enums

import com.github.tminglei.slickpg.ExPostgresProfile
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.slick.KebsSlickSupport

import scala.compiletime.testing.typeCheckErrors

// Scala 2 rejects these too, in a phase that ScalaTest's macros do not run
class SlickEnumMixingTests extends AnyFunSuite with Matchers {
  test("mixing KebsEnumImplicits with a casing variant does not compile") {
    typeCheckErrors(
      "trait P extends ExPostgresProfile with KebsSlickSupport { trait API extends KebsEnumImplicits with KebsUppercaseEnumImplicits }"
    ).map(_.message).mkString should include("kebsSlickEnums")
    typeCheckErrors(
      "trait P extends ExPostgresProfile with KebsSlickSupport { trait API extends KebsEnumImplicits with KebsLowercaseEnumImplicits }"
    ).map(_.message).mkString should include("kebsSlickEnums")
  }

  test("mixing two casing variants does not compile") {
    typeCheckErrors(
      "trait P extends ExPostgresProfile with KebsSlickSupport { trait API extends KebsUppercaseEnumImplicits with KebsLowercaseEnumImplicits }"
    ).map(_.message).mkString should include("inherits conflicting members")
  }
}
