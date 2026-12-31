package kebstest

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.valueclasses.CaseClass1ToValueClass
import pl.iterators.kebs.pureconfig.KebsPureConfig
import pl.iterators.kebs.testkit.model.{Circle, Empty, Id, Shape}
import pureconfig.generic.derivation.EnumConfigReader
import pureconfig.{ConfigReader, ConfigSource}

object OwnEnumInstancesScala3 {
  object Conf extends KebsPureConfig
  import Conf.*

  enum Tone derives ConfigReader      { case Warm, IceCold }
  enum Pitch derives EnumConfigReader { case High, VeryLow }

  enum Mode { case Fast, Safe }
  given ConfigReader[Mode] = ConfigReader.derived

  final case class WithMood(mood: OwnEnumInstances.Mood) derives ConfigReader
  final case class WithTone(tone: Tone) derives ConfigReader
  final case class WithPitch(pitch: Pitch, others: List[Pitch]) derives ConfigReader
  final case class WithMode(mode: Mode) derives ConfigReader
  final case class WithShape(shape: Shape) derives ConfigReader
}

object ValueClassesScala3 {
  object Conf extends KebsPureConfig with CaseClass1ToValueClass
  import Conf.*

  final case class Plain(a: Int, id: Id, tags: List[String]) derives ConfigReader
}

class PureConfigOwnEnumInstancesScala3Tests extends AnyFunSuite with Matchers {
  import OwnEnumInstancesScala3.*

  test("the reader in the companion of an enum is the one used in a class that derives ConfigReader") {
    ConfigSource.string("mood = at-ease").load[WithMood] shouldBe Right(WithMood(OwnEnumInstances.Mood.Calm))
  }

  test("the reader an enum derives is the one used") {
    ConfigSource.string("tone { type = ice-cold }").load[WithTone] shouldBe Right(WithTone(Tone.IceCold))
    ConfigSource.string("tone = IceCold").load[WithTone].isLeft shouldBe true
    ConfigSource.string("pitch = very-low, others = [high]").load[WithPitch] shouldBe Right(WithPitch(Pitch.VeryLow, List(Pitch.High)))
    ConfigSource.string("pitch = VeryLow, others = []").load[WithPitch].isLeft shouldBe true
  }

  test("an enum with a derived reader of its own is read as a sealed hierarchy") {
    ConfigSource.string("mode { type = fast }").load[WithMode] shouldBe Right(WithMode(Mode.Fast))
    ConfigSource.string("mode = fast").load[WithMode].isLeft shouldBe true
  }

  test("a sealed hierarchy that is no enum is derived by PureConfig") {
    ConfigSource.string("shape { type = circle, r = 1.5, label = a }").load[WithShape] shouldBe Right(WithShape(Circle(1.5, "a")))
    ConfigSource.string("shape { type = empty }").load[WithShape] shouldBe Right(WithShape(Empty))
  }

  test("a class without enums is derived by PureConfig, with kebs' value classes") {
    import ValueClassesScala3.Plain
    ConfigSource.string("a = 1, id = x, tags = [t]").load[Plain] shouldBe Right(Plain(1, Id("x"), List("t")))
  }
}
