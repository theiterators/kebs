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

  // one enum with a column type of its own
  trait Own extends ExPostgresProfile with PgArraySupport with KebsSlickSupport {
    def naming: EnumNaming
    def ofShade: EnumNaming
    override val api: EnumAPI = new EnumAPI {}
    trait EnumAPI extends ExtPostgresAPI with ArrayImplicits with KebsBasicImplicits with KebsEnumImplicits {
      override def kebsEnumNaming: EnumNaming              = naming
      implicit lazy val shadeColumn: BaseColumnType[Shade] = namedEnumColumn(Shade.enumLike, ofShade)
    }
  }

  // the member for the database, next to another kebsEnumNaming
  trait Usage extends ExPostgresProfile with PgArraySupport with KebsSlickSupport {
    def naming: EnumNaming
    def general: EnumNaming
    override val api: EnumAPI = new EnumAPI {}
    trait EnumAPI extends ExtPostgresAPI with ArrayImplicits with KebsBasicImplicits with KebsEnumImplicits {
      override def kebsEnumNaming: EnumNaming         = general
      override def kebsDatabaseEnumNaming: EnumNaming = naming
    }
  }

  // a preset that is told otherwise
  trait KebabUppercase extends ExPostgresProfile with PgArraySupport with KebsSlickSupport {
    override val api: EnumAPI = new EnumAPI {}
    trait EnumAPI extends ExtPostgresAPI with ArrayImplicits with KebsBasicImplicits with KebsUppercaseEnumImplicits {
      override def kebsDatabaseEnumNaming: EnumNaming = EnumNaming.kebabCase
    }
  }
  object KebabUppercase extends KebabUppercase

  // a preset next to another kebsEnumNaming
  trait UppercaseAmong extends ExPostgresProfile with PgArraySupport with KebsSlickSupport {
    def general: EnumNaming
    override val api: EnumAPI = new EnumAPI {}
    trait EnumAPI extends ExtPostgresAPI with ArrayImplicits with KebsBasicImplicits with KebsUppercaseEnumImplicits {
      override def kebsEnumNaming: EnumNaming = general
    }
  }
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
  override protected def uppercasePresetIn: Option[EnumNaming => Wire] = Some { naming =>
    val driver = new UppercaseAmong { def general: EnumNaming = naming }
    import driver.api._
    wire(driver)(implicitly[BaseColumnType[Shade]])
  }
  override protected def lowercase: Wire = {
    import LowercaseDriver.api._
    wire(LowercaseDriver)(implicitly[BaseColumnType[Shade]])
  }
  protected def usage(databaseNaming: EnumNaming): Wire = {
    val driver = new Usage { def naming: EnumNaming = databaseNaming; def general: EnumNaming = elsewhere }
    import driver.api._
    wire(driver)(implicitly[BaseColumnType[Shade]])
  }
  protected def own(shadeNaming: EnumNaming): Wire = {
    val driver = new Own { def naming: EnumNaming = elsewhere; def ofShade: EnumNaming = shadeNaming }
    import driver.api._
    wire(driver)(implicitly[BaseColumnType[Shade]])
  }

  test("a list, a Seq and an hstore value of one enum are named on their own too") {
    val driver = renamed(elsewhere)
    import driver.api._
    val list = mapped[List[Shade], List[String]](driver)(namedEnumListColumn(Shade.enumLike, EnumNaming.kebabCase))
    list.map(List(Shade.DarkBlue)) shouldBe List("dark-blue")
    list.comap(List("dark-blue")) shouldBe List(Shade.DarkBlue)
    val seq = mapped[Seq[Shade], List[String]](driver)(namedEnumSeqColumn(Shade.enumLike, EnumNaming.kebabCase))
    seq.map(Seq(Shade.DarkBlue)) shouldBe List("dark-blue")
    val hstore = namedEnumToFromStringForHstore(Shade.enumLike, EnumNaming.kebabCase)
    hstore.to(Shade.DarkBlue) shouldBe "dark-blue"
    hstore.from("dark-blue") shouldBe Shade.DarkBlue
  }

  test("lists and hstore values are named like single columns") {
    val driver = renamed(EnumNaming.screamingSnakeCase)
    import driver.api._
    val list = mapped[List[Shade], List[String]](driver)(implicitly[BaseColumnType[List[Shade]]])
    list.map(List(Shade.DarkBlue)) shouldBe List("DARK_BLUE")
    list.comap(List("dark_blue")) shouldBe List(Shade.DarkBlue)
  }

  test("a preset's kebsDatabaseEnumNaming can be overridden too") {
    import KebabUppercase.api._
    wire(KebabUppercase)(implicitly[BaseColumnType[Shade]]).write(Shade.DarkBlue) shouldBe "dark-blue"
  }
}
