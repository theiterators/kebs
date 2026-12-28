package pl.iterators.kebs.jsoniter.formats

import com.github.plokhotnyuk.jsoniter_scala.core._
import pl.iterators.kebs.core.enums.EnumNaming
import pl.iterators.kebs.enumeratum.{KebsEnumeratum, KebsValueEnumeratum}
import pl.iterators.kebs.jsoniter.KebsJsoniter
import pl.iterators.kebs.jsoniter.enums.{
  KebsJsoniterEnums,
  KebsJsoniterEnumsBase,
  KebsJsoniterEnumsLowercase,
  KebsJsoniterEnumsUppercase,
  KebsJsoniterValueEnums
}
import pl.iterators.kebs.testkit.EnumNamingSpec
import pl.iterators.kebs.testkit.EnumNamingSpec.Shade
import pl.iterators.kebs.testkit.model._

import scala.util.Try

class JsoniterEnumNamingTests extends EnumNamingSpec {
  private def wireOf(codec: JsonValueCodec[Shade]): Wire = new Wire {
    override def write(shade: Shade): String               = writeToString(shade)(codec).stripPrefix("\"").stripSuffix("\"")
    override def read(name: String): Either[String, Shade] =
      Try(readFromString[Shade]("\"" + name + "\"")(codec)).toEither.left.map(_.getMessage)
  }
  private def wire(protocol: KebsJsoniterEnumsBase): Wire = {
    import protocol._
    wireOf(implicitly[JsonValueCodec[Shade]])
  }

  protected def default: Wire                        = wire(new KebsJsoniterEnums {})
  protected def configured(naming: EnumNaming): Wire = wire(new KebsJsoniterEnums { override def kebsEnumNaming: EnumNaming = naming })
  protected def usage(naming: EnumNaming): Wire      = wire(new KebsJsoniterEnums {
    override def kebsEnumNaming: EnumNaming     = elsewhere
    override def kebsJsonEnumNaming: EnumNaming = naming
  })
  override protected def uppercase: Wire                               = wire(new KebsJsoniterEnumsUppercase {})
  override protected def uppercasePresetIn: Option[EnumNaming => Wire] =
    Some(general => wire(new KebsJsoniterEnumsUppercase { override def kebsEnumNaming: EnumNaming = general }))
  override protected def lowercase: Wire      = wire(new KebsJsoniterEnumsLowercase {})
  protected def own(naming: EnumNaming): Wire = {
    object Own extends KebsJsoniterEnums {
      override def kebsEnumNaming: EnumNaming        = elsewhere
      implicit val shadeCodec: JsonValueCodec[Shade] = namedEnumCodec(Shade.enumLike, naming)
    }
    import Own._
    wireOf(implicitly[JsonValueCodec[Shade]])
  }

  object Protocol extends KebsJsoniter with KebsEnumeratum with KebsValueEnumeratum with KebsJsoniterEnums with KebsJsoniterValueEnums {
    override def kebsEnumNaming: EnumNaming = EnumNaming.screamingSnakeCase
  }

  test("a derived codec names enum fields with the protocol's kebsEnumNaming") {
    import Protocol._
    writeToString(Paint(Color.DarkBlue, Level.High)) shouldBe """{"color":"DARK_BLUE","level":2}"""
    readFromString[Paint]("""{"color":"dark_blue","level":2}""") shouldBe Paint(Color.DarkBlue, Level.High)
  }
}
