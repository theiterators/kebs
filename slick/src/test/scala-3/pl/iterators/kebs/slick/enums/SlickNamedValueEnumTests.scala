package pl.iterators.kebs.slick.enums

import com.github.tminglei.slickpg._
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.enums.{EnumNaming, ValueEnumLikeEntry}
import pl.iterators.kebs.enums.KebsEnum
import pl.iterators.kebs.slick.KebsSlickSupport

object SlickNamedValueEnumTests {
  // an enum and a value enum
  enum Rank(val value: Int) extends ValueEnumLikeEntry[Int] {
    case Low  extends Rank(1)
    case High extends Rank(2)
  }

  // an enum only
  enum Grade(val value: Int) {
    case Pass extends Grade(1)
  }

  trait LegacyUppercase extends ExPostgresProfile with PgArraySupport with KebsSlickSupport {
    override val api: EnumAPI = new EnumAPI {}
    trait EnumAPI extends ExtPostgresAPI with ArrayImplicits with KebsBasicImplicits with KebsEnumImplicits {
      override def kebsDatabaseEnumNaming: EnumNaming = EnumNaming.uppercase
    }
  }
  object LegacyUppercase extends LegacyUppercase

  trait Uppercase extends ExPostgresProfile with PgArraySupport with KebsSlickSupport {
    override val api: EnumAPI = new EnumAPI {}
    trait EnumAPI extends ExtPostgresAPI with ArrayImplicits with KebsBasicImplicits with KebsSlickEnums with KebsSlickValueEnums {
      override def kebsDatabaseEnumNaming: EnumNaming = EnumNaming.uppercase
    }
  }
  object Uppercase extends Uppercase

  trait UppercaseNames extends ExPostgresProfile with PgArraySupport with KebsSlickSupport {
    override val api: EnumAPI = new EnumAPI {}
    trait EnumAPI extends ExtPostgresAPI with ArrayImplicits with KebsBasicImplicits with KebsSlickEnums {
      override def kebsDatabaseEnumNaming: EnumNaming = EnumNaming.uppercase
    }
  }
  object UppercaseNames extends UppercaseNames

  // a profile of kebs 2 for enums by name: KebsEnum without KebsValueEnum
  trait Kebs2Names extends ExPostgresProfile with PgArraySupport with KebsSlickSupport {
    override val api: EnumAPI = new EnumAPI {}
    trait EnumAPI extends ExtPostgresAPI with ArrayImplicits with KebsBasicImplicits with KebsEnumImplicits with KebsEnum
  }
  object Kebs2Names extends Kebs2Names

  object Legacy {
    import EnumProfiles.LegacyDriver.api._

    class Rows(tag: Tag) extends Table[List[Rank]](tag, "rows") {
      def ranks      = column[List[Rank]]("ranks")
      override def * = ranks
    }

    def contains(ranks: List[Rank]): String = TableQuery[Rows].map(_.ranks @> ranks).result.statements.mkString
  }

  object Traits {
    import EnumProfiles.DefaultDriver.api._

    class Rows(tag: Tag) extends Table[List[Rank]](tag, "rows") {
      def ranks      = column[List[Rank]]("ranks")
      override def * = ranks
    }

    def contains(ranks: List[Rank]): String = TableQuery[Rows].map(_.ranks @> ranks).result.statements.mkString
  }
}

// which of the two instances a column uses decides what is stored, so it must not change silently
class SlickNamedValueEnumTests extends AnyFunSuite with Matchers {
  import EnumProfiles._
  import SlickNamedValueEnumTests._

  private def stored(driver: ExPostgresProfile)(columnType: Any, value: Any): Any =
    mapped[Any, Any](driver)(columnType).map(value)

  test("KebsSlickEnums with KebsSlickValueEnums: an enum with a value is stored by value, in a list too") {
    import DefaultDriver.api._
    stored(DefaultDriver)(implicitly[BaseColumnType[Rank]], Rank.High) shouldBe 2
    stored(DefaultDriver)(implicitly[BaseColumnType[List[Rank]]], List(Rank.High)) shouldBe List(2)
    stored(DefaultDriver)(implicitly[BaseColumnType[Seq[Rank]]], Seq(Rank.High)) shouldBe List(2)
    implicitly[DefaultDriver.ToFromStringForHstore[Rank]].to(Rank.High) shouldBe "2"
    Traits.contains(List(Rank.High)) shouldBe """select "ranks" @> '{2}' from "rows""""
  }

