package kebstest

import enumeratum.{Enum, EnumEntry}
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.pureconfig.KebsPureConfig
import pl.iterators.kebs.testkit.model.{Color, Level}
import pureconfig.generic.semiauto.{deriveReader, deriveWriter}
import pureconfig.{ConfigReader, ConfigSource, ConfigWriter}

object OwnEnumInstances {
  sealed trait Mood extends EnumEntry
  object Mood       extends Enum[Mood] {
    case object Calm  extends Mood
    case object Tense extends Mood
    val values                              = findValues
    implicit val reader: ConfigReader[Mood] = ConfigReader[String].map(name => if (name == "at-ease") Calm else Tense)
    implicit val writer: ConfigWriter[Mood] = ConfigWriter[String].contramap(mood => if (mood == Calm) "at-ease" else "tense")
  }

  object Conf extends KebsPureConfig
  import Conf._

  final case class WithMood(mood: Mood)
  val withMood: ConfigReader[WithMood]       = deriveReader[WithMood]
  val withMoodWriter: ConfigWriter[WithMood] = deriveWriter[WithMood]

  object InScope {
    implicit val colorReader: ConfigReader[Color] = ConfigReader[String].map(name => if (name == "crimson") Color.Red else Color.DarkBlue)
    final case class WithColor(color: Color)
    val withColor: ConfigReader[WithColor] = deriveReader[WithColor]
  }

  object WithModule {
    import pureconfig.module.enumeratum._
    final case class WithColor(color: Color, level: Level)
    val withColor: ConfigReader[WithColor] = deriveReader[WithColor]
  }
}

// next to KebsPureConfig without the enum traits, the instance an enum has elsewhere is the one that reads and writes it
class PureConfigOwnEnumInstancesTests extends AnyFunSuite with Matchers {
  import OwnEnumInstances._

  private def read[T](config: String, reader: ConfigReader[T]): Option[T] = {
    implicit val used: ConfigReader[T] = reader
    ConfigSource.string(config).load[T].toOption
  }

  test("the instances in the companion of an enum are the ones used") {
    read("mood = at-ease", withMood) shouldBe Some(WithMood(Mood.Calm))
    read("mood = Calm", withMood) shouldBe Some(WithMood(Mood.Tense))
    withMoodWriter.to(WithMood(Mood.Calm)).unwrapped.toString shouldBe "{mood=at-ease}"
  }

  test("the reader in scope is the one used") {
    read("color = crimson", InScope.withColor) shouldBe Some(InScope.WithColor(Color.Red))
    read("color = red", InScope.withColor) shouldBe Some(InScope.WithColor(Color.DarkBlue))
  }

  test("the readers of pureconfig-enumeratum are the ones used, which match the case of a name") {
    read("color = DarkBlue, level = 2", WithModule.withColor) shouldBe Some(WithModule.WithColor(Color.DarkBlue, Level.High))
    read("color = darkblue, level = 2", WithModule.withColor) shouldBe None
  }
}
