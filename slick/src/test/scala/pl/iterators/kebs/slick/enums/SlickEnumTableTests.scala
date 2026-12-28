package pl.iterators.kebs.slick.enums

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.enumeratum.{KebsEnumeratum, KebsValueEnumeratum}
import pl.iterators.kebs.slick.KebsSlickSupport
import pl.iterators.kebs.testkit.model.{Color, Level}
import slick.jdbc.PostgresProfile

class SlickEnumTableTests extends AnyFunSuite with Matchers with KebsEnumeratum with KebsValueEnumeratum {
  // without slick-pg
  object MyPostgresProfile extends PostgresProfile with KebsSlickSupport {
    override val api: EnumAPI = new EnumAPI {}
    trait EnumAPI extends JdbcAPI with KebsSlickEnums with KebsSlickValueEnums
  }

  import MyPostgresProfile.api._

  test("enums and value enums have a column type") {
    "implicitly[BaseColumnType[Color]]" should compile
    "implicitly[BaseColumnType[Level]]" should compile
  }

  test("a table with columns of an enum and a value enum") {
    """
      |class ATable(tag: Tag) extends Table[(Long, Color, Level)](tag, "A_TABLE") {
      |      def id    = column[Long]("id")
      |      def color = column[Color]("color")
      |      def level = column[Level]("level")
      |
      |      override def * = (id, color, level)
      |}
    """.stripMargin should compile
  }
}
