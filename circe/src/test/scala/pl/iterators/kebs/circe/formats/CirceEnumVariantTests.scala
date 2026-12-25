package pl.iterators.kebs.circe.formats

import io.circe.syntax._
import io.circe.{Decoder, Encoder, Json}
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.circe.KebsCirce
import pl.iterators.kebs.circe.enums.{KebsCirceEnumsLowercase, KebsCirceEnumsUppercase, KebsCirceValueEnums}
import pl.iterators.kebs.core.enums.{EnumLike, EnumNaming}
import pl.iterators.kebs.enumeratum.{KebsEnumeratum, KebsValueEnumeratum}
import pl.iterators.kebs.testkit.model._

class CirceEnumVariantTests extends AnyFunSuite with Matchers {
  object Enums     extends KebsEnumeratum with KebsValueEnumeratum
  object Uppercase extends KebsCirce with KebsEnumeratum with KebsValueEnumeratum with KebsCirceEnumsUppercase with KebsCirceValueEnums
  object Lowercase extends KebsCirce with KebsEnumeratum with KebsValueEnumeratum with KebsCirceEnumsLowercase with KebsCirceValueEnums
  object Renaming  extends KebsEnumeratum with KebsCirceEnumsUppercase {
    override def namedEnumDecoder[E](`enum`: EnumLike[E], naming: EnumNaming): Decoder[E] =
      super.namedEnumDecoder(`enum`, EnumNaming.screamingSnakeCase)
    override def namedEnumEncoder[E](`enum`: EnumLike[E], naming: EnumNaming): Encoder[E] =
      super.namedEnumEncoder(`enum`, EnumNaming.screamingSnakeCase)
  }

  private val paint = Paint(Color.DarkBlue, Level.High)

  private def json(color: String) = Json.obj("color" -> Json.fromString(color), "level" -> Json.fromInt(2))

  test("a variant mixed into a protocol") {
    locally {
      import Uppercase._
      paint.asJson shouldBe json("DARKBLUE")
      json("DARKBLUE").as[Paint] shouldBe Right(paint)
    }
    locally {
      import Lowercase._
      paint.asJson shouldBe json("darkblue")
      json("darkblue").as[Paint] shouldBe Right(paint)
    }
  }

  test("a variant imported from its package") {
    import Enums._
    locally {
      import pl.iterators.kebs.circe.enums.uppercase._
      (Color.DarkBlue: Color).asJson shouldBe Json.fromString("DARKBLUE")
      (Level.High: Level).asJson shouldBe Json.fromInt(2)
    }
    locally {
      import pl.iterators.kebs.circe.enums.lowercase._
      (Color.DarkBlue: Color).asJson shouldBe Json.fromString("darkblue")
      (Level.High: Level).asJson shouldBe Json.fromInt(2)
    }
  }

  test("a variant uses the methods of the protocol it is mixed into") {
    import Renaming._
    (Color.DarkBlue: Color).asJson shouldBe Json.fromString("DARK_BLUE")
    Json.fromString("DARK_BLUE").as[Color] shouldBe Right(Color.DarkBlue)
  }
}
