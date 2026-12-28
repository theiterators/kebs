package pl.iterators.kebs.slick.enums

import com.github.tminglei.slickpg.ExPostgresProfile
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.enumeratum.{KebsEnumeratum, KebsValueEnumeratum}
import pl.iterators.kebs.testkit.model.{Color, Grade, Level, Shipping}

import scala.util.Try

// kebs 2.x enum strings (verified against v2.3.0); a deliberate change goes to the migration guide, not into these expectations
class SlickEnumGoldenTests extends AnyFunSuite with Matchers with KebsEnumeratum with KebsValueEnumeratum {
  import EnumProfiles._

  private def read[T, U](column: ExPostgresProfile#MappedJdbcType[T, U], raw: U): Option[T] = Try(column.comap(raw)).toOption

  test("enum names are stored as they are") {
    import DefaultDriver.api._
    val color    = mapped[Color, String](DefaultDriver)(implicitly[BaseColumnType[Color]])
    val shipping = mapped[Shipping, String](DefaultDriver)(implicitly[BaseColumnType[Shipping]])
    color.map(Color.DarkBlue) shouldBe "DarkBlue"
    shipping.map(Shipping.Express) shouldBe "express-delivery"
    read(color, "DarkBlue") shouldBe Some(Color.DarkBlue)
    read(shipping, "express-delivery") shouldBe Some(Shipping.Express)
    read(shipping, "Express") shouldBe None
    read(color, "Purple") shouldBe None
  }

  test("enum names are stored in upper case with KebsUppercaseEnumImplicits") {
    import UppercaseDriver.api._
    val color    = mapped[Color, String](UppercaseDriver)(implicitly[BaseColumnType[Color]])
    val shipping = mapped[Shipping, String](UppercaseDriver)(implicitly[BaseColumnType[Shipping]])
    color.map(Color.DarkBlue) shouldBe "DARKBLUE"
    shipping.map(Shipping.Express) shouldBe "EXPRESS-DELIVERY"
    read(color, "DARKBLUE") shouldBe Some(Color.DarkBlue)
    read(shipping, "EXPRESS-DELIVERY") shouldBe Some(Shipping.Express)
    read(color, "PURPLE") shouldBe None
  }

  test("enum names are stored in lower case with KebsLowercaseEnumImplicits") {
    import LowercaseDriver.api._
    val color    = mapped[Color, String](LowercaseDriver)(implicitly[BaseColumnType[Color]])
    val shipping = mapped[Shipping, String](LowercaseDriver)(implicitly[BaseColumnType[Shipping]])
    color.map(Color.DarkBlue) shouldBe "darkblue"
    shipping.map(Shipping.Express) shouldBe "express-delivery"
    read(color, "darkblue") shouldBe Some(Color.DarkBlue)
    read(shipping, "express-delivery") shouldBe Some(Shipping.Express)
    read(color, "purple") shouldBe None
  }

  test("value enums are stored by value") {
    import DefaultDriver.api._
    val level = mapped[Level, Int](DefaultDriver)(implicitly[BaseColumnType[Level]])
    val grade = mapped[Grade, String](DefaultDriver)(implicitly[BaseColumnType[Grade]])
    level.map(Level.High) shouldBe 2
    grade.map(Grade.B) shouldBe "b"
    read(level, 2) shouldBe Some(Level.High)
    read(level, 3) shouldBe None
    read(grade, "b") shouldBe Some(Grade.B)
    read(grade, "B") shouldBe None
  }

  test("KebsEnumImplicits, the trait of kebs 2, stores both as it did") {
    import LegacyDriver.api._
    val color    = mapped[Color, String](LegacyDriver)(implicitly[BaseColumnType[Color]])
    val shipping = mapped[Shipping, String](LegacyDriver)(implicitly[BaseColumnType[Shipping]])
    val colors   = mapped[List[Color], List[String]](LegacyDriver)(implicitly[BaseColumnType[List[Color]]])
    val level    = mapped[Level, Int](LegacyDriver)(implicitly[BaseColumnType[Level]])
    val grades   = mapped[List[Grade], List[String]](LegacyDriver)(implicitly[BaseColumnType[List[Grade]]])
    color.map(Color.DarkBlue) shouldBe "DarkBlue"
    shipping.map(Shipping.Express) shouldBe "express-delivery"
    colors.map(List(Color.DarkBlue)) shouldBe List("DarkBlue")
    level.map(Level.High) shouldBe 2
    grades.map(List(Grade.B)) shouldBe List("b")
    read(color, "Purple") shouldBe None
    read(level, 3) shouldBe None
    implicitly[LegacyDriver.ToFromStringForHstore[Color]].to(Color.DarkBlue) shouldBe "DarkBlue"
    implicitly[LegacyDriver.ToFromStringForHstore[Grade]].to(Grade.B) shouldBe "b"
  }

  test("names are read in any case (kebs 3, see the migration guide)") {
    {
      import DefaultDriver.api._
      read(mapped[Color, String](DefaultDriver)(implicitly[BaseColumnType[Color]]), "darkblue") shouldBe Some(Color.DarkBlue)
      read(mapped[Shipping, String](DefaultDriver)(implicitly[BaseColumnType[Shipping]]), "EXPRESS-DELIVERY") shouldBe Some(
        Shipping.Express
      )
    }
    {
      import UppercaseDriver.api._
      read(mapped[Color, String](UppercaseDriver)(implicitly[BaseColumnType[Color]]), "DarkBlue") shouldBe Some(Color.DarkBlue)
    }
    {
      import LowercaseDriver.api._
      read(mapped[Color, String](LowercaseDriver)(implicitly[BaseColumnType[Color]]), "DARKBLUE") shouldBe Some(Color.DarkBlue)
    }
  }
}
