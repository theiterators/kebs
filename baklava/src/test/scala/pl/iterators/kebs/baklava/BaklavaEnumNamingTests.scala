package pl.iterators.kebs.baklava

import pl.iterators.baklava._
import pl.iterators.kebs.baklava.params.enums.{
  KebsBaklavaEnumsHeaders,
  KebsBaklavaEnumsLowercaseParams,
  KebsBaklavaEnumsParams,
  KebsBaklavaEnumsParamsBase,
  KebsBaklavaEnumsPathParams,
  KebsBaklavaEnumsQueryParams,
  KebsBaklavaEnumsUppercaseParams
}
import pl.iterators.kebs.baklava.schema.enums.KebsBaklavaEnumsSchema
import pl.iterators.kebs.core.enums.EnumNaming
import pl.iterators.kebs.testkit.EnumNamingSpec
import pl.iterators.kebs.testkit.EnumNamingSpec.Shade

// a path parameter written, a header read: a name that no entry has is not read, and there is no message
class BaklavaEnumNamingTests extends EnumNamingSpec {
  private def wireOf(path: ToPathParam[Shade], header: ToHeader[Shade]): Wire = new Wire {
    override def write(shade: Shade): String               = path(shade)
    override def read(name: String): Either[String, Shade] = header.unapply(name).toRight("")
  }
  private def wire(protocol: KebsBaklavaEnumsParamsBase): Wire = {
    import protocol._
    wireOf(implicitly[ToPathParam[Shade]], implicitly[ToHeader[Shade]])
  }

  override protected def explains: Boolean           = false
  protected def default: Wire                        = wire(new KebsBaklavaEnumsParams {})
  protected def configured(naming: EnumNaming): Wire = wire(new KebsBaklavaEnumsParams {
    override def kebsEnumNaming: EnumNaming = naming
  })
  override protected def uppercase: Wire      = wire(new KebsBaklavaEnumsUppercaseParams {})
  override protected def lowercase: Wire      = wire(new KebsBaklavaEnumsLowercaseParams {})
  protected def own(naming: EnumNaming): Wire = {
    object Own extends KebsBaklavaEnumsParams {
      override def kebsEnumNaming: EnumNaming    = elsewhere
      implicit val shadePath: ToPathParam[Shade] = namedEnumPathParam(Shade.enumLike, naming)
      implicit val shadeHeader: ToHeader[Shade]  = namedEnumHeader(Shade.enumLike, naming)
    }
    import Own._
    wireOf(implicitly[ToPathParam[Shade]], implicitly[ToHeader[Shade]])
  }

  test("the parameters and the schema of one enum are made outside the object too") {
    object Docs extends KebsBaklavaEnumsParams with KebsBaklavaEnumsSchema { override def kebsEnumNaming: EnumNaming = elsewhere }
    Docs.namedEnumQueryParam(Shade.enumLike, EnumNaming.kebabCase).apply(Shade.DarkBlue) shouldBe Seq("dark-blue")
    Docs.namedEnumPathParam(Shade.enumLike, EnumNaming.kebabCase).apply(Shade.DarkBlue) shouldBe "dark-blue"
    Docs.namedEnumHeader(Shade.enumLike, EnumNaming.kebabCase).apply(Shade.DarkBlue) shouldBe Some("dark-blue")
    Docs.namedEnumSchema(Shade.enumLike, EnumNaming.kebabCase).`enum` shouldBe Some(Set("red", "dark-blue", "mb"))
  }

  test("the schema and the parameters of one object share its kebsEnumNaming") {
    object Docs extends KebsBaklavaEnumsParams with KebsBaklavaEnumsSchema {
      override def kebsEnumNaming: EnumNaming = EnumNaming.screamingSnakeCase
    }
    import Docs._
    implicitly[Schema[Shade]].`enum` shouldBe Some(Set("RED", "DARK_BLUE", "MB"))
    implicitly[ToQueryParam[Shade]].apply(Shade.DarkBlue) shouldBe Seq("DARK_BLUE")
    implicitly[ToHeader[Shade]].apply(Shade.DarkBlue) shouldBe Some("DARK_BLUE")
  }

  test("path parameters, query parameters and headers of different objects are named differently") {
    object Paths   extends KebsBaklavaEnumsPathParams  { override def kebsEnumNaming: EnumNaming = EnumNaming.kebabCase          }
    object Queries extends KebsBaklavaEnumsQueryParams { override def kebsEnumNaming: EnumNaming = EnumNaming.snakeCase          }
    object Headers extends KebsBaklavaEnumsHeaders     { override def kebsEnumNaming: EnumNaming = EnumNaming.screamingSnakeCase }
    import Paths._
    import Queries._
    import Headers._
    implicitly[ToPathParam[Shade]].apply(Shade.DarkBlue) shouldBe "dark-blue"
    implicitly[ToQueryParam[Shade]].apply(Shade.DarkBlue) shouldBe Seq("dark_blue")
    implicitly[ToHeader[Shade]].apply(Shade.DarkBlue) shouldBe Some("DARK_BLUE")
    implicitly[ToHeader[Shade]].unapply("DARK_BLUE") shouldBe Some(Shade.DarkBlue)
    implicitly[ToHeader[Shade]].unapply("dark-blue") shouldBe None
  }
}
