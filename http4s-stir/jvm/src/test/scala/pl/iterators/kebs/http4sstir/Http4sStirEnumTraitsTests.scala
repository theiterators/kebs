package pl.iterators.kebs.http4sstir

import cats.effect.unsafe.implicits.global
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.enums.{EnumLike, ValueEnumLike}
import pl.iterators.kebs.http4sstir.unmarshallers.KebsHttp4sStirUnmarshallers
import pl.iterators.kebs.http4sstir.enums.{KebsHttp4sStirEnums, KebsHttp4sStirValueEnums}
import pl.iterators.kebs.testkit.model.{Color, Grade, Level, Rank, Size}
import pl.iterators.stir.unmarshalling.FromStringUnmarshaller

// what each trait leaves out is in Http4sStirEnumRequiredTests
class Http4sStirEnumTraitsTests extends AnyFunSuite with Matchers {
  implicit val colors: EnumLike[Color]              = EnumLike(Color.values, _.entryName)
  implicit val levels: ValueEnumLike[Int, Level]    = ValueEnumLike[Int, Level](Level.values)
  implicit val grades: ValueEnumLike[String, Grade] = ValueEnumLike[String, Grade](Grade.values)

  object Names  extends KebsHttp4sStirUnmarshallers with KebsHttp4sStirEnums
  object Values extends KebsHttp4sStirUnmarshallers with KebsHttp4sStirValueEnums
  object Both   extends KebsHttp4sStirUnmarshallers with KebsHttp4sStirEnums with KebsHttp4sStirValueEnums

  private def unmarshalled[A](raw: String)(implicit unmarshaller: FromStringUnmarshaller[A]): Option[A] =
    unmarshaller(raw).attempt.unsafeRunSync().toOption

  test("KebsHttp4sStirEnums adds those of enums") {
    import Names._
    unmarshalled[Color]("darkblue") shouldBe Some(Color.DarkBlue)
  }

  test("KebsHttp4sStirValueEnums adds those of value enums") {
    import Values._
    unmarshalled[Level]("2") shouldBe Some(Level.High)
    unmarshalled[Grade]("b") shouldBe Some(Grade.B)
  }

  test("entries with a name and a value are read by value where both traits are mixed in") {
    import Both._
    unmarshalled[Size]("s") shouldBe Some(Size.Small)
    unmarshalled[Size]("Small") shouldBe None
    unmarshalled[Rank]("2") shouldBe Some(Rank.Second)
    unmarshalled[Rank]("Second") shouldBe None
  }

  test("entries with a name and a value are read by name with KebsHttp4sStirEnums only") {
    import Names._
    unmarshalled[Size]("Small") shouldBe Some(Size.Small)
    unmarshalled[Rank]("second") shouldBe Some(Rank.Second)
  }

  test("KebsHttp4sStir is the unmarshallers and the matchers") {
    object Http extends KebsHttp4sStir with KebsHttp4sStirEnums
    import Http._
    unmarshalled[Color]("darkblue") shouldBe Some(Color.DarkBlue)
    pl.iterators.stir.server.PathMatchers.Segment.asEnum[Color] should not be null
  }

  test("the traits for enums have the names of kebs 2 too") {
    object Kebs2
        extends KebsHttp4sStirUnmarshallers
        with unmarshallers.KebsHttp4sStirEnumUnmarshallers
        with unmarshallers.KebsHttp4sStirValueEnumUnmarshallers
    import Kebs2._
    unmarshalled[Color]("darkblue") shouldBe Some(Color.DarkBlue)
    unmarshalled[Level]("2") shouldBe Some(Level.High)
  }
}
