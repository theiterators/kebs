package pl.iterators.kebs.circe

import io.circe._
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.circe.enums.KebsCirceValueEnums
import pl.iterators.kebs.testkit.enums.LongGreeting
import pl.iterators.kebs.testkit.enums.LongGreeting._
import pl.iterators.kebs.core.enums.{ValueEnumLike, ValueEnumLikeEntry}

class CirceValueEnumDecoderEncoderTests extends AnyFunSuite with Matchers with KebsValueEnumForTests {

  object KebsProtocol extends KebsCirceValueEnums

  test("a value enum is written and read by value") {
    import KebsProtocol._
    val decoder = implicitly[Decoder[LongGreeting]]
    val encoder = implicitly[Encoder[LongGreeting]]
    decoder(Json.fromLong(0).hcursor) shouldBe Right(Hello)
    decoder(Json.fromLong(1).hcursor) shouldBe Right(GoodBye)
    encoder(Hello) shouldBe Json.fromLong(0)
    encoder(GoodBye) shouldBe Json.fromLong(1)
  }

  test("a value that no entry has is reported with the values there are") {
    import KebsProtocol._
    val decoder = implicitly[Decoder[LongGreeting]]
    decoder(Json.fromLong(4).hcursor) shouldBe Left(DecodingFailure("4 is not a member of 0, 1, 2, 3", List.empty[CursorOp]))
    decoder(Json.fromString("x").hcursor) shouldBe Left(DecodingFailure("\"x\" is not a member of 0, 1, 2, 3", List.empty[CursorOp]))
  }

  test("an unknown value is reported as the value it is, with the known ones in declaration order") {
    final case class Letter(value: String) extends ValueEnumLikeEntry[String]
    val letters = KebsProtocol.valueEnumDecoder(ValueEnumLike[String, Letter](List("f", "e", "d", "c", "b", "a").map(Letter(_))))
    letters.decodeJson(Json.fromString("x")) shouldBe Left(
      DecodingFailure("x is not a member of f, e, d, c, b, a", List.empty[CursorOp])
    )
    letters.decodeJson(Json.fromInt(1)) shouldBe Left(DecodingFailure("1 is not a member of f, e, d, c, b, a", List.empty[CursorOp]))
  }

  test("the error message is made only when decoding fails") {
    val greetings = new ValueEnumLike[Long, LongGreeting] {
      def values: Seq[LongGreeting]                         = Seq(Hello)
      override def unknownValueMessage(value: Long): String = fail("made the message")
    }
    KebsProtocol.valueEnumDecoder(greetings).decodeJson(Json.fromLong(0)) shouldBe Right(Hello)
  }
}
