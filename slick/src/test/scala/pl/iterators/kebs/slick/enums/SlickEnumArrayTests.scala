package pl.iterators.kebs.slick.enums

import com.github.tminglei.slickpg._
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.valueclasses.CaseClass1ToValueClass
import pl.iterators.kebs.enumeratum.{KebsEnumeratum, KebsValueEnumeratum}
import pl.iterators.kebs.instances.time.YearMonthString
import pl.iterators.kebs.slick.KebsSlickSupport
import pl.iterators.kebs.testkit.model.{Color, Level}

import java.time.YearMonth

object SlickEnumArrayTests extends KebsEnumeratum with KebsValueEnumeratum {
  import EnumProfiles._

  object Default {
    import DefaultDriver.api._

    class Rows(tag: Tag) extends Table[(List[Color], Seq[Color], List[Level])](tag, "rows") {
      def colors     = column[List[Color]]("colors")
      def shades     = column[Seq[Color]]("shades")
      def levels     = column[List[Level]]("levels")
      def optional   = column[Option[List[Color]]]("optional")
      override def * = (colors, shades, levels)
    }
    private val rows = TableQuery[Rows]

    def contains(colors: List[Color]): String         = rows.map(_.colors @> colors).result.statements.mkString
    def containsValues(levels: List[Level]): String   = rows.map(_.levels @> levels).result.statements.mkString
    def optionalContains(colors: List[Color]): String = rows.map(_.optional @> colors).result.statements.mkString
    def seqContains(colors: Seq[Color]): String       = rows.map(_.shades @> colors).result.statements.mkString
    def overlaps(colors: List[Color]): String         = rows.filter(_.colors @& colors).map(_.levels).result.statements.mkString
    def any(color: Color): String                     = rows.filter(_.colors.any === color).map(_.levels).result.statements.mkString
  }

  object Uppercase {
    import UppercaseDriver.api._

    class Rows(tag: Tag) extends Table[(List[Color], List[Level])](tag, "rows") {
      def colors     = column[List[Color]]("colors")
      def levels     = column[List[Level]]("levels")
      override def * = (colors, levels)
    }
    private val rows = TableQuery[Rows]

    def contains(colors: List[Color]): String       = rows.map(_.colors @> colors).result.statements.mkString
    def containsValues(levels: List[Level]): String = rows.map(_.levels @> levels).result.statements.mkString
  }

  trait FullDriver extends ExPostgresProfile with PgArraySupport with KebsSlickSupport {
    override val api: FullAPI = new FullAPI {}
    trait FullAPI
        extends ExtPostgresAPI
        with ArrayImplicits
        with KebsBasicImplicits
        with KebsValueClassLikeImplicits
        with KebsInstanceConverterImplicits
        with KebsSlickEnums
        with KebsSlickValueEnums
        with CaseClass1ToValueClass
        with YearMonthString
  }
  object FullDriver extends FullDriver

  case class Id(value: Int)

  object Full {
    import FullDriver.api._

    class Rows(tag: Tag) extends Table[(List[Color], List[Level], List[Id], List[YearMonth])](tag, "rows") {
      def colors     = column[List[Color]]("colors")
      def levels     = column[List[Level]]("levels")
      def ids        = column[List[Id]]("ids")
      def months     = column[List[YearMonth]]("months")
      override def * = (colors, levels, ids, months)
    }
    private val rows = TableQuery[Rows]

    def contains(colors: List[Color], levels: List[Level], ids: List[Id], months: List[YearMonth]): String =
      rows.map(r => (r.colors @> colors, r.levels @> levels, r.ids @> ids, r.months @> months)).result.statements.mkString
  }
}

class SlickEnumArrayTests extends AnyFunSuite with Matchers {
  import SlickEnumArrayTests._

  test("array operators on enum columns compare names") {
    Default.contains(List(Color.Red)) shouldBe """select "colors" @> '{Red}' from "rows""""
    Default.optionalContains(List(Color.Red)) shouldBe """select "optional" @> '{Red}' from "rows""""
    Default.seqContains(Seq(Color.Red)) shouldBe """select "shades" @> '{Red}' from "rows""""
    Default.overlaps(List(Color.Red)) shouldBe """select "levels" from "rows" where "colors" && '{Red}'"""
    Default.any(Color.Red) shouldBe """select "levels" from "rows" where any("colors") = 'Red'"""
  }

  test("array operators on value enum columns compare values") {
    Default.containsValues(List(Level.High)) shouldBe """select "levels" @> '{2}' from "rows""""
  }

  test("array operators next to the casing variants") {
    Uppercase.contains(List(Color.DarkBlue)) shouldBe """select "colors" @> '{DARKBLUE}' from "rows""""
    Uppercase.containsValues(List(Level.High)) shouldBe """select "levels" @> '{2}' from "rows""""
  }

  test("array operators on enums, value classes and converted types in one profile") {
    Full.contains(List(Color.Red), List(Level.Low), List(Id(7)), List(YearMonth.of(2024, 5))) shouldBe
    """select "colors" @> '{Red}', "levels" @> '{1}', "ids" @> '{7}', "months" @> '{2024-05}' from "rows""""
  }
}
