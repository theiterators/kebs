package pl.iterators.kebs.doobie

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import org.typelevel.doobie.Get
import pl.iterators.kebs.doobie.H2.stored
import pl.iterators.kebs.enumeratum.{KebsEnumeratum, KebsValueEnumeratum}
import pl.iterators.kebs.testkit.model.{Color, Grade, Level, Shipping}

import scala.util.Try

// kebs 2.x enum strings (verified against v2.3.0); a deliberate change goes to the migration guide, not into these expectations
class DoobieEnumGoldenTests extends AnyFunSuite with Matchers with KebsEnumeratum with KebsValueEnumeratum {
  private def read[A: Get](name: String, column: String = "varchar(32)"): Option[A] = Try(H2.read[A](s"'$name'", column)).toOption

  test("enum names are stored as they are") {
    import pl.iterators.kebs.doobie.enums._
    stored[Color](Color.DarkBlue) shouldBe "DarkBlue"
    stored[Shipping](Shipping.Express) shouldBe "express-delivery"
    read[Color]("DarkBlue") shouldBe Some(Color.DarkBlue)
    read[Shipping]("express-delivery") shouldBe Some(Shipping.Express)
    read[Shipping]("Express") shouldBe None
    read[Color]("Purple") shouldBe None
  }

  test("enum names are stored in upper case with the uppercase variant") {
    import pl.iterators.kebs.doobie.enums.uppercase._
    stored[Color](Color.DarkBlue) shouldBe "DARKBLUE"
    stored[Shipping](Shipping.Express) shouldBe "EXPRESS-DELIVERY"
    read[Color]("DARKBLUE") shouldBe Some(Color.DarkBlue)
    read[Shipping]("EXPRESS-DELIVERY") shouldBe Some(Shipping.Express)
    read[Color]("PURPLE") shouldBe None
  }

  test("enum names are stored in lower case with the lowercase variant") {
    import pl.iterators.kebs.doobie.enums.lowercase._
    stored[Color](Color.DarkBlue) shouldBe "darkblue"
    stored[Shipping](Shipping.Express) shouldBe "express-delivery"
    read[Color]("darkblue") shouldBe Some(Color.DarkBlue)
    read[Shipping]("express-delivery") shouldBe Some(Shipping.Express)
    read[Color]("purple") shouldBe None
  }

  test("value enums are stored by value") {
    import pl.iterators.kebs.doobie.enums._
    stored[Level](Level.High, "int") shouldBe "2"
    stored[Grade](Grade.B) shouldBe "b"
    read[Level]("2", "int") shouldBe Some(Level.High)
    read[Level]("3", "int") shouldBe None
    read[Grade]("b") shouldBe Some(Grade.B)
    read[Grade]("B") shouldBe None
  }

  test("names are read in any case (kebs 3, see the migration guide)") {
    {
      import pl.iterators.kebs.doobie.enums._
      read[Color]("darkblue") shouldBe Some(Color.DarkBlue)
      read[Shipping]("EXPRESS-DELIVERY") shouldBe Some(Shipping.Express)
    }
    {
      import pl.iterators.kebs.doobie.enums.uppercase._
      read[Color]("DarkBlue") shouldBe Some(Color.DarkBlue)
    }
    {
      import pl.iterators.kebs.doobie.enums.lowercase._
      read[Color]("DARKBLUE") shouldBe Some(Color.DarkBlue)
    }
  }
}
