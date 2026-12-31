package pl.iterators.kebs.doobie

import cats.data.NonEmptyList
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import org.tpolecat.typename.TypeName
import org.typelevel.doobie._
import org.typelevel.doobie.enumerated.JdbcType
import org.typelevel.doobie.util.invariant.InvalidValue
import pl.iterators.kebs.core.enums.{EnumLike, EnumNaming}
import pl.iterators.kebs.doobie.H2.read
import pl.iterators.kebs.doobie.enums.KebsDoobieEnums
import pl.iterators.kebs.enumeratum.{KebsEnumeratum, KebsValueEnumeratum}
import pl.iterators.kebs.testkit.model.{Color, Grade, Level}

import scala.reflect.ClassTag

class DoobieEnumValidationTests extends AnyFunSuite with Matchers with KebsEnumeratum with KebsValueEnumeratum {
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

  private def rejected[A: Get](literal: String, column: String): String = intercept[InvalidValue[?, ?]](read[A](literal, column)).reason

  test("an unknown enum name is an InvalidValue") {
    import pl.iterators.kebs.doobie.enums._
    rejected[Color]("'Purple'", "varchar(8)") shouldBe "Purple should be one of Red, DarkBlue"
  }

  test("an unknown enum name is an InvalidValue - uppercase") {
    import pl.iterators.kebs.doobie.enums.uppercase._
    rejected[Color]("'Purple'", "varchar(8)") shouldBe "Purple should be one of RED, DARKBLUE"
  }

  test("an unknown enum name is an InvalidValue - lowercase") {
    import pl.iterators.kebs.doobie.enums.lowercase._
    rejected[Color]("'Purple'", "varchar(8)") shouldBe "Purple should be one of red, darkblue"
  }

  test("an unknown enum value is an InvalidValue") {
    import pl.iterators.kebs.doobie.enums._
    rejected[Level]("3", "int") shouldBe "3 is not a member of 1, 2"
    rejected[Grade]("'B'", "varchar(8)") shouldBe "B is not a member of a, b"
  }

  test("an unknown name in an array is an InvalidValue") {
    import pl.iterators.kebs.doobie.enums._
    read[Array[Color]]("array['Red', 'DarkBlue']", "varchar(8) array").toList shouldBe List(Color.Red, Color.DarkBlue)
    rejected[Array[Color]]("array['Red', 'Purple']", "varchar(8) array") shouldBe "Purple should be one of Red, DarkBlue"
  }

  test("an unknown name in an array of options is an InvalidValue") {
    import pl.iterators.kebs.doobie.enums._
    read[Array[Option[Color]]]("array['Red', null]", "varchar(8) array").toList shouldBe List(Some(Color.Red), None)
    rejected[Array[Option[Color]]]("array[null, 'Purple']", "varchar(8) array") shouldBe "Purple should be one of Red, DarkBlue"
  }

  test("an unknown value in an array is an InvalidValue") {
    import pl.iterators.kebs.doobie.enums._
    read[Array[Level]]("array[1, 2]", "int array").toList shouldBe List(Level.Low, Level.High)
    rejected[Array[Level]]("array[1, 3]", "int array") shouldBe "3 is not a member of 1, 2"
  }

  test("an unknown value in an array of options is an InvalidValue") {
    import pl.iterators.kebs.doobie.enums._
    read[Array[Option[Level]]]("array[1, null]", "int array").toList shouldBe List(Some(Level.Low), None)
    rejected[Array[Option[Level]]]("array[null, 3]", "int array") shouldBe "3 is not a member of 1, 2"
  }

  test("the array metas of one enum are made with a naming of its own") {
    val protocol                           = new KebsDoobieEnums { override def kebsEnumNaming: EnumNaming = EnumNaming.uppercase }
    implicit val colors: Get[Array[Color]] = protocol.namedEnumArrayMeta(implicitly[EnumLike[Color]], EnumNaming.kebabCase).get
    implicit val options: Get[Array[Option[Color]]] =
      protocol.namedEnumOptionArrayMeta(implicitly[EnumLike[Color]], EnumNaming.kebabCase).get
    read[Array[Color]]("array['red', 'dark-blue']", "varchar(16) array").toList shouldBe List(Color.Red, Color.DarkBlue)
    read[Array[Option[Color]]]("array['dark-blue', null]", "varchar(16) array").toList shouldBe List(Some(Color.DarkBlue), None)
    rejected[Array[Color]]("array['DARKBLUE']", "varchar(16) array") shouldBe "DARKBLUE should be one of red, dark-blue"
  }

  test("the message for an array shows its elements") {
    import pl.iterators.kebs.doobie.enums._
    intercept[InvalidValue[?, ?]](read[Array[Color]]("array['Red', 'Purple']", "varchar(8) array")).getMessage should include(
      "Array(Red, Purple)"
    )
  }
}
