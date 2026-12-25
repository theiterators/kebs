package pl.iterators.kebs.slick.arrays

import com.github.tminglei.slickpg._
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.valueclasses.CaseClass1ToValueClass
import slick.lifted.ProvenShape

import java.time.YearMonth
import java.util.UUID

class SlickPgArrayTests extends AnyFunSuite with Matchers {
  import pl.iterators.kebs.instances.time.YearMonthString
  import pl.iterators.kebs.slick.KebsSlickSupport

  trait PostgresDriver extends ExPostgresProfile with PgArraySupport with KebsSlickSupport {
    override val api: ArrayAPI = new ArrayAPI {}
    trait ArrayAPI
        extends ExtPostgresAPI
        with ArrayImplicits
        with KebsValueClassLikeImplicits
        with CaseClass1ToValueClass
        with KebsInstanceConverterImplicits
        with YearMonthString
  }
  object PostgresDriver extends PostgresDriver

  import PostgresDriver.api._

  case class TestId(value: UUID)
  case class TestCC(value: Int)
  case class Test(id: TestId, ccList: List[TestCC])

  class Tests(tag: Tag) extends Table[Test](tag, "test") {
    def id     = column[TestId]("id")
    def ccList = column[List[TestCC]]("cc_list")

    override def * : ProvenShape[Test] = (id, ccList) <> ((Test.apply _).tupled, Test.unapply)
  }

  test("a converted type is not a value class") {
    "implicitly[pl.iterators.kebs.core.valueclasses.ValueClassLike[YearMonth, String]]" shouldNot typeCheck
    "implicitly[pl.iterators.kebs.core.valueclasses.ValueClassLike[String, YearMonth]]" shouldNot typeCheck
  }

  test("array operators on a List column of a value class") {
    """
      |class TestRepository1 {
      |      import PostgresDriver.api._
      |
      |      def contains(arr: List[TestCC]) =
      |        tests.map(_.ccList @> arr)
      |
      |      private val tests = TableQuery[Tests]
      |}
      |""".stripMargin should compile
  }

  case class ObjectTest(id: TestId, objList: List[YearMonth])

  class ObjectTests(tag: Tag) extends Table[ObjectTest](tag, "test") {
    def id      = column[TestId]("id")
    def objList = column[List[YearMonth]]("obj_list")

    override def * : ProvenShape[ObjectTest] = (id, objList) <> ((ObjectTest.apply _).tupled, ObjectTest.unapply)
  }

  test("array operators on a List column of a converted type") {
    """
      |class TestRepository1 {
      |      import PostgresDriver.api._
      |
      |      def contains(arr: List[YearMonth]) =
      |        tests.map(_.objList @> arr)
      |
      |      private val tests = TableQuery[ObjectTests]
      |}
      |""".stripMargin should compile
  }
}
