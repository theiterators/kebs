package pl.iterators.kebs.doobie

import cats.data.NonEmptyList
import cats.effect.IO
import cats.effect.unsafe.implicits.global
import cats.syntax.apply._
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import org.tpolecat.typename.TypeName
import org.typelevel.doobie._
import org.typelevel.doobie.enumerated.JdbcType
import org.typelevel.doobie.implicits._
import org.typelevel.doobie.util.invariant.InvalidValue
import pl.iterators.kebs.enumeratum.{KebsEnumeratum, KebsValueEnumeratum}
import pl.iterators.kebs.testkit.model.{Color, Grade, Level}

import java.util.concurrent.atomic.AtomicInteger
import scala.reflect.ClassTag

class DoobieEnumValidationTests extends AnyFunSuite with Matchers with KebsEnumeratum with KebsValueEnumeratum {
  private val databases = new AtomicInteger

  // H2 reads every array as an Object[]
  private def arrayMeta[A: ClassTag](element: AnyRef => A)(implicit name: TypeName[Array[A]]): Meta[Array[A]] =
    Meta.Advanced.one[Array[A]](
      JdbcType.Array,
      NonEmptyList.of("array"),
      (rs, n) => rs.getArray(n).getArray.asInstanceOf[Array[AnyRef]].map(element),
      (_, _, _) => (),
      (_, _, _) => ()
    )

  implicit private val strings: Meta[Array[String]]               = arrayMeta(_.toString)
  implicit private val optionStrings: Meta[Array[Option[String]]] = arrayMeta(Option(_).map(_.toString))
  implicit private val ints: Meta[Array[Int]]                     = arrayMeta(_.toString.toInt)
  implicit private val optionInts: Meta[Array[Option[Int]]]       = arrayMeta(Option(_).map(_.toString.toInt))

  private def read[A: Get](column: String, raw: String): A =
    (Fragment.const(s"create table t (c $column)").update.run *>
      Fragment.const(s"insert into t values ($raw)").update.run *> sql"select c from t".query[A].unique)
      .transact(
        Transactor.fromDriverManager[IO](
          "org.h2.Driver",
          s"jdbc:h2:mem:enum-validation-${databases.incrementAndGet()};DB_CLOSE_DELAY=-1",
          "sa",
          "",
          None
        )
      )
      .unsafeRunSync()

  private def rejected[A: Get](column: String, raw: String): String = intercept[InvalidValue[?, ?]](read[A](column, raw)).reason

  test("an unknown enum name is an InvalidValue") {
    import pl.iterators.kebs.doobie.enums._
    rejected[Color]("varchar(8)", "'Purple'") shouldBe "Purple should be one of Red, DarkBlue"
  }

  test("an unknown enum name is an InvalidValue - uppercase") {
    import pl.iterators.kebs.doobie.enums.uppercase._
    rejected[Color]("varchar(8)", "'Purple'") shouldBe "Purple should be one of RED, DARKBLUE"
  }

  test("an unknown enum name is an InvalidValue - lowercase") {
    import pl.iterators.kebs.doobie.enums.lowercase._
    rejected[Color]("varchar(8)", "'Purple'") shouldBe "Purple should be one of red, darkblue"
  }

  test("an unknown enum value is an InvalidValue") {
    import pl.iterators.kebs.doobie.enums._
    rejected[Level]("int", "3") shouldBe "3 is not a member of 1, 2"
    rejected[Grade]("varchar(8)", "'B'") shouldBe "B is not a member of a, b"
  }

  test("an unknown name in an array is an InvalidValue") {
    import pl.iterators.kebs.doobie.enums._
    read[Array[Color]]("varchar(8) array", "array['Red', 'DarkBlue']").toList shouldBe List(Color.Red, Color.DarkBlue)
    rejected[Array[Color]]("varchar(8) array", "array['Red', 'Purple']") shouldBe "Purple should be one of Red, DarkBlue"
  }

  test("an unknown name in an array of options is an InvalidValue") {
    import pl.iterators.kebs.doobie.enums._
    read[Array[Option[Color]]]("varchar(8) array", "array['Red', null]").toList shouldBe List(Some(Color.Red), None)
    rejected[Array[Option[Color]]]("varchar(8) array", "array[null, 'Purple']") shouldBe "Purple should be one of Red, DarkBlue"
  }

  test("an unknown value in an array is an InvalidValue") {
    import pl.iterators.kebs.doobie.enums._
    read[Array[Level]]("int array", "array[1, 2]").toList shouldBe List(Level.Low, Level.High)
    rejected[Array[Level]]("int array", "array[1, 3]") shouldBe "3 is not a member of 1, 2"
  }

  test("an unknown value in an array of options is an InvalidValue") {
    import pl.iterators.kebs.doobie.enums._
    read[Array[Option[Level]]]("int array", "array[1, null]").toList shouldBe List(Some(Level.Low), None)
    rejected[Array[Option[Level]]]("int array", "array[null, 3]") shouldBe "3 is not a member of 1, 2"
  }

  test("the message for an array shows its elements") {
    import pl.iterators.kebs.doobie.enums._
    intercept[InvalidValue[?, ?]](read[Array[Color]]("varchar(8) array", "array['Red', 'Purple']")).getMessage should include(
      "Array(Red, Purple)"
    )
  }
}
