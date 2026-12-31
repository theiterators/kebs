package pl.iterators.kebs.slick.enums

import com.github.tminglei.slickpg.ExPostgresProfile
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.enums.{EnumLike, EnumNaming, ValueEnumLike, ValueEnumLikeEntry}

object SlickNamedValueEnumTests {
  import EnumProfiles.DefaultDriver.api._

  enum Rank(val value: Int) extends ValueEnumLikeEntry[Int] {
    case Low  extends Rank(1)
    case High extends Rank(2)
  }
  // both instances, as with KebsEnum and KebsValueEnum in scope
  object Rank {
    implicit val names: EnumLike[Rank]             = EnumLike(Rank.values.toList, _.toString)
    implicit val entries: ValueEnumLike[Int, Rank] = ValueEnumLike(Rank.values.toList)
  }

  enum Grade(val value: Int) extends ValueEnumLikeEntry[Int] {
    case Pass extends Grade(1)
  }
  // the names only, as with KebsEnum and without KebsValueEnum
  object Grade {
    implicit val names: EnumLike[Grade] = EnumLike(Grade.values.toList, _.toString)
  }

  class Rows(tag: Tag) extends Table[List[Rank]](tag, "rows") {
    def ranks      = column[List[Rank]]("ranks")
    override def * = ranks
  }

  def contains(ranks: List[Rank]): String = TableQuery[Rows].map(_.ranks @> ranks).result.statements.mkString
}

// which of the two instances a column uses decides what is stored, so it must not change silently
class SlickNamedValueEnumTests extends AnyFunSuite with Matchers {
  import EnumProfiles._
  import SlickNamedValueEnumTests._

  private def stored(driver: ExPostgresProfile)(columnType: Any, value: Any): Any =
    mapped[Any, Any](driver)(columnType).map(value)

  test("an enum with a value is stored by value in a column of its own, by name in a list") {
    import DefaultDriver.api._
    stored(DefaultDriver)(implicitly[BaseColumnType[Rank]], Rank.High) shouldBe 2
    stored(DefaultDriver)(implicitly[BaseColumnType[List[Rank]]], List(Rank.High)) shouldBe List("High")
    stored(DefaultDriver)(implicitly[BaseColumnType[Seq[Rank]]], Seq(Rank.High)) shouldBe List("High")
    implicitly[DefaultDriver.ToFromStringForHstore[Rank]].to(Rank.High) shouldBe "2"
  }

  test("an enum with a value is stored by name - uppercase") {
    import UppercaseDriver.api._
    stored(UppercaseDriver)(implicitly[BaseColumnType[Rank]], Rank.High) shouldBe "HIGH"
    stored(UppercaseDriver)(implicitly[BaseColumnType[List[Rank]]], List(Rank.High)) shouldBe List("HIGH")
    stored(UppercaseDriver)(implicitly[BaseColumnType[Seq[Rank]]], Seq(Rank.High)) shouldBe List("HIGH")
    implicitly[UppercaseDriver.ToFromStringForHstore[Rank]].to(Rank.High) shouldBe "HIGH"
  }

  test("an enum with a value is stored by name - lowercase") {
    import LowercaseDriver.api._
    stored(LowercaseDriver)(implicitly[BaseColumnType[Rank]], Rank.High) shouldBe "high"
    stored(LowercaseDriver)(implicitly[BaseColumnType[List[Rank]]], List(Rank.High)) shouldBe List("high")
    stored(LowercaseDriver)(implicitly[BaseColumnType[Seq[Rank]]], Seq(Rank.High)) shouldBe List("high")
    implicitly[LowercaseDriver.ToFromStringForHstore[Rank]].to(Rank.High) shouldBe "high"
  }

  // what the migration guide gives in place of the deprecated casing traits
  test("KebsEnumImplicits with a naming stores an enum with a value by value, and by name where it is a plain enum only") {
    val driver = SlickEnumNamingTests.renamed(EnumNaming.uppercase)
    import driver.api._
    stored(driver)(implicitly[BaseColumnType[Rank]], Rank.High) shouldBe 2
    stored(driver)(implicitly[BaseColumnType[List[Rank]]], List(Rank.High)) shouldBe List("HIGH")
    implicitly[driver.ToFromStringForHstore[Rank]].to(Rank.High) shouldBe "2"
    stored(driver)(implicitly[BaseColumnType[Grade]], Grade.Pass) shouldBe "PASS"
    implicitly[driver.ToFromStringForHstore[Grade]].to(Grade.Pass) shouldBe "PASS"
  }

  test("array operators on an enum with a value compare what the column stores") {
    contains(List(Rank.High)) shouldBe """select "ranks" @> '{High}' from "rows""""
  }
}
