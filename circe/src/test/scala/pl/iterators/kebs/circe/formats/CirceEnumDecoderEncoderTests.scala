package pl.iterators.kebs.circe.formats

import io.circe._
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.circe.KebsEnumForTests
import pl.iterators.kebs.circe.enums.KebsCirceEnums
import pl.iterators.kebs.circe.enums.{KebsCirceEnumsLowercase, KebsCirceEnumsUppercase}
import pl.iterators.kebs.core.enums.EnumLike
import pl.iterators.kebs.testkit.enums.Greeting
import pl.iterators.kebs.testkit.enums.Greeting._

class CirceEnumDecoderEncoderTests extends AnyFunSuite with Matchers with KebsEnumForTests {

  object KebsProtocol          extends KebsCirceEnums
  object KebsProtocolUppercase extends KebsCirceEnumsUppercase
  object KebsProtocolLowercase extends KebsCirceEnumsLowercase

  test("an enum is written by name and read whatever the case") {
    import KebsProtocol._
    val decoder = implicitly[Decoder[Greeting]]
    val encoder = implicitly[Encoder[Greeting]]
    decoder(Json.fromString("hElLo").hcursor) shouldBe Right(Hello)
    decoder(Json.fromString("goodbye").hcursor) shouldBe Right(GoodBye)
    encoder(Hello) shouldBe Json.fromString("Hello")
    encoder(GoodBye) shouldBe Json.fromString("GoodBye")
  }

  test("an unknown name is reported with the names there are") {
    val unknown = Json.fromString("Ciao").hcursor
    KebsProtocol.enumDecoderImpl[Greeting].apply(unknown) shouldBe Left(
      DecodingFailure("Ciao should be one of Hello, GoodBye, Hi, Bye", List.empty[CursorOp])
    )
    KebsProtocolUppercase.enumDecoderImpl[Greeting].apply(unknown) shouldBe Left(
      DecodingFailure("Ciao should be one of HELLO, GOODBYE, HI, BYE", List.empty[CursorOp])
    )
  }

  test("a JSON value that is not a string is reported as such") {
    import KebsProtocol._
    val decoder = implicitly[Decoder[Greeting]]
    decoder(Json.fromInt(1).hcursor) shouldBe Left(
      DecodingFailure("1 should be a string of value Hello, GoodBye, Hi, Bye", List.empty[CursorOp])
    )
  }

  test("an error tells where in the JSON it is") {
    import KebsProtocol._
    val json = Json.obj("greeting" -> Json.fromString("Ciao"), "n" -> Json.fromInt(1))
    json.hcursor.get[Greeting]("greeting").left.map(_.history) shouldBe Left(List(CursorOp.DownField("greeting")))
    json.hcursor.get[Greeting]("n").left.map(_.history) shouldBe Left(List(CursorOp.DownField("n")))
  }

  test("the error message is made only when decoding fails") {
    val greetings = new EnumLike[Greeting] {
      def values: Seq[Greeting]        = Seq(Hello)
      def getName(e: Greeting): String = "Hello"
      override def names: Seq[String]  = fail("made the message")
    }
    KebsProtocol.enumDecoder(greetings).decodeJson(Json.fromString("Hello")) shouldBe Right(Hello)
  }

  test("the lowercase variant writes and reads lower case names") {
    import KebsProtocolLowercase._
    val decoder = implicitly[Decoder[Greeting]]
    val encoder = implicitly[Encoder[Greeting]]
    decoder(Json.fromString("hello").hcursor) shouldBe Right(Hello)
    decoder(Json.fromString("goodbye").hcursor) shouldBe Right(GoodBye)
    encoder(Hello) shouldBe Json.fromString("hello")
    encoder(GoodBye) shouldBe Json.fromString("goodbye")
  }

  test("the uppercase variant writes and reads upper case names") {
    import KebsProtocolUppercase._
    val decoder = implicitly[Decoder[Greeting]]
    val encoder = implicitly[Encoder[Greeting]]
    decoder(Json.fromString("HELLO").hcursor) shouldBe Right(Hello)
    decoder(Json.fromString("GOODBYE").hcursor) shouldBe Right(GoodBye)
    encoder(Hello) shouldBe Json.fromString("HELLO")
    encoder(GoodBye) shouldBe Json.fromString("GOODBYE")
  }
}
