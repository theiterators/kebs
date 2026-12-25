package pl.iterators.kebs.doobie

import cats.effect.IO
import cats.effect.unsafe.implicits.global
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import org.typelevel.doobie._
import org.typelevel.doobie.implicits._
import pl.iterators.kebs.doobie.enums.{KebsDoobieEnumsLowercase, KebsDoobieEnumsUppercase, KebsDoobieValueEnums}
import pl.iterators.kebs.enumeratum.{KebsEnumeratum, KebsValueEnumeratum}
import pl.iterators.kebs.testkit.model.{Color, Level}

object DoobieEnumVariantsTests {
  object Uppercase extends KebsDoobieEnumsUppercase with KebsDoobieValueEnums
  object Lowercase extends KebsDoobieEnumsLowercase with KebsDoobieValueEnums
}

class DoobieEnumVariantsTests extends AnyFunSuite with Matchers with KebsEnumeratum with KebsValueEnumeratum {
  import DoobieEnumVariantsTests._

  private def echo[A: Get, B: Put](value: B): A =
    sql"select $value"
      .query[A]
      .unique
      .transact(Transactor.fromDriverManager[IO]("org.h2.Driver", "jdbc:h2:mem:enum-variants", "sa", "", None))
      .unsafeRunSync()

  test("a casing variant mixed into an object of one's own - uppercase") {
    import Uppercase._
    echo[String, Color](Color.DarkBlue) shouldBe "DARKBLUE"
    echo[Color, String]("DARKBLUE") shouldBe Color.DarkBlue
    echo[Int, Level](Level.High) shouldBe 2
  }

  test("a casing variant mixed into an object of one's own - lowercase") {
    import Lowercase._
    echo[String, Color](Color.DarkBlue) shouldBe "darkblue"
    echo[Color, String]("darkblue") shouldBe Color.DarkBlue
    echo[Int, Level](Level.High) shouldBe 2
  }

  test("a casing variant imported nearer than the base trait's instances replaces them") {
    import pl.iterators.kebs.doobie.enums._
    echo[String, Color](Color.DarkBlue) shouldBe "DarkBlue"
    locally {
      import pl.iterators.kebs.doobie.enums.uppercase._
      echo[String, Color](Color.DarkBlue) shouldBe "DARKBLUE"
    }
  }
}
