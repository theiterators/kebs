package kebstest.setups

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.testkit.model.Color
import pureconfig.{ConfigReader, ConfigSource}

object DerivesImported {
  import Conventions.*
  final case class Settings(color: Color, others: List[Color]) derives ConfigReader
}

object DerivesInCompanion {
  final case class Settings(color: Color, others: List[Color]) derives ConfigReader
  object Settings extends Conventions
}

// what docs/pureconfig.md says of a derives clause
class PureConfigDerivesSetupTests extends AnyFunSuite with Matchers {
  private val colors = "color = red, others = [darkBlue]"

  test("the object is imported where the class is declared") {
    ConfigSource.string(colors).load[DerivesImported.Settings] shouldBe Right(DerivesImported.Settings(Color.Red, List(Color.DarkBlue)))
  }

  test("the object is exported into the package of the class") {
    ConfigSource.string(colors).load[exported.Settings] shouldBe Right(exported.Settings(Color.Red, List(Color.DarkBlue)))
  }

  test("an export of the givens alone leaves kebs' instances out") {
    assertCompiles("object Scope { export Conventions.*; val reader = summon[ConfigReader[Color]] }")
    assertDoesNotCompile("object Scope { export Conventions.given; val reader = summon[ConfigReader[Color]] }")
  }

  test("the companion of the class has the instances") {
    ConfigSource.string(colors).load[DerivesInCompanion.Settings] shouldBe Right(
      DerivesInCompanion.Settings(Color.Red, List(Color.DarkBlue))
    )
  }
}
