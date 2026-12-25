package pl.iterators.kebs.tagged.circe

import io.circe.{Decoder, Encoder, Json}
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.valueclasses.ValueClassLike
import pl.iterators.kebs.tagged._

import java.time.Instant
import java.util.UUID

object KebsTaggedCirceTestDomain {
  trait Tag
  trait OtherTag

  // has an instance of its own, written as a String
  trait HashedTag
  object HashedTag {
    implicit val encoder: Encoder[Long @@ HashedTag] = Encoder[String].contramap(id => s"#${id: Long}")
    implicit val decoder: Decoder[Long @@ HashedTag] = Decoder[String].map(_.drop(1).toLong.taggedWith[HashedTag])
  }

  trait PositiveTag
  object PositiveTag {
    implicit val valueClassLike: ValueClassLike[Long @@ PositiveTag, Long] =
      new ValueClassLike[Long @@ PositiveTag, Long](
        _.taggedWith[PositiveTag],
        identity,
        n => if (n > 0) Right(n.taggedWith[PositiveTag]) else Left("not positive")
      )
  }

  final case class Money(amount: BigDecimal, currency: String)
  object Money {
    implicit val encoder: Encoder[Money] = Encoder[String].contramap(money => s"${money.amount} ${money.currency}")
    implicit val decoder: Decoder[Money] = Decoder[String].map(_.split(' ')).map(parts => Money(BigDecimal(parts(0)), parts(1)))
  }

  // as in KebsCirce
  trait ValueClassLikeCodecs {
    implicit def flatDecoder[T, A](implicit rep: ValueClassLike[T, A], decoder: Decoder[A]): Decoder[T] = decoder.emap(rep.from)
    implicit def flatEncoder[T, A](implicit rep: ValueClassLike[T, A], encoder: Encoder[A]): Encoder[T] = encoder.contramap(rep.unapply)
  }
}

// on the JVM only: http4s and http4s-stir link the shared tests of kebs-tagged for Scala.js and Scala Native, without circe
class KebsTaggedCirceTests extends AnyFunSuite with Matchers {
  import KebsTaggedCirceTestDomain._

  private def writtenAs[A](value: A, json: Json)(implicit encoder: Encoder[A], decoder: Decoder[A]) = {
    encoder(value) shouldBe json
    decoder.decodeJson(json) shouldBe Right(value)
  }

  private val uuid = UUID.fromString("123e4567-e89b-12d3-a456-426614174000")

  test("a tagged String, UUID, BigDecimal, Int or Json is written as the value") {
    writtenAs("a".taggedWith[Tag], Json.fromString("a"))
    writtenAs(uuid.taggedWith[Tag], Json.fromString(uuid.toString))
    writtenAs(BigDecimal("1.50").taggedWith[Tag], Json.fromBigDecimal(BigDecimal("1.50")))
    writtenAs(1.taggedWith[Tag], Json.fromInt(1))
    writtenAs(Json.obj("a" -> Json.Null).taggedWith[Tag], Json.obj("a" -> Json.Null))
  }

  test("a tagged Long is written as the value") {
    writtenAs(Long.MaxValue.taggedWith[Tag], Json.fromLong(Long.MaxValue))
    Decoder[Long @@ Tag].decodeJson(Json.fromString("x")).isLeft shouldBe true
  }

  test("a tagged value of any other type with a codec is written as the value") {
    writtenAs(1.toShort.taggedWith[Tag], Json.fromInt(1))
    writtenAs(1.toByte.taggedWith[Tag], Json.fromInt(1))
    writtenAs(1.5f.taggedWith[Tag], Json.fromFloatOrNull(1.5f))
    writtenAs(1.5d.taggedWith[Tag], Json.fromDoubleOrNull(1.5d))
    writtenAs(true.taggedWith[Tag], Json.True)
    writtenAs(BigInt(10).pow(30).taggedWith[Tag], Json.fromBigInt(BigInt(10).pow(30)))
    writtenAs(Instant.EPOCH.taggedWith[Tag], Json.fromString("1970-01-01T00:00:00Z"))
    writtenAs(List(1, 2).taggedWith[Tag], Json.arr(Json.fromInt(1), Json.fromInt(2)))
    writtenAs(Option(1).taggedWith[Tag], Json.fromInt(1))
    writtenAs(Money(BigDecimal(5), "PLN").taggedWith[Tag], Json.fromString("5 PLN"))
  }

  test("tagged values in containers and with several tags") {
    writtenAs(List(1L, 2L).taggedWithF[Tag], Json.arr(Json.fromInt(1), Json.fromInt(2)))
    writtenAs(Option(1L).taggedWithF[Tag], Json.fromInt(1))
    writtenAs(1L.taggedWith[Tag].andTaggedWith[OtherTag], Json.fromInt(1))
  }

  test("a type without a codec has none when tagged") {
    "Encoder[Thread @@ Tag]" shouldNot compile
    "Decoder[Thread @@ Tag]" shouldNot compile
  }

  test("an instance in the tag's companion wins") {
    writtenAs(7L.taggedWith[HashedTag], Json.fromString("#7"))
  }

  test("an instance in scope wins") {
    implicit def encoder[T]: Encoder[Long @@ T] = Encoder[String].contramap(n => (n: Long).toString)
    implicit def decoder[T]: Decoder[Long @@ T] = Decoder[String].map(_.toLong.taggedWith[T])
    writtenAs(7L.taggedWith[Tag], Json.fromString("7"))
  }

  test("next to kebs-circe's codecs, a ValueClassLike decides what is read") {
    object Protocol extends KebsTaggedCirce with ValueClassLikeCodecs
    import Protocol._
    writtenAs(7L.taggedWith[PositiveTag], Json.fromInt(7))
    Decoder[Long @@ PositiveTag].decodeJson(Json.fromInt(-7)).left.map(_.message) shouldBe Left("not positive")
  }
}
