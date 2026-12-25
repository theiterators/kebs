package pl.iterators.kebs.slick.enums

import com.github.tminglei.slickpg._
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.enums.{EnumLike, ValueEnumLike, ValueEnumLikeEntry}
import pl.iterators.kebs.slick.KebsSlickSupport

object SlickNamedValueEnumTests {
  enum Rank(val value: Int) extends ValueEnumLikeEntry[Int] {
    case Low  extends Rank(1)
    case High extends Rank(2)
  }
  // both instances, as with KebsEnum and KebsValueEnum in scope
  object Rank {
    implicit val names: EnumLike[Rank]             = EnumLike(Rank.values.toList, _.toString)
    implicit val entries: ValueEnumLike[Int, Rank] = ValueEnumLike(Rank.values.toList)
  }
}

// which of the two instances a column uses decides what is stored, so it must not change silently
class SlickNamedValueEnumTests extends AnyFunSuite with Matchers {
  import SlickNamedValueEnumTests._

  trait DefaultDriver extends ExPostgresProfile with PgArraySupport with KebsSlickSupport {
    override val api: EnumAPI = new EnumAPI {}
    trait EnumAPI extends ExtPostgresAPI with ArrayImplicits with KebsBasicImplicits with KebsEnumImplicits
  }
  object DefaultDriver extends DefaultDriver

  trait UppercaseDriver extends ExPostgresProfile with PgArraySupport with KebsSlickSupport {
    override val api: EnumAPI = new EnumAPI {}
    trait EnumAPI extends ExtPostgresAPI with ArrayImplicits with KebsBasicImplicits with KebsUppercaseEnumImplicits
  }
  object UppercaseDriver extends UppercaseDriver

  trait LowercaseDriver extends ExPostgresProfile with PgArraySupport with KebsSlickSupport {
    override val api: EnumAPI = new EnumAPI {}
    trait EnumAPI extends ExtPostgresAPI with ArrayImplicits with KebsBasicImplicits with KebsLowercaseEnumImplicits
  }
  object LowercaseDriver extends LowercaseDriver

  private def stored(driver: ExPostgresProfile)(columnType: Any, value: Any): Any =
    columnType.asInstanceOf[driver.MappedJdbcType[Any, Any]].map(value)

  test("an enum with a value - default") {
    import DefaultDriver.api._
    stored(DefaultDriver)(implicitly[BaseColumnType[Rank]], Rank.High) shouldBe 2
    stored(DefaultDriver)(implicitly[BaseColumnType[List[Rank]]], List(Rank.High)) shouldBe List("High")
    stored(DefaultDriver)(implicitly[BaseColumnType[Seq[Rank]]], Seq(Rank.High)) shouldBe List("High")
    implicitly[DefaultDriver.ToFromStringForHstore[Rank]].to(Rank.High) shouldBe "2"
  }

  test("an enum with a value - uppercase") {
    import UppercaseDriver.api._
    stored(UppercaseDriver)(implicitly[BaseColumnType[Rank]], Rank.High) shouldBe "HIGH"
    stored(UppercaseDriver)(implicitly[BaseColumnType[List[Rank]]], List(Rank.High)) shouldBe List("HIGH")
    stored(UppercaseDriver)(implicitly[BaseColumnType[Seq[Rank]]], Seq(Rank.High)) shouldBe List("HIGH")
    implicitly[UppercaseDriver.ToFromStringForHstore[Rank]].to(Rank.High) shouldBe "HIGH"
  }

  test("an enum with a value - lowercase") {
    import LowercaseDriver.api._
    stored(LowercaseDriver)(implicitly[BaseColumnType[Rank]], Rank.High) shouldBe "high"
    stored(LowercaseDriver)(implicitly[BaseColumnType[List[Rank]]], List(Rank.High)) shouldBe List("high")
    stored(LowercaseDriver)(implicitly[BaseColumnType[Seq[Rank]]], Seq(Rank.High)) shouldBe List("high")
    implicitly[LowercaseDriver.ToFromStringForHstore[Rank]].to(Rank.High) shouldBe "high"
  }
}
