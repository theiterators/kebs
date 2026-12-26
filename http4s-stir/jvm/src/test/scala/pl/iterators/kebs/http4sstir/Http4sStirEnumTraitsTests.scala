package pl.iterators.kebs.http4sstir

import cats.effect.unsafe.implicits.global
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.enums.{EnumLike, ValueEnumLike}
import pl.iterators.kebs.http4sstir.unmarshallers.{
  KebsHttp4sStirEnumUnmarshallers,
  KebsHttp4sStirUnmarshallers,
  KebsHttp4sStirValueEnumUnmarshallers
}
import pl.iterators.kebs.testkit.model.{Color, Grade, Level, Rank, Size}
import pl.iterators.stir.unmarshalling.FromStringUnmarshaller

class Http4sStirEnumTraitsTests extends AnyFunSuite with Matchers {
  implicit val colors: EnumLike[Color]              = EnumLike(Color.values, _.entryName)
  implicit val levels: ValueEnumLike[Int, Level]    = ValueEnumLike[Int, Level](Level.values)
  implicit val grades: ValueEnumLike[String, Grade] = ValueEnumLike[String, Grade](Grade.values)

  object ValueClasses extends KebsHttp4sStirUnmarshallers
  object Names        extends KebsHttp4sStirUnmarshallers with KebsHttp4sStirEnumUnmarshallers
  object Values       extends KebsHttp4sStirUnmarshallers with KebsHttp4sStirValueEnumUnmarshallers
  object Both         extends KebsHttp4sStirUnmarshallers with KebsHttp4sStirEnumUnmarshallers with KebsHttp4sStirValueEnumUnmarshallers

  private def unmarshalled[A](raw: String)(implicit unmarshaller: FromStringUnmarshaller[A]): Option[A] =
    unmarshaller(raw).attempt.unsafeRunSync().toOption

  test("KebsHttp4sStirUnmarshallers alone has no unmarshallers of enums") {
    import ValueClasses._
    "implicitly[FromStringUnmarshaller[Color]]" shouldNot typeCheck
    "implicitly[FromStringUnmarshaller[Level]]" shouldNot typeCheck
    "implicitly[FromStringUnmarshaller[Grade]]" shouldNot typeCheck
  }

  test("KebsHttp4sStirEnumUnmarshallers adds those of enums") {
    import Names._
    unmarshalled[Color]("darkblue") shouldBe Some(Color.DarkBlue)
    "implicitly[FromStringUnmarshaller[Level]]" shouldNot typeCheck
  }

  test("KebsHttp4sStirValueEnumUnmarshallers adds those of value enums") {
    import Values._
    unmarshalled[Level]("2") shouldBe Some(Level.High)
    unmarshalled[Grade]("b") shouldBe Some(Grade.B)
    "implicitly[FromStringUnmarshaller[Color]]" shouldNot typeCheck
  }

  test("entries with a name and a value are read by value where both traits are mixed in") {
    import Both._
    unmarshalled[Size]("s") shouldBe Some(Size.Small)
    unmarshalled[Size]("Small") shouldBe None
    unmarshalled[Rank]("2") shouldBe Some(Rank.Second)
    unmarshalled[Rank]("Second") shouldBe None
  }

  test("entries with a name and a value are read by name with KebsHttp4sStirEnumUnmarshallers only") {
    import Names._
    unmarshalled[Size]("Small") shouldBe Some(Size.Small)
    unmarshalled[Rank]("second") shouldBe Some(Rank.Second)
  }
}
