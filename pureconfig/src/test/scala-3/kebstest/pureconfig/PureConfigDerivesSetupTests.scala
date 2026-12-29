package kebstest.pureconfig

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.pureconfig.KebsPureConfig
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

object DerivesWithoutEnumTrait {
  object Conf extends KebsPureConfig
  import Conf.*
  final case class Settings(color: Color) derives ConfigReader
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

  test("without the enum trait, PureConfig's derivation reads an enum as a sealed hierarchy") {
    import DerivesWithoutEnumTrait.*
    ConfigSource.string("color = red").load[Settings].isLeft shouldBe true
    ConfigSource.string("color { type = red }").load[Settings] shouldBe Right(Settings(Color.Red))
  }
}
