package pl.iterators.kebs.sprayjson.formats

import pl.iterators.kebs.core.enums.EnumNaming
import pl.iterators.kebs.sprayjson.KebsSprayJson
import pl.iterators.kebs.sprayjson.enums.{
  KebsSprayJsonEnums,
  KebsSprayJsonEnumsBase,
  KebsSprayJsonEnumsLowercase,
  KebsSprayJsonEnumsUppercase,
  KebsSprayJsonValueEnums
}
import pl.iterators.kebs.testkit.EnumNamingSpec
import pl.iterators.kebs.testkit.EnumNamingSpec.Shade
import pl.iterators.kebs.testkit.model._
import spray.json._

import scala.util.Try

class SprayEnumNamingTests extends EnumNamingSpec {
  private def wireOf(format: JsonFormat[Shade]): Wire = new Wire {
    override def write(shade: Shade): String = format.write(shade) match {
      case JsString(name) => name
      case other          => fail(other.toString)
    }
    override def read(name: String): Either[String, Shade] = Try(format.read(JsString(name))).toEither.left.map(_.getMessage)
  }
  private def wire(protocol: KebsSprayJsonEnumsBase): Wire = {
    import protocol._
    wireOf(implicitly[JsonFormat[Shade]])
  }

  protected def default: Wire                        = wire(new KebsSprayJsonEnums {})
  protected def configured(naming: EnumNaming): Wire = wire(new KebsSprayJsonEnums { override def kebsEnumNaming: EnumNaming = naming })
  protected def usage(naming: EnumNaming): Wire      = wire(new KebsSprayJsonEnums {
    override def kebsEnumNaming: EnumNaming     = elsewhere
    override def kebsJsonEnumNaming: EnumNaming = naming
  })
  override protected def uppercase: Wire                               = wire(new KebsSprayJsonEnumsUppercase {})
  override protected def uppercasePresetIn: Option[EnumNaming => Wire] =
    Some(general => wire(new KebsSprayJsonEnumsUppercase { override def kebsEnumNaming: EnumNaming = general }))
  override protected def lowercase: Wire      = wire(new KebsSprayJsonEnumsLowercase {})
  protected def own(naming: EnumNaming): Wire = {
    object Own extends KebsSprayJsonEnums {
      override def kebsEnumNaming: EnumNaming     = elsewhere
      implicit val shadeFormat: JsonFormat[Shade] = namedJsonFormat(Shade.enumLike, naming)
    }
    import Own._
    wireOf(implicitly[JsonFormat[Shade]])
  }

  object Protocol extends DefaultJsonProtocol with KebsSprayJson with KebsSprayJsonEnums with KebsSprayJsonValueEnums {
    override def kebsEnumNaming: EnumNaming = EnumNaming.screamingSnakeCase
  }

  test("the message for a JSON value that is not a string lists a name of two entries once") {
    val format = (new KebsSprayJsonEnums {}).namedJsonFormat(Shade.enumLike, EnumNaming.lowercase)
    the[DeserializationException] thrownBy format.read(JsNumber(1)) should have message "1 should be a string of value red, darkblue, mb"
  }

  test("a derived format names enum fields with the protocol's kebsEnumNaming") {
    import Protocol._
    val format = implicitly[JsonFormat[Paint]]
    format.write(Paint(Color.DarkBlue, Level.High)) shouldBe """{"color":"DARK_BLUE","level":2}""".parseJson
    format.read("""{"color":"dark_blue","level":2}""".parseJson) shouldBe Paint(Color.DarkBlue, Level.High)
  }
}
