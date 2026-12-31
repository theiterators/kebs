package kebstest

import org.http4s.{QueryParamDecoder, QueryParameterValue}
import pl.iterators.kebs.core.enums.EnumNaming
import pl.iterators.kebs.http4s.{KebsHttp4s, KebsHttp4sEnumQueryParamDecoders, KebsHttp4sPathVars, PathVar}
import pl.iterators.kebs.testkit.EnumNamingSpec
import pl.iterators.kebs.testkit.EnumNamingSpec.Shade

// outside kebs's packages, as a user's code is: inside, Scala 2 takes the implicits of the package object before those of an imported object
// a query parameter
class Http4sEnumNamingTests extends EnumNamingSpec {
  private def wireOf(decoder: QueryParamDecoder[Shade]): Wire = new Wire {
    override def read(name: String): Either[String, Shade] =
      decoder.decode(QueryParameterValue(name)).toEither.left.map(_.head.sanitized)
  }
  private def wire(protocol: KebsHttp4sEnumQueryParamDecoders): Wire = {
    import protocol._
    wireOf(implicitly[QueryParamDecoder[Shade]])
  }

  override protected def writes: Boolean             = false
  protected def default: Wire                        = wire(new KebsHttp4sEnumQueryParamDecoders {})
  protected def configured(naming: EnumNaming): Wire = wire(new KebsHttp4sEnumQueryParamDecoders {
    override def kebsEnumNaming: EnumNaming = naming
  })
  protected def usage(naming: EnumNaming): Wire = wire(new KebsHttp4sEnumQueryParamDecoders {
    override def kebsEnumNaming: EnumNaming      = elsewhere
    override def kebsQueryEnumNaming: EnumNaming = naming
  })
  protected def own(naming: EnumNaming): Wire = {
    object Own extends KebsHttp4sEnumQueryParamDecoders {
      override def kebsEnumNaming: EnumNaming             = elsewhere
      implicit val shadeDecoder: QueryParamDecoder[Shade] = namedEnumQueryParamDecoder(Shade.enumLike, naming)
    }
    import Own._
    wireOf(implicitly[QueryParamDecoder[Shade]])
  }

  test("one object names path variables and query parameters differently") {
    object Http extends KebsHttp4s with KebsHttp4sEnumQueryParamDecoders {
      override def kebsPathEnumNaming: EnumNaming  = EnumNaming.kebabCase
      override def kebsQueryEnumNaming: EnumNaming = EnumNaming.snakeCase
    }
    import Http._
    def query(name: String): Option[Shade] = implicitly[QueryParamDecoder[Shade]].decode(QueryParameterValue(name)).toOption
    EnumString[Shade].unapply("dark-blue") shouldBe Some(Shade.DarkBlue)
    EnumString[Shade].unapply("dark_blue") shouldBe None
    query("dark_blue") shouldBe Some(Shade.DarkBlue)
    query("dark-blue") shouldBe None
  }

  test("path variables and query parameters of different objects are named differently") {
    object Paths   extends KebsHttp4sPathVars               { override def kebsEnumNaming: EnumNaming = EnumNaming.kebabCase }
    object Queries extends KebsHttp4sEnumQueryParamDecoders { override def kebsEnumNaming: EnumNaming = EnumNaming.snakeCase }
    import Paths._
    import Queries._
    def query(name: String): Option[Shade] = implicitly[QueryParamDecoder[Shade]].decode(QueryParameterValue(name)).toOption
    EnumString[Shade].unapply("dark-blue") shouldBe Some(Shade.DarkBlue)
    EnumString[Shade].unapply("dark_blue") shouldBe None
    query("dark_blue") shouldBe Some(Shade.DarkBlue)
    query("dark-blue") shouldBe None
  }
}

// a path variable: a name that no entry has does not match, and there is no message
class Http4sEnumStringNamingTests extends EnumNamingSpec {
  private def wireOf(shade: PathVar[Shade]): Wire = new Wire {
    override def read(name: String): Either[String, Shade] = shade.unapply(name).toRight("")
  }
  private def wire(protocol: KebsHttp4s): Wire = wireOf(protocol.EnumString[Shade])

  override protected def writes: Boolean             = false
  override protected def explains: Boolean           = false
  protected def default: Wire                        = wire(new KebsHttp4s {})
  protected def configured(naming: EnumNaming): Wire = wire(new KebsHttp4s { override def kebsEnumNaming: EnumNaming = naming })
  protected def usage(naming: EnumNaming): Wire      = wire(new KebsHttp4s {
    override def kebsEnumNaming: EnumNaming     = elsewhere
    override def kebsPathEnumNaming: EnumNaming = naming
  })
  protected def own(naming: EnumNaming): Wire = {
    val protocol = new KebsHttp4sPathVars { override def kebsEnumNaming: EnumNaming = elsewhere }
    wireOf(protocol.NamedEnumString[Shade](naming))
  }
}
