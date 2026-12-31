package pl.iterators.kebs.jsoniter.formats

import com.github.plokhotnyuk.jsoniter_scala.core._
import pl.iterators.kebs.core.enums.{EnumLike, EnumNaming, ValueEnumLike, ValueEnumLikeEntry}
import pl.iterators.kebs.jsoniter.KebsJsoniter
import pl.iterators.kebs.jsoniter.enums.{KebsJsoniterEnums, KebsJsoniterValueEnums}
import pl.iterators.kebs.testkit.model._

class JsoniterEnumTests extends JsoniterTestBase {
  object Protocol  extends KebsJsoniter with KebsJsoniterEnums with KebsJsoniterValueEnums
  object Uppercase extends KebsJsoniter with KebsJsoniterEnums with KebsJsoniterValueEnums {
    override def kebsJsonEnumNaming: EnumNaming = EnumNaming.uppercase
  }
  object Lowercase extends KebsJsoniter with KebsJsoniterEnums {
    override def kebsJsonEnumNaming: EnumNaming = EnumNaming.lowercase
  }
  object Renaming extends KebsJsoniterEnums {
    override def namedEnumCodec[E](naming: EnumNaming)(implicit `enum`: EnumLike[E]): JsonValueCodec[E] =
      super.namedEnumCodec(EnumNaming.screamingSnakeCase)(`enum`)
  }

  test("an enum is written by name and read whatever the case, and nothing else is read") {
    import Protocol._
    roundTrip[Color](Color.DarkBlue, "\"DarkBlue\"")
    readFromString[Color]("\"darkblue\"") shouldBe Color.DarkBlue
    rejected[Color]("\"Purple\"", "Purple should be one of Red, DarkBlue")
    rejected[Color]("null", "")
    rejected[Color]("1", "")
  }

  test("a value enum is written by value, and nothing else is read") {
    import Protocol._
    roundTrip[Level](Level.High, "2")
    rejected[Level]("7", "7 is not a member of 1, 2")
    rejected[Level]("\"2\"", "")
  }

  test("an unknown value is reported with the known ones in declaration order") {
    final case class Letter(value: String) extends ValueEnumLikeEntry[String]
    val letters = Protocol.valueEnumCodec(ValueEnumLike[String, Letter](List("f", "e", "d", "c", "b", "a").map(Letter(_))))
    rejected("\"x\"", "x is not a member of f, e, d, c, b, a")(letters)
  }

  test("enums as fields and in containers") {
    import Protocol._
    roundTrip(Paint(Color.DarkBlue, Level.High), """{"color":"DarkBlue","level":2}""")
    roundTrip[Map[String, Color]](Map("a" -> Color.Red), """{"a":"Red"}""")
  }

  test("upper and lower case, as the protocol's naming says") {
    {
      import Uppercase._
      roundTrip(Paint(Color.DarkBlue, Level.High), """{"color":"DARKBLUE","level":2}""")
      readFromString[Paint]("""{"color":"darkblue","level":2}""") shouldBe Paint(Color.DarkBlue, Level.High)
    }

    {
      import Lowercase._
      roundTrip[Color](Color.DarkBlue, "\"darkblue\"")
    }
  }

  test("the implicit codec is made by namedEnumCodec of the protocol") {
    import Renaming._
    roundTrip[Color](Color.DarkBlue, "\"DARK_BLUE\"")
  }
}
