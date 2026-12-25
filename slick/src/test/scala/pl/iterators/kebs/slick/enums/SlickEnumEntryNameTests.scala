package pl.iterators.kebs.slick.enums

import enumeratum.{Enum, EnumEntry}
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import pl.iterators.kebs.enumeratum.KebsEnumeratum

object SlickEnumEntryNameTests {
  sealed trait Status extends EnumEntry
  object Status       extends Enum[Status] {
    case object Active   extends Status { override val entryName = "is-active" }
    case object Inactive extends Status
    val values = findValues
  }
}

class SlickEnumEntryNameTests extends AnyFunSuite with Matchers with KebsEnumeratum {
  import EnumProfiles._
  import SlickEnumEntryNameTests._

  test("enum columns use entryName") {
    import DefaultDriver.api._
    val column = mapped[Status, String](DefaultDriver)(implicitly[BaseColumnType[Status]])
    column.map(Status.Active) shouldBe "is-active"
    column.comap("is-active") shouldBe Status.Active
  }

  test("enum List and Seq columns use entryName") {
    import DefaultDriver.api._
    val list = mapped[List[Status], List[String]](DefaultDriver)(implicitly[BaseColumnType[List[Status]]])
    list.map(List(Status.Active, Status.Inactive)) shouldBe List("is-active", "Inactive")
    list.comap(List("is-active")) shouldBe List(Status.Active)

    val seq = mapped[Seq[Status], List[String]](DefaultDriver)(implicitly[BaseColumnType[Seq[Status]]])
    seq.map(Seq(Status.Active)) shouldBe List("is-active")
    seq.comap(List("is-active", "Inactive")) shouldBe Seq(Status.Active, Status.Inactive)
  }

  test("enum hstore entries use entryName") {
    import DefaultDriver.api._
    val hstore = implicitly[DefaultDriver.ToFromStringForHstore[Status]]
    hstore.to(Status.Active) shouldBe "is-active"
    hstore.from("is-active") shouldBe Status.Active
  }

  test("uppercase enum columns use entryName") {
    import UppercaseDriver.api._
    val column = mapped[Status, String](UppercaseDriver)(implicitly[BaseColumnType[Status]])
    column.map(Status.Active) shouldBe "IS-ACTIVE"
    column.comap("IS-ACTIVE") shouldBe Status.Active

    val seq = mapped[Seq[Status], List[String]](UppercaseDriver)(implicitly[BaseColumnType[Seq[Status]]])
    seq.map(Seq(Status.Active)) shouldBe List("IS-ACTIVE")
  }
}
