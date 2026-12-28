package pl.iterators.kebs.slick.enums

import com.github.tminglei.slickpg._
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.core.enums.{EnumLike, EnumNaming}
import pl.iterators.kebs.core.valueclasses.CaseClass1ToValueClass
import pl.iterators.kebs.enumeratum.{KebsEnumeratum, KebsValueEnumeratum}
import pl.iterators.kebs.slick.KebsSlickSupport
import pl.iterators.kebs.testkit.compileErrors
import pl.iterators.kebs.testkit.model.{Color, Level, Size}

object SlickEnumTraitsTests extends KebsEnumeratum with KebsValueEnumeratum {
  trait NamesDriver extends ExPostgresProfile with PgArraySupport with KebsSlickSupport {
    override val api: EnumAPI = new EnumAPI {}
    trait EnumAPI extends ExtPostgresAPI with ArrayImplicits with KebsBasicImplicits with KebsSlickEnums
  }
  object NamesDriver extends NamesDriver

  trait ValuesDriver extends ExPostgresProfile with PgArraySupport with KebsSlickSupport {
    override val api: EnumAPI = new EnumAPI {}
    trait EnumAPI extends ExtPostgresAPI with ArrayImplicits with KebsBasicImplicits with KebsSlickValueEnums
  }
  object ValuesDriver extends ValuesDriver

  trait SnakeCaseDriver extends ExPostgresProfile with PgArraySupport with KebsSlickSupport {
    override val api: EnumAPI = new EnumAPI {}
    trait EnumAPI extends ExtPostgresAPI with ArrayImplicits with KebsBasicImplicits with KebsSlickEnums with KebsSlickValueEnums {
      override def kebsDatabaseEnumNaming: EnumNaming = EnumNaming.snakeCase
    }
  }
  object SnakeCaseDriver extends SnakeCaseDriver

  // what the migration guide gives for a list that holds the names of entries with a value
  trait NamedListDriver extends ExPostgresProfile with PgArraySupport with KebsSlickSupport {
    override val api: EnumAPI = new EnumAPI {}
    trait EnumAPI extends ExtPostgresAPI with ArrayImplicits with KebsBasicImplicits with KebsSlickEnums with KebsSlickValueEnums {
      implicit lazy val sizeListColumn: BaseColumnType[List[Size]] =
        namedEnumListColumn(implicitly[EnumLike[Size]], kebsDatabaseEnumNaming)
    }
  }
  object NamedListDriver extends NamedListDriver

  // next to everything else a profile mixes in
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
  }
  object FullDriver extends FullDriver

  case class Id(value: Int)

  object ByName {
    import NamesDriver.api._

    class Rows(tag: Tag) extends Table[List[Size]](tag, "rows") {
      def sizes      = column[List[Size]]("sizes")
      override def * = sizes
    }
    def contains(sizes: List[Size]): String = TableQuery[Rows].map(_.sizes @> sizes).result.statements.mkString
  }

  object ByValue {
    import EnumProfiles.DefaultDriver.api._

    class Rows(tag: Tag) extends Table[(List[Size], Seq[Size])](tag, "rows") {
      def sizes      = column[List[Size]]("sizes")
      def more       = column[Seq[Size]]("more")
      override def * = (sizes, more)
    }
    def contains(sizes: List[Size]): String   = TableQuery[Rows].map(_.sizes @> sizes).result.statements.mkString
    def seqContains(sizes: Seq[Size]): String = TableQuery[Rows].map(_.more @> sizes).result.statements.mkString
  }

  object NamedList {
    import NamedListDriver.api._

    class Rows(tag: Tag) extends Table[List[Size]](tag, "rows") {
      def sizes      = column[List[Size]]("sizes")
      override def * = sizes
    }
    def contains(sizes: List[Size]): String = TableQuery[Rows].map(_.sizes @> sizes).result.statements.mkString
  }

  object Full {
    import FullDriver.api._

    class Rows(tag: Tag) extends Table[(List[Color], List[Level], List[Size], List[Id])](tag, "rows") {
      def colors     = column[List[Color]]("colors")
      def levels     = column[List[Level]]("levels")
      def sizes      = column[List[Size]]("sizes")
      def ids        = column[List[Id]]("ids")
      override def * = (colors, levels, sizes, ids)
    }
    def contains(colors: List[Color], levels: List[Level], sizes: List[Size], ids: List[Id]): String =
      TableQuery[Rows].map(r => (r.colors @> colors, r.levels @> levels, r.sizes @> sizes, r.ids @> ids)).result.statements.mkString
  }
}

// one trait for enums by name and one for value enums by value, as in every other module
class SlickEnumTraitsTests extends AnyFunSuite with Matchers with KebsEnumeratum with KebsValueEnumeratum {
  import EnumProfiles._
  import SlickEnumTraitsTests._

  private def stored(driver: ExPostgresProfile)(columnType: Any, value: Any): Any = mapped[Any, Any](driver)(columnType).map(value)
  private def read(driver: ExPostgresProfile)(columnType: Any, raw: Any): Any     = mapped[Any, Any](driver)(columnType).comap(raw)

