package pl.iterators.kebs.doobie

import cats.effect.IO
import cats.effect.unsafe.implicits.global
import cats.syntax.apply._
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import org.typelevel.doobie._
import org.typelevel.doobie.implicits._
import pl.iterators.kebs.enumeratum.{KebsEnumeratum, KebsValueEnumeratum}
import pl.iterators.kebs.testkit.model.{Color, Grade, Level, Shipping}

import java.util.concurrent.atomic.AtomicInteger
import scala.util.Try

// kebs 2.x enum strings (verified against v2.3.0); a deliberate change goes to the migration guide, not into these expectations
class DoobieEnumGoldenTests extends AnyFunSuite with Matchers with KebsEnumeratum with KebsValueEnumeratum {
  private val databases = new AtomicInteger

  private def run[A](column: String)(statements: ConnectionIO[A]): A = {
    val db = s"jdbc:h2:mem:enum-golden-${databases.incrementAndGet()};DB_CLOSE_DELAY=-1"
    (Fragment.const(s"create table t (c $column)").update.run *> statements)
      .transact(Transactor.fromDriverManager[IO]("org.h2.Driver", db, "sa", "", None))
      .unsafeRunSync()
  }

  private def stored[A: Put](value: A, column: String = "varchar(32)"): String =
    run(column)(sql"insert into t values ($value)".update.run *> sql"select cast(c as varchar) from t".query[String].unique)

  private def read[A: Get](raw: String, column: String = "varchar(32)"): Option[A] =
    Try(run(column)(Fragment.const(s"insert into t values ('$raw')").update.run *> sql"select c from t".query[A].unique)).toOption

  test("names") {
    import pl.iterators.kebs.doobie.enums._
    stored[Color](Color.DarkBlue) shouldBe "DarkBlue"
    stored[Shipping](Shipping.Express) shouldBe "express-delivery"
    read[Color]("DarkBlue") shouldBe Some(Color.DarkBlue)
    read[Shipping]("express-delivery") shouldBe Some(Shipping.Express)
    read[Shipping]("Express") shouldBe None
    read[Color]("Purple") shouldBe None
  }

  test("uppercase names") {
    import pl.iterators.kebs.doobie.enums.uppercase._
    stored[Color](Color.DarkBlue) shouldBe "DARKBLUE"
    stored[Shipping](Shipping.Express) shouldBe "EXPRESS-DELIVERY"
    read[Color]("DARKBLUE") shouldBe Some(Color.DarkBlue)
    read[Shipping]("EXPRESS-DELIVERY") shouldBe Some(Shipping.Express)
    read[Color]("PURPLE") shouldBe None
  }

  test("lowercase names") {
    import pl.iterators.kebs.doobie.enums.lowercase._
    stored[Color](Color.DarkBlue) shouldBe "darkblue"
    stored[Shipping](Shipping.Express) shouldBe "express-delivery"
    read[Color]("darkblue") shouldBe Some(Color.DarkBlue)
    read[Shipping]("express-delivery") shouldBe Some(Shipping.Express)
    read[Color]("purple") shouldBe None
  }

  test("values") {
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
