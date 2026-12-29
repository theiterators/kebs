package pl.iterators.kebs.slick.enums

import com.github.tminglei.slickpg._
import enumeratum.{Enum, EnumEntry}
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.enums.KebsEnum
import pl.iterators.kebs.slick.KebsSlickSupport

object SlickCompanionColumnTests {
  sealed abstract class Drink(val code: String) extends EnumEntry
  object Drink                                  extends Enum[Drink] {
    case object Tea    extends Drink("T")
    case object Coffee extends Drink("C")
    val values: IndexedSeq[Drink] = IndexedSeq(Tea, Coffee)

    import EnumProfiles.LegacyDriver.api._
    implicit val column: BaseColumnType[Drink] = byCode
    def byCode: BaseColumnType[Drink]          = MappedColumnType.base[Drink, String](_.code, code => values.find(_.code == code).get)
  }

  trait OwnColumnDriver extends ExPostgresProfile with PgArraySupport with KebsSlickSupport {
    override val api: EnumAPI = new EnumAPI {}
    trait EnumAPI extends ExtPostgresAPI with ArrayImplicits with KebsBasicImplicits with KebsEnumImplicits {
      implicit lazy val drinkColumn: BaseColumnType[Drink] =
        MappedColumnType.base[Drink, String](_.code, code => Drink.values.find(_.code == code).get)
    }
  }
  object OwnColumnDriver extends OwnColumnDriver

  trait SupportTraitDriver extends ExPostgresProfile with PgArraySupport with KebsSlickSupport {
    override val api: EnumAPI = new EnumAPI {}
    trait EnumAPI extends ExtPostgresAPI with ArrayImplicits with KebsBasicImplicits with KebsEnumImplicits with KebsEnum
  }
  object SupportTraitDriver extends SupportTraitDriver
}

// what the migration guide says of an enum with a column in its companion
class SlickCompanionColumnTests extends AnyFunSuite with Matchers {
  import EnumProfiles._
  import SlickCompanionColumnTests._

  test("the enum implicits of the profile win over a column in the companion") {
    import LegacyDriver.api._
    mapped[Drink, String](LegacyDriver)(implicitly[BaseColumnType[Drink]]).map(Drink.Tea) shouldBe "Tea"
  }

  test("a column in the profile wins over the enum implicits") {
    import OwnColumnDriver.api._
    mapped[Drink, String](OwnColumnDriver)(implicitly[BaseColumnType[Drink]]).map(Drink.Tea) shouldBe "T"
  }

  test("with a support trait of kebs 2 that does not cover the enum, the column in the companion is used") {
    import SupportTraitDriver.api._
    val column: Any = implicitly[slick.ast.TypedType[Drink]]
    mapped[Drink, String](SupportTraitDriver)(column).map(Drink.Tea) shouldBe "T"
  }
}
