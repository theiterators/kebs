package kebstest.pureconfig

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.pureconfig.KebsPureConfig
import pl.iterators.kebs.testkit.model.Color
import pureconfig.ConfigSource
import pureconfig.generic.auto._

object MissingEnumTrait {
  final case class Settings(color: Color)
}

class PureConfigMissingEnumTraitTests extends AnyFunSuite with Matchers {
  import MissingEnumTrait._

  object Conf extends KebsPureConfig
  import Conf._

  test("without the enum trait, PureConfig's automatic derivation reads an enum as a sealed hierarchy") {
    ConfigSource.string("color = red").load[Settings].isLeft shouldBe true
    ConfigSource.string("color { type = red }").load[Settings] shouldBe Right(Settings(Color.Red))
  }
}
