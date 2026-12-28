package pl.iterators.kebs.playjson

import pl.iterators.kebs.core.enums.{EnumLike, EnumNaming, ValueEnumLike, ValueEnumLikeEntry}
import pl.iterators.kebs.enumeratum.{KebsEnumeratum, KebsValueEnumeratum}
import pl.iterators.kebs.playjson.enums.{
  KebsPlayJsonEnums,
  KebsPlayJsonEnumsBase,
  KebsPlayJsonEnumsLowercase,
  KebsPlayJsonEnumsUppercase,
  KebsPlayJsonValueEnums
}
import pl.iterators.kebs.testkit.EnumNamingSpec
import pl.iterators.kebs.testkit.EnumNamingSpec.Shade
import pl.iterators.kebs.testkit.model._
import play.api.libs.json._

class PlayJsonEnumNamingTests extends EnumNamingSpec {
  private def wireOf(writes: Writes[Shade], reads: Reads[Shade]): Wire = new Wire {
    override def write(shade: Shade): String = writes.writes(shade) match {
      case JsString(name) => name
      case other          => fail(other.toString)
    }
    override def read(name: String): Either[String, Shade] =
      reads.reads(JsString(name)).asEither.left.map(_.flatMap(_._2).flatMap(_.messages).mkString("; "))
  }
  private def wire(protocol: KebsPlayJsonEnumsBase): Wire = {
    import protocol._
    wireOf(implicitly[Writes[Shade]], implicitly[Reads[Shade]])
  }

  protected def default: Wire                        = wire(new KebsPlayJsonEnums {})
  protected def configured(naming: EnumNaming): Wire = wire(new KebsPlayJsonEnums { override def kebsEnumNaming: EnumNaming = naming })
  protected def usage(naming: EnumNaming): Wire      = wire(new KebsPlayJsonEnums {
    override def kebsEnumNaming: EnumNaming     = elsewhere
    override def kebsJsonEnumNaming: EnumNaming = naming
  })
  override protected def uppercase: Wire                               = wire(new KebsPlayJsonEnumsUppercase {})
  override protected def uppercasePresetIn: Option[EnumNaming => Wire] =
    Some(general => wire(new KebsPlayJsonEnumsUppercase { override def kebsEnumNaming: EnumNaming = general }))
  override protected def lowercase: Wire      = wire(new KebsPlayJsonEnumsLowercase {})
  protected def own(naming: EnumNaming): Wire = {
    object Own extends KebsPlayJsonEnums {
      override def kebsEnumNaming: EnumNaming = elsewhere
      implicit val shadeWrites: Writes[Shade] = namedEnumWrites(Shade.enumLike, naming)
      implicit val shadeReads: Reads[Shade]   = namedEnumReads(Shade.enumLike, naming)
    }
    import Own._
    wireOf(implicitly[Writes[Shade]], implicitly[Reads[Shade]])
  }

  object Protocol extends KebsEnumeratum with KebsValueEnumeratum with KebsPlayJsonEnums with KebsPlayJsonValueEnums {
    override def kebsEnumNaming: EnumNaming = EnumNaming.screamingSnakeCase
  }

  test("a format names enum fields with the protocol's kebsEnumNaming") {
    import Protocol._
    implicit val paintFormat: OFormat[Paint] = Json.format[Paint]
    Json.toJson(Paint(Color.DarkBlue, Level.High)) shouldBe Json.parse("""{"color":"DARK_BLUE","level":2}""")
    Json.parse("""{"color":"dark_blue","level":2}""").as[Paint] shouldBe Paint(Color.DarkBlue, Level.High)
  }

  test("an unknown name or value is reported with those there are, values in declaration order") {
    final case class Letter(value: String) extends ValueEnumLikeEntry[String]
    import Protocol._
    val letters = valueEnumReads(ValueEnumLike[String, Letter](List("f", "e", "d", "c", "b", "a").map(Letter(_))))
    letters.reads(JsString("x")) shouldBe JsError("x is not a member of f, e, d, c, b, a")
    uppercaseEnumReads(implicitly[EnumLike[Color]]).reads(JsString("x")) shouldBe JsError("x should be one of RED, DARKBLUE")
  }
}
