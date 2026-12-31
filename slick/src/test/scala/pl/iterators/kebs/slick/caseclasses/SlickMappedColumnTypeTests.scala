package pl.iterators.kebs.slick.caseclasses

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.valueclasses.CaseClass1ToValueClass
import pl.iterators.kebs.slick.KebsSlickSupport
import slick.jdbc.PostgresProfile
import slick.lifted.ProvenShape

class SlickMappedColumnTypeTests extends AnyFunSuite with Matchers {
  object MyPostgresProfile extends PostgresProfile with KebsSlickSupport {
    override val api: APITagged = new APITagged {}
    trait APITagged extends JdbcAPI with KebsBasicImplicits with KebsValueClassLikeImplicits with CaseClass1ToValueClass
  }

  import MyPostgresProfile.api._

  case class Id(id: Long)
  case class Row(id: Id, name: String, num: Long)
  case class Name(name: String)
  case class WrappedName(name: Name)

  test("a value class has a column type") {
    "implicitly[BaseColumnType[Id]]" should compile
  }

  // a trait and its object: an object that overrides api itself fails when it is initialized
  trait ShortProfile extends PostgresProfile with KebsSlickSupport {
    override val api: ShortAPI = new ShortAPI {}
    trait ShortAPI extends JdbcAPI with KebsSlick with CaseClass1ToValueClass with pl.iterators.kebs.instances.time.YearMonthString
  }
  object ShortProfile extends ShortProfile

  test("KebsSlick is the traits for value classes and types with a converter at once") {
    import ShortProfile.api._
    implicitly[BaseColumnType[Id]] should not be null
    implicitly[BaseColumnType[java.time.YearMonth]] should not be null
  }

  test("a table with a column of a value class") {
    """
      |class ATable(tag: Tag) extends Table[(Id, String, Long)](tag, "A_TABLE") {
      |      def id   = column[Id]("id")
      |      def name = column[String]("name")
      |      def num  = column[Long]("num")
      |
      |      override def * = (id, name, num)
      |}
    """.stripMargin should compile
  }

  test("a table of a case class with a value class field") {
    """
      |
      |class ATable(tag: Tag) extends Table[Row](tag, "A_TABLE") {
      |      def id   = column[Id]("id")
      |      def name = column[String]("name")
      |      def num  = column[Long]("num")
      |
      |      override def * : ProvenShape[Row] = (id, name, num) <> ((Row.apply _).tupled, Row.unapply)
      |    }
    """.stripMargin should compile
  }

  // Scala 3 has no Name.unapply that returns an Option

  test("a table of a value class") {
    """
      |class OneElement(tag: Tag) extends Table[Name](tag, "ONE_ELEMENT_TABLE") {
      |      def name                           = column[String]("name")
      |
      |      override def * : ProvenShape[Name] = name <> (Name.apply, (n: Name) => Some(n.name))
      |    }
    """.stripMargin should compile
  }

  test("a table of a value class of a value class") {
    """
      |class Matryoshka(tag: Tag) extends Table[WrappedName](tag, "MATRYOSHKA") {
      |      def name                                  = column[Name]("name")
      |
      |      override def * : ProvenShape[WrappedName] = name <> (WrappedName.apply, (n: WrappedName) => Some(n.name))
      |}
    """.stripMargin should compile
  }

  test("a table of a value class of a value class, with the projection in a member of its own") {
    """
      |class Matryoshka(tag: Tag) extends Table[WrappedName](tag, "MATRYOSHKA") {
      |      def name                                  = column[Name]("name")
      |      private def mappedProjection              = name <> (WrappedName.apply, (n: WrappedName) => Some(n.name))
      |
      |      override def * : ProvenShape[WrappedName] = mappedProjection
      |    }
    """.stripMargin should compile
  }

  test("a class that is no value class has no column type") {
    """
      |class NoMapping(id: Long)
      |
      |class ATable(tag: Tag) extends Table[(NoMapping, String)](tag, "A_TABLE") {
      |      def id   = column[NoMapping]("id")
      |      def name = column[String]("name")
      |
      |      override def * = (id, name)
      |}
    """.stripMargin shouldNot typeCheck
  }
}
