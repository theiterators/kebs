package kebstest

import org.http4s.{QueryParamDecoder, QueryParameterValue}
import pl.iterators.kebs.core.enums.EnumNaming
import pl.iterators.kebs.http4s.KebsHttp4s
import pl.iterators.kebs.testkit.EnumNamingSpec
import pl.iterators.kebs.testkit.EnumNamingSpec.Shade

// outside kebs's packages, as a user's code is: inside, Scala 2 takes the implicits of the package object before those of an imported object
// a query parameter
class Http4sEnumNamingTests extends EnumNamingSpec {
  private def wire(protocol: KebsHttp4s): Wire = new Wire {
    import protocol._
    override def read(name: String): Either[String, Shade] =
      implicitly[QueryParamDecoder[Shade]].decode(QueryParameterValue(name)).toEither.left.map(_.head.sanitized)
  }

  override protected def writes: Boolean             = false
  protected def default: Wire                        = wire(new KebsHttp4s {})
  protected def configured(naming: EnumNaming): Wire = wire(new KebsHttp4s { override def kebsEnumNaming: EnumNaming = naming })
}

// a path variable: a name that no entry has does not match, and there is no message
class Http4sEnumStringNamingTests extends EnumNamingSpec {
  private def wire(protocol: KebsHttp4s): Wire = new Wire {
    private val shade                                      = protocol.EnumString[Shade]
    override def read(name: String): Either[String, Shade] = shade.unapply(name).toRight("")
  }

  override protected def writes: Boolean             = false
  override protected def explains: Boolean           = false
  protected def default: Wire                        = wire(new KebsHttp4s {})
  protected def configured(naming: EnumNaming): Wire = wire(new KebsHttp4s { override def kebsEnumNaming: EnumNaming = naming })
}
