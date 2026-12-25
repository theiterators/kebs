package pl.iterators.kebs.slick.arrays

import com.github.tminglei.slickpg._
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.valueclasses.CaseClass1ToValueClass
import pl.iterators.kebs.enumeratum.KebsEnumeratum
import pl.iterators.kebs.testkit.model.Color

class SlickPgArrayColumnTypeTests extends AnyFunSuite with Matchers with KebsEnumeratum {
  case class Institution(value: Long)
  case class MarketFinancialProduct(value: String)

  import pl.iterators.kebs.slick.KebsSlickSupport

  object MyPostgresProfile extends ExPostgresProfile with PgArraySupport with KebsSlickSupport {
    override val api: APIWithArrays = new APIWithArrays {}
    trait APIWithArrays
        extends ExtPostgresAPI
        with ArrayImplicits
        with KebsBasicImplicits
        with KebsValueClassLikeImplicits
        with CaseClass1ToValueClass
        with KebsEnumImplicits
  }

  object MyPostgresProfileWithSeq extends ExPostgresProfile with PgArraySupport with KebsSlickSupport {
    override val api: APIWithSeq = new APIWithSeq {}
    trait APIWithSeq
        extends ExtPostgresAPI
        with ArrayImplicits
        with KebsBasicImplicits
        with KebsValueClassLikeImplicits
        with KebsSeqImplicits
        with CaseClass1ToValueClass
        with KebsEnumImplicits
  }

  import MyPostgresProfile.api._
  test("List columns of value classes") {
    """
      |    class ArrayTestTable(tag: Tag) extends Table[(Long, List[Institution], Option[List[MarketFinancialProduct]])](tag, "ArrayTest") {
      |      def id = column[Long]("id", O.AutoInc, O.PrimaryKey)
      |      def institutions = column[List[Institution]]("institutions")
      |      def mktFinancialProducts = column[Option[List[MarketFinancialProduct]]]("mktFinancialProducts")
      |
      |      def * = (id, institutions, mktFinancialProducts)
      |    }
    """.stripMargin should compile
  }

  test("a List column of an enum") {
    """
      |    class EnumSeqTestTable(tag: Tag) extends Table[(Long, List[Color])](tag, "EnumSeqTest") {
      |      def id    = column[Long]("id", O.AutoInc, O.PrimaryKey)
      |      def enums = column[List[Color]]("enums")
      |
      |      def * = (id, enums)
      |    }
    """.stripMargin should compile
  }

  test("List columns of a value class and an enum in one table") {
    """
      |    class EnumSeqTestTable(tag: Tag) extends Table[(Long, List[Institution], List[Color])](tag, "EnumSeqTest") {
      |      def id = column[Long]("id", O.AutoInc, O.PrimaryKey)
      |      def institutions = column[List[Institution]]("institutions")
      |      def enums = column[List[Color]]("enums")
      |
      |      def * = (id, institutions, enums)
      |    }
      """.stripMargin should compile
  }

  test("Seq columns of value classes and an enum with KebsSeqImplicits") {
    import MyPostgresProfileWithSeq.api._
    """
      |    class SeqTestTable(tag: Tag) extends Table[(Long, Seq[Institution], Option[Seq[MarketFinancialProduct]], Seq[Color])](tag, "SeqTest") {
      |      def id = column[Long]("id", O.AutoInc, O.PrimaryKey)
      |      def institutions = column[Seq[Institution]]("institutions")
      |      def mktFinancialProducts = column[Option[Seq[MarketFinancialProduct]]]("mktFinancialProducts")
      |      def enums = column[Seq[Color]]("enums")
      |
      |      def * = (id, institutions, mktFinancialProducts, enums)
      |    }
    """.stripMargin should compile
  }
}
