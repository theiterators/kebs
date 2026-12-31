package kebstest

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.pureconfig.KebsPureConfig
import pl.iterators.kebs.pureconfig.enums.{KebsPureConfigEnums, KebsPureConfigValueEnums}
import pl.iterators.kebs.testkit.model.{Color, Grade, Level, Rank, Size}
import pureconfig.{ConfigReader, ConfigSource, ConfigWriter}

// what does not compile without a trait is in PureConfigEnumRequiredTests
class PureConfigEnumTraitsTests extends AnyFunSuite with Matchers {
  object Names  extends KebsPureConfig with KebsPureConfigEnums
  object Values extends KebsPureConfig with KebsPureConfigValueEnums
  object Both   extends KebsPureConfig with KebsPureConfigEnums with KebsPureConfigValueEnums

  private def read[T: ConfigReader](value: String): Option[T] = ConfigSource.string(s"key = $value").at("key").load[T].toOption
  private def written[T: ConfigWriter](value: T): Any         = ConfigWriter[T].to(value).unwrapped

  test("KebsPureConfigEnums adds those of enums") {
    import Names._
    read[Color]("darkblue") shouldBe Some(Color.DarkBlue)
    written[Color](Color.DarkBlue) shouldBe "DarkBlue"
  }

  test("KebsPureConfigValueEnums adds those of value enums") {
    import Values._
    read[Level]("2") shouldBe Some(Level.High)
    written[Grade](Grade.B) shouldBe "b"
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
