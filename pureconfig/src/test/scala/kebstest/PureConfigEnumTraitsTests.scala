package kebstest

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.enumeratum.{KebsEnumeratum, KebsValueEnumeratum}
import pl.iterators.kebs.pureconfig.KebsPureConfig
import pl.iterators.kebs.pureconfig.enums.{KebsPureConfigEnums, KebsPureConfigValueEnums}
import pl.iterators.kebs.testkit.model.{Color, Grade, Level, Rank, Size}
import pureconfig.{ConfigReader, ConfigSource, ConfigWriter}

class PureConfigEnumTraitsTests extends AnyFunSuite with Matchers with KebsEnumeratum with KebsValueEnumeratum {
  object ValueClasses extends KebsPureConfig
  object Names        extends KebsPureConfig with KebsPureConfigEnums
  object Values       extends KebsPureConfig with KebsPureConfigValueEnums
  object Both         extends KebsPureConfig with KebsPureConfigEnums with KebsPureConfigValueEnums

  private def read[T: ConfigReader](value: String): Option[T] = ConfigSource.string(s"key = $value").at("key").load[T].toOption
  private def written[T: ConfigWriter](value: T): Any         = ConfigWriter[T].to(value).unwrapped

  test("KebsPureConfig alone has no readers and writers of enums") {
    import ValueClasses._
    "implicitly[ConfigReader[Color]]" shouldNot typeCheck
    "implicitly[ConfigWriter[Color]]" shouldNot typeCheck
    "implicitly[ConfigReader[Level]]" shouldNot typeCheck
    "implicitly[ConfigWriter[Grade]]" shouldNot typeCheck
  }

  test("KebsPureConfigEnums adds those of enums") {
    import Names._
    read[Color]("darkblue") shouldBe Some(Color.DarkBlue)
    written[Color](Color.DarkBlue) shouldBe "DarkBlue"
    "implicitly[ConfigReader[Level]]" shouldNot typeCheck
  }

  test("KebsPureConfigValueEnums adds those of value enums") {
    import Values._
    read[Level]("2") shouldBe Some(Level.High)
    written[Grade](Grade.B) shouldBe "b"
    "implicitly[ConfigReader[Color]]" shouldNot typeCheck
  }

  test("entries with a name and a value are read and written by value where both traits are mixed in") {
    import Both._
    read[Size]("s") shouldBe Some(Size.Small)
    read[Size]("Small") shouldBe None
    written[Size](Size.Small) shouldBe "s"
    read[Rank]("2") shouldBe Some(Rank.Second)
    written[Rank](Rank.Second) shouldBe 2
  }

  test("entries with a name and a value are read and written by name with KebsPureConfigEnums only") {
    import Names._
    read[Size]("Small") shouldBe Some(Size.Small)
    written[Rank](Rank.Second) shouldBe "Second"
  }
}
