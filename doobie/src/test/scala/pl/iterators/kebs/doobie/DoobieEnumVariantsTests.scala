package pl.iterators.kebs.doobie

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.doobie.H2.{read, stored}
import pl.iterators.kebs.doobie.enums.{KebsDoobieEnumsLowercase, KebsDoobieEnumsUppercase, KebsDoobieValueEnums}
import pl.iterators.kebs.enumeratum.{KebsEnumeratum, KebsValueEnumeratum}
import pl.iterators.kebs.testkit.model.{Color, Level}

object DoobieEnumVariantsTests {
  object Uppercase extends KebsDoobieEnumsUppercase with KebsDoobieValueEnums
  object Lowercase extends KebsDoobieEnumsLowercase with KebsDoobieValueEnums
}

class DoobieEnumVariantsTests extends AnyFunSuite with Matchers with KebsEnumeratum with KebsValueEnumeratum {
  import DoobieEnumVariantsTests._

  test("a casing variant mixed into an object of one's own - uppercase") {
    import Uppercase._
    stored[Color](Color.DarkBlue) shouldBe "DARKBLUE"
    read[Color]("'DARKBLUE'") shouldBe Color.DarkBlue
    stored[Level](Level.High, "int") shouldBe "2"
  }

  test("a casing variant mixed into an object of one's own - lowercase") {
    import Lowercase._
    stored[Color](Color.DarkBlue) shouldBe "darkblue"
    read[Color]("'darkblue'") shouldBe Color.DarkBlue
    stored[Level](Level.High, "int") shouldBe "2"
  }

  test("a casing variant imported nearer than the base trait's instances replaces them") {
    import pl.iterators.kebs.doobie.enums._
    stored[Color](Color.DarkBlue) shouldBe "DarkBlue"
    locally {
      import pl.iterators.kebs.doobie.enums.uppercase._
      stored[Color](Color.DarkBlue) shouldBe "DARKBLUE"
    }
  }
}
