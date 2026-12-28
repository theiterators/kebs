package pl.iterators.kebs.slick.enums

import com.github.tminglei.slickpg.ExPostgresProfile
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.slick.KebsSlickSupport

import scala.compiletime.testing.typeCheckErrors

// Scala 2 rejects these too, in a phase that ScalaTest's macros do not run
class SlickEnumMixingTests extends AnyFunSuite with Matchers {
  // they differ in how a Scala 3 enum with a value is stored, so neither can silently win
  test("KebsEnumImplicits and a casing preset do not mix") {
    typeCheckErrors(
      "trait P extends ExPostgresProfile with KebsSlickSupport { trait API extends KebsEnumImplicits with KebsUppercaseEnumImplicits }"
    ).map(_.message).mkString should include("enumEntryColumn")
    typeCheckErrors(
      "trait P extends ExPostgresProfile with KebsSlickSupport { trait API extends KebsEnumImplicits with KebsLowercaseEnumImplicits }"
    ).map(_.message).mkString should include("enumEntryColumn")
  }

  test("KebsEnumImplicits and KebsSlickEnums do not mix") {
    typeCheckErrors(
      "trait P extends ExPostgresProfile with KebsSlickSupport { trait API extends KebsEnumImplicits with KebsSlickEnums }"
    ).map(_.message).mkString should include("enumEntryColumn")
  }

  test("KebsSlickEnums and KebsSlickValueEnums mix in either order") {
    typeCheckErrors(
      "trait P extends ExPostgresProfile with KebsSlickSupport { trait API extends KebsSlickValueEnums with KebsSlickEnums }"
    ) shouldBe empty
  }

  test("of two casing presets the one mixed in last counts") {
    typeCheckErrors(
      "trait P extends ExPostgresProfile with KebsSlickSupport { trait API extends KebsUppercaseEnumImplicits with KebsLowercaseEnumImplicits }"
    ) shouldBe empty
  }
}