  test("KebsSlickEnums with KebsSlickValueEnums: the naming names an enum that is no value enum") {
    import Uppercase.api._
    stored(Uppercase)(implicitly[BaseColumnType[Rank]], Rank.High) shouldBe 2
    stored(Uppercase)(implicitly[BaseColumnType[List[Rank]]], List(Rank.High)) shouldBe List(2)
    stored(Uppercase)(implicitly[BaseColumnType[Grade]], Grade.Pass) shouldBe "PASS"
    stored(Uppercase)(implicitly[BaseColumnType[List[Grade]]], List(Grade.Pass)) shouldBe List("PASS")
    implicitly[Uppercase.ToFromStringForHstore[Grade]].to(Grade.Pass) shouldBe "PASS"
  }

  // the way to store the name of an enum with a value: kebs finds its values without a trait
  test("KebsSlickEnums alone: an enum with a value is stored by name, in a list too") {
    import UppercaseNames.api._
    stored(UppercaseNames)(implicitly[BaseColumnType[Rank]], Rank.High) shouldBe "HIGH"
    stored(UppercaseNames)(implicitly[BaseColumnType[List[Rank]]], List(Rank.High)) shouldBe List("HIGH")
    stored(UppercaseNames)(implicitly[BaseColumnType[Seq[Rank]]], Seq(Rank.High)) shouldBe List("HIGH")
    implicitly[UppercaseNames.ToFromStringForHstore[Rank]].to(Rank.High) shouldBe "HIGH"
  }

  test("KebsEnumImplicits: an enum with a value is stored by value in a column of its own, by name in a list") {
    import LegacyDriver.api._
    stored(LegacyDriver)(implicitly[BaseColumnType[Rank]], Rank.High) shouldBe 2
    stored(LegacyDriver)(implicitly[BaseColumnType[List[Rank]]], List(Rank.High)) shouldBe List("High")
    stored(LegacyDriver)(implicitly[BaseColumnType[Seq[Rank]]], Seq(Rank.High)) shouldBe List("High")
    implicitly[LegacyDriver.ToFromStringForHstore[Rank]].to(Rank.High) shouldBe "2"
  }

  // the support traits in scope say which enums there are: kebs finds no value enum by itself here
  test("KebsEnumImplicits with KebsEnum and without KebsValueEnum stores an enum with a value by name, as kebs 2 did") {
    import Kebs2Names.api._
    stored(Kebs2Names)(implicitly[BaseColumnType[Rank]], Rank.High) shouldBe "High"
    stored(Kebs2Names)(implicitly[BaseColumnType[List[Rank]]], List(Rank.High)) shouldBe List("High")
    implicitly[Kebs2Names.ToFromStringForHstore[Rank]].to(Rank.High) shouldBe "High"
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

  test("KebsEnumImplicits with a naming stores an enum with a value by value, and by name where it is no value enum") {
    import LegacyUppercase.api._
    stored(LegacyUppercase)(implicitly[BaseColumnType[Rank]], Rank.High) shouldBe 2
    stored(LegacyUppercase)(implicitly[BaseColumnType[List[Rank]]], List(Rank.High)) shouldBe List("HIGH")
    implicitly[LegacyUppercase.ToFromStringForHstore[Rank]].to(Rank.High) shouldBe "2"
    stored(LegacyUppercase)(implicitly[BaseColumnType[Grade]], Grade.Pass) shouldBe "PASS"
    implicitly[LegacyUppercase.ToFromStringForHstore[Grade]].to(Grade.Pass) shouldBe "PASS"
  }

  test("KebsEnumImplicits: array operators on an enum with a value compare what the column stores") {
    Legacy.contains(List(Rank.High)) shouldBe """select "ranks" @> '{High}' from "rows""""
  }
}
