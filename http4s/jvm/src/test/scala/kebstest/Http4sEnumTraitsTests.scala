package kebstest

import org.http4s.{QueryParamDecoder, QueryParameterValue}
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.enums.{EnumLike, ValueEnumLike}
import pl.iterators.kebs.http4s.{KebsHttp4s, KebsHttp4sEnumQueryParamDecoders, KebsHttp4sValueEnumQueryParamDecoders}
import pl.iterators.kebs.testkit.model.{Color, Grade, Level, Rank, Size}

class Http4sEnumTraitsTests extends AnyFunSuite with Matchers {
  implicit val colors: EnumLike[Color]              = EnumLike(Color.values, _.entryName)
  implicit val levels: ValueEnumLike[Int, Level]    = ValueEnumLike[Int, Level](Level.values)
  implicit val grades: ValueEnumLike[String, Grade] = ValueEnumLike[String, Grade](Grade.values)

  object ValueClasses extends KebsHttp4s
  object Names        extends KebsHttp4s with KebsHttp4sEnumQueryParamDecoders
  object Values       extends KebsHttp4s with KebsHttp4sValueEnumQueryParamDecoders
  object Both         extends KebsHttp4s with KebsHttp4sEnumQueryParamDecoders with KebsHttp4sValueEnumQueryParamDecoders

  private def decoded[A](raw: String)(implicit decoder: QueryParamDecoder[A]): Option[A] =
    decoder.decode(QueryParameterValue(raw)).toOption

  test("KebsHttp4s alone has no query parameter decoders of enums") {
    import ValueClasses._
    "implicitly[QueryParamDecoder[Color]]" shouldNot typeCheck
    "implicitly[QueryParamDecoder[Level]]" shouldNot typeCheck
    "implicitly[QueryParamDecoder[Grade]]" shouldNot typeCheck
  }

  test("KebsHttp4s alone has the path variables of enums") {
    ValueClasses.EnumString[Color].unapply("darkblue") shouldBe Some(Color.DarkBlue)
    ValueClasses.ValueEnumInt[Level].unapply("2") shouldBe Some(Level.High)
  }

  test("KebsHttp4sEnumQueryParamDecoders adds those of enums") {
    import Names._
    decoded[Color]("darkblue") shouldBe Some(Color.DarkBlue)
    "implicitly[QueryParamDecoder[Level]]" shouldNot typeCheck
  }

  test("KebsHttp4sValueEnumQueryParamDecoders adds those of value enums") {
    import Values._
    decoded[Level]("2") shouldBe Some(Level.High)
    decoded[Grade]("b") shouldBe Some(Grade.B)
    "implicitly[QueryParamDecoder[Color]]" shouldNot typeCheck
  }

  test("entries with a name and a value are read by value where both traits are mixed in") {
    import Both._
    decoded[Size]("s") shouldBe Some(Size.Small)
    decoded[Size]("Small") shouldBe None
    decoded[Rank]("2") shouldBe Some(Rank.Second)
    decoded[Rank]("Second") shouldBe None
  }

  test("entries with a name and a value are read by name with KebsHttp4sEnumQueryParamDecoders only") {
    import Names._
    decoded[Size]("Small") shouldBe Some(Size.Small)
    decoded[Rank]("second") shouldBe Some(Rank.Second)
  }
}
