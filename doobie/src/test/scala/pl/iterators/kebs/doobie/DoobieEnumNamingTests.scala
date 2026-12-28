package pl.iterators.kebs.doobie

import org.typelevel.doobie.{Get, Meta, Put}
import pl.iterators.kebs.core.enums.EnumNaming
import pl.iterators.kebs.doobie.enums.{KebsDoobieEnums, KebsDoobieEnumsBase, KebsDoobieEnumsLowercase, KebsDoobieEnumsUppercase}
import pl.iterators.kebs.testkit.EnumNamingSpec
import pl.iterators.kebs.testkit.EnumNamingSpec.Shade

import scala.util.Try

class DoobieEnumNamingTests extends EnumNamingSpec {
  private def wireOf(meta: Meta[Shade]): Wire = new Wire {
    implicit private val put: Put[Shade]                   = meta.put
    implicit private val get: Get[Shade]                   = meta.get
    override def write(shade: Shade): String               = H2.stored[Shade](shade)
    override def read(name: String): Either[String, Shade] = Try(H2.read[Shade](s"'$name'")).toEither.left.map(_.getMessage)
  }
  private def wire(protocol: KebsDoobieEnumsBase): Wire = {
    import protocol._
    wireOf(implicitly[Meta[Shade]])
  }

  protected def default: Wire                        = wire(new KebsDoobieEnums {})
  protected def configured(naming: EnumNaming): Wire = wire(new KebsDoobieEnums { override def kebsEnumNaming: EnumNaming = naming })
  protected def usage(naming: EnumNaming): Wire      = wire(new KebsDoobieEnums {
    override def kebsEnumNaming: EnumNaming         = elsewhere
    override def kebsDatabaseEnumNaming: EnumNaming = naming
  })
  override protected def uppercase: Wire                               = wire(new KebsDoobieEnumsUppercase {})
  override protected def uppercasePresetIn: Option[EnumNaming => Wire] =
    Some(general => wire(new KebsDoobieEnumsUppercase { override def kebsEnumNaming: EnumNaming = general }))
  override protected def lowercase: Wire      = wire(new KebsDoobieEnumsLowercase {})
  protected def own(naming: EnumNaming): Wire = {
    object Own extends KebsDoobieEnums {
      override def kebsEnumNaming: EnumNaming = elsewhere
      implicit val shadeMeta: Meta[Shade]     = namedEnumMeta(Shade.enumLike, naming)
    }
    import Own._
    wireOf(implicitly[Meta[Shade]])
  }

  test("the meta of one enum is made outside the object too") {
    val protocol = new KebsDoobieEnums { override def kebsEnumNaming: EnumNaming = elsewhere }
    wireOf(protocol.namedEnumMeta(Shade.enumLike, EnumNaming.kebabCase)).write(Shade.DarkBlue) shouldBe "dark-blue"
  }
}
