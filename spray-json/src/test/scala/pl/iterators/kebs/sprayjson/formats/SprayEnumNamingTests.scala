package pl.iterators.kebs.sprayjson.formats

import pl.iterators.kebs.core.enums.EnumNaming
import pl.iterators.kebs.enumeratum.{KebsEnumeratum, KebsValueEnumeratum}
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
  private def wire(protocol: KebsSprayJsonEnumsBase): Wire = new Wire {
    import protocol._
    override def write(shade: Shade): String = implicitly[JsonFormat[Shade]].write(shade) match {
      case JsString(name) => name
      case other          => fail(other.toString)
    }
    override def read(name: String): Either[String, Shade] =
      Try(implicitly[JsonFormat[Shade]].read(JsString(name))).toEither.left.map(_.getMessage)
  }

  protected def default: Wire                        = wire(new KebsSprayJsonEnums {})
  protected def configured(naming: EnumNaming): Wire = wire(new KebsSprayJsonEnums { override def kebsEnumNaming: EnumNaming = naming })
  override protected def uppercase: Wire             = wire(new KebsSprayJsonEnumsUppercase {})
  override protected def lowercase: Wire             = wire(new KebsSprayJsonEnumsLowercase {})

  object Protocol
      extends DefaultJsonProtocol
      with KebsSprayJson
      with KebsEnumeratum
      with KebsValueEnumeratum
      with KebsSprayJsonEnums
      with KebsSprayJsonValueEnums {
    override def kebsEnumNaming: EnumNaming = EnumNaming.screamingSnakeCase
  }

  test("a derived format names enum fields with the protocol's kebsEnumNaming") {
    import Protocol._
    val format = implicitly[JsonFormat[Paint]]
    format.write(Paint(Color.DarkBlue, Level.High)) shouldBe """{"color":"DARK_BLUE","level":2}""".parseJson
    format.read("""{"color":"dark_blue","level":2}""".parseJson) shouldBe Paint(Color.DarkBlue, Level.High)
  }
}
