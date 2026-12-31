package kebstest

import enumeratum.{Enum, EnumEntry}
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.valueclasses.CaseClass1ToValueClass
import pl.iterators.kebs.pureconfig.KebsPureConfig
import pl.iterators.kebs.testkit.model.{Circle, Color, Empty, Id, Shape}
import pureconfig.generic.semiauto.{deriveEnumerationReader, deriveReader}
import pureconfig.{ConfigReader, ConfigSource}

object OwnEnumInstancesScala2 {
  sealed trait Tone extends EnumEntry
  object Tone       extends Enum[Tone] {
    case object Warm    extends Tone
    case object IceCold extends Tone
    val values                              = findValues
    implicit val reader: ConfigReader[Tone] = deriveEnumerationReader[Tone]
  }

  object Conf         extends KebsPureConfig
  object ValueClasses extends KebsPureConfig with CaseClass1ToValueClass

  final case class WithMood(mood: OwnEnumInstances.Mood)
  final case class WithTone(tone: Tone)
  final case class WithColor(color: Color)
  final case class WithShape(shape: Shape)
  final case class Plain(a: Int, id: Id, tags: List[String])
}

class PureConfigOwnEnumInstancesScala2Tests extends AnyFunSuite with Matchers {
  import OwnEnumInstancesScala2._
  import pureconfig.generic.auto._

  test("the reader in the companion of an enum is the one used with pureconfig.generic.auto") {
    import Conf._
    ConfigSource.string("mood = at-ease").load[WithMood] shouldBe Right(WithMood(OwnEnumInstances.Mood.Calm))
  }

  test("the reader deriveEnumerationReader made in the companion is the one used") {
    import Conf._
    ConfigSource.string("tone = ice-cold").load[WithTone] shouldBe Right(WithTone(Tone.IceCold))
    ConfigSource.string("tone = IceCold").load[WithTone].isLeft shouldBe true
  }

  test("an enum with a derived reader of its own is read as a sealed hierarchy") {
    import Conf._
    implicit val colorReader: ConfigReader[Color] = deriveReader[Color]
    ConfigSource.string("color { type = dark-blue }").load[WithColor] shouldBe Right(WithColor(Color.DarkBlue))
    ConfigSource.string("color = darkBlue").load[WithColor].isLeft shouldBe true
  }

  test("a sealed hierarchy that is no enum is derived by PureConfig") {
    import Conf._
    ConfigSource.string("shape { type = circle, r = 1.5, label = a }").load[WithShape] shouldBe Right(WithShape(Circle(1.5, "a")))
    ConfigSource.string("shape { type = empty }").load[WithShape] shouldBe Right(WithShape(Empty))
  }

  test("a class without enums is derived by PureConfig, with kebs' value classes") {
    import ValueClasses._
    ConfigSource.string("a = 1, id = x, tags = [t]").load[Plain] shouldBe Right(Plain(1, Id("x"), List("t")))
  }
}