  test("KebsSlickEnums alone stores an enum by name, one with a value too") {
    import NamesDriver.api._
    stored(NamesDriver)(implicitly[BaseColumnType[Color]], Color.DarkBlue) shouldBe "DarkBlue"
    stored(NamesDriver)(implicitly[BaseColumnType[Size]], Size.Small) shouldBe "Small"
    stored(NamesDriver)(implicitly[BaseColumnType[List[Size]]], List(Size.Small)) shouldBe List("Small")
    stored(NamesDriver)(implicitly[BaseColumnType[Seq[Size]]], Seq(Size.Small)) shouldBe List("Small")
    implicitly[NamesDriver.ToFromStringForHstore[Size]].to(Size.Small) shouldBe "Small"
    read(NamesDriver)(implicitly[BaseColumnType[Size]], "Small") shouldBe Size.Small
    ByName.contains(List(Size.Small)) shouldBe """select "sizes" @> '{Small}' from "rows""""
  }

  test("KebsSlickEnums alone has no column for a value enum") {
    import NamesDriver.api._
    compileErrors("implicitly[BaseColumnType[Level]]") should not be empty
    compileErrors("implicitly[BaseColumnType[List[Level]]]") should not be empty
    compileErrors("implicitly[NamesDriver.ToFromStringForHstore[Level]]") should not be empty
  }

  test("KebsSlickValueEnums alone stores a value enum by value, one with a name too") {
    import ValuesDriver.api._
    stored(ValuesDriver)(implicitly[BaseColumnType[Level]], Level.High) shouldBe 2
    stored(ValuesDriver)(implicitly[BaseColumnType[Size]], Size.Small) shouldBe "s"
    stored(ValuesDriver)(implicitly[BaseColumnType[List[Size]]], List(Size.Small)) shouldBe List("s")
    stored(ValuesDriver)(implicitly[BaseColumnType[Seq[Size]]], Seq(Size.Small)) shouldBe List("s")
    implicitly[ValuesDriver.ToFromStringForHstore[Size]].to(Size.Small) shouldBe "s"
    read(ValuesDriver)(implicitly[BaseColumnType[Size]], "s") shouldBe Size.Small
  }

  test("KebsSlickValueEnums alone has no column for an enum") {
    import ValuesDriver.api._
    compileErrors("implicitly[BaseColumnType[Color]]") should not be empty
    compileErrors("implicitly[BaseColumnType[List[Color]]]") should not be empty
    compileErrors("implicitly[ValuesDriver.ToFromStringForHstore[Color]]") should not be empty
  }

  test("with both, an entry that has a name and a value is stored by its value everywhere") {
    import DefaultDriver.api._
    stored(DefaultDriver)(implicitly[BaseColumnType[Color]], Color.DarkBlue) shouldBe "DarkBlue"
    stored(DefaultDriver)(implicitly[BaseColumnType[Level]], Level.High) shouldBe 2
    stored(DefaultDriver)(implicitly[BaseColumnType[Size]], Size.Small) shouldBe "s"
    stored(DefaultDriver)(implicitly[BaseColumnType[List[Size]]], List(Size.Small)) shouldBe List("s")
    stored(DefaultDriver)(implicitly[BaseColumnType[Seq[Size]]], Seq(Size.Small)) shouldBe List("s")
    implicitly[DefaultDriver.ToFromStringForHstore[Size]].to(Size.Small) shouldBe "s"
    implicitly[DefaultDriver.ToFromStringForHstore[Size]].from("l") shouldBe Size.Large
    read(DefaultDriver)(implicitly[BaseColumnType[List[Size]]], List("l", "s")) shouldBe List(Size.Large, Size.Small)
  }

  test("with both, array operators on such an entry compare values") {
    ByValue.contains(List(Size.Small)) shouldBe """select "sizes" @> '{s}' from "rows""""
    ByValue.seqContains(Seq(Size.Small)) shouldBe """select "more" @> '{s}' from "rows""""
  }

  test("a column type of its own in the API trait keeps one list by name, next to both traits") {
    import NamedListDriver.api._
    stored(NamedListDriver)(implicitly[BaseColumnType[List[Size]]], List(Size.Small)) shouldBe List("Small")
    stored(NamedListDriver)(implicitly[BaseColumnType[Size]], Size.Small) shouldBe "s"
    NamedList.contains(List(Size.Small)) shouldBe """select "sizes" @> '{Small}' from "rows""""
  }

  test("the naming of the database names enums, and no value enum") {
    import SnakeCaseDriver.api._
    stored(SnakeCaseDriver)(implicitly[BaseColumnType[Color]], Color.DarkBlue) shouldBe "dark_blue"
    stored(SnakeCaseDriver)(implicitly[BaseColumnType[List[Color]]], List(Color.DarkBlue)) shouldBe List("dark_blue")
    stored(SnakeCaseDriver)(implicitly[BaseColumnType[Seq[Color]]], Seq(Color.DarkBlue)) shouldBe List("dark_blue")
    implicitly[SnakeCaseDriver.ToFromStringForHstore[Color]].to(Color.DarkBlue) shouldBe "dark_blue"
    stored(SnakeCaseDriver)(implicitly[BaseColumnType[Size]], Size.Small) shouldBe "s"
  }

  test("array operators on enums, value enums and value classes in one profile") {
    Full.contains(List(Color.Red), List(Level.Low), List(Size.Large), List(Id(7))) shouldBe
    """select "colors" @> '{Red}', "levels" @> '{1}', "sizes" @> '{l}', "ids" @> '{7}' from "rows""""
  }
}
