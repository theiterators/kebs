package pl.iterators.kebs.slick.enums

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.enumeratum.{KebsEnumeratum, KebsValueEnumeratum}
import pl.iterators.kebs.testkit.model.{Grade, Level}

class SlickValueEnumTests extends AnyFunSuite with Matchers with KebsEnumeratum with KebsValueEnumeratum {
  import EnumProfiles._

  test("value enums are stored by value") {
    import DefaultDriver.api._
    val level  = mapped[Level, Int](DefaultDriver)(implicitly[BaseColumnType[Level]])
    val levels = mapped[List[Level], List[Int]](DefaultDriver)(implicitly[BaseColumnType[List[Level]]])
    val grades = mapped[Seq[Grade], List[String]](DefaultDriver)(implicitly[BaseColumnType[Seq[Grade]]])
    val hstore = implicitly[DefaultDriver.ToFromStringForHstore[Grade]]
    level.map(Level.High) shouldBe 2
    level.comap(2) shouldBe Level.High
    levels.map(List(Level.High, Level.Low)) shouldBe List(2, 1)
    levels.comap(List(2, 1)) shouldBe List(Level.High, Level.Low)
    grades.map(Seq(Grade.B)) shouldBe List("b")
    grades.comap(List("b")) shouldBe Seq(Grade.B)
    hstore.to(Grade.B) shouldBe "b"
    hstore.from("b") shouldBe Grade.B
  }

  test("value enums are stored by value - uppercase") {
    import UppercaseDriver.api._
    val level  = mapped[Level, Int](UppercaseDriver)(implicitly[BaseColumnType[Level]])
    val levels = mapped[List[Level], List[Int]](UppercaseDriver)(implicitly[BaseColumnType[List[Level]]])
    val grades = mapped[Seq[Grade], List[String]](UppercaseDriver)(implicitly[BaseColumnType[Seq[Grade]]])
    val hstore = implicitly[UppercaseDriver.ToFromStringForHstore[Grade]]
    level.map(Level.High) shouldBe 2
    level.comap(2) shouldBe Level.High
    levels.map(List(Level.High, Level.Low)) shouldBe List(2, 1)
    levels.comap(List(2, 1)) shouldBe List(Level.High, Level.Low)
    grades.map(Seq(Grade.B)) shouldBe List("b")
    grades.comap(List("b")) shouldBe Seq(Grade.B)
    hstore.to(Grade.B) shouldBe "b"
    hstore.from("b") shouldBe Grade.B
  }

  test("value enums are stored by value - lowercase") {
    import LowercaseDriver.api._
    val level  = mapped[Level, Int](LowercaseDriver)(implicitly[BaseColumnType[Level]])
    val levels = mapped[List[Level], List[Int]](LowercaseDriver)(implicitly[BaseColumnType[List[Level]]])
    val grades = mapped[Seq[Grade], List[String]](LowercaseDriver)(implicitly[BaseColumnType[Seq[Grade]]])
    val hstore = implicitly[LowercaseDriver.ToFromStringForHstore[Grade]]
    level.map(Level.High) shouldBe 2
    level.comap(2) shouldBe Level.High
    levels.map(List(Level.High, Level.Low)) shouldBe List(2, 1)
    levels.comap(List(2, 1)) shouldBe List(Level.High, Level.Low)
    grades.map(Seq(Grade.B)) shouldBe List("b")
    grades.comap(List("b")) shouldBe Seq(Grade.B)
    hstore.to(Grade.B) shouldBe "b"
    hstore.from("b") shouldBe Grade.B
  }

  test("an unknown value in a list is an error") {
    import DefaultDriver.api._
    val levels = mapped[List[Level], List[Int]](DefaultDriver)(implicitly[BaseColumnType[List[Level]]])
    a[NoSuchElementException] should be thrownBy levels.comap(List(1, 3))
  }

  test("array operators on a List column of a plain type, next to the enum implicits") {
    """
      |class Rows(tag: DefaultDriver.api.Tag) extends DefaultDriver.Table[List[Int]](tag, "rows") {
      |  import DefaultDriver.api._
      |
      |  def ints       = column[List[Int]]("ints")
      |  override def * = ints
      |}
      |class Repository {
      |  import DefaultDriver.api._
      |
      |  def contains(values: List[Int]) = TableQuery[Rows].map(_.ints @> values)
      |}
      |""".stripMargin should compile
  }
}
