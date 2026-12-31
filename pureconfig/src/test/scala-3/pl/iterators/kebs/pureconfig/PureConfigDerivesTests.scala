package pl.iterators.kebs.pureconfig

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.valueclasses.CaseClass1ToValueClass
import pl.iterators.kebs.enumeratum.{KebsEnumeratum, KebsValueEnumeratum}
import pl.iterators.kebs.pureconfig.enums.{KebsPureConfigEnums, KebsPureConfigValueEnums}
import pl.iterators.kebs.instances.UtilInstances
import pl.iterators.kebs.testkit.model.{Color, Id, Level}
import pureconfig.generic.derivation.default.*
import pureconfig.{ConfigReader, ConfigSource}

import java.util.Currency

object PureConfigDerivesTestDomain {
  object Protocol
      extends KebsPureConfig
      with KebsPureConfigEnums
      with KebsPureConfigValueEnums
      with KebsEnumeratum
      with KebsValueEnumeratum
      with UtilInstances
      with CaseClass1ToValueClass
  import Protocol.*

  final case class Nested(level: Option[Level], byName: Map[String, Color]) derives ConfigReader
  final case class Settings(id: Id, color: Color, level: Level, currency: Currency, others: List[Color], nested: Nested)
      derives ConfigReader
}

class PureConfigDerivesTests extends AnyFunSuite with Matchers {
  import PureConfigDerivesTestDomain.*

  test("in a derives clause") {
    ConfigSource
      .string("id = x, color = red, level = 2, currency = USD, others = [red], nested { level = 1, by-name { a = darkBlue } }")
      .load[Settings] shouldBe Right(
      Settings(
        Id("x"),
        Color.Red,
        Level.High,
        Currency.getInstance("USD"),
        List(Color.Red),
        Nested(Some(Level.Low), Map("a" -> Color.DarkBlue))
      )
    )
  }
}
