package pl.iterators.kebs.circe.formats

import io.circe.{Decoder, Encoder, Json}
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.circe.KebsCirce
import pl.iterators.kebs.circe.enums.{KebsCirceEnums, KebsCirceValueEnums}
import pl.iterators.kebs.enums.KebsEnum
import pl.iterators.kebs.testkit.enums.{ShirtSize, SortOrder}

object CirceScala3EnumTraitsTests {
  enum Shape {
    case Circle(radius: Double)
    case Dot
  }
  // toString without parentheses
  enum Hex(val code: String) {
    case Red   extends Hex("f00")
    case Green extends Hex("0f0")
    override def toString: String = code
  }
  final case class Paint(name: String, hex: Hex)
  final case class Drawing(shape: Shape, order: SortOrder, size: ShirtSize)
}

class CirceScala3EnumTraitsTests extends AnyFunSuite with Matchers {
  import CirceScala3EnumTraitsTests.*

  object Names extends KebsCirce with KebsCirceEnums
  object Both  extends KebsCirce with KebsCirceEnums with KebsCirceValueEnums
  object Kebs2 extends KebsCirce with KebsCirceEnums with KebsEnum

  test("next to the enum traits, an enum with a case that has parameters is an object for each case") {
    import Both.*
    val drawing = Drawing(Shape.Circle(1.5), SortOrder.Desc, ShirtSize.Large)
    val json    = Encoder[Drawing].apply(drawing)
    json.noSpaces shouldBe """{"shape":{"Circle":{"radius":1.5}},"order":"Desc","size":"L"}"""
    Decoder[Drawing].decodeJson(json) shouldBe Right(drawing)
    Encoder[Shape].apply(Shape.Dot).noSpaces shouldBe """{"Dot":{}}"""
  }

  test("an enum that overrides toString is written by it, as a field too, also with the support trait of kebs 2") {
    val paint = Paint("wall", Hex.Red)
    val json  = """{"name":"wall","hex":"f00"}"""
    locally {
      import Both.*
      Encoder[Paint].apply(paint).noSpaces shouldBe json
      Decoder[Paint].decodeJson(Encoder[Paint].apply(paint)) shouldBe Right(paint)
    }
    locally {
      import Kebs2.*
      Encoder[Paint].apply(paint).noSpaces shouldBe json
      Decoder[Paint].decodeJson(Encoder[Paint].apply(paint)) shouldBe Right(paint)
    }
  }

  test("an enum with a value is written by its name with the trait for enums only") {
    import Names.*
    Encoder[ShirtSize].apply(ShirtSize.Large) shouldBe Json.fromString("Large")
    Decoder[ShirtSize].decodeJson(Json.fromString("Large")) shouldBe Right(ShirtSize.Large)
  }
}
