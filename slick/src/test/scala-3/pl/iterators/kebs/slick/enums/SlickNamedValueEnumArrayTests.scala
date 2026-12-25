package pl.iterators.kebs.slick.enums

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

object SlickNamedValueEnumArrayTests {
  import EnumProfiles.DefaultDriver.api._
  import SlickNamedValueEnumTests.Rank

  class Rows(tag: Tag) extends Table[List[Rank]](tag, "rows") {
    def ranks      = column[List[Rank]]("ranks")
    override def * = ranks
  }

  def contains(ranks: List[Rank]): String = TableQuery[Rows].map(_.ranks @> ranks).result.statements.mkString
}
class SlickNamedValueEnumArrayTests extends AnyFunSuite with Matchers {
  test("array operators on an enum with a value compare what the column stores") {
    SlickNamedValueEnumArrayTests.contains(List(SlickNamedValueEnumTests.Rank.High)) shouldBe """select "ranks" @> '{High}' from "rows""""
  }
}
