package pl.iterators.kebs.doobie

import pl.iterators.kebs.core.enums.EnumNaming
import pl.iterators.kebs.doobie.enums.{KebsDoobieEnums, KebsDoobieEnumsBase, KebsDoobieEnumsLowercase, KebsDoobieEnumsUppercase}
import pl.iterators.kebs.testkit.EnumNamingSpec
import pl.iterators.kebs.testkit.EnumNamingSpec.Shade

import scala.util.Try

class DoobieEnumNamingTests extends EnumNamingSpec {
  private def wire(protocol: KebsDoobieEnumsBase): Wire = new Wire {
    import protocol._
    override def write(shade: Shade): String               = H2.stored[Shade](shade)
    override def read(name: String): Either[String, Shade] = Try(H2.read[Shade](s"'$name'")).toEither.left.map(_.getMessage)
  }

  protected def default: Wire                        = wire(new KebsDoobieEnums {})
  protected def configured(naming: EnumNaming): Wire = wire(new KebsDoobieEnums { override def kebsEnumNaming: EnumNaming = naming })
  override protected def uppercase: Wire             = wire(new KebsDoobieEnumsUppercase {})
  override protected def lowercase: Wire             = wire(new KebsDoobieEnumsLowercase {})
}
