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
import pl.iterators.kebs.testkit.EnumNamingSpec
import pl.iterators.kebs.testkit.EnumNamingSpec.Shade
import pl.iterators.kebs.testkit.model._

class CirceEnumNamingTests extends EnumNamingSpec {
  private def wireOf(encoder: Encoder[Shade], decoder: Decoder[Shade]): Wire = new Wire {
    override def write(shade: Shade): String               = encoder(shade).asString.getOrElse(fail("not a string"))
    override def read(name: String): Either[String, Shade] = decoder.decodeJson(Json.fromString(name)).left.map(_.message)
  }
  private def wire(protocol: KebsCirceEnumsBase): Wire = {
    import protocol._
    wireOf(implicitly[Encoder[Shade]], implicitly[Decoder[Shade]])
  }

  protected def default: Wire                        = wire(new KebsCirceEnums {})
  protected def configured(naming: EnumNaming): Wire = wire(new KebsCirceEnums { override def kebsEnumNaming: EnumNaming = naming })
  protected def usage(naming: EnumNaming): Wire      = wire(new KebsCirceEnums {
    override def kebsEnumNaming: EnumNaming     = elsewhere
    override def kebsJsonEnumNaming: EnumNaming = naming
  })
  override protected def uppercase: Wire                               = wire(new KebsCirceEnumsUppercase {})
  override protected def uppercasePresetIn: Option[EnumNaming => Wire] =
    Some(general => wire(new KebsCirceEnumsUppercase { override def kebsEnumNaming: EnumNaming = general }))
  override protected def lowercase: Wire      = wire(new KebsCirceEnumsLowercase {})
  protected def own(naming: EnumNaming): Wire = {
    object Own extends KebsCirceEnums {
      override def kebsEnumNaming: EnumNaming   = elsewhere
      implicit val shadeEncoder: Encoder[Shade] = namedEnumEncoder(Shade.enumLike, naming)
      implicit val shadeDecoder: Decoder[Shade] = namedEnumDecoder(Shade.enumLike, naming)
    }
    import Own._
    wireOf(implicitly[Encoder[Shade]], implicitly[Decoder[Shade]])
  }

  private def json(s: String): Json = io.circe.parser.parse(s).fold(throw _, identity)

  object Protocol extends KebsCirce with KebsCirceEnums with KebsCirceValueEnums {
    override def kebsEnumNaming: EnumNaming = EnumNaming.screamingSnakeCase
  }

  test("a derived codec names enum fields with the protocol's kebsEnumNaming") {
    import Protocol._
    implicitly[Encoder[Paint]].apply(Paint(Color.DarkBlue, Level.High)) shouldBe json("""{"color":"DARK_BLUE","level":2}""")
    implicitly[Decoder[Paint]].decodeJson(json("""{"color":"dark_blue","level":2}""")) shouldBe Right(Paint(Color.DarkBlue, Level.High))
  }

  test("the message for a JSON value that is not a string lists a name of two entries once") {
    val decoder = (new KebsCirceEnums {}).namedEnumDecoder(Shade.enumLike, EnumNaming.lowercase)
    decoder.decodeJson(Json.fromInt(1)).left.map(_.message) shouldBe Left("1 should be a string of value red, darkblue, mb")
  }

  test("of a preset and the base trait in one object, the one mixed in last counts") {
    wire(new KebsCirceEnums with KebsCirceEnumsUppercase {}).write(Shade.DarkBlue) shouldBe "DARKBLUE"
    wire(new KebsCirceEnumsUppercase with KebsCirceEnumsLowercase {}).write(Shade.DarkBlue) shouldBe "darkblue"
    wire(new KebsCirceEnumsUppercase { override def kebsJsonEnumNaming: EnumNaming = EnumNaming.kebabCase })
      .write(Shade.DarkBlue) shouldBe "dark-blue"
  }
}
