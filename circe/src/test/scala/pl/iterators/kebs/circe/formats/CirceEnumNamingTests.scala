package pl.iterators.kebs.circe.formats

import io.circe.{Decoder, Encoder, Json}
import pl.iterators.kebs.circe.KebsCirce
import pl.iterators.kebs.circe.enums.{
  KebsCirceEnums,
  KebsCirceEnumsBase,
  KebsCirceEnumsLowercase,
  KebsCirceEnumsUppercase,
  KebsCirceValueEnums
}
import pl.iterators.kebs.core.enums.EnumNaming
import pl.iterators.kebs.enumeratum.{KebsEnumeratum, KebsValueEnumeratum}
import pl.iterators.kebs.testkit.EnumNamingSpec
import pl.iterators.kebs.testkit.EnumNamingSpec.Shade
import pl.iterators.kebs.testkit.model._

class CirceEnumNamingTests extends EnumNamingSpec {
  private def wire(protocol: KebsCirceEnumsBase): Wire = new Wire {
    import protocol._
    override def write(shade: Shade): String = implicitly[Encoder[Shade]].apply(shade).asString.getOrElse(fail("not a string"))
    override def read(name: String): Either[String, Shade] =
      implicitly[Decoder[Shade]].decodeJson(Json.fromString(name)).left.map(_.message)
  }

  protected def default: Wire                        = wire(new KebsCirceEnums {})
  protected def configured(naming: EnumNaming): Wire = wire(new KebsCirceEnums { override def kebsEnumNaming: EnumNaming = naming })
  override protected def uppercase: Wire             = wire(new KebsCirceEnumsUppercase {})
  override protected def lowercase: Wire             = wire(new KebsCirceEnumsLowercase {})

  private def json(s: String): Json = io.circe.parser.parse(s).fold(throw _, identity)

  object Protocol extends KebsCirce with KebsEnumeratum with KebsValueEnumeratum with KebsCirceEnums with KebsCirceValueEnums {
    override def kebsEnumNaming: EnumNaming = EnumNaming.screamingSnakeCase
  }

  test("a derived codec names enum fields with the protocol's kebsEnumNaming") {
    import Protocol._
    implicitly[Encoder[Paint]].apply(Paint(Color.DarkBlue, Level.High)) shouldBe json("""{"color":"DARK_BLUE","level":2}""")
    implicitly[Decoder[Paint]].decodeJson(json("""{"color":"dark_blue","level":2}""")) shouldBe Right(Paint(Color.DarkBlue, Level.High))
  }

  test("of a preset and the base trait in one object, the one mixed in last counts") {
    wire(new KebsCirceEnums with KebsCirceEnumsUppercase {}).write(Shade.DarkBlue) shouldBe "DARKBLUE"
    wire(new KebsCirceEnumsUppercase with KebsCirceEnumsLowercase {}).write(Shade.DarkBlue) shouldBe "darkblue"
    wire(new KebsCirceEnumsUppercase { override def kebsEnumNaming: EnumNaming = EnumNaming.kebabCase })
      .write(Shade.DarkBlue) shouldBe "dark-blue"
  }
}
