package pl.iterators.kebs.circe.formats

import io.circe.{Decoder, Encoder, Json}
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.testkit.enums.{Greeting, LibraryItem}
import pl.iterators.kebs.testkit.model.{Color, Level, Priority, Rank, Shipping, Size}
import pl.iterators.kebs.circe.KebsCirce
import pl.iterators.kebs.circe.enums.{KebsCirceEnums, KebsCirceValueEnums}

object CirceEnumTraitsTests {
  final case class Card(greeting: Greeting, item: LibraryItem, color: Color, level: Level, priority: Priority.Value, shipping: Shipping)
}

class CirceEnumTraitsTests extends AnyFunSuite with Matchers {
  import CirceEnumTraitsTests._

  object Names extends KebsCirce with KebsCirceEnums
  object Both  extends KebsCirce with KebsCirceEnums with KebsCirceValueEnums

  test("the two enum traits are all it takes: kebs finds the entries of every enum by itself") {
    import Both._
    val card = Card(Greeting.Hello, LibraryItem.Book, Color.DarkBlue, Level.High, Priority.Mid, Shipping.Express)
    val json = Encoder[Card].apply(card)
    json.noSpaces shouldBe """{"greeting":"Hello","item":1,"color":"DarkBlue","level":2,"priority":"Mid","shipping":"express-delivery"}"""
    Decoder[Card].decodeJson(json) shouldBe Right(card)
  }

  test("an entry with a name and a value is written by its value where both enum traits are mixed in") {
    import Both._
    Encoder[Size].apply(Size.Small) shouldBe Json.fromString("s")
    Decoder[Size].decodeJson(Json.fromString("s")) shouldBe Right(Size.Small)
    Encoder[Rank].apply(Rank.Second) shouldBe Json.fromInt(2)
    Decoder[Rank].decodeJson(Json.fromInt(2)) shouldBe Right(Rank.Second)
  }

  test("an entry with a name and a value is written by its name with the trait for enums only") {
    import Names._
    Encoder[Size].apply(Size.Small) shouldBe Json.fromString("Small")
    Decoder[Rank].decodeJson(Json.fromString("Second")) shouldBe Right(Rank.Second)
  }
}
