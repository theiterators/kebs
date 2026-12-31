package pl.iterators.kebs.slick.enums

import com.github.tminglei.slickpg._
import pl.iterators.kebs.core.enums.EnumNaming
import pl.iterators.kebs.slick.KebsSlickSupport
import pl.iterators.kebs.testkit.EnumNamingSpec
import pl.iterators.kebs.testkit.EnumNamingSpec.Shade

import scala.util.Try

object SlickEnumNamingTests {
  // traits, as a profile is written: a class that overrides api is not initialised in the right order
  trait Renamed extends ExPostgresProfile with PgArraySupport with KebsSlickSupport {
    def naming: EnumNaming
    override val api: EnumAPI = new EnumAPI {}
    trait EnumAPI extends ExtPostgresAPI with ArrayImplicits with KebsBasicImplicits with KebsEnumImplicits {
      override def kebsEnumNaming: EnumNaming = naming
    }
  }
  def renamed(to: EnumNaming): Renamed = new Renamed { def naming: EnumNaming = to }

  // a preset that is told otherwise
  trait KebabUppercase extends ExPostgresProfile with PgArraySupport with KebsSlickSupport {
    override val api: EnumAPI = new EnumAPI {}
    trait EnumAPI extends ExtPostgresAPI with ArrayImplicits with KebsBasicImplicits with KebsUppercaseEnumImplicits {
      override def kebsEnumNaming: EnumNaming = EnumNaming.kebabCase
    }
  }
  object KebabUppercase extends KebabUppercase
}

class SlickEnumNamingTests extends EnumNamingSpec {
  import EnumProfiles._
  import SlickEnumNamingTests._

  private def wire(driver: ExPostgresProfile)(columnType: Any): Wire = new Wire {
    private val column                                     = mapped[Shade, String](driver)(columnType)
    override def write(shade: Shade): String               = column.map(shade)
    override def read(name: String): Either[String, Shade] = Try(column.comap(name)).toEither.left.map(_.getMessage)
  }

  protected def default: Wire = {
    import DefaultDriver.api._
    wire(DefaultDriver)(implicitly[BaseColumnType[Shade]])
  }
  protected def configured(naming: EnumNaming): Wire = {
    val driver = renamed(naming)
    import driver.api._
    wire(driver)(implicitly[BaseColumnType[Shade]])
  }
  override protected def uppercase: Wire = {
    import UppercaseDriver.api._
    wire(UppercaseDriver)(implicitly[BaseColumnType[Shade]])
  }
  override protected def lowercase: Wire = {
    import LowercaseDriver.api._
    wire(LowercaseDriver)(implicitly[BaseColumnType[Shade]])
  }

  test("lists and hstore values are named like single columns") {
    val driver = renamed(EnumNaming.screamingSnakeCase)
    import driver.api._
    val list = mapped[List[Shade], List[String]](driver)(implicitly[BaseColumnType[List[Shade]]])
    list.map(List(Shade.DarkBlue)) shouldBe List("DARK_BLUE")
    list.comap(List("dark_blue")) shouldBe List(Shade.DarkBlue)
  }

  test("a preset's kebsEnumNaming can be overridden too") {
    import KebabUppercase.api._
    wire(KebabUppercase)(implicitly[BaseColumnType[Shade]]).write(Shade.DarkBlue) shouldBe "dark-blue"
  }
}
