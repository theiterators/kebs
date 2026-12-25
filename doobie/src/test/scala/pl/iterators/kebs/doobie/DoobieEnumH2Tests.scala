package pl.iterators.kebs.doobie

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.enums.EnumNaming
import pl.iterators.kebs.doobie.H2.{read, stored}
import pl.iterators.kebs.enumeratum.{KebsEnumeratum, KebsValueEnumeratum}
import pl.iterators.kebs.testkit.model.{Color, Level}

object DoobieEnumH2Tests {
  sealed trait DataUnit extends enumeratum.EnumEntry
  object DataUnit       extends enumeratum.Enum[DataUnit] {
    case object Megabit  extends DataUnit { override val entryName = "Mb" }
    case object Megabyte extends DataUnit { override val entryName = "MB" }
    val values = findValues
  }
}

class DoobieEnumH2Tests extends AnyFunSuite with Matchers with KebsEnumeratum with KebsValueEnumeratum {
  test("enum names stored and read back") {
    import pl.iterators.kebs.doobie.enums._
    stored[Color](Color.DarkBlue) shouldBe "DarkBlue"
    read[Color]("'DarkBlue'") shouldBe Color.DarkBlue
  }

  test("uppercase enum names stored and read back") {
    import pl.iterators.kebs.doobie.enums.uppercase._
    stored[Color](Color.DarkBlue) shouldBe "DARKBLUE"
    read[Color]("'DARKBLUE'") shouldBe Color.DarkBlue
  }

  test("lowercase enum names stored and read back") {
    import pl.iterators.kebs.doobie.enums.lowercase._
    stored[Color](Color.DarkBlue) shouldBe "darkblue"
    read[Color]("'darkblue'") shouldBe Color.DarkBlue
  }

  test("an EnumNaming in scope renames stored names") {
    import pl.iterators.kebs.doobie.enums._
    implicit val enumNaming: EnumNaming = EnumNaming.screamingSnakeCase
    stored[Color](Color.DarkBlue) shouldBe "DARK_BLUE"
    read[Color]("'dark_blue'") shouldBe Color.DarkBlue
  }

  test("names are read case-insensitively") {
    import pl.iterators.kebs.doobie.enums._
    read[Color]("'darkblue'") shouldBe Color.DarkBlue
  }

  test("names differing only in case are read back exactly") {
    import DoobieEnumH2Tests.DataUnit
    import pl.iterators.kebs.doobie.enums._
    read[DataUnit]("'MB'") shouldBe DataUnit.Megabyte
  }

  test("value enums stored and read back by value") {
    import pl.iterators.kebs.doobie.enums._
    stored[Level](Level.High, "int") shouldBe "2"
    read[Level]("2", "int") shouldBe Level.High
  }
}
